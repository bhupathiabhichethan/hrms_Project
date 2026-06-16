package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.AuditLogRequestDTO;
import com.hrms.hrms_backend.dto.request.EmployeeRequestDTO;
import com.hrms.hrms_backend.dto.request.GenerateEmployeeCredentialsRequestDTO;
import com.hrms.hrms_backend.dto.response.EmployeeHierarchyResponseDTO;
import com.hrms.hrms_backend.dto.response.EmployeeResponseDTO;
import com.hrms.hrms_backend.dto.response.GenerateEmployeeCredentialsResponseDTO;
import com.hrms.hrms_backend.entity.*;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.EmployeeMapper;
import com.hrms.hrms_backend.repository.*;
import com.hrms.hrms_backend.service.interfaces.AuditLogServiceInterface;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import com.hrms.hrms_backend.service.interfaces.EmailServiceInterface;
import com.hrms.hrms_backend.service.interfaces.EmployeeServiceInterface;
import com.hrms.hrms_backend.util.SensitiveDataUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImplementation implements EmployeeServiceInterface {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PositionRepository positionRepository;
    private final JobRepository jobRepository;
    private final SensitiveDataUtil sensitiveDataUtil;
    private final AuditLogServiceInterface auditLogServiceInterface;
    private final CurrentUserServiceInterface currentUserServiceInterface;
    private final AppUserRepository appUserRepository;
    private final OnboardingRepository onboardingRepository;


    private final PasswordEncoder passwordEncoder;

    private final EmailServiceInterface emailServiceInterface;

    @Override
    public List<EmployeeResponseDTO> createEmployees(List<EmployeeRequestDTO> requestDTOs) {


        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        UUID currentUserId =
                currentUserServiceInterface.getCurrentUserId();

        List<Employee> employees = requestDTOs.stream()
                .map(requestDTO -> {

                    Onboarding onboarding =
                            onboardingRepository
                                    .findByReferenceIdAndDeletedAtIsNull(
                                            requestDTO.getOnboardingId()
                                    )
                                    .orElseThrow(() ->
                                            new ResourceNotFoundException(
                                                    "Onboarding not found"
                                            )
                                    );

                    if (onboarding.getEmployeeId() != null) {

                        throw new InvalidRequestException(
                                "Employee already created for this onboarding"
                        );
                    }

                    if (!"COMPLETED".equalsIgnoreCase(
                            onboarding.getStatus()
                    )) {

                        throw new InvalidRequestException(
                                "Employee can be created only after onboarding is completed"
                        );
                    }

                    validateBasicDuplicates(requestDTO);
                    checkSensitiveDuplicates(requestDTO);
                    validateEmployeeReferences(
                            requestDTO,
                            organizationId,
                            branchId
                    );
                    validateSelfManager(null, requestDTO.getManagerId());
                    validateHeadcount(requestDTO.getPositionId());

                    Employee employee = EmployeeMapper.toEntity(requestDTO);

                    employee.setOrganizationId(organizationId);

                    employee.setBranchId(branchId);

                    employee.setCreatedBy(currentUserId);

                    employee.setCreatedAt(LocalDateTime.now());

                    applySensitiveSecurity(employee, requestDTO);

                    return employee;
                })
                .toList();

        List<Employee> savedEmployees = employeeRepository.saveAll(employees);

        for (int i = 0; i < savedEmployees.size(); i++) {

            Employee savedEmployee =
                    savedEmployees.get(i);

            EmployeeRequestDTO requestDTO =
                    requestDTOs.get(i);

            Onboarding onboarding =
                    onboardingRepository
                            .findByReferenceIdAndDeletedAtIsNull(
                                    requestDTO.getOnboardingId()
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Onboarding not found"
                                    )
                            );

            onboarding.setEmployeeId(
                    savedEmployee.getReferenceId()
            );

            onboarding.setModifiedBy(
                    currentUserId
            );

            onboarding.setModifiedAt(
                    LocalDateTime.now()
            );

            onboardingRepository.save(
                    onboarding
            );
        }

        savedEmployees.forEach(employee ->
                auditLogServiceInterface.createAuditLog(
                        AuditLogRequestDTO.builder()
                                .organizationId(employee.getOrganizationId())
                                .branchId(employee.getBranchId())
                                .performerId(employee.getCreatedBy())
                                .actionType("CREATE")
                                .tableName("employee")
                                .recordId(employee.getReferenceId())
                                .oldValues(Map.of())
                                .newValues(Map.of(
                                        "employeeCode", safe(employee.getEmployeeCode()),
                                        "firstName", safe(employee.getFirstName()),
                                        "lastName", safe(employee.getLastName()),
                                        "email", safe(employee.getEmail()),
                                        "workEmail", safe(employee.getWorkEmail()),
                                        "status", employee.getStatus() != null ? employee.getStatus().name() : ""
                                ))
                                .build()
                )
        );

        return savedEmployees.stream()
                .map(this::buildEmployeeResponse)
                .toList();
    }

    @Override
    public EmployeeResponseDTO getEmployeeById(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        return buildEmployeeResponse(employee);
    }
    @Override
    public Page<EmployeeResponseDTO> getEmployees(
            UUID organizationId,
            UUID branchId,
            int page,
            int size,
            String search,
            String sortBy,
            String sortDir,
            Employee.EmployeeStatus status,
            UUID departmentId,
            UUID positionId
    ) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(page, size, sort);

        Specification<Employee> specification =
                (root, query, criteriaBuilder) -> {

                    List<Predicate> predicates =
                            new ArrayList<>();

                    predicates.add(
                            criteriaBuilder.equal(
                                    root.get("organizationId"),
                                    organizationId
                            )
                    );

                    predicates.add(
                            criteriaBuilder.equal(
                                    root.get("branchId"),
                                    branchId
                            )
                    );

                    predicates.add(
                            criteriaBuilder.isNull(
                                    root.get("deletedAt")
                            )
                    );

                    if (search != null
                            && !search.isBlank()) {

                        Predicate firstNamePredicate =
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(
                                                root.get("firstName")
                                        ),
                                        "%" + search.toLowerCase() + "%"
                                );

                        Predicate emailPredicate =
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(
                                                root.get("email")
                                        ),
                                        "%" + search.toLowerCase() + "%"
                                );

                        Predicate employeeCodePredicate =
                                criteriaBuilder.like(
                                        criteriaBuilder.lower(
                                                root.get("employeeCode")
                                        ),
                                        "%" + search.toLowerCase() + "%"
                                );

                        predicates.add(
                                criteriaBuilder.or(
                                        firstNamePredicate,
                                        emailPredicate,
                                        employeeCodePredicate
                                )
                        );
                    }

                    if (status != null) {

                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("status"),
                                        status
                                )
                        );
                    }

                    if (departmentId != null) {

                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("departmentId"),
                                        departmentId
                                )
                        );
                    }

                    if (positionId != null) {

                        predicates.add(
                                criteriaBuilder.equal(
                                        root.get("positionId"),
                                        positionId
                                )
                        );
                    }

                    return criteriaBuilder.and(
                            predicates.toArray(
                                    new Predicate[0]
                            )
                    );
                };

        return employeeRepository
                .findAll(specification, pageable)
                .map(this::buildEmployeeResponse);
    }
