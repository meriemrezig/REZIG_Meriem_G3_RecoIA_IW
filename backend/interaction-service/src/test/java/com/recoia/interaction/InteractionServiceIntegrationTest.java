package com.recoia.interaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import com.recoia.interaction.client.CatalogClient;
import com.recoia.interaction.exception.ApiException;
import com.recoia.interaction.repository.ConsultationRepository;
import com.recoia.interaction.repository.FavoriteRepository;
import com.recoia.interaction.repository.FeedbackRepository;
import com.recoia.interaction.repository.RatingRepository;
import com.recoia.interaction.service.InteractionService;
import com.recoia.interaction.service.InteractionStatsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** Service + requêtes JPA réelles (H2) ; l'appel gRPC au catalogue est simulé. */
@SpringBootTest
class InteractionServiceIntegrationTest {

    @Autowired
    private InteractionService service;
    @Autowired
    private InteractionStatsService stats;
    @Autowired
    private ConsultationRepository consultations;
    @Autowired
    private RatingRepository ratings;
    @Autowired
    private FavoriteRepository favorites;
    @Autowired
    private FeedbackRepository feedbacks;

    @MockitoBean
    private CatalogClient catalog;

    @BeforeEach
    void setUp() {
        consultations.deleteAll();
        ratings.deleteAll();
        favorites.deleteAll();
        feedbacks.deleteAll();
        when(catalog.isActiveFormation(anyLong())).thenReturn(true);
    }

    @Test
    void ratingAndFeedbackAreUpdatedNotDuplicated() {
        service.rate(1, 10, 2, "moyen");
        service.rate(1, 10, 5, null);
        service.giveFeedback(1, 10, true);
        service.giveFeedback(1, 10, false);

        assertThat(ratings.findAll()).hasSize(1);
        assertThat(service.ratingSummary(10).average()).isEqualTo(5.0);
        assertThat(stats.globalStats(5).getRejectedCount()).isEqualTo(1);
        assertThat(stats.globalStats(5).getAcceptedCount()).isZero();
    }

    @Test
    void favoritesAreIdempotentAndRemovable() {
        service.addFavorite(1, 10);
        service.addFavorite(1, 10);
        assertThat(service.myInteractions(1).favoriteIds()).containsExactly(10L);

        service.removeFavorite(1, 10);
        assertThat(service.myInteractions(1).favoriteIds()).isEmpty();
    }

    @Test
    void immediateReloadCountsOneConsultation() {
        service.recordConsultation(1, 10);
        service.recordConsultation(1, 10);
        service.recordConsultation(2, 10);

        assertThat(stats.globalStats(5).getMostViewed(0).getCount()).isEqualTo(2);
    }

    @Test
    void unknownFormationIsRejected() {
        when(catalog.isActiveFormation(99)).thenReturn(false);

        assertThatThrownBy(() -> service.addFavorite(1, 99)).isInstanceOf(ApiException.class);
    }
}
