package com.FlowOrder.demo.Services;

import com.FlowOrder.demo.DTO.CategoryTotalResponse;
import com.FlowOrder.demo.DTO.DashboardSummaryResponse;
import com.FlowOrder.demo.DTO.TrendPointResponse;
import com.FlowOrder.demo.Entity.FinancialRecord;
import com.FlowOrder.demo.Entity.RecordType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final FinancialRecordService financialRecordService;

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary(LocalDate startDate, LocalDate endDate) {
        List<FinancialRecord> records = financialRecordService.findForSummary(startDate, endDate);

        BigDecimal totalIncome = sumByType(records, RecordType.INCOME);
        BigDecimal totalExpenses = sumByType(records, RecordType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        List<CategoryTotalResponse> categoryTotals = records.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        FinancialRecord::getCategory,
                        java.util.stream.Collectors.reducing(
                                BigDecimal.ZERO,
                                FinancialRecord::getAmount,
                                BigDecimal::add
                        )
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .map(entry -> new CategoryTotalResponse(entry.getKey(), entry.getValue()))
                .toList();

        Map<YearMonth, List<FinancialRecord>> monthlyGroups = records.stream()
                .collect(java.util.stream.Collectors.groupingBy(record -> YearMonth.from(record.getRecordDate())));

        List<TrendPointResponse> trends = monthlyGroups.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    BigDecimal income = sumByType(entry.getValue(), RecordType.INCOME);
                    BigDecimal expense = sumByType(entry.getValue(), RecordType.EXPENSE);
                    return new TrendPointResponse(
                            entry.getKey().toString(),
                            income,
                            expense,
                            income.subtract(expense)
                    );
                })
                .toList();

        List<com.FlowOrder.demo.DTO.FinancialRecordResponse> recentActivity = records.stream()
                .sorted(Comparator.comparing(FinancialRecord::getRecordDate).reversed().thenComparing(FinancialRecord::getCreatedAt).reversed())
                .limit(5)
                .map(financialRecordService::toResponse)
                .toList();

        return new DashboardSummaryResponse(
                totalIncome,
                totalExpenses,
                netBalance,
                records.size(),
                categoryTotals,
                trends,
                recentActivity
        );
    }

    private BigDecimal sumByType(List<FinancialRecord> records, RecordType type) {
        return records.stream()
                .filter(record -> record.getType() == type)
                .map(FinancialRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
