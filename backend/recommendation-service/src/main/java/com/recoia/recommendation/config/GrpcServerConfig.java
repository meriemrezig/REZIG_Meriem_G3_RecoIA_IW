package com.recoia.recommendation.config;

import com.recoia.grpc.support.GrpcServerLifecycle;
import io.grpc.BindableService;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Publie en gRPC tous les composants Spring qui implémentent un service gRPC. */
@Configuration
public class GrpcServerConfig {

    @Bean
    GrpcServerLifecycle grpcServer(@Value("${recoia.grpc.server.port}") int port,
                                   @Value("${recoia.grpc.token}") String token,
                                   List<BindableService> services) {
        return new GrpcServerLifecycle(port, token, services);
    }
}
