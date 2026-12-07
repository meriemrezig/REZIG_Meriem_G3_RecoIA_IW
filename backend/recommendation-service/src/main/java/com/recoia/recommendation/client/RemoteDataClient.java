package com.recoia.recommendation.client;

import com.recoia.grpc.catalog.CatalogGrpcServiceGrpc;
import com.recoia.grpc.catalog.FormationIdsRequest;
import com.recoia.grpc.catalog.FormationMessage;
import com.recoia.grpc.common.EmptyRequest;
import com.recoia.grpc.common.UserIdRequest;
import com.recoia.grpc.interaction.FormationRating;
import com.recoia.grpc.interaction.InteractionGrpcServiceGrpc;
import com.recoia.grpc.interaction.UserInteractionsResponse;
import com.recoia.grpc.user.StudentProfileMessage;
import com.recoia.grpc.user.UserGrpcServiceGrpc;
import com.recoia.recommendation.exception.ApiException;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Tous les appels gRPC sortants : user, catalog et interaction. */
@Component
@RequiredArgsConstructor
public class RemoteDataClient {

    private static final Logger log = LoggerFactory.getLogger(RemoteDataClient.class);
    private static final int TIMEOUT_SECONDS = 5;

    private final UserGrpcServiceGrpc.UserGrpcServiceBlockingStub users;
    private final CatalogGrpcServiceGrpc.CatalogGrpcServiceBlockingStub catalog;
    private final InteractionGrpcServiceGrpc.InteractionGrpcServiceBlockingStub interactions;

    public StudentProfileMessage studentProfile(long userId) {
        return call("user-service", () -> users.withDeadlineAfter(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .getStudentProfile(userRequest(userId)));
    }

    public List<Long> studentIds() {
        return call("user-service", () -> users.withDeadlineAfter(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .listStudentIds(EmptyRequest.getDefaultInstance()).getUserIdsList());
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

    public UserInteractionsResponse interactionsOf(long userId) {
        return call("interaction-service", () -> interactions
                .withDeadlineAfter(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .getUserInteractions(userRequest(userId)));
    }

    public List<FormationRating> formationRatings() {
        return call("interaction-service", () -> interactions
                .withDeadlineAfter(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .getFormationRatings(EmptyRequest.getDefaultInstance()).getRatingsList());
    }

    private static UserIdRequest userRequest(long userId) {
        return UserIdRequest.newBuilder().setUserId(userId).build();
    }

    private static <T> T call(String service, Supplier<T> request) {
        try {
            return request.get();
        } catch (StatusRuntimeException e) {
            if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                throw ApiException.notFound(e.getStatus().getDescription());
            }
            log.error("Appel gRPC vers {} en échec : {}", service, e.getStatus());
            throw ApiException.unavailable("Le service « " + service + " » est momentanément indisponible");
        }
    }
}
