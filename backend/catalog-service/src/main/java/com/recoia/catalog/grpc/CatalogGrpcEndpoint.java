package com.recoia.catalog.grpc;

import com.recoia.catalog.dto.FormationResponse;
import com.recoia.catalog.service.FormationService;
import com.recoia.grpc.catalog.CatalogGrpcServiceGrpc;
import com.recoia.grpc.catalog.FormationIdsRequest;
import com.recoia.grpc.catalog.FormationListResponse;
import com.recoia.grpc.catalog.FormationMessage;
import com.recoia.grpc.common.CountResponse;
import com.recoia.grpc.common.EmptyRequest;
import io.grpc.stub.StreamObserver;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** API gRPC interne de catalog-service. */
@Component
@RequiredArgsConstructor
public class CatalogGrpcEndpoint extends CatalogGrpcServiceGrpc.CatalogGrpcServiceImplBase {

    private final FormationService formationService;

    @Override
    public void listActiveFormations(EmptyRequest request, StreamObserver<FormationListResponse> observer) {
        reply(formationService.allActive(), observer);
    }

    @Override
    public void getFormationsByIds(FormationIdsRequest request, StreamObserver<FormationListResponse> observer) {
        reply(formationService.getByIds(request.getIdsList()), observer);
    }

    @Override
    public void countActiveFormations(EmptyRequest request, StreamObserver<CountResponse> observer) {
        observer.onNext(CountResponse.newBuilder().setCount(formationService.countActive()).build());
        observer.onCompleted();
    }

    private void reply(List<FormationResponse> formations, StreamObserver<FormationListResponse> observer) {
        FormationListResponse.Builder response = FormationListResponse.newBuilder();
        formations.forEach(formation -> response.addFormations(toMessage(formation)));
        observer.onNext(response.build());
        observer.onCompleted();
    }

    private static FormationMessage toMessage(FormationResponse f) {
        return FormationMessage.newBuilder()
                .setId(f.id())
                .setTitle(f.title())
                .setDescription(f.description())
                .setCategory(f.categoryName())
                .addAllKeywords(f.keywords())
                .setLevel(f.level().name())
                .setModality(f.modality().name())
                .setDurationHours(f.durationHours())
                .setProvider(f.provider())
                .setImageUrl(Objects.toString(f.imageUrl(), ""))
                .setActive(f.active())
                .build();
    }
}
