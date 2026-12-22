package com.authplatform.backend.exception;

import com.authplatform.backend.common.exception.ApiException;
import com.authplatform.backend.common.response.ApiErrorCode;

public class OAuth2ExchangeCodeInvalidException extends ApiException {

    public OAuth2ExchangeCodeInvalidException() {
        this(ApiErrorCode.INVALID_OAUTH2_EXCHANGE_CODE);
    }

    public OAuth2ExchangeCodeInvalidException(ApiErrorCode code) {
        super(code);
    }
}
