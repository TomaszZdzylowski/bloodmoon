package com.bloodmoon.server.features.user.mapper;

import com.bloodmoon.server.features.auth.dto.request.RegisterRequest;
import com.bloodmoon.server.features.user.dto.request.UserUpdateRequest;
import com.bloodmoon.server.features.user.dto.response.UserResponse;
import com.bloodmoon.server.features.user.entity.User;

import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public User toEntity(RegisterRequest request, String email, String password) {
        return new User(email, password, request.firstName(), request.lastName());
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getCreatedAt());
    }

    public void updateEntity(UserUpdateRequest request, User user) {
        user.updateProfile(request.firstName(), request.lastName());
    }

    public List<UserResponse> toResponseList(List<User> users) {
        return users.stream().map(this::toResponse).toList();
    }
}
