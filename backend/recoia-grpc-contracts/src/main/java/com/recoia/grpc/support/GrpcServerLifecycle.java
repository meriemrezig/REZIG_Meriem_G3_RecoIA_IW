package com.recoia.grpc.support;

import io.grpc.BindableService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.ServerInterceptors;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;

/** Démarre le serveur gRPC avec l'application Spring et l'arrête proprement avec elle. */
public class GrpcServerLifecycle implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(GrpcServerLifecycle.class);

    private final int port;
    private final String token;
    private final List<BindableService> services;
    private Server server;

    public GrpcServerLifecycle(int port, String token, List<BindableService> services) {
        this.port = port;
        this.token = token;
        this.services = services;
    }

    @Override
    public void start() {
        ServerBuilder<?> builder = ServerBuilder.forPort(port);
        services.forEach(service ->
                builder.addService(ServerInterceptors.intercept(service, InternalAuth.server(token))));
        try {
            server = builder.build().start();
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de démarrer le serveur gRPC sur le port " + port, e);
        }
        log.info("Serveur gRPC démarré sur le port {}", port);
    }

    @Override
    public void stop() {
        if (server == null) {
            return;
        }
        server.shutdown();
        try {
            if (!server.awaitTermination(5, TimeUnit.SECONDS)) {
                server.shutdownNow();
            }
        } catch (InterruptedException e) {
            server.shutdownNow();
            Thread.currentThread().interrupt();
        }
        server = null;
    }

    @Override
    public boolean isRunning() {
        return server != null && !server.isShutdown();
    }
}
