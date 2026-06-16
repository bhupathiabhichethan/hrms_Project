package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.LeaveRequestApplyDTO;
import com.hrms.hrms_backend.dto.request.LeaveReviewRequestDTO;
import com.hrms.hrms_backend.dto.request.LeaveTypeRequestDTO;
import com.hrms.hrms_backend.dto.response.LeaveAnalyticsResponseDTO;
import com.hrms.hrms_backend.dto.response.LeaveRequestResponseDTO;
import com.hrms.hrms_backend.dto.response.LeaveTypeResponseDTO;
import com.hrms.hrms_backend.entity.LeaveRequest;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LeaveServiceInterface {

    List<LeaveTypeResponseDTO> createLeaveTypes(List<LeaveTypeRequestDTO> requestDTOs);

    List<LeaveTypeResponseDTO> getLeaveTypes(UUID organizationId, UUID branchId);

    List<LeaveRequestResponseDTO> applyLeaves(List<LeaveRequestApplyDTO> requestDTOs);

    LeaveRequestResponseDTO approveLeave(
            UUID leaveRequestId,
            LeaveReviewRequestDTO requestDTO,
            UUID organizationId,
            UUID branchId
    );

    LeaveRequestResponseDTO rejectLeave(
            UUID leaveRequestId,
            LeaveReviewRequestDTO requestDTO,
            UUID organizationId,
            UUID branchId
    );

    List<LeaveRequestResponseDTO> getLeaveRequestsByEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    List<LeaveRequestResponseDTO> getAllAppliedLeaveRequests(
            UUID organizationId,
            UUID branchId
    );

    LeaveRequestResponseDTO cancelLeave(
            UUID leaveRequestId,
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    );

    Page<LeaveRequestResponseDTO> getLeaveRequests(

            UUID organizationId,

            UUID branchId,

            UUID employeeId,

            UUID leaveTypeId,

            LeaveRequest.LeaveStatus status,

            LocalDate startDate,

            LocalDate endDate,

            int page,

            int size,

            String sortBy,

            String sortDir
    );

    LeaveAnalyticsResponseDTO getLeaveAnalytics(

            UUID organizationId,

            UUID branchId
    );
}