//
//    @Override
//    public Page<EmployeeResponseDTO> getEmployeesWithPagination(
//            UUID organizationId,
//            UUID branchId,
//            int page,
//            int size,
//            String sortBy,
//            String sortDir
//    ) {
//
//        Sort sort = sortDir.equalsIgnoreCase("desc")
//                ? Sort.by(sortBy).descending()
//                : Sort.by(sortBy).ascending();
//
//        Pageable pageable = PageRequest.of(page, size, sort);
//
//        return employeeRepository
//                .findByOrganizationIdAndBranchIdAndDeletedAtIsNull(
//                        organizationId,
//                        branchId,
//                        pageable
//                )
//                .map(this::buildEmployeeResponse);
//    }
//
//    @Override
//    public List<EmployeeResponseDTO> searchEmployees(
//            UUID organizationId,
//            UUID branchId,
//            String keyword
//    ) {
//
//        List<Employee> employees = employeeRepository
//                .findByOrganizationIdAndBranchIdAndDeletedAtIsNullAndFirstNameContainingIgnoreCaseOrOrganizationIdAndBranchIdAndDeletedAtIsNullAndEmailContainingIgnoreCaseOrOrganizationIdAndBranchIdAndDeletedAtIsNullAndEmployeeCodeContainingIgnoreCase(
//                        organizationId,
//                        branchId,
//                        keyword,
//                        organizationId,
//                        branchId,
//                        keyword,
//                        organizationId,
//                        branchId,
//                        keyword
//                );
//
//        return employees.stream()
//                .map(this::buildEmployeeResponse)
//                .toList();
//    }

    @Override
    public EmployeeResponseDTO updateEmployee(
            UUID employeeId,
            EmployeeRequestDTO requestDTO
    ) {

        UUID organizationId =
                currentUserServiceInterface.getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface.getCurrentBranchId();

        UUID currentUserId =
                currentUserServiceInterface.getCurrentUserId();

        Employee employee = employeeRepository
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

        Map<String, Object> oldValues = Map.of(
                "employeeCode", safe(employee.getEmployeeCode()),
                "firstName", safe(employee.getFirstName()),
                "lastName", safe(employee.getLastName()),
                "email", safe(employee.getEmail()),
                "workEmail", safe(employee.getWorkEmail()),
                "phone", safe(employee.getPhone()),
                "status", employee.getStatus() != null
                        ? employee.getStatus().name()
                        : "",
                "managerId", employee.getManagerId() != null
                        ? employee.getManagerId().toString()
                        : ""
        );

        if (requestDTO.getPositionId() != null
                && !requestDTO.getPositionId().equals(
                employee.getPositionId()
        )) {

            validateHeadcount(
                    requestDTO.getPositionId()
            );
        }

        validateEmployeeReferences(
                requestDTO,
                organizationId,
                branchId
        );

        validateSelfManager(
                employeeId,
                requestDTO.getManagerId()
        );

        employee.setEmployeeCode(
                requestDTO.getEmployeeCode()
        );

        employee.setFirstName(
                requestDTO.getFirstName()
        );

        employee.setLastName(
                requestDTO.getLastName()
        );

        employee.setEmail(
                requestDTO.getEmail()
        );

        employee.setWorkEmail(
                requestDTO.getWorkEmail()
        );

        employee.setPhone(
                requestDTO.getPhone()
        );

        employee.setGender(
                requestDTO.getGender()
        );

        employee.setDateOfBirth(
                requestDTO.getDateOfBirth()
        );

        employee.setHireDate(
                requestDTO.getHireDate()
        );

        employee.setEmploymentType(
                requestDTO.getEmploymentType()
        );

        employee.setStatus(
                requestDTO.getStatus()
        );

        employee.setDepartmentId(
                requestDTO.getDepartmentId()
        );

        employee.setPositionId(
                requestDTO.getPositionId()
        );

        employee.setManagerId(
                requestDTO.getManagerId()
        );

        employee.setUanNumber(
                requestDTO.getUanNumber()
        );

        employee.setBankName(
                requestDTO.getBankName()
        );

        employee.setAccountHolderName(
                requestDTO.getAccountHolderName()
        );

        employee.setAddress(
                requestDTO.getAddress()
        );

        employee.setEmergencyPhone(
                requestDTO.getEmergencyPhone()
        );

        employee.setProfilePhotoPath(
                requestDTO.getProfilePhotoPath()
        );

        employee.setEffectiveStartDate(
                requestDTO.getEffectiveStartDate()
        );

        employee.setEffectiveEndDate(
                requestDTO.getEffectiveEndDate()
        );

        employee.setProbationEndDate(
                requestDTO.getProbationEndDate()
        );

        employee.setModifiedAt(
                LocalDateTime.now()
        );

        employee.setModifiedBy(
                currentUserId
        );

        applySensitiveSecurity(
                employee,
                requestDTO
        );

        Employee updatedEmployee =
                employeeRepository.save(employee);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(
                                updatedEmployee.getOrganizationId()
                        )
                        .branchId(
                                updatedEmployee.getBranchId()
                        )
                        .performerId(
                                currentUserId
                        )
                        .actionType("UPDATE")
                        .tableName("employee")
                        .recordId(
                                updatedEmployee.getReferenceId()
                        )
                        .oldValues(oldValues)
                        .newValues(Map.of(
                                "employeeCode",
                                safe(updatedEmployee.getEmployeeCode()),

                                "firstName",
                                safe(updatedEmployee.getFirstName()),

                                "lastName",
                                safe(updatedEmployee.getLastName()),

                                "email",
                                safe(updatedEmployee.getEmail()),

                                "workEmail",
                                safe(updatedEmployee.getWorkEmail()),

                                "phone",
                                safe(updatedEmployee.getPhone()),

                                "status",
                                updatedEmployee.getStatus() != null
                                        ? updatedEmployee.getStatus().name()
                                        : "",

                                "managerId",
                                updatedEmployee.getManagerId() != null
                                        ? updatedEmployee.getManagerId().toString()
                                        : ""
                        ))
                        .build()
        );

        return buildEmployeeResponse(
                updatedEmployee
        );
    }

    @Override
    public void deleteEmployee(
            UUID employeeId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        Map<String, Object> oldValues = Map.of(
                "employeeCode", safe(employee.getEmployeeCode()),
                "firstName", safe(employee.getFirstName()),
                "lastName", safe(employee.getLastName()),
                "email", safe(employee.getEmail()),
                "workEmail", safe(employee.getWorkEmail()),
                "status", employee.getStatus() != null ? employee.getStatus().name() : ""
        );

        employee.setDeletedAt(LocalDateTime.now());

        Employee deletedEmployee = employeeRepository.save(employee);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(
                                deletedEmployee.getOrganizationId()
                        )
                        .branchId(
                                deletedEmployee.getBranchId()
                        )
                        .performerId(null)
                        .actionType("DELETE")
                        .tableName("employee")
                        .recordId(deletedEmployee.getReferenceId())
                        .oldValues(oldValues)
                        .newValues(Map.of(
                                "deletedAt", deletedEmployee.getDeletedAt().toString()
                        ))
                        .build()
        );
    }

    @Override
    public EmployeeResponseDTO assignManager(
            UUID employeeId,
            UUID managerId,
            UUID organizationId,
            UUID branchId
    ) {

        if (employeeId.equals(managerId)) {
            throw new InvalidRequestException("Employee cannot be their own manager");
        }

        Employee employee = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employeeId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        Employee manager = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        managerId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Manager not found"));

        UUID oldManagerId = employee.getManagerId();

        employee.setManagerId(manager.getReferenceId());
        employee.setModifiedAt(LocalDateTime.now());

        Employee savedEmployee = employeeRepository.save(employee);

        auditLogServiceInterface.createAuditLog(
                AuditLogRequestDTO.builder()
                        .organizationId(
                                savedEmployee.getOrganizationId()
                        )
                        .branchId(
                                savedEmployee.getBranchId()
                        )
                        .performerId(null)
                        .actionType("ASSIGN_MANAGER")
                        .tableName("employee")
                        .recordId(savedEmployee.getReferenceId())
                        .oldValues(Map.of(
                                "managerId", oldManagerId != null ? oldManagerId.toString() : ""
                        ))
                        .newValues(Map.of(
                                "managerId", savedEmployee.getManagerId() != null
                                        ? savedEmployee.getManagerId().toString()
                                        : ""
                        ))
                        .build()
        );

        return buildEmployeeResponse(savedEmployee);
    }

    @Override
    public List<EmployeeResponseDTO> getDirectSubordinates(
            UUID managerId,
            UUID organizationId,
            UUID branchId
    ) {

        boolean managerExists = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        managerId,
                        organizationId,
                        branchId
                )
                .isPresent();

        if (!managerExists) {
            throw new ResourceNotFoundException("Manager not found");
        }

        return employeeRepository
                .findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        managerId,
                        organizationId,
                        branchId
                )
                .stream()
                .map(this::buildEmployeeResponse)
                .toList();
    }

    @Override
    public EmployeeHierarchyResponseDTO getEmployeeHierarchy(
            UUID managerId,
            UUID organizationId,
            UUID branchId
    ) {

        Employee manager = employeeRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        managerId,
                        organizationId,
                        branchId
                )
                .orElseThrow(() -> new ResourceNotFoundException("Manager not found"));

        return buildHierarchy(manager, organizationId, branchId, new HashSet<>());
    }

    private EmployeeHierarchyResponseDTO buildHierarchy(
            Employee employee,
            UUID organizationId,
            UUID branchId,
            Set<UUID> visited
    ) {

        if (visited.contains(employee.getReferenceId())) {
            return EmployeeHierarchyResponseDTO.builder()
                    .referenceId(employee.getReferenceId())
                    .employeeCode(employee.getEmployeeCode())
                    .fullName(getFullName(employee) + " (Circular Reference Detected)")
                    .email(employee.getEmail())
                    .departmentId(employee.getDepartmentId())
                    .positionId(employee.getPositionId())
                    .managerId(employee.getManagerId())
                    .subordinates(List.of())
                    .build();
        }

        visited.add(employee.getReferenceId());

        Department department = getDepartmentIfPresent(
                employee.getDepartmentId(),
                organizationId,
                branchId
        );

        Position position = getPositionIfPresent(
                employee.getPositionId(),
                organizationId,
                branchId
        );

        List<Employee> subordinates = employeeRepository
                .findByManagerIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        employee.getReferenceId(),
                        organizationId,
                        branchId
                );

        List<EmployeeHierarchyResponseDTO> subordinateTree = subordinates.stream()
                .map(subordinate -> buildHierarchy(
                        subordinate,
                        organizationId,
                        branchId,
                        new HashSet<>(visited)
                ))
                .toList();

        return EmployeeHierarchyResponseDTO.builder()
                .referenceId(employee.getReferenceId())
                .employeeCode(employee.getEmployeeCode())
                .fullName(getFullName(employee))
                .email(employee.getEmail())
                .departmentId(employee.getDepartmentId())
                .departmentName(department != null ? department.getDepartmentName() : null)
                .positionId(employee.getPositionId())
                .positionTitle(position != null ? position.getPositionTitle() : null)
                .managerId(employee.getManagerId())
                .subordinates(subordinateTree)
                .build();
    }

    private void validateBasicDuplicates(EmployeeRequestDTO requestDTO) {

        if (employeeRepository.existsByEmployeeCode(requestDTO.getEmployeeCode())) {
            throw new DuplicateResourceException("Employee code already exists");
        }

        if (employeeRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        if (requestDTO.getWorkEmail() != null &&
                employeeRepository.existsByWorkEmail(requestDTO.getWorkEmail())) {
            throw new DuplicateResourceException("Work email already exists");
        }
    }
    private void validateEmployeeReferences(
            EmployeeRequestDTO requestDTO,
            UUID organizationId,
            UUID branchId
    ) {

        if (requestDTO.getDepartmentId() != null) {

            departmentRepository
                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                            requestDTO.getDepartmentId(),
                            organizationId,
                            branchId
                    )
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Department not found"
                            )
                    );
        }

        if (requestDTO.getPositionId() != null) {

            positionRepository
                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                            requestDTO.getPositionId(),
                            organizationId,
                            branchId
                    )
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Position not found"
                            )
                    );
        }

        if (requestDTO.getManagerId() != null) {

            employeeRepository
                    .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                            requestDTO.getManagerId(),
                            organizationId,
                            branchId
                    )
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Manager employee not found"
                            )
                    );
        }
    }

    private void validateSelfManager(UUID employeeId, UUID managerId) {

        if (employeeId != null && managerId != null && employeeId.equals(managerId)) {
            throw new InvalidRequestException("Employee cannot be their own manager");
        }
    }

    private EmployeeResponseDTO buildEmployeeResponse(Employee employee) {

        Department department = getDepartmentIfPresent(
                employee.getDepartmentId(),
                employee.getOrganizationId(),
                employee.getBranchId()
        );

        Position position = getPositionIfPresent(
                employee.getPositionId(),
                employee.getOrganizationId(),
                employee.getBranchId()
        );

        Job job = null;

        if (position != null) {
            job = getJobIfPresent(
                    position.getJobId(),
                    employee.getOrganizationId(),
                    employee.getBranchId()
            );
        }

        return EmployeeMapper.toResponse(employee, department, position, job);
    }

    private Department getDepartmentIfPresent(
            UUID departmentId,
            UUID organizationId,
            UUID branchId
    ) {

        if (departmentId == null) {
            return null;
        }

        return departmentRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        departmentId,
                        organizationId,
                        branchId
                )
                .orElse(null);
    }

    private Position getPositionIfPresent(
            UUID positionId,
            UUID organizationId,
            UUID branchId
    ) {

        if (positionId == null) {
            return null;
        }

        return positionRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        positionId,
                        organizationId,
                        branchId
                )
                .orElse(null);
    }

    private Job getJobIfPresent(
            UUID jobId,
            UUID organizationId,
            UUID branchId
    ) {

        if (jobId == null) {
            return null;
        }

        return jobRepository
                .findByReferenceIdAndOrganizationIdAndBranchIdAndDeletedAtIsNull(
                        jobId,
                        organizationId,
                        branchId
                )
                .orElse(null);
    }

    private void checkSensitiveDuplicates(EmployeeRequestDTO requestDTO) {

        if (requestDTO.getPanNumber() != null) {
            String panHash = sensitiveDataUtil.hash(requestDTO.getPanNumber());

            if (employeeRepository.existsByPanHash(panHash)) {
                throw new DuplicateResourceException("PAN already exists");
            }
        }

        if (requestDTO.getAadharNumber() != null) {
            String aadharHash = sensitiveDataUtil.hash(requestDTO.getAadharNumber());

            if (employeeRepository.existsByAadharHash(aadharHash)) {
                throw new DuplicateResourceException("Aadhaar already exists");
            }
        }

        if (requestDTO.getBankAccountNumber() != null) {
            String bankHash = sensitiveDataUtil.hash(requestDTO.getBankAccountNumber());

            if (employeeRepository.existsByBankAccountHash(bankHash)) {
                throw new DuplicateResourceException("Bank account already exists");
            }
        }
    }

    private void applySensitiveSecurity(
            Employee employee,
            EmployeeRequestDTO requestDTO
    ) {

        if (requestDTO.getPanNumber() != null) {
            employee.setPanNumber(sensitiveDataUtil.encrypt(requestDTO.getPanNumber()));
            employee.setPanLast4(sensitiveDataUtil.getLast4(requestDTO.getPanNumber()));
            employee.setPanHash(sensitiveDataUtil.hash(requestDTO.getPanNumber()));
        }

        if (requestDTO.getAadharNumber() != null) {
            employee.setAadharNumber(sensitiveDataUtil.encrypt(requestDTO.getAadharNumber()));
            employee.setAadharLast4(sensitiveDataUtil.getLast4(requestDTO.getAadharNumber()));
            employee.setAadharHash(sensitiveDataUtil.hash(requestDTO.getAadharNumber()));
        }

        if (requestDTO.getBankAccountNumber() != null) {
            employee.setBankAccountNumber(sensitiveDataUtil.encrypt(requestDTO.getBankAccountNumber()));
            employee.setBankAccountLast4(sensitiveDataUtil.getLast4(requestDTO.getBankAccountNumber()));
            employee.setBankAccountHash(sensitiveDataUtil.hash(requestDTO.getBankAccountNumber()));
        }

        if (requestDTO.getBankIfscCode() != null) {
            employee.setBankIfscCode(sensitiveDataUtil.encrypt(requestDTO.getBankIfscCode()));
        }
    }

    private void validateHeadcount(UUID positionId) {

        if (positionId == null) {
            return;
        }

        Position position = positionRepository
                .findByReferenceIdAndDeletedAtIsNull(positionId)
                .orElseThrow(() -> new ResourceNotFoundException("Position not found"));

        long currentCount = employeeRepository.countByPositionIdAndDeletedAtIsNull(positionId);

        if (position.getHeadcount() != null && currentCount >= position.getHeadcount()) {
            throw new InvalidRequestException("Position capacity is full");
        }
    }

    private String getFullName(Employee employee) {
        return employee.getLastName() == null
                ? employee.getFirstName()
                : employee.getFirstName() + " " + employee.getLastName();
    }

    private Object safe(Object value) {
        return value != null ? value : "";
    }


    @Override
    public GenerateEmployeeCredentialsResponseDTO
    generateEmployeeCredentials(
            UUID employeeId,
            GenerateEmployeeCredentialsRequestDTO requestDTO
    ){

        UUID organizationId =
                currentUserServiceInterface
                        .getCurrentOrganizationId();

        UUID branchId =
                currentUserServiceInterface
                        .getCurrentBranchId();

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

        if (employee.getEmail() == null
                || employee.getEmail().isBlank()) {

            throw new InvalidRequestException(
                    "Employee email is required"
            );
        }

        if (appUserRepository
                .existsByEmployeeIdAndDeletedAtIsNull(
                        employeeId
                )) {

            throw new DuplicateResourceException(
                    "Credentials already generated"
            );
        }

        String temporaryPassword =
                generateTemporaryPassword();

        if (requestDTO.getRole() == null) {

            throw new InvalidRequestException(
                    "Role is required"
            );
        }

        AppUser currentUser =
                currentUserServiceInterface
                        .getCurrentUser();

        if (currentUser.getRole() == AppUser.UserRole.HR
                && requestDTO.getRole() == AppUser.UserRole.ADMIN) {

            throw new InvalidRequestException(
                    "HR cannot create admin users"
            );
        }

        if (currentUser.getRole() == AppUser.UserRole.HR
                && requestDTO.getRole() == AppUser.UserRole.HR) {

            throw new InvalidRequestException(
                    "HR cannot create HR users"
            );
        }

        AppUser appUser =
                AppUser.builder()
                        .organizationId(
                                organizationId
                        )
                        .branchId(
                                branchId
                        )
                        .employeeId(
                                employee.getReferenceId()
                        )
                        .username(
                                employee.getEmployeeCode()
                        )
                        .email(
                                employee.getEmail()
                        )
                        .password(
                                passwordEncoder.encode(
                                        temporaryPassword
                                )
                        )
                        .role(
                                requestDTO.getRole()
                        )
                        .active(true)
                        .build();



        appUserRepository.save(appUser);

        String employeeName =
                employee.getFirstName()
                        + (
                        employee.getLastName() != null
                                ? " " + employee.getLastName()
                                : ""
                );

        emailServiceInterface
                .sendEmployeeCredentialsEmail(
                        employee.getEmail(),
                        employeeName,
                        employee.getEmail(),
                        temporaryPassword
                );

        return GenerateEmployeeCredentialsResponseDTO
                .builder()
                .email(
                        employee.getEmail()
                )
                .temporaryPassword(
                        temporaryPassword
                )
                .message(
                        "Credentials generated and emailed successfully"
                )
                .build();
    }
    private AppUser.UserRole determineUserRole(
            Employee employee
    ) {

        if (employee.getPositionId() == null) {

            return AppUser.UserRole.EMPLOYEE;
        }

        Position position =
                positionRepository
                        .findByReferenceIdAndDeletedAtIsNull(
                                employee.getPositionId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Position not found"
                                )
                        );

        String positionTitle =
                position.getPositionTitle();

        if (positionTitle == null) {

            return AppUser.UserRole.EMPLOYEE;
        }

        positionTitle =
                positionTitle.toLowerCase();

        if (positionTitle.contains("hr")) {

            return AppUser.UserRole.HR;
        }

        if (positionTitle.contains("manager")) {

            return AppUser.UserRole.MANAGER;
        }

        return AppUser.UserRole.EMPLOYEE;
    }

    private String generateTemporaryPassword() {

        String chars =
                "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
                        + "abcdefghijklmnopqrstuvwxyz"
                        + "0123456789"
                        + "@#$%";

        Random random = new Random();

        StringBuilder password =
                new StringBuilder();

        for (int i = 0; i < 10; i++) {

            password.append(
                    chars.charAt(
                            random.nextInt(
                                    chars.length()
                            )
                    )
            );
        }

        return password.toString();
    }
}