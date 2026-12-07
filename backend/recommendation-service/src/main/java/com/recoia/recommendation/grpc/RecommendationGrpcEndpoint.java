package com.recoia.recommendation.grpc;

import com.recoia.grpc.common.FormationCount;
import com.recoia.grpc.common.LimitRequest;
import com.recoia.grpc.recommendation.RecommendationGrpcServiceGrpc;
import com.recoia.grpc.recommendation.RecommendationStatsResponse;
import com.recoia.recommendation.repository.RecommendationRepository;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

/** API gRPC interne de recommendation-service. */
@Component
@RequiredArgsConstructor
public class RecommendationGrpcEndpoint
        extends RecommendationGrpcServiceGrpc.RecommendationGrpcServiceImplBase {

    private final RecommendationRepository repository;

    @Override
    public void getRecommendationStats(LimitRequest request,
                                       StreamObserver<RecommendationStatsResponse> observer) {
        RecommendationStatsResponse.Builder response = RecommendationStatsResponse.newBuilder()
                .setTotalRecommendations(repository.count())
                .setAverageScore(repository.averageScore());
        repository.mostRecommended(PageRequest.of(0, Math.clamp(request.getLimit(), 1, 200)))
                .forEach(row -> response.addMostRecommended(FormationCount.newBuilder()
                        .setFormationId(row.formationId())
                        .setCount(row.count())));
        observer.onNext(response.build());
        observer.onCompleted();
    }
}
