package com.recoia.interaction.config;

import com.recoia.grpc.catalog.CatalogGrpcServiceGrpc;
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
    ManagedChannel catalogChannel(@Value("${recoia.grpc.client.catalog}") String address,
                                 @Value("${recoia.grpc.token}") String token) {
        return GrpcChannels.create(address, token);
    }

    @Bean
    CatalogGrpcServiceGrpc.CatalogGrpcServiceBlockingStub catalogStub(@Qualifier("catalogChannel") ManagedChannel channel) {
        return CatalogGrpcServiceGrpc.newBlockingStub(channel);
    }
}
