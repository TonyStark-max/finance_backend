package com.FlowOrder.demo.Repositories;

import com.FlowOrder.demo.Entity.FinancialRecord;
import com.FlowOrder.demo.Entity.RecordType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {
    List<FinancialRecord> findAllByRecordDateBetween(LocalDate startDate, LocalDate endDate, Sort sort);

    List<FinancialRecord> findAllByTypeAndRecordDateBetween(RecordType type, LocalDate startDate, LocalDate endDate, Sort sort);
}
