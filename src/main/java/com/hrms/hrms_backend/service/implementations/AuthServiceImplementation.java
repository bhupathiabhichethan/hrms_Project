package com.hrms.hrms_backend.service.implementations;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.AppUserResponseDTO;
import com.hrms.hrms_backend.dto.response.LoginResponseDTO;
import com.hrms.hrms_backend.entity.AppUser;
import com.hrms.hrms_backend.entity.Employee;
import com.hrms.hrms_backend.entity.PasswordResetOtp;
import com.hrms.hrms_backend.exception.DuplicateResourceException;
import com.hrms.hrms_backend.exception.InvalidRequestException;
import com.hrms.hrms_backend.exception.ResourceNotFoundException;
import com.hrms.hrms_backend.mapper.AuthMapper;
import com.hrms.hrms_backend.repository.AppUserRepository;
import com.hrms.hrms_backend.repository.EmployeeRepository;
import com.hrms.hrms_backend.repository.PasswordResetOtpRepository;
import com.hrms.hrms_backend.security.JwtService;
import com.hrms.hrms_backend.service.interfaces.AuthServiceInterface;
import com.hrms.hrms_backend.service.interfaces.CurrentUserServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

import com.hrms.hrms_backend.service.interfaces.EmailServiceInterface;

@Service
@RequiredArgsConstructor
public class AuthServiceImplementation implements AuthServiceInterface {

    private final AppUserRepository appUserRepository;
    private final PasswordResetOtpRepository passwordResetOtpRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmployeeRepository employeeRepository;
    private final EmailServiceInterface emailServiceInterface;
    private final CurrentUserServiceInterface currentUserServiceInterface;




    @Override
    public AppUserResponseDTO bootstrapAdmin(
            BootstrapAdminRequestDTO requestDTO
    ) {

        if (appUserRepository.count() > 0) {

            throw new InvalidRequestException(
                    "System already initialized"
            );
        }

        if (requestDTO.getOrganizationId() == null) {

            throw new InvalidRequestException(
                    "Organization id is required"
            );
        }

        AppUser admin =
                AppUser.builder()
                        .organizationId(
                                requestDTO.getOrganizationId()
                        )
                        .branchId(
                                requestDTO.getBranchId()
                        )
                        .username(
                                requestDTO.getUsername()
                        )
                        .email(
                                requestDTO.getEmail()
                        )
                        .password(
                                passwordEncoder.encode(
                                        requestDTO.getPassword()
                                )
                        )
                        .role(
                                AppUser.UserRole.ADMIN
                        )
                        .active(true)
                        .build();

        AppUser savedAdmin =
                appUserRepository.save(admin);

        return AuthMapper.toAppUserResponseDTO(
                savedAdmin
        );
    }



    @Override
    public AppUserResponseDTO registerUser(RegisterUserRequestDTO requestDTO) {

        if (appUserRepository.count() == 0) {

            throw new InvalidRequestException(
                    "Create admin using bootstrap-admin first"
            );
        }

        AppUser currentUser =
                currentUserServiceInterface
                        .getCurrentUser();


        if (!currentUser.getOrganizationId().equals(
                requestDTO.getOrganizationId()
        )) {

            throw new InvalidRequestException(
                    "Cannot create users for another organization"
            );
        }

        if (currentUser.getRole()
                != AppUser.UserRole.ADMIN
                &&
                currentUser.getRole()
                        != AppUser.UserRole.HR) {

            throw new InvalidRequestException(
                    "Not authorized to create users"
            );
        }

        if (currentUser.getRole()
                == AppUser.UserRole.HR
                &&
                requestDTO.getRole()
                        == AppUser.UserRole.ADMIN) {

            throw new InvalidRequestException(
                    "HR cannot create admin users"
            );
        }

        if (requestDTO.getEmail() == null || requestDTO.getEmail().isBlank()) {
            throw new InvalidRequestException("Email is required");
        }

        if (requestDTO.getUsername() == null || requestDTO.getUsername().isBlank()) {
            throw new InvalidRequestException("Username is required");
        }

        if (requestDTO.getPassword() == null || requestDTO.getPassword().isBlank()) {
            throw new InvalidRequestException("Password is required");
        }

        if (requestDTO.getRole() == null) {
            throw new InvalidRequestException("User role is required");
        }

        if (requestDTO.getOrganizationId() == null) {
            throw new InvalidRequestException("Organization id is required");
        }
        if (requestDTO.getEmployeeId() == null) {
            throw new InvalidRequestException("Employee id is required");
        }

        Employee employee =
                employeeRepository
                        .findByReferenceIdAndDeletedAtIsNull(
                                requestDTO.getEmployeeId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found"
                                )
                        );

        if (!employee.getOrganizationId().equals(
                requestDTO.getOrganizationId()
        )) {

            throw new InvalidRequestException(
                    "Employee does not belong to organization"
            );
        }

        if (requestDTO.getBranchId() != null
                && !employee.getBranchId().equals(
                requestDTO.getBranchId()
        )) {

            throw new InvalidRequestException(
                    "Employee does not belong to branch"
            );
        }

        if (employee.getStatus() != Employee.EmployeeStatus.ACTIVE) {

            throw new InvalidRequestException(
                    "User account can only be created for active employees"
            );
        }

