package com.recoia.analytics;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.recoia.analytics.client.PlatformDataClient;
import com.recoia.grpc.interaction.InteractionStatsResponse;
import com.recoia.grpc.recommendation.RecommendationStatsResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class AnalyticsGraphQlIntegrationTest {

    private static final String QUERY =
            "{\"query\":\"{ platformStats { totalStudents acceptanceRate } }\"}";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private PlatformDataClient platform;

    @Test
    void adminReadsPlatformStats() throws Exception {
        when(platform.countStudents()).thenReturn(34L);
        when(platform.interactionStats(anyInt())).thenReturn(InteractionStatsResponse.newBuilder()
                .setAcceptedCount(3).setRejectedCount(1).build());
        when(platform.recommendationStats(anyInt())).thenReturn(RecommendationStatsResponse.getDefaultInstance());

        // GraphQL sur HTTP est traité en asynchrone
        MvcResult pending = mvc.perform(post("/graphql")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON).content(QUERY))
                .andExpect(request().asyncStarted())
                .andReturn();

        mvc.perform(asyncDispatch(pending))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.platformStats.totalStudents").value(34))
                .andExpect(jsonPath("$.data.platformStats.acceptanceRate").value(0.75));
    }

    @Test
    void studentIsForbidden() throws Exception {
        mvc.perform(post("/graphql")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ETUDIANT")))
                        .contentType(MediaType.APPLICATION_JSON).content(QUERY))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousIsUnauthorized() throws Exception {
        mvc.perform(post("/graphql").contentType(MediaType.APPLICATION_JSON).content(QUERY))
                .andExpect(status().isUnauthorized());
    }
}
