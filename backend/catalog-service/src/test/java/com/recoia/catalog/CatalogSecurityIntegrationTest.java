package com.recoia.catalog;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.recoia.catalog.entity.Category;
import com.recoia.catalog.repository.CategoryRepository;
import com.recoia.catalog.repository.FormationRepository;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest
@AutoConfigureMockMvc
class CatalogSecurityIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CategoryRepository categories;

    @Autowired
    private FormationRepository formations;

    private long categoryId;

    private static RequestPostProcessor as(String role) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private String formationJson() {
        return """
                {"title":"Kotlin","description":"Applications Android","categoryId":%d,"level":"DEBUTANT",
                 "modality":"EN_LIGNE","durationHours":20,"provider":"Institut","language":"Français",
                 "keywords":["Kotlin","Android"]}
                """.formatted(categoryId);
    }

    @BeforeEach
    void setUp() {
        formations.deleteAll();
        categories.deleteAll();
        categoryId = categories.save(new Category("Mobile", null)).getId();
    }

    @Test
    void studentCannotCreateAFormation() throws Exception {
        mvc.perform(post("/api/catalog/formations").with(as("ETUDIANT"))
                        .contentType(MediaType.APPLICATION_JSON).content(formationJson()))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousUserCannotReadTheCatalog() throws Exception {
        mvc.perform(get("/api/catalog/formations")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/catalog/public/highlights")).andExpect(status().isOk());
    }

    @Test
    void adminCreatesSearchesAndArchives() throws Exception {
        String created = mvc.perform(post("/api/catalog/formations").with(as("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(formationJson()))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(created, "$.id");

        mvc.perform(get("/api/catalog/formations").param("search", "android").with(as("ETUDIANT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].categoryName").value("Mobile"));

        mvc.perform(delete("/api/catalog/formations/" + id).with(as("ADMIN")))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/catalog/formations/" + id).with(as("ETUDIANT")))
                .andExpect(status().isNotFound());
    }

    @Test
    void importReportsValidAndInvalidRows() throws Exception {
        String csv = """
                title;description;category;level;modality;durationHours;provider
                Swift;Applications iOS;Mobile;DEBUTANT;EN_LIGNE;10;Institut
                Erreur;Sans niveau;Mobile;;EN_LIGNE;10;Institut
                """;
        var file = new MockMultipartFile("file", "formations.csv", "text/csv",
                csv.getBytes(StandardCharsets.UTF_8));

        mvc.perform(multipart("/api/catalog/import").file(file).with(as("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(1))
                .andExpect(jsonPath("$.skipped").value(1));
    }
}
