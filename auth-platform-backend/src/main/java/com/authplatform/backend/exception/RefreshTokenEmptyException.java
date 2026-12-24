package com.authplatform.backend.exception;

import com.authplatform.backend.common.exception.ApiException;
import com.authplatform.backend.common.response.ApiErrorCode;

public class RefreshTokenEmptyException extends ApiException {

    public RefreshTokenEmptyException() {
        this(ApiErrorCode.REFRESH_TOKEN_EMPTY);
    }

    public RefreshTokenEmptyException(ApiErrorCode code) {
        super(code);
    }
}
