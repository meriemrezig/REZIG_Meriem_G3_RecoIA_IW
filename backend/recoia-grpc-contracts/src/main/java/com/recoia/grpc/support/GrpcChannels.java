package com.recoia.grpc.support;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

/** Création des canaux gRPC clients (réseau interne, sans TLS en environnement local). */
public final class GrpcChannels {

    private GrpcChannels() {
    }

    public static ManagedChannel create(String address, String token) {
        return ManagedChannelBuilder.forTarget(address)
                .usePlaintext()
                .intercept(InternalAuth.client(token))
                .build();
    }
}
