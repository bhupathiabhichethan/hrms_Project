package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.AppUserResponseDTO;
import com.hrms.hrms_backend.dto.response.LoginResponseDTO;
import com.hrms.hrms_backend.service.interfaces.AuthServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthServiceInterface authServiceInterface;

    @PostMapping("/bootstrap-admin")
    public AppUserResponseDTO bootstrapAdmin(
            @RequestBody BootstrapAdminRequestDTO requestDTO
    ) {
        return authServiceInterface.bootstrapAdmin(requestDTO);
    }

    // ================= REGISTER ================

    @PostMapping("/register")
    public AppUserResponseDTO registerUser(
            @RequestBody RegisterUserRequestDTO requestDTO
    ) {
        return authServiceInterface.registerUser(requestDTO);
    }

    // ================= LOGIN =================

    @PostMapping("/login")
    public LoginResponseDTO login(
            @RequestBody LoginRequestDTO requestDTO
    ) {
        return authServiceInterface.login(requestDTO);
    }

    // ================= FORGOT PASSWORD =================

    @PostMapping("/forgot-password/send-otp")
    public String sendForgotPasswordOtp(
            @RequestBody ForgotPasswordRequestDTO requestDTO
    ) {
        authServiceInterface.sendForgotPasswordOtp(requestDTO);

        return "OTP sent successfully";
    }

    // ================= VERIFY OTP =================

    @PostMapping("/forgot-password/verify-otp")
    public String verifyForgotPasswordOtp(
            @RequestBody VerifyOtpRequestDTO requestDTO
    ) {
        authServiceInterface.verifyForgotPasswordOtp(requestDTO);

        return "OTP verified successfully";
    }

    // ================= RESET PASSWORD =================

    @PostMapping("/forgot-password/reset")
    public String resetPassword(
            @RequestBody ResetPasswordRequestDTO requestDTO
    ) {
        authServiceInterface.resetPassword(requestDTO);

        return "Password reset successfully";
    }
}