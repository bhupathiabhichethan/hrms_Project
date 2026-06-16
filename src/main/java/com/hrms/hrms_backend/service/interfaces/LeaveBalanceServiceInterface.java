package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.LeaveBalanceRequestDTO;
import com.hrms.hrms_backend.dto.response.LeaveBalanceResponseDTO;

import java.util.List;
import java.util.UUID;

public interface LeaveBalanceServiceInterface {

    List<LeaveBalanceResponseDTO> createLeaveBalances(
            List<LeaveBalanceRequestDTO> requestDTOs
    );

    List<LeaveBalanceResponseDTO> getEmployeeLeaveBalances(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );
    void autoCreditMonthlyLeaves();

    void processYearEndCarryForward();
}