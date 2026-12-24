package com.authplatform.backend.exception;

import com.authplatform.backend.common.exception.ApiException;
import com.authplatform.backend.common.response.ApiErrorCode;

public class RefreshTokenMissingException extends ApiException {

    public RefreshTokenMissingException() {
        this(ApiErrorCode.REFRESH_TOKEN_MISSING);
    }

    public RefreshTokenMissingException(ApiErrorCode code) {
        super(code);
    }
}
