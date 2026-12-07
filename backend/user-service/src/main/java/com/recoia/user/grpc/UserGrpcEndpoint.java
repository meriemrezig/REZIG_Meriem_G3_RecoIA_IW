package com.recoia.user.grpc;

import com.recoia.grpc.common.CountResponse;
import com.recoia.grpc.common.EmptyRequest;
import com.recoia.grpc.common.UserIdRequest;
import com.recoia.grpc.user.StudentIdsResponse;
import com.recoia.grpc.user.StudentProfileMessage;
import com.recoia.grpc.user.UserGrpcServiceGrpc;
import com.recoia.user.dto.UserResponse;
import com.recoia.user.exception.ApiException;
import com.recoia.user.service.UserService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** API gRPC interne de user-service. */
@Component
@RequiredArgsConstructor
public class UserGrpcEndpoint extends UserGrpcServiceGrpc.UserGrpcServiceImplBase {

    private final UserService userService;

    @Override
    public void getStudentProfile(UserIdRequest request, StreamObserver<StudentProfileMessage> observer) {
        try {
            observer.onNext(toMessage(userService.getStudent(request.getUserId())));
            observer.onCompleted();
        } catch (ApiException e) {
            observer.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void listStudentIds(EmptyRequest request, StreamObserver<StudentIdsResponse> observer) {
        observer.onNext(StudentIdsResponse.newBuilder()
                .addAllUserIds(userService.activeStudentIds())
                .build());
        observer.onCompleted();
    }

    @Override
    public void countStudents(EmptyRequest request, StreamObserver<CountResponse> observer) {
        observer.onNext(CountResponse.newBuilder().setCount(userService.countStudents()).build());
        observer.onCompleted();
    }

    private static StudentProfileMessage toMessage(UserResponse user) {
        // protobuf n'accepte pas null : une valeur absente devient "" ou 0
        return StudentProfileMessage.newBuilder()
                .setUserId(user.id())
                .addAllSkills(user.skills())
                .addAllInterests(user.interests())
                .addAllPreferredCategories(user.preferredCategories())
                .setFieldOfStudy(Objects.toString(user.fieldOfStudy(), ""))
                .setAcademicBackground(Objects.toString(user.academicBackground(), ""))
                .setGoal(Objects.toString(user.goal(), ""))
                .setLevel(Objects.toString(user.level(), ""))
                .setPreferredModality(Objects.toString(user.preferredModality(), ""))
                .setMaxDurationHours(user.maxDurationHours() == null ? 0 : user.maxDurationHours())
                .build();
    }
}
