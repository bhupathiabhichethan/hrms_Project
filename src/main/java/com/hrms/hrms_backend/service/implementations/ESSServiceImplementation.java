package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.*;
import com.hrms.hrms_backend.entity.*;
import com.hrms.hrms_backend.service.interfaces.*;
import org.springframework.security.core.Authentication;
import com.hrms.hrms_backend.dto.response.AttendanceResponseDTO;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.AttendanceMapper;
import com.hrms.hrms_backend.mapper.EmployeeMapper;
import com.hrms.hrms_backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.hrms.hrms_backend.mapper.LeaveBalanceMapper;
import com.hrms.hrms_backend.mapper.PayrollMapper;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;


import java.math.BigDecimal;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import com.hrms.hrms_backend.dto.response.AttendanceRegularizationResponseDTO;
import com.hrms.hrms_backend.dto.request.AttendanceRegularizationRequestDTO;
import com.hrms.hrms_backend.dto.response.AttendanceRegularizationResponseDTO;
import com.hrms.hrms_backend.entity.PayrollItem;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ESSServiceImplementation implements ESSServiceInterface {

    private final CurrentUserServiceInterface currentUserServiceInterface;
    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final LeaveServiceInterface leaveServiceInterface;
    private final PayrollRepository payrollRepository;
    private final PayCycleRepository payCycleRepository;
    private final PayrollItemRepository payrollItemRepository;
    private final PayslipRepository payslipRepository;
    private final NotificationRepository notificationRepository;
    private final EmployeeDocumentServiceInterface employeeDocumentServiceInterface;
    private final ProfileUpdateServiceInterface profileUpdateServiceInterface;
    private final EmergencyContactServiceInterface emergencyContactServiceInterface;
    private final AssetServiceInterface assetServiceInterface;
    private final SeparationServiceInterface separationServiceInterface;
    private final DepartmentRepository departmentRepository;
    private final PositionRepository positionRepository;
    private final JobRepository jobRepository;
    private final AttendanceServiceInterface attendanceServiceInterface;
    private final NotificationServiceInterface notificationServiceInterface;
    private final PerformanceServiceInterface performanceServiceInterface;
    private final GoalRepository goalRepository;
    private final PerformanceReviewRepository performanceReviewRepository;
    private final DevelopmentPlanRepository developmentPlanRepository;


    @Override
    public EmployeeResponseDTO getMyProfile() {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with id: " + employeeId
                        )
                );

        Department department = null;

        if (employee.getDepartmentId() != null) {
            department = departmentRepository
                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                            employee.getDepartmentId(),
                            organizationId,
                            branchId
                    )
                    .orElse(null);
        }

        Position position = null;

        if (employee.getPositionId() != null) {
            position = positionRepository
                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                            employee.getPositionId(),
                            organizationId,
                            branchId
                    )
                    .orElse(null);
        }

        Job job = null;

        if (position != null && position.getJobId() != null) {
            job = jobRepository
                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                            position.getJobId(),
                            organizationId,
                            branchId
                    )
                    .orElse(null);
        }

        return EmployeeMapper.toResponse(
                employee,
                department,
                position,
                job
        );
    }

    @Override
    public List<AttendanceResponseDTO> getMyAttendance() {

        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with id: " + employeeId
                        )
                );

        List<Attendance> attendanceList =
                attendanceRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByAttendanceDateDesc(
                                employeeId,
                                organizationId,
                                branchId
                        );

        return attendanceList.stream()
                .map(attendance ->
                        AttendanceMapper.toAttendanceResponse(attendance, employee)
                )
                .toList();
    }

    @Override
    public List<AttendanceRegularizationResponseDTO>
    getMyRegularizations() {

        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        return attendanceServiceInterface.getRegularizations(
                organizationId,
                branchId,
                null,
                employeeId
        );
    }

    @Override
    public AttendanceRegularizationResponseDTO
    createMyRegularization(
            AttendanceRegularizationRequestDTO requestDTO
    ) {

        getCurrentActiveEmployee();

        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        UUID userId =
                currentUserServiceInterface.getCurrentUserId();

        requestDTO.setEmployeeId(employeeId);

        requestDTO.setOrganizationId(organizationId);

        requestDTO.setBranchId(branchId);

//        requestDTO.setCreatedBy(userId);

        return attendanceServiceInterface
                .requestRegularization(requestDTO);
    }

