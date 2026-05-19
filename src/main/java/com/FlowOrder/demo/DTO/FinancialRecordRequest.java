package com.FlowOrder.demo.DTO;

import com.FlowOrder.demo.Entity.RecordType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FinancialRecordRequest(
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        @Digits(integer = 12, fraction = 2, message = "Amount must have up to 12 integer digits and 2 decimal places")
        BigDecimal amount,

        @NotNull(message = "Type is required")
        RecordType type,

        @NotBlank(message = "Category is required")
        @Size(max = 100, message = "Category can be at most 100 characters")
        String category,

        @NotNull(message = "Record date is required")
        LocalDate recordDate,

        @Size(max = 500, message = "Description can be at most 500 characters")
        String description
) {
}
