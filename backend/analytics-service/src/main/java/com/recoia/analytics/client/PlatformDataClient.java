package com.recoia.analytics.client;

import com.recoia.analytics.exception.ApiException;
import com.recoia.grpc.catalog.CatalogGrpcServiceGrpc;
import com.recoia.grpc.catalog.FormationIdsRequest;
import com.recoia.grpc.catalog.FormationMessage;
import com.recoia.grpc.common.EmptyRequest;
import com.recoia.grpc.common.LimitRequest;
import com.recoia.grpc.interaction.InteractionGrpcServiceGrpc;
import com.recoia.grpc.interaction.InteractionStatsResponse;
import com.recoia.grpc.recommendation.RecommendationGrpcServiceGrpc;
import com.recoia.grpc.recommendation.RecommendationStatsResponse;
import com.recoia.grpc.user.UserGrpcServiceGrpc;
import io.grpc.StatusRuntimeException;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Collecte des statistiques par gRPC auprès des quatre autres services métier. */
@Component
@RequiredArgsConstructor
public class PlatformDataClient {

    private static final Logger log = LoggerFactory.getLogger(PlatformDataClient.class);
    private static final int TIMEOUT_SECONDS = 5;

    private final UserGrpcServiceGrpc.UserGrpcServiceBlockingStub users;
    private final CatalogGrpcServiceGrpc.CatalogGrpcServiceBlockingStub catalog;
    private final InteractionGrpcServiceGrpc.InteractionGrpcServiceBlockingStub interactions;
    private final RecommendationGrpcServiceGrpc.RecommendationGrpcServiceBlockingStub recommendations;

    public long countStudents() {
        return call("user-service", () -> users.withDeadlineAfter(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .countStudents(EmptyRequest.getDefaultInstance()).getCount());
    }

    public long countFormations() {
        return call("catalog-service", () -> catalog.withDeadlineAfter(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .countActiveFormations(EmptyRequest.getDefaultInstance()).getCount());
    }

    public List<FormationMessage> activeFormations() {
        return call("catalog-service", () -> catalog.withDeadlineAfter(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .listActiveFormations(EmptyRequest.getDefaultInstance()).getFormationsList());
    }

    public List<FormationMessage> formationsByIds(Collection<Long> ids) {
        return call("catalog-service", () -> catalog.withDeadlineAfter(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .getFormationsByIds(FormationIdsRequest.newBuilder().addAllIds(ids).build())
                .getFormationsList());
    }

    public InteractionStatsResponse interactionStats(int limit) {
        return call("interaction-service", () -> interactions
                .withDeadlineAfter(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .getGlobalStats(LimitRequest.newBuilder().setLimit(limit).build()));
    }

    public RecommendationStatsResponse recommendationStats(int limit) {
        return call("recommendation-service", () -> recommendations
                .withDeadlineAfter(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .getRecommendationStats(LimitRequest.newBuilder().setLimit(limit).build()));
    }

    private static <T> T call(String service, Supplier<T> request) {
        try {
            return request.get();
        } catch (StatusRuntimeException e) {
            log.error("Appel gRPC vers {} en échec : {}", service, e.getStatus());
            throw ApiException.unavailable("Le service « " + service + " » est momentanément indisponible");
        }
    }
}
