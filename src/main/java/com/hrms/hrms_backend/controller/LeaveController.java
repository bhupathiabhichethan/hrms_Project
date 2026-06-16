package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.LeaveRequestApplyDTO;
import com.hrms.hrms_backend.dto.request.LeaveReviewRequestDTO;
import com.hrms.hrms_backend.dto.request.LeaveTypeRequestDTO;
import com.hrms.hrms_backend.dto.response.LeaveAnalyticsResponseDTO;
import com.hrms.hrms_backend.dto.response.LeaveRequestResponseDTO;
import com.hrms.hrms_backend.dto.response.LeaveTypeResponseDTO;
import com.hrms.hrms_backend.entity.LeaveRequest;
import com.hrms.hrms_backend.service.interfaces.LeaveServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import java.time.LocalDate;
@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('HR','ADMIN','MANAGER')")
public class LeaveController {

    private final LeaveServiceInterface leaveServiceInterface;

    @PostMapping("/types")
    public List<LeaveTypeResponseDTO> createLeaveTypes(
            @RequestBody List<LeaveTypeRequestDTO> requestDTOs
    ) {
        return leaveServiceInterface.createLeaveTypes(requestDTOs);
    }

    @GetMapping("/types")
    public List<LeaveTypeResponseDTO> getLeaveTypes(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return leaveServiceInterface.getLeaveTypes(organizationId, branchId);
    }

    @PostMapping("/apply")
    public List<LeaveRequestResponseDTO> applyLeaves(
            @RequestBody List<LeaveRequestApplyDTO> requestDTOs
    ) {
        return leaveServiceInterface.applyLeaves(requestDTOs);
    }

    @PutMapping("/{leaveRequestId}/approve")
    public LeaveRequestResponseDTO approveLeave(
            @PathVariable UUID leaveRequestId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody LeaveReviewRequestDTO requestDTO
    ) {
        return leaveServiceInterface.approveLeave(
                leaveRequestId,
                requestDTO,
                organizationId,
                branchId
        );
    }

    @PutMapping("/{leaveRequestId}/reject")
    public LeaveRequestResponseDTO rejectLeave(
            @PathVariable UUID leaveRequestId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId,
            @RequestBody LeaveReviewRequestDTO requestDTO
    ) {
        return leaveServiceInterface.rejectLeave(
                leaveRequestId,
                requestDTO,
                organizationId,
                branchId
        );
    }

    @GetMapping("/employee/{employeeId}")
    public List<LeaveRequestResponseDTO> getLeaveRequestsByEmployee(
            @PathVariable UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return leaveServiceInterface.getLeaveRequestsByEmployee(
                employeeId,
                organizationId,
                branchId
        );
    }

    @GetMapping("/applied")
    public List<LeaveRequestResponseDTO> getAllAppliedLeaveRequests(
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {
        return leaveServiceInterface.getAllAppliedLeaveRequests(
                organizationId,
                branchId
        );
    }


    @PutMapping("/{leaveRequestId}/cancel")
    public LeaveRequestResponseDTO cancelLeave(
            @PathVariable UUID leaveRequestId,
            @RequestParam UUID employeeId,
            @RequestParam UUID organizationId,
            @RequestParam UUID branchId
    ) {

        return leaveServiceInterface.cancelLeave(
                leaveRequestId,
                employeeId,
                organizationId,
                branchId
        );
    }

    @GetMapping
    public Page<LeaveRequestResponseDTO> getLeaveRequests(

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId,

            @RequestParam(required = false) UUID employeeId,

            @RequestParam(required = false) UUID leaveTypeId,

            @RequestParam(required = false)
            LeaveRequest.LeaveStatus status,

            @RequestParam(required = false) LocalDate startDate,

            @RequestParam(required = false) LocalDate endDate,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "createdAt") String sortBy,

            @RequestParam(defaultValue = "desc") String sortDir
    ) {

        return leaveServiceInterface.getLeaveRequests(
                organizationId,
                branchId,
                employeeId,
                leaveTypeId,
                status,
                startDate,
                endDate,
                page,
                size,
                sortBy,
                sortDir
        );
    }

    @GetMapping("/analytics")
    public LeaveAnalyticsResponseDTO getLeaveAnalytics(

            @RequestParam UUID organizationId,

            @RequestParam UUID branchId
    ) {

        return leaveServiceInterface.getLeaveAnalytics(
                organizationId,
                branchId
        );
    }
}