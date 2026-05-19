package com.FlowOrder.demo.Services;

import com.FlowOrder.demo.Entity.FinancialRecord;
import com.FlowOrder.demo.Entity.RecordType;
import com.FlowOrder.demo.Entity.Roles;
import com.FlowOrder.demo.Entity.UserStatus;
import com.FlowOrder.demo.Entity.Users;
import com.FlowOrder.demo.Repositories.FinancialRecordRepository;
import com.FlowOrder.demo.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class BootstrapService implements CommandLineRunner {
    private final UserRepository userRepository;
    private final FinancialRecordRepository financialRecordRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin-email}")
    private String adminEmail;

    @Value("${app.bootstrap.admin-password}")
    private String adminPassword;

    @Value("${app.bootstrap.admin-name}")
    private String adminName;

    @Override
    @Transactional
    public void run(String... args) {
        String normalizedAdminEmail = adminEmail.trim().toLowerCase();
        Users admin = userRepository.findByEmail(normalizedAdminEmail)
                .orElseGet(() -> userRepository.save(new Users(
                        normalizedAdminEmail,
                        passwordEncoder.encode(adminPassword),
                        Roles.ADMIN,
                        UserStatus.ACTIVE,
                        adminName.trim()
                )));

        if (financialRecordRepository.count() == 0) {
            seedFinancialRecords(admin);
        }
    }

    private void seedFinancialRecords(Users admin) {
        LocalDate today = LocalDate.now();
        financialRecordRepository.saveAll(List.of(
                new FinancialRecord(
                        new BigDecimal("18500.00"),
                        RecordType.INCOME,
                        "Enterprise Retainer",
                        today.minusMonths(5).withDayOfMonth(6),
                        "Quarterly client retainer",
                        admin
                ),
                new FinancialRecord(
                        new BigDecimal("4200.00"),
                        RecordType.EXPENSE,
                        "Cloud Infrastructure",
                        today.minusMonths(5).withDayOfMonth(18),
                        "Production compute and observability",
                        admin
                ),
                new FinancialRecord(
                        new BigDecimal("22600.00"),
                        RecordType.INCOME,
                        "Product Revenue",
                        today.minusMonths(4).withDayOfMonth(8),
                        "Dashboard subscription revenue",
                        admin
                ),
                new FinancialRecord(
                        new BigDecimal("6100.00"),
                        RecordType.EXPENSE,
                        "Payroll",
                        today.minusMonths(4).withDayOfMonth(25),
                        "Operations and finance team payroll",
                        admin
                ),
                new FinancialRecord(
                        new BigDecimal("19850.00"),
                        RecordType.INCOME,
                        "Consulting",
                        today.minusMonths(3).withDayOfMonth(12),
                        "Implementation advisory project",
                        admin
                ),
                new FinancialRecord(
                        new BigDecimal("2750.00"),
                        RecordType.EXPENSE,
                        "Marketing",
                        today.minusMonths(3).withDayOfMonth(20),
                        "Campaign launch spend",
                        admin
                ),
                new FinancialRecord(
                        new BigDecimal("24400.00"),
                        RecordType.INCOME,
                        "Product Revenue",
                        today.minusMonths(2).withDayOfMonth(7),
                        "Monthly platform revenue",
                        admin
                ),
                new FinancialRecord(
                        new BigDecimal("3900.00"),
                        RecordType.EXPENSE,
                        "Vendor Services",
                        today.minusMonths(2).withDayOfMonth(19),
                        "Data enrichment vendor invoice",
                        admin
                ),
                new FinancialRecord(
                        new BigDecimal("26750.00"),
                        RecordType.INCOME,
                        "Enterprise Retainer",
                        today.minusMonths(1).withDayOfMonth(9),
                        "Renewed annual client retainer",
                        admin
                ),
                new FinancialRecord(
                        new BigDecimal("5350.00"),
                        RecordType.EXPENSE,
                        "Operations",
                        today.minusMonths(1).withDayOfMonth(22),
                        "Office, compliance, and tooling",
                        admin
                ),
                new FinancialRecord(
                        new BigDecimal("28900.00"),
                        RecordType.INCOME,
                        "Product Revenue",
                        today.withDayOfMonth(Math.min(today.getDayOfMonth(), 10)),
                        "Current month subscription revenue",
                        admin
                ),
                new FinancialRecord(
                        new BigDecimal("4750.00"),
                        RecordType.EXPENSE,
                        "Cloud Infrastructure",
                        today.withDayOfMonth(Math.min(today.getDayOfMonth(), 16)),
                        "Current month infrastructure run rate",
                        admin
                )
        ));
    }
}
