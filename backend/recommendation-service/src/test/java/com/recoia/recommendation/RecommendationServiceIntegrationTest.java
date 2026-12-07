package com.recoia.recommendation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.recoia.grpc.catalog.FormationMessage;
import com.recoia.grpc.interaction.FeedbackMessage;
import com.recoia.grpc.interaction.UserInteractionsResponse;
import com.recoia.grpc.user.StudentProfileMessage;
import com.recoia.recommendation.client.RemoteDataClient;
import com.recoia.recommendation.dto.RecommendationListResponse;
import com.recoia.recommendation.repository.RecommendationRepository;
import com.recoia.recommendation.service.RecommendationService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** Chaîne complète service → moteur → base, avec des réponses gRPC simulées. */
@SpringBootTest
class RecommendationServiceIntegrationTest {

    @Autowired
    private RecommendationService service;

    @Autowired
    private RecommendationRepository repository;

    @MockitoBean
    private RemoteDataClient remote;

    private static FormationMessage formation(long id, String title, String keyword) {
        return FormationMessage.newBuilder().setId(id).setTitle(title).setDescription(title)
                .setCategory("Informatique").addKeywords(keyword).setLevel("DEBUTANT")
                .setModality("EN_LIGNE").setDurationHours(10).setActive(true).build();
    }

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        when(remote.studentProfile(1)).thenReturn(
                StudentProfileMessage.newBuilder().setUserId(1).addSkills("Python").build());
        when(remote.activeFormations()).thenReturn(List.of(
                formation(10, "Python débutant", "Python"),
                formation(11, "Python avancé", "Python"),
                formation(12, "Marketing", "SEO")));
        when(remote.formationRatings()).thenReturn(List.of());
        when(remote.interactionsOf(1)).thenReturn(UserInteractionsResponse.getDefaultInstance());
    }

    @Test
    void recommendationsAreComputedAndStored() {
        RecommendationListResponse response = service.recommend(1, 5);

        assertThat(response.profileComplete()).isTrue();
        assertThat(response.items()).extracting(i -> i.formation().id()).containsExactly(10L, 11L);
        assertThat(repository.findByUserId(1L)).hasSize(2);
    }

    @Test
    void negativeFeedbackChangesTheNextList() {
        service.recommend(1, 5);
        when(remote.interactionsOf(1)).thenReturn(UserInteractionsResponse.newBuilder()
                .addFeedbacks(FeedbackMessage.newBuilder().setFormationId(10).setLiked(false))
                .build());

        RecommendationListResponse response = service.recommend(1, 5);

        assertThat(response.items()).extracting(i -> i.formation().id()).doesNotContain(10L);
        assertThat(repository.findByUserId(1L))
                .filteredOn(r -> r.getFormationId() == 10L)
                .allMatch(r -> !r.isActive());
    }
}
