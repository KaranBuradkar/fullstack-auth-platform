package com.authplatform.backend.phone.controller;

import com.authplatform.backend.common.controller.BaseController;
import com.authplatform.backend.common.response.ApiResponse;
import com.authplatform.backend.common.response.ApiSuccessCode;
import com.authplatform.backend.dto.request.PhoneOtpResentRequest;
import com.authplatform.backend.dto.request.PhoneOtpVerifyRequest;
import com.authplatform.backend.dto.request.PhoneRegisterRequest;
import com.authplatform.backend.dto.response.AuthResponse;
import com.authplatform.backend.phone.service.PhoneOtpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth/phone")
public class PhoneAuthController extends BaseController {

    private final PhoneOtpService phoneOtpService;

    protected PhoneAuthController(
            HttpServletRequest request,
            PhoneOtpService phoneOtpService) {
        super(request);
        this.phoneOtpService = phoneOtpService;
    }

    @PostMapping("/register/request-otp")
    public ResponseEntity<ApiResponse<Void>> createAccount(
            @RequestBody @Valid PhoneRegisterRequest request
    ) {
        phoneOtpService.createAccount(request);
        return buildResponse(
                ApiSuccessCode.PHONE_VERIFICATION_OTP_SENT,
                null,
                HttpStatus.CREATED
        );
    }
}
