package com.authplatform.backend.phone.service;

import com.authplatform.backend.dto.request.PhoneOtpVerifyRequest;
import com.authplatform.backend.dto.response.AuthResponse;

public interface SmsOtpService {

    void sendVerificationOtp(String phoneNumber);

    AuthResponse verifyVerificationOtp(PhoneOtpVerifyRequest request);
}
