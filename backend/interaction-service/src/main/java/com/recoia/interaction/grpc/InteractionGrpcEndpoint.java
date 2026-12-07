package com.recoia.interaction.grpc;

import com.recoia.grpc.common.EmptyRequest;
import com.recoia.grpc.common.LimitRequest;
import com.recoia.grpc.common.UserIdRequest;
import com.recoia.grpc.interaction.FormationRatingsResponse;
import com.recoia.grpc.interaction.InteractionGrpcServiceGrpc;
import com.recoia.grpc.interaction.InteractionStatsResponse;
import com.recoia.grpc.interaction.UserInteractionsResponse;
import com.recoia.interaction.service.InteractionStatsService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** API gRPC interne de interaction-service. */
@Component
@RequiredArgsConstructor
public class InteractionGrpcEndpoint extends InteractionGrpcServiceGrpc.InteractionGrpcServiceImplBase {

    private final InteractionStatsService stats;

    @Override
    public void getUserInteractions(UserIdRequest request, StreamObserver<UserInteractionsResponse> observer) {
        observer.onNext(stats.userInteractions(request.getUserId()));
        observer.onCompleted();
    }

    @Override
    public void getFormationRatings(EmptyRequest request, StreamObserver<FormationRatingsResponse> observer) {
        observer.onNext(stats.formationRatings());
        observer.onCompleted();
    }

    @Override
    public void getGlobalStats(LimitRequest request, StreamObserver<InteractionStatsResponse> observer) {
        observer.onNext(stats.globalStats(request.getLimit()));
        observer.onCompleted();
    }
}
