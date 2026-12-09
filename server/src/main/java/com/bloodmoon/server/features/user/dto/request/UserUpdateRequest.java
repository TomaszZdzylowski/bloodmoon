package com.bloodmoon.server.features.user.dto.request;

import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
        @Size(max = 255) String firstName,
        @Size(max = 255) String lastName
) {
}
