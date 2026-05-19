package com.FlowOrder.demo.DTO;

import com.FlowOrder.demo.Entity.Roles;
import com.FlowOrder.demo.Entity.UserStatus;

import java.time.Instant;

public record UserResponse(
        Integer id,
        String fullName,
        String email,
        Roles role,
        UserStatus status,
        Instant createdAt
) {
}
