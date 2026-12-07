package com.recoia.interaction.client;

import com.recoia.grpc.catalog.CatalogGrpcServiceGrpc;
import com.recoia.grpc.catalog.FormationIdsRequest;
import com.recoia.grpc.catalog.FormationMessage;
import com.recoia.interaction.exception.ApiException;
import io.grpc.StatusRuntimeException;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Appels gRPC vers catalog-service. */
@Component
@RequiredArgsConstructor
public class CatalogClient {

    private static final Logger log = LoggerFactory.getLogger(CatalogClient.class);

    private final CatalogGrpcServiceGrpc.CatalogGrpcServiceBlockingStub catalog;

    public boolean isActiveFormation(long formationId) {
        try {
            return catalog.withDeadlineAfter(5, TimeUnit.SECONDS)
                    .getFormationsByIds(FormationIdsRequest.newBuilder().addIds(formationId).build())
                    .getFormationsList().stream()
                    .anyMatch(FormationMessage::getActive);
        } catch (StatusRuntimeException e) {
            log.error("Appel gRPC vers catalog-service en échec : {}", e.getStatus());
            throw ApiException.unavailable("Le service catalogue est momentanément indisponible");
        }
    }
}
