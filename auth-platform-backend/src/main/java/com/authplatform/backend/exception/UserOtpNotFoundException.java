package com.authplatform.backend.exception;

import com.authplatform.backend.common.exception.ApiException;
import com.authplatform.backend.common.response.ApiErrorCode;

public class UserOtpNotFoundException extends ApiException {

    public UserOtpNotFoundException() {
        this(ApiErrorCode.OTP_NOT_FOUND);
    }

    public UserOtpNotFoundException(ApiErrorCode code) {
        super(code);
    }
}
