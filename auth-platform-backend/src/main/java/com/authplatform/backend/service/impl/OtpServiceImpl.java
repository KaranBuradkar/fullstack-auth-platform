package com.authplatform.backend.service.impl;

import com.authplatform.backend.dto.request.PhoneOtpVerifyRequest;
import com.authplatform.backend.dto.request.VerifyEmailRequest;
import com.authplatform.backend.dto.response.AuthResponse;
import com.authplatform.backend.phone.service.SmsOtpService;
import com.authplatform.backend.service.EmailOtpService;
import com.authplatform.backend.service.OtpService;
import org.springframework.stereotype.Service;

@Service
public class OtpServiceImpl implements OtpService {

    private final EmailOtpService emailOtpService;
    private final SmsOtpService smsOtpService;

    public OtpServiceImpl(
            EmailOtpService emailOtpService,
            SmsOtpService smsOtpService
    ) {
        this.emailOtpService = emailOtpService;
        this.smsOtpService = smsOtpService;
    }

    @Override
    public void sendEmailVerificationOtp(String email) {
        emailOtpService.sendVerificationOtp(email);
    }

    @Override
    public void verifyEmailVerificationOtp(VerifyEmailRequest request) {
        emailOtpService.verifyVerificationOtp(request);
    }

    @Override
    public void sendPhoneVerificationOtp(String phoneNumber) {
        smsOtpService.sendVerificationOtp(phoneNumber);
    }

    @Override
    public AuthResponse verifyPhoneVerificationOtp(PhoneOtpVerifyRequest request) {
        return smsOtpService.verifyVerificationOtp(request);
    }
}
