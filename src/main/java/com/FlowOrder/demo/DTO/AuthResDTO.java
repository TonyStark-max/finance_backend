package com.FlowOrder.demo.DTO;

import com.FlowOrder.demo.Entity.Roles;
import com.FlowOrder.demo.Entity.UserStatus;

public record AuthResDTO(
        String token,
        Integer userId,
        String email,
        String fullName,
        Roles role,
        UserStatus status
) {
}
