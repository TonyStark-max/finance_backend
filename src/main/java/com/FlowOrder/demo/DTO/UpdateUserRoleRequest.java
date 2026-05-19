package com.FlowOrder.demo.DTO;

import com.FlowOrder.demo.Entity.Roles;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(
        @NotNull(message = "Role is required")
        Roles role
) {
}
