package com.recoia.analytics.config;

import com.recoia.grpc.catalog.CatalogGrpcServiceGrpc;
import com.recoia.grpc.interaction.InteractionGrpcServiceGrpc;
import com.recoia.grpc.recommendation.RecommendationGrpcServiceGrpc;
import com.recoia.grpc.user.UserGrpcServiceGrpc;
import com.recoia.grpc.support.GrpcChannels;
import io.grpc.ManagedChannel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Canaux et stubs gRPC vers les autres microservices. */
@Configuration
public class GrpcClientConfig {

    @Bean(destroyMethod = "shutdown")
    ManagedChannel userChannel(@Value("${recoia.grpc.client.user}") String address,
                              @Value("${recoia.grpc.token}") String token) {
        return GrpcChannels.create(address, token);
    }

    @Bean
    UserGrpcServiceGrpc.UserGrpcServiceBlockingStub userStub(@Qualifier("userChannel") ManagedChannel channel) {
        return UserGrpcServiceGrpc.newBlockingStub(channel);
    }

    @Bean(destroyMethod = "shutdown")
    ManagedChannel catalogChannel(@Value("${recoia.grpc.client.catalog}") String address,
                                 @Value("${recoia.grpc.token}") String token) {
        return GrpcChannels.create(address, token);
    }

    @Bean
    CatalogGrpcServiceGrpc.CatalogGrpcServiceBlockingStub catalogStub(@Qualifier("catalogChannel") ManagedChannel channel) {
        return CatalogGrpcServiceGrpc.newBlockingStub(channel);
    }

    @Bean(destroyMethod = "shutdown")
    ManagedChannel interactionChannel(@Value("${recoia.grpc.client.interaction}") String address,
                                     @Value("${recoia.grpc.token}") String token) {
        return GrpcChannels.create(address, token);
    }

    @Bean
    InteractionGrpcServiceGrpc.InteractionGrpcServiceBlockingStub interactionStub(@Qualifier("interactionChannel") ManagedChannel channel) {
        return InteractionGrpcServiceGrpc.newBlockingStub(channel);
    }

    @Bean(destroyMethod = "shutdown")
    ManagedChannel recommendationChannel(@Value("${recoia.grpc.client.recommendation}") String address,
                                        @Value("${recoia.grpc.token}") String token) {
        return GrpcChannels.create(address, token);
    }

    @Bean
    RecommendationGrpcServiceGrpc.RecommendationGrpcServiceBlockingStub recommendationStub(@Qualifier("recommendationChannel") ManagedChannel channel) {
        return RecommendationGrpcServiceGrpc.newBlockingStub(channel);
    }
}
