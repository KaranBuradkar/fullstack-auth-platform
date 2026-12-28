package com.authplatform.backend.phone.service;

import com.authplatform.backend.dto.request.PhoneRegisterRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

@Service
public interface PhoneOtpService {

    void createAccount(@Valid PhoneRegisterRequest request);
}
