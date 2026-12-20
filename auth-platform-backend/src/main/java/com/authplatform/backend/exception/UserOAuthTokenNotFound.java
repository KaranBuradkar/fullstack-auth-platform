package com.authplatform.backend.exception;

import com.authplatform.backend.common.exception.ApiException;
import com.authplatform.backend.common.response.ApiErrorCode;

public class UserOAuthTokenNotFound extends ApiException {

    public UserOAuthTokenNotFound() {
        this(ApiErrorCode.USER_OAUTH2_TOKEN_NOT_FOUND);
    }

    public UserOAuthTokenNotFound(ApiErrorCode code) {
        super(code);
    }
}
