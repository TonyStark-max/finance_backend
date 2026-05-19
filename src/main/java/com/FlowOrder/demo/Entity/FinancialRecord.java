package com.FlowOrder.demo.Entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "financial_records")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FinancialRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RecordType type;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(nullable = false)
    private LocalDate recordDate;

    @Column(length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id")
    private Users createdBy;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public FinancialRecord(
            BigDecimal amount,
            RecordType type,
            String category,
            LocalDate recordDate,
            String description,
            Users createdBy
    ) {
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.recordDate = recordDate;
        this.description = description;
        this.createdBy = createdBy;
    }

    public void update(
            BigDecimal amount,
            RecordType type,
            String category,
            LocalDate recordDate,
            String description
    ) {
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.recordDate = recordDate;
        this.description = description;
    }
}
