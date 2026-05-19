package com.FlowOrder.demo.Controllers;

import com.FlowOrder.demo.DTO.FinancialRecordRequest;
import com.FlowOrder.demo.DTO.FinancialRecordResponse;
import com.FlowOrder.demo.Entity.RecordType;
import com.FlowOrder.demo.Entity.Users;
import com.FlowOrder.demo.Services.FinancialRecordService;
import com.FlowOrder.demo.Services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class FinancialRecordController {
    private final FinancialRecordService financialRecordService;
    private final UserService userService;

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping
    public ResponseEntity<FinancialRecordResponse> create(
            @Valid @RequestBody FinancialRecordRequest request,
            Authentication authentication
    ) {
        Users actor = userService.getUserByEmail(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(financialRecordService.create(request, actor));
    }

    @PreAuthorize("hasAnyAuthority('ANALYST','ADMIN')")
    @GetMapping
    public ResponseEntity<List<FinancialRecordResponse>> list(
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(financialRecordService.list(type, category, startDate, endDate));
    }

    @PreAuthorize("hasAnyAuthority('ANALYST','ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<FinancialRecordResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(financialRecordService.getById(id));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<FinancialRecordResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody FinancialRecordRequest request
    ) {
        return ResponseEntity.ok(financialRecordService.update(id, request));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        financialRecordService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
