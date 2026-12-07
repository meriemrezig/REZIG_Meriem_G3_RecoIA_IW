package com.recoia.grpc.support;

import io.grpc.ClientInterceptor;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.Status;
import io.grpc.stub.MetadataUtils;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Authentification entre microservices : chaque appel gRPC transporte un jeton partagé
 * (propriété recoia.grpc.token), vérifié par le serveur appelé.
 */
public final class InternalAuth {

    private static final Metadata.Key<String> TOKEN =
            Metadata.Key.of("x-internal-token", Metadata.ASCII_STRING_MARSHALLER);

    private InternalAuth() {
    }

    public static ClientInterceptor client(String token) {
        Metadata headers = new Metadata();
        headers.put(TOKEN, token);
        return MetadataUtils.newAttachHeadersInterceptor(headers);
    }

    public static ServerInterceptor server(String token) {
        byte[] expected = token.getBytes(StandardCharsets.UTF_8);
        return new ServerInterceptor() {
            @Override
            public <Q, R> ServerCall.Listener<Q> interceptCall(ServerCall<Q, R> call, Metadata headers,
                                                               ServerCallHandler<Q, R> next) {
                String received = headers.get(TOKEN);
                if (received == null
                        || !MessageDigest.isEqual(expected, received.getBytes(StandardCharsets.UTF_8))) {
                    call.close(Status.UNAUTHENTICATED.withDescription("Jeton interne invalide"), new Metadata());
                    return new ServerCall.Listener<Q>() {
                    };
                }
                return next.startCall(call, headers);
            }
        };
    }
}
