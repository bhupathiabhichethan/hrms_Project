package com.hrms.hrms_backend.service.interfaces;

import com.hrms.hrms_backend.dto.request.*;
import com.hrms.hrms_backend.dto.response.AppUserResponseDTO;
import com.hrms.hrms_backend.dto.response.LoginResponseDTO;

public interface AuthServiceInterface {

    AppUserResponseDTO bootstrapAdmin(
            BootstrapAdminRequestDTO requestDTO
    );

    AppUserResponseDTO registerUser(RegisterUserRequestDTO requestDTO);

    LoginResponseDTO login(LoginRequestDTO requestDTO);

    void sendForgotPasswordOtp(ForgotPasswordRequestDTO dto);

    void verifyForgotPasswordOtp(VerifyOtpRequestDTO dto);

    void resetPassword(ResetPasswordRequestDTO dto);
}