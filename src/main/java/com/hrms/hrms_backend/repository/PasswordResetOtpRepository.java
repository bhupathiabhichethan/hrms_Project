package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.PasswordResetOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PasswordResetOtpRepository
        extends JpaRepository<PasswordResetOtp, UUID> {

    Optional<PasswordResetOtp>
    findTopByEmailOrderByCreatedAtDesc(
            String email
    );

    Optional<PasswordResetOtp>
    findTopByEmailAndOtpCodeOrderByCreatedAtDesc(
            String email,
            String otpCode
    );
}