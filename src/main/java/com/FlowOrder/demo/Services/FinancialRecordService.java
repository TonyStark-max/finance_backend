package com.FlowOrder.demo.Services;

import com.FlowOrder.demo.DTO.FinancialRecordRequest;
import com.FlowOrder.demo.DTO.FinancialRecordResponse;
import com.FlowOrder.demo.Entity.FinancialRecord;
import com.FlowOrder.demo.Entity.RecordType;
import com.FlowOrder.demo.Entity.Users;
import com.FlowOrder.demo.Exceptions.BadRequestException;
import com.FlowOrder.demo.Exceptions.ResourceNotFoundException;
import com.FlowOrder.demo.Repositories.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinancialRecordService {
    private final FinancialRecordRepository financialRecordRepository;

    @Transactional
    public FinancialRecordResponse create(FinancialRecordRequest request, Users actor) {
        validateDateRange(request.recordDate(), request.recordDate());
        FinancialRecord record = new FinancialRecord(
                request.amount(),
                request.type(),
                request.category().trim(),
                request.recordDate(),
                normalizeDescription(request.description()),
                actor
        );
        financialRecordRepository.save(record);
        return toResponse(record);
    }

    @Transactional(readOnly = true)
    public List<FinancialRecordResponse> list(
            RecordType type,
            String category,
            LocalDate startDate,
            LocalDate endDate
    ) {
        LocalDate effectiveStart = startDate != null ? startDate : LocalDate.of(2000, 1, 1);
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now().plusYears(10);
        validateDateRange(effectiveStart, effectiveEnd);

        return financialRecordRepository.findAllByRecordDateBetween(
                        effectiveStart,
                        effectiveEnd,
                        Sort.by(Sort.Direction.DESC, "recordDate").and(Sort.by(Sort.Direction.DESC, "createdAt"))
                ).stream()
                .filter(record -> type == null || record.getType() == type)
                .filter(record -> category == null || record.getCategory().equalsIgnoreCase(category.trim()))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FinancialRecordResponse getById(Long id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public FinancialRecordResponse update(Long id, FinancialRecordRequest request) {
        FinancialRecord record = getEntity(id);
        record.update(
                request.amount(),
                request.type(),
                request.category().trim(),
                request.recordDate(),
                normalizeDescription(request.description())
        );
        return toResponse(record);
    }

    @Transactional
    public void delete(Long id) {
        financialRecordRepository.delete(getEntity(id));
    }

    @Transactional(readOnly = true)
    public List<FinancialRecord> findForSummary(LocalDate startDate, LocalDate endDate) {
        LocalDate effectiveStart = startDate != null ? startDate : LocalDate.now().minusMonths(11).withDayOfMonth(1);
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        validateDateRange(effectiveStart, effectiveEnd);
        return financialRecordRepository.findAllByRecordDateBetween(
                effectiveStart,
                effectiveEnd,
                Sort.by(Sort.Direction.DESC, "recordDate").and(Sort.by(Sort.Direction.DESC, "createdAt"))
        );
    }

    private FinancialRecord getEntity(Long id) {
        return financialRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record not found with id " + id));
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BadRequestException("Start date must be on or before end date");
        }
    }

    private String normalizeDescription(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }
        return description.trim();
    }

    public FinancialRecordResponse toResponse(FinancialRecord record) {
        return new FinancialRecordResponse(
                record.getId(),
                record.getAmount(),
                record.getType(),
                record.getCategory(),
                record.getRecordDate(),
                record.getDescription(),
                record.getCreatedBy().getId(),
                record.getCreatedBy().getEmail(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }
}
