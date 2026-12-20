package com.authplatform.backend.common.exception;

import com.authplatform.backend.common.response.ApiErrorCode;

public class UserOAuthTokenExpiredException extends ApiException {

    public UserOAuthTokenExpiredException() {
        this(ApiErrorCode.USER_OAUTH2_TOKEN_EXPIRED);
    }

    public UserOAuthTokenExpiredException(ApiErrorCode code) {
        super(code);
    }
}
