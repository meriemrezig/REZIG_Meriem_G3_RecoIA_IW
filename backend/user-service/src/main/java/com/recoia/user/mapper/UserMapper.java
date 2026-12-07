package com.recoia.user.mapper;

import com.recoia.user.dto.UserResponse;
import com.recoia.user.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);
}
