package com.authplatform.backend.oauth2;

import com.authplatform.backend.dto.request.OAuth2CodeExchangeRequest;
import com.authplatform.backend.dto.response.AuthResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

@Service
public interface OAuth2Service {

    AuthResponse exchangeCode(@Valid OAuth2CodeExchangeRequest request);
}
