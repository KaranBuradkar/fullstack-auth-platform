package com.authplatform.backend.exception;

import com.authplatform.backend.common.exception.ApiException;
import com.authplatform.backend.common.response.ApiErrorCode;

public class UserOAuthTokenAlreadyUsed extends ApiException {

    public UserOAuthTokenAlreadyUsed() {
        this(ApiErrorCode.USER_OAUTH2_TOKEN_ALREADY_USED);
    }

    public UserOAuthTokenAlreadyUsed(ApiErrorCode code) {
        super(code);
    }
}
