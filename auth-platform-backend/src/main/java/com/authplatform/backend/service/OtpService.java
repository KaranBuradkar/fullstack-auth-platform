package com.authplatform.backend.service;

import com.authplatform.backend.dto.request.PhoneOtpVerifyRequest;
import com.authplatform.backend.dto.request.VerifyEmailRequest;
import com.authplatform.backend.dto.response.AuthResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

@Service
public interface OtpService {

    void sendEmailVerificationOtp(String email);

    void verifyEmailVerificationOtp(VerifyEmailRequest request);

    void sendPhoneVerificationOtp(String phoneNumber);

    AuthResponse verifyPhoneVerificationOtp(@Valid PhoneOtpVerifyRequest request);
}
