package com.FlowOrder.demo.DTO;

import com.FlowOrder.demo.Entity.RecordType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record FinancialRecordResponse(
        Long id,
        BigDecimal amount,
        RecordType type,
        String category,
        LocalDate recordDate,
        String description,
        Integer createdByUserId,
        String createdByEmail,
        Instant createdAt,
        Instant updatedAt
) {
}
