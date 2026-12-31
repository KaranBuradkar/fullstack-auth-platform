package com.authplatform.backend.exception;

import com.authplatform.backend.common.exception.ApiException;
import com.authplatform.backend.common.response.ApiErrorCode;

public class SmsDeliveryException extends ApiException {
    public SmsDeliveryException(ApiErrorCode code) {
        super(code);
    }
}
