package com.FlowOrder.demo;

import com.FlowOrder.demo.DTO.FinancialRecordRequest;
import com.FlowOrder.demo.Entity.CustomUserDetails;
import com.FlowOrder.demo.Entity.Roles;
import com.FlowOrder.demo.Entity.UserStatus;
import com.FlowOrder.demo.Entity.Users;
import com.FlowOrder.demo.Repositories.UserRepository;
import com.FlowOrder.demo.Services.JWTService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
class FinanceBackendIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JWTService jwtService;

    @Test
    void adminCanCreateFinancialRecord() throws Exception {
        String token = tokenFor(createUser(Roles.ADMIN));

        FinancialRecordRequest request = new FinancialRecordRequest(
                new BigDecimal("1200.00"),
                com.FlowOrder.demo.Entity.RecordType.INCOME,
                "Salary",
                LocalDate.of(2026, 4, 1),
                "April payroll"
        );

        mockMvc.perform(post("/api/records")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.category").value("Salary"))
                .andExpect(jsonPath("$.type").value("INCOME"));
    }

    @Test
    void viewerCannotCreateFinancialRecord() throws Exception {
        String token = tokenFor(createUser(Roles.VIEWER));

        FinancialRecordRequest request = new FinancialRecordRequest(
                new BigDecimal("250.00"),
                com.FlowOrder.demo.Entity.RecordType.EXPENSE,
                "Travel",
                LocalDate.of(2026, 4, 2),
                "Cab fare"
        );

        mockMvc.perform(post("/api/records")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void viewerCanAccessDashboardSummary() throws Exception {
        String token = tokenFor(createUser(Roles.VIEWER));

        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").exists())
                .andExpect(jsonPath("$.totalExpenses").exists())
                .andExpect(jsonPath("$.recentActivity").isArray());
    }

    private Users createUser(Roles role) {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        Users user = new Users(
                unique + "@finance.local",
                passwordEncoder.encode("Password123"),
                role,
                UserStatus.ACTIVE,
                role.name() + " User"
        );
        return userRepository.save(user);
    }

    private String tokenFor(Users user) {
        CustomUserDetails principal = new CustomUserDetails(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                true,
                List.of(new SimpleGrantedAuthority(user.getRole().name()))
        );
        return jwtService.generateToken(principal);
    }
}
