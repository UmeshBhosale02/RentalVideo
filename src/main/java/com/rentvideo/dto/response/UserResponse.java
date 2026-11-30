package com.rentvideo.dto.response;

import com.rentvideo.enums.UserRole;

public record UserResponse(Long id, String email, String firstName, String lastName, UserRole role) {
}
