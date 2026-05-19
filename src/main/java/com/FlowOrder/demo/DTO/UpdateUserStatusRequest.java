package com.FlowOrder.demo.DTO;

import com.FlowOrder.demo.Entity.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull(message = "Status is required")
        UserStatus status
) {
}
