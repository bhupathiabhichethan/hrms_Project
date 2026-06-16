package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.LeaveBalanceRequestDTO;
import com.hrms.hrms_backend.dto.response.LeaveBalanceResponseDTO;
import com.hrms.hrms_backend.service.interfaces.LeaveBalanceServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/leave-balances")
@RequiredArgsConstructor
public class LeaveBalanceController {

    private final LeaveBalanceServiceInterface leaveBalanceService;

    @PostMapping
    public ResponseEntity<List<LeaveBalanceResponseDTO>> createLeaveBalances(
            @RequestBody List<LeaveBalanceRequestDTO> requestDTOs
    ) {

        return ResponseEntity.ok(
                leaveBalanceService.createLeaveBalances(requestDTOs)
        );
    }

    @GetMapping("/employee")
    public ResponseEntity<List<LeaveBalanceResponseDTO>>
    getEmployeeLeaveBalances(

            @RequestParam UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        return ResponseEntity.ok(
                leaveBalanceService.getEmployeeLeaveBalances(
                        employeeId,
                        organizationId,
                        branchId
                )
        );
    }
}