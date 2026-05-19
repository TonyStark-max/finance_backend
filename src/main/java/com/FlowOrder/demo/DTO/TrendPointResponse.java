package com.FlowOrder.demo.DTO;

import java.math.BigDecimal;

public record TrendPointResponse(
        String period,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal net
) {
}