        if (appUserRepository.existsByEmployeeIdAndDeletedAtIsNull(
                requestDTO.getEmployeeId()
        )) {

            throw new DuplicateResourceException(
                    "User account already exists for employee"
            );
        }

        if (appUserRepository.existsByEmailAndDeletedAtIsNull(requestDTO.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        if (appUserRepository.existsByUsernameAndDeletedAtIsNull(requestDTO.getUsername())) {
            throw new DuplicateResourceException("Username already exists");
        }

        AppUser appUser = AppUser.builder()
                .organizationId(requestDTO.getOrganizationId())
                .branchId(requestDTO.getBranchId())
                .employeeId(requestDTO.getEmployeeId())
                .username(requestDTO.getUsername())
                .email(requestDTO.getEmail())
                .password(passwordEncoder.encode(requestDTO.getPassword()))
                .role(requestDTO.getRole())
                .active(true)
                .createdBy(currentUser.getReferenceId())
                .build();

        AppUser savedUser = appUserRepository.save(appUser);

        return AuthMapper.toAppUserResponseDTO(savedUser);
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO requestDTO) {

        if (requestDTO.getEmail() == null || requestDTO.getEmail().isBlank()) {
            throw new InvalidRequestException("Email is required");
        }

        if (requestDTO.getPassword() == null || requestDTO.getPassword().isBlank()) {
            throw new InvalidRequestException("Password is required");
        }

        AppUser appUser = appUserRepository.findByEmailAndDeletedAtIsNull(requestDTO.getEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with email: " + requestDTO.getEmail()
                        )
                );

        if (Boolean.FALSE.equals(appUser.getActive())) {
            throw new InvalidRequestException("User account is inactive");
        }
//
//        if (appUser.getEmployeeId() != null) {
//
//            Employee employee =
//                    employeeRepository
//                            .findByReferenceIdAndDeletedAtIsNull(
//                                    appUser.getEmployeeId()
//                            )
//                            .orElse(null);
//
//            if (employee != null
//                    && employee.getStatus()
//                    == Employee.EmployeeStatus.INACTIVE) {
//
//                throw new InvalidRequestException(
//                        "Employee account is inactive"
//                );
//            }
//        }

        if (!passwordEncoder.matches(requestDTO.getPassword(), appUser.getPassword())) {
            throw new InvalidRequestException("Invalid password");
        }

        String token = jwtService.generateToken(appUser);

        appUser.setLastLogin(LocalDateTime.now());
        appUserRepository.save(appUser);

        return LoginResponseDTO.builder()
                .userId(appUser.getReferenceId())
                .employeeId(appUser.getEmployeeId())
                .organizationId(appUser.getOrganizationId())
                .branchId(appUser.getBranchId())
                .username(appUser.getUsername())
                .email(appUser.getEmail())
                .role(appUser.getRole())
                .token(token)
                .build();
    }

    @Override
    public void sendForgotPasswordOtp(ForgotPasswordRequestDTO dto) {

        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new InvalidRequestException("Email is required");
        }

        AppUser user = appUserRepository
                .findByEmailAndDeletedAtIsNull(dto.getEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        if (Boolean.FALSE.equals(user.getActive())) {
            throw new InvalidRequestException(
                    "User account is inactive"
            );
        }

        String otp = String.valueOf(
                100000 + new Random().nextInt(900000)
        );

        PasswordResetOtp passwordResetOtp = PasswordResetOtp.builder()
                .userId(user.getReferenceId())
                .email(user.getEmail())
                .otpCode(otp)
                .verified(false)
                .expiryTime(LocalDateTime.now().plusMinutes(10))
                .build();

        passwordResetOtpRepository.save(passwordResetOtp);

        emailServiceInterface.sendOtpEmail(
                user.getEmail(),
                otp
        );
    }

    @Override
    public void verifyForgotPasswordOtp(VerifyOtpRequestDTO dto) {

        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new InvalidRequestException("Email is required");
        }

        if (dto.getOtp() == null || dto.getOtp().isBlank()) {
            throw new InvalidRequestException("OTP is required");
        }

        PasswordResetOtp otpEntity = passwordResetOtpRepository
                .findTopByEmailAndOtpCodeOrderByCreatedAtDesc(
                        dto.getEmail(),
                        dto.getOtp()
                )
                .orElseThrow(() ->
                        new InvalidRequestException("Invalid OTP")
                );

        if (otpEntity.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new InvalidRequestException("OTP expired");
        }

        otpEntity.setVerified(true);

        passwordResetOtpRepository.save(otpEntity);
    }

    @Override
    public void resetPassword(ResetPasswordRequestDTO dto) {

        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new InvalidRequestException("Email is required");
        }

        if (dto.getNewPassword() == null || dto.getNewPassword().isBlank()) {
            throw new InvalidRequestException("New password is required");
        }

        PasswordResetOtp otpEntity = passwordResetOtpRepository
                .findTopByEmailOrderByCreatedAtDesc(dto.getEmail())
                .orElseThrow(() ->
                        new InvalidRequestException("OTP verification required")
                );

        if (!Boolean.TRUE.equals(otpEntity.getVerified())) {
            throw new InvalidRequestException("OTP not verified");
        }

        AppUser user = appUserRepository
                .findByEmailAndDeletedAtIsNull(dto.getEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        user.setPassword(
                passwordEncoder.encode(dto.getNewPassword())
        );

        user.setModifiedAt(LocalDateTime.now());

        appUserRepository.save(user);
    }
}