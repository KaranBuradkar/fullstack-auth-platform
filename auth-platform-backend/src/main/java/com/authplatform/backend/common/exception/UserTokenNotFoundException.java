package com.authplatform.backend.common.exception;

import com.authplatform.backend.common.response.ApiErrorCode;

public class UserTokenNotFoundException extends ApiException{

    public UserTokenNotFoundException() {
        this(ApiErrorCode.USER_TOKEN_NOT_FOUND, ApiErrorCode.USER_TOKEN_NOT_FOUND.message());
    }

    public UserTokenNotFoundException(ApiErrorCode code, String message) {
        super(code, message);
    }
}