//Leave balance
@Override
public List<LeaveBalanceResponseDTO> getMyLeaveBalance() {

    UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();

    Employee employee = getCurrentActiveEmployee();

    List<LeaveBalance> leaveBalances =
            leaveBalanceRepository.findByEmployeeIdAndDeletedAtIsNull(employeeId);

    return leaveBalances.stream()
            .map(leaveBalance -> {

                LeaveType leaveType = leaveTypeRepository
                        .findById(leaveBalance.getLeaveTypeId())
                        .orElse(null);

                return LeaveBalanceMapper.toLeaveBalanceResponse(
                        leaveBalance,
                        employee,
                        leaveType
                );
            })
            .toList();
}

//ESS Leave apply
@Override
public LeaveRequestResponseDTO applyLeave(ESSLeaveApplyRequestDTO requestDTO) {

    getCurrentActiveEmployee();

    UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
    UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
    UUID branchId = currentUserServiceInterface.getCurrentBranchId();
    UUID userId = currentUserServiceInterface.getCurrentUserId();

    LeaveRequestApplyDTO leaveRequestApplyDTO = LeaveRequestApplyDTO.builder()
            .organizationId(organizationId)
            .branchId(branchId)
            .employeeId(employeeId)
            .leaveTypeId(requestDTO.getLeaveTypeId())
            .startDate(requestDTO.getStartDate())
            .endDate(requestDTO.getEndDate())
            .reason(requestDTO.getReason())
            .createdBy(userId)
            .build();

    return leaveServiceInterface
            .applyLeaves(List.of(leaveRequestApplyDTO))
            .getFirst();
    }

    //ESS to get all leaves of an user
    @Override
    public List<LeaveRequestResponseDTO> getMyLeaves() {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        return leaveServiceInterface.getLeaveRequestsByEmployee(
                employeeId,
                organizationId,
                branchId
        );
    }

    @Override
    public List<PayrollResponseDTO> getMyPayrolls() {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        Employee employee = employeeRepository
                .findById(employeeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with id: " + employeeId
                        )
                );

        List<Payroll> payrolls =
                payrollRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByPayPeriodStartDesc(
                                employeeId,
                                organizationId,
                                branchId
                        );

        return payrolls.stream()
                .map(payroll -> {

                    PayCycle payCycle = payroll.getPayCycleId() == null
                            ? null
                            : payCycleRepository
                            .findById(payroll.getPayCycleId())
                            .orElse(null);

                    List<PayrollItem> payrollItems =
                            payrollItemRepository
                                    .findByPayrollIdAndDeletedAtIsNull(
                                            payroll.getReferenceId()
                                    );

                    return PayrollMapper.toPayrollResponse(
                            payroll,
                            employee,
                            payCycle,
                            payrollItems
                    );
                })
                .toList();
    }


    @Override
    public List<PayslipResponseDTO> getMyPayslips() {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        List<Payroll> payrolls =
                payrollRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByPayPeriodStartDesc(
                                employeeId,
                                organizationId,
                                branchId
                        );

        List<UUID> payrollIds = payrolls.stream()
                .map(Payroll::getReferenceId)
                .toList();

        if (payrollIds.isEmpty()) {
            return List.of();
        }

        List<Payslip> payslips =
                payslipRepository.findByPayrollIdInAndDeletedAtIsNullOrderByGeneratedAtDesc(payrollIds);

        return payslips.stream()
                .map(PayrollMapper::toPayslipResponse)
                .toList();
    }


    @Override
    public PayslipResponseDTO getMyPayslipById(UUID payslipId) {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        Payslip payslip = payslipRepository.findById(payslipId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payslip not found with id: " + payslipId
                        )
                );

        Payroll payroll = payrollRepository
                .findById(payslip.getPayrollId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payroll not found for payslip"
                        )
                );

        if (!payroll.getEmployeeId().equals(employeeId)
                || !payroll.getOrganizationId().equals(organizationId)
                || !payroll.getBranchId().equals(branchId)) {
            throw new InvalidRequestException("You are not allowed to access this payslip");
        }

        return PayrollMapper.toPayslipResponse(payslip);
    }


    @Override
    public Resource downloadMyPayslip(UUID payslipId) {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        Payslip payslip = payslipRepository.findById(payslipId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payslip not found with id: " + payslipId
                        )
                );

        Payroll payroll = payrollRepository.findById(payslip.getPayrollId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payroll not found for payslip")
                );

        if (!payroll.getEmployeeId().equals(employeeId)
                || !payroll.getOrganizationId().equals(organizationId)
                || !payroll.getBranchId().equals(branchId)) {
            throw new InvalidRequestException("You are not allowed to download this payslip");
        }

        try {
            Path filePath = Paths.get(payslip.getFilePath()).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Payslip PDF file not found");
            }

            return resource;

        } catch (MalformedURLException exception) {
            throw new InvalidRequestException("Invalid payslip file path");
        }
    }

    @Override
    public EmployeeDashboardResponseDTO getMyDashboard() {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with id: " + employeeId
                        )
                );

        List<Attendance> attendanceList =
                attendanceRepository
                        .findByEmployeeIdAndDeletedAtIsNullOrderByAttendanceDateDesc(
                                employeeId
                        );

        int presentDays = (int) attendanceList.stream()
                .filter(attendance ->
                        attendance.getStatus()
                                == Attendance.AttendanceStatusType.PRESENT
                )
                .count();

        int absentDays = (int) attendanceList.stream()
                .filter(attendance ->
                        attendance.getStatus()
                                == Attendance.AttendanceStatusType.ABSENT
                )
                .count();

        int leaveDays = (int) attendanceList.stream()
                .filter(attendance ->
                        attendance.getStatus()
                                == Attendance.AttendanceStatusType.ON_LEAVE
                )
                .count();

        List<LeaveBalance> leaveBalances =
                leaveBalanceRepository
                        .findByEmployeeIdAndDeletedAtIsNull(employeeId);

        BigDecimal totalRemainingLeaves = leaveBalances
                .stream()
                .map(LeaveBalance::getRemainingLeaves)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<LeaveBalanceResponseDTO> leaveBalanceResponses =
                leaveBalances.stream()
                        .map(leaveBalance -> {

                            LeaveType leaveType =
                                    leaveTypeRepository
                                            .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                                    leaveBalance.getLeaveTypeId(),
                                                    organizationId,
                                                    branchId
                                            )
                                            .orElse(null);

                            return LeaveBalanceResponseDTO.builder()

                                    .leaveTypeId(
                                            leaveBalance.getLeaveTypeId()
                                    )

                                    .leaveTypeName(
                                            leaveType != null
                                                    ? leaveType.getLeaveName()
                                                    : null
                                    )

                                    .leaveTypeCode(
                                            leaveType != null
                                                    ? leaveType.getLeaveCode()
                                                    : null
                                    )

                                    .leaveYear(
                                            leaveBalance.getLeaveYear()
                                    )

                                    .usedLeaves(
                                            leaveBalance.getUsedLeaves()
                                    )

                                    .remainingLeaves(
                                            leaveBalance.getRemainingLeaves()
                                    )

                                    .build();
                        })
                        .toList();

        int unreadNotifications = notificationRepository
                .findByEmployeeIdAndOrganizationIdAndBranchIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
                        employeeId,
                        organizationId,
                        branchId,
                        Notification.NotificationStatus.UNREAD
                )
                .size();

        List<Payroll> payrolls =
                payrollRepository
                        .findByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNullOrderByPayPeriodStartDesc(
                                employeeId,
                                organizationId,
                                branchId
                        );

        Payroll latestPayroll =
                payrolls.isEmpty()
                        ? null
                        : payrolls.getFirst();

        // PERFORMANCE DATA

        List<Goal> goals =
                goalRepository
                        .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        );

        List<PerformanceReview> reviews =
                performanceReviewRepository
                        .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        );

        List<DevelopmentPlan> developmentPlans =
                developmentPlanRepository
                        .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        );

        long completedGoals =
                goals.stream()
                        .filter(goal ->
                                goal.getStatus()
                                        == Goal.GoalStatus.COMPLETED
                        )
                        .count();

        long inProgressGoals =
                goals.stream()
                        .filter(goal ->
                                goal.getStatus()
                                        == Goal.GoalStatus.IN_PROGRESS
                        )
                        .count();

        long activeDevelopmentPlans =
                developmentPlans.stream()
                        .filter(plan ->
                                plan.getPlanStatus()
                                        == DevelopmentPlan.PlanStatus.IN_PROGRESS
                        )
                        .count();

        PerformanceReview latestReview =
                reviews.stream()
                        .max(
                                Comparator.comparing(
                                        PerformanceReview::getCreatedAt
                                )
                        )
                        .orElse(null);

        return EmployeeDashboardResponseDTO.builder()

                .employeeId(employee.getReferenceId())

                .employeeName(
                        employee.getFirstName() + " " +
                                (
                                        employee.getLastName() != null
                                                ? employee.getLastName()
                                                : ""
                                )
                )

                .employeeCode(employee.getEmployeeCode())

                .totalAttendanceRecords(attendanceList.size())

                .presentDays(presentDays)

                .absentDays(absentDays)

                .leaveDays(leaveDays)

                .totalRemainingLeaves(totalRemainingLeaves)

                .leaveBalances(leaveBalanceResponses)

                .unreadNotifications(unreadNotifications)

                .latestNetSalary(
                        latestPayroll != null
                                ? latestPayroll.getNetSalary()
                                : BigDecimal.ZERO
                )

                .latestPayrollStatus(
                        latestPayroll != null
                                ? latestPayroll.getStatus().name()
                                : null
                )

                // PERFORMANCE SUMMARY

                .latestPerformanceRating(
                        latestReview != null
                                ? latestReview.getFinalRating()
                                : null
                )

                .performanceRatingBand(
                        latestReview != null
                                ? latestReview.getRatingBand()
                                : null
                )

                .totalGoals(
                        (long) goals.size()
                )

                .completedGoals(
                        completedGoals
                )

                .inProgressGoals(
                        inProgressGoals
                )

                .performanceReviewStatus(
                        latestReview != null
                                ? latestReview.getReviewStatus().name()
                                : null
                )

                .activeDevelopmentPlans(
                        activeDevelopmentPlans
                )

                .build();
    }

    @Override
    public List<EmployeeDocumentResponseDTO> getMyDocuments() {
        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        return employeeDocumentServiceInterface
                .getEmployeeDocuments(
                        employeeId,
                        organizationId,
                        branchId,
                        null,
                        null
                );
    }

    @Override
    public EmployeeDocumentResponseDTO uploadMyDocument(
            EmployeeDocumentRequestDTO requestDTO,
            MultipartFile file
    ) {

        getCurrentActiveEmployee();

        UUID employeeId =
                currentUserServiceInterface
                        .getCurrentEmployeeId();

        requestDTO.setEmployeeId(employeeId);

        return employeeDocumentServiceInterface
                .createDocument(
                        requestDTO,
                        file
                );
    }

    @Override
    public Resource downloadMyDocument(
            UUID documentId
    ) {

        getCurrentActiveEmployee();

        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        List<EmployeeDocumentResponseDTO> documents =
                employeeDocumentServiceInterface
                        .getEmployeeDocuments(
                                employeeId,
                                organizationId,
                                branchId,
                                null,
                                null
                        );

        EmployeeDocumentResponseDTO document =
                documents.stream()
                        .filter(d ->
                                d.getReferenceId()
                                        .equals(documentId)
                        )
                        .findFirst()
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Document not found"
                                )
                        );

        return employeeDocumentServiceInterface
                .downloadDocument(documentId);
    }

    @Override
    public List<EmployeeDocumentResponseDTO> getMyCurrentDocuments() {

        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        /*
         * Only official approved documents
         * should appear in ESS
         */
        return employeeDocumentServiceInterface
                .getCurrentEmployeeDocuments(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .filter(document ->
                        Boolean.TRUE.equals(document.getVerified())
                                && Boolean.TRUE.equals(document.getIsCurrent())
                )
                .toList();
    }

    //profile update
    @Override
    public ProfileUpdateResponseDTO createMyProfileUpdateRequest(
            ProfileUpdateRequestDTO requestDTO
    ) {

        getCurrentActiveEmployee();
        return profileUpdateServiceInterface
                .createMyProfileUpdateRequest(requestDTO);
    }

    @Override
    public List<ProfileUpdateResponseDTO> getMyProfileUpdateRequests() {
        return profileUpdateServiceInterface
                .getMyProfileUpdateRequests();
    }

    @Override
    public List<EmergencyContactResponseDTO> getMyEmergencyContacts() {

        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        return emergencyContactServiceInterface.getEmployeeContacts(
                employeeId,
                organizationId,
                branchId
        );
    }

    @Override
    public EmergencyContactResponseDTO createMyEmergencyContact(
            EmergencyContactRequestDTO requestDTO
    ) {

        getCurrentActiveEmployee();

        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        requestDTO.setEmployeeId(employeeId);

        requestDTO.setOrganizationId(organizationId);

        requestDTO.setBranchId(branchId);

        return emergencyContactServiceInterface.createContact(
                requestDTO
        );
    }
    @Override
    public EmergencyContactResponseDTO updateMyEmergencyContact(
            UUID contactId,
            EmergencyContactRequestDTO requestDTO
    ) {

        getCurrentActiveEmployee();

        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        requestDTO.setEmployeeId(employeeId);

        requestDTO.setOrganizationId(organizationId);

        requestDTO.setBranchId(branchId);

        return emergencyContactServiceInterface.updateContact(
                contactId,
                requestDTO
        );
    }

    //Emergency contact
    @Override
    public EmergencyContactResponseDTO deleteMyEmergencyContact(
            UUID contactId
    ) {

        getCurrentActiveEmployee();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        UUID userId =
                currentUserServiceInterface.getCurrentUserId();

        return emergencyContactServiceInterface.deleteContact(
                contactId,
                organizationId,
                branchId,
                userId
        );
    }

    //Asset
    @Override
    public List<AssetAssignmentResponseDTO> getMyAssets() {

        UUID employeeId = currentUserServiceInterface.getCurrentEmployeeId();
        UUID organizationId = currentUserServiceInterface.getCurrentOrganizationId();
        UUID branchId = currentUserServiceInterface.getCurrentBranchId();

        return assetServiceInterface
                .getEmployeeAssetAssignments(
                        employeeId,
                        organizationId,
                        branchId
                )
                .stream()
                .filter(asset ->
                        asset.getStatus() ==
                                Asset.AssetStatus.ASSIGNED
                )
                .toList();
    }

    //separation
    @Override
    public SeparationResponseDTO createMySeparationRequest(
            SeparationRequestDTO requestDTO
    ) {
        getCurrentActiveEmployee();
        return separationServiceInterface.createMySeparationRequest(requestDTO);
    }

    @Override
    public List<SeparationResponseDTO> getMySeparationRequests() {
        return separationServiceInterface.getMySeparationRequests();
    }



    @Override
    public AttendanceResponseDTO punchAttendance(
            ESSAttendancePunchRequestDTO dto,
            Authentication authentication
    ) {
        getCurrentActiveEmployee();
        AppUser appUser = (AppUser) authentication.getPrincipal();

        Employee employee = employeeRepository
                .findByReferenceIdAndDeletedAtIsNull(appUser.getEmployeeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Employee not found")
                );

        AttendancePunchRequestDTO attendanceDTO =
                AttendancePunchRequestDTO.builder()
                        .organizationId(employee.getOrganizationId())
                        .branchId(employee.getBranchId())
                        .employeeId(employee.getReferenceId())
                        .logTime(dto.getLogTime())
                        .direction(dto.getDirection())
                        .source(dto.getSource())
                        .deviceId(dto.getDeviceId())
                        .gpsCoordinates(dto.getGpsCoordinates())
//                        .createdBy(employee.getReferenceId())
                        .build();

        return attendanceServiceInterface
                .punchAttendance(List.of(attendanceDTO))
                .get(0);
    }


    @Override
    public List<NotificationResponseDTO> getMyNotifications() {
        return notificationServiceInterface.getMyNotifications();
    }

    @Override
    public List<NotificationResponseDTO> getMyUnreadNotifications() {
        return notificationServiceInterface.getMyUnreadNotifications();
    }

    @Override
    public NotificationResponseDTO markMyNotificationAsRead(
            UUID notificationId
    ) {
        return notificationServiceInterface.markAsRead(notificationId);
    }


    @Override
    public AttendanceSummaryResponseDTO getMyAttendanceSummary(
            LocalDate startDate,
            LocalDate endDate
    ) {

        UUID employeeId =
                currentUserServiceInterface
                        .getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        return attendanceServiceInterface
                .getAttendanceSummary(
                        employeeId,
                        organizationId,
                        branchId,
                        startDate,
                        endDate
                );
    }


    @Override
    public LeaveRequestResponseDTO cancelMyLeave(
            UUID leaveRequestId
    ) {
        getCurrentActiveEmployee();
        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        return leaveServiceInterface.cancelLeave(
                leaveRequestId,
                employeeId,
                organizationId,
                branchId
        );
    }


    @Override
    public List<GoalResponseDTO> getMyGoals() {

        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        return performanceServiceInterface.getGoalsByEmployee(
                employeeId,
                organizationId,
                branchId
        );
    }

    @Override
    public GoalResponseDTO updateMyGoalProgress(
            UUID goalId,
            GoalProgressUpdateRequestDTO requestDTO
    ) {
        getCurrentActiveEmployee();
        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        UUID userId =
                currentUserServiceInterface.getCurrentUserId();

        GoalResponseDTO goal =
                performanceServiceInterface.getGoalById(
                        goalId,
                        organizationId,
                        branchId
                );

        if (!goal.getEmployeeId().equals(employeeId)) {

            throw new InvalidRequestException(
                    "You are not allowed to update this goal"
            );
        }

        currentUserServiceInterface.getCurrentUserId();

        return performanceServiceInterface.updateGoalProgress(
                goalId,
                organizationId,
                branchId,
                requestDTO
        );
    }

    @Override
    public List<PerformanceReviewResponseDTO>
    getMyPerformanceReviews() {

        UUID employeeId =
                currentUserServiceInterface
                        .getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        return performanceServiceInterface
                .getReviewsByEmployee(
                        employeeId,
                        organizationId,
                        branchId
                );
    }

    @Override
    public PerformanceReviewResponseDTO
    getMyPerformanceReview(
            UUID reviewId
    ) {

        UUID employeeId =
                currentUserServiceInterface
                        .getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        PerformanceReviewResponseDTO review =
                performanceServiceInterface
                        .getPerformanceReviewById(
                                reviewId,
                                organizationId,
                                branchId
                        );

        if (!review.getEmployeeId().equals(employeeId)) {

            throw new InvalidRequestException(
                    "You are not allowed to access this review"
            );
        }

        return review;
    }

    @Override
    public PerformanceReviewResponseDTO submitMySelfReview(
            UUID reviewId,
            PerformanceReviewWorkflowRequestDTO requestDTO
    ) {
        getCurrentActiveEmployee();
        UUID employeeId =
                currentUserServiceInterface
                        .getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        UUID userId =
                currentUserServiceInterface
                        .getCurrentUserId();

        PerformanceReviewResponseDTO review =
                performanceServiceInterface
                        .getPerformanceReviewById(
                                reviewId,
                                organizationId,
                                branchId
                        );

        if (!review.getEmployeeId().equals(employeeId)) {

            throw new InvalidRequestException(
                    "You are not allowed to submit this review"
            );
        }

        currentUserServiceInterface.getCurrentUserId();

        return performanceServiceInterface
                .submitSelfReview(
                        reviewId,
                        organizationId,
                        branchId,
                        requestDTO
                );
    }

    @Override
    public List<FeedbackResponseDTO> getMyFeedback() {

        UUID employeeId =
                currentUserServiceInterface
                        .getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        return performanceServiceInterface
                .getFeedbacksByEmployee(
                        employeeId,
                        organizationId,
                        branchId
                );
    }

    @Override
    public List<DevelopmentPlanResponseDTO>
    getMyDevelopmentPlans() {

        UUID employeeId =
                currentUserServiceInterface
                        .getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        return performanceServiceInterface
                .getDevelopmentPlansByEmployee(
                        employeeId,
                        organizationId,
                        branchId
                );
    }

    @Override
    public EmployeePerformanceDashboardResponseDTO
    getMyPerformanceDashboard() {

        UUID employeeId =
                currentUserServiceInterface
                        .getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

        List<Goal> goals =
                goalRepository
                        .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        );

        List<PerformanceReview> reviews =
                performanceReviewRepository
                        .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        );

        List<DevelopmentPlan> plans =
                developmentPlanRepository
                        .findAllByEmployeeIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        );

        long completedGoals =
                goals.stream()
                        .filter(goal ->
                                goal.getStatus()
                                        == Goal.GoalStatus.COMPLETED
                        )
                        .count();

        long inProgressGoals =
                goals.stream()
                        .filter(goal ->
                                goal.getStatus()
                                        == Goal.GoalStatus.IN_PROGRESS
                        )
                        .count();

        long activePlans =
                plans.stream()
                        .filter(plan ->
                                plan.getPlanStatus()
                                        == DevelopmentPlan.PlanStatus.IN_PROGRESS
                        )
                        .count();

        long completedPlans =
                plans.stream()
                        .filter(plan ->
                                plan.getPlanStatus()
                                        == DevelopmentPlan.PlanStatus.COMPLETED
                        )
                        .count();

        PerformanceReview latestReview =
                reviews.stream()
                        .findFirst()
                        .orElse(null);

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found"
                                )
                        );

        return EmployeePerformanceDashboardResponseDTO
                .builder()
                .employeeId(employeeId)
                .employeeName(
                        employee.getFirstName()
                                + " "
                                + employee.getLastName()
                )
                .finalRating(
                        latestReview != null
                                ? latestReview.getFinalRating()
                                : null
                )
                .ratingBand(
                        latestReview != null
                                ? latestReview.getRatingBand()
                                : null
                )
                .goalKpiScore(
                        latestReview != null
                                ? latestReview.getGoalKpiScore()
                                : null
                )
                .totalGoals(
                        (long) goals.size()
                )
                .completedGoals(
                        completedGoals
                )
                .inProgressGoals(
                        inProgressGoals
                )
                .reviewStatus(
                        latestReview != null
                                ? latestReview
                                .getReviewStatus()
                                .name()
                                : null
                )
                .activeDevelopmentPlans(
                        activePlans
                )
                .completedDevelopmentPlans(
                        completedPlans
                )
                .build();
    }

    @Override
    public AssetReturnRequestResponseDTO
    createMyAssetReturnRequest(
            AssetReturnRequestCreateDTO dto
    ) {
        getCurrentActiveEmployee();
        dto.setEmployeeId(
                currentUserServiceInterface.getCurrentEmployeeId()
        );

        dto.setOrganizationId(
                currentUserServiceInterface.getCurrentOrganizationId()
        );

        dto.setBranchId(
                currentUserServiceInterface.getCurrentBranchId()
        );

//        dto.setCreatedBy(
//                currentUserServiceInterface.getCurrentUserId()
//        );

        return assetServiceInterface
                .createReturnRequest(dto);
    }
    @Override
    public List<AssetReturnRequestResponseDTO>
    getMyAssetReturnRequests() {

        return assetServiceInterface
                .getEmployeeReturnRequests(
                        currentUserServiceInterface.getCurrentEmployeeId(),
                        currentUserServiceInterface.getCurrentOrganizationId(),
                        currentUserServiceInterface.getCurrentBranchId()
                );
    }

    private Employee getCurrentActiveEmployee() {

        UUID employeeId =
                currentUserServiceInterface.getCurrentEmployeeId();

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                                employeeId,
                                organizationId,
                                branchId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found"
                                )
                        );

        if (employee.getStatus() != Employee.EmployeeStatus.ACTIVE) {

            throw new InvalidRequestException(
                    "Inactive employee cannot perform ESS operations"
            );
        }

        return employee;
    }
}