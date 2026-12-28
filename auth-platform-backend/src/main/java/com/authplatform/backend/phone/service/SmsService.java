package com.authplatform.backend.phone.service;

import org.springframework.stereotype.Service;

@Service
public interface SmsService {
    void sentOtp(String phoneNumber, String otp);
}
