package com.authplatform.backend.phone.service.impl;

import com.authplatform.backend.phone.service.SmsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SmsServiceImpl implements SmsService {
    private static final Logger log = LoggerFactory.getLogger(SmsServiceImpl.class);

    @Override
    public void sentOtp(String phoneNumber, String otp) {
        log.info("OTP is sent to {} -> {}", phoneNumber, otp);
    }
}
