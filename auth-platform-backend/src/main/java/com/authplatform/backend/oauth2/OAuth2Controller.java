package com.authplatform.backend.oauth2;

import com.authplatform.backend.common.controller.BaseController;
import com.authplatform.backend.common.response.ApiResponse;
import com.authplatform.backend.common.response.ApiSuccessCode;
import com.authplatform.backend.dto.request.OAuth2CodeExchangeRequest;
import com.authplatform.backend.dto.response.AuthResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/oauth2")
public class OAuth2Controller extends BaseController {

    private final OAuth2Service oAuth2Service;

    protected OAuth2Controller(
            HttpServletRequest request,
            OAuth2Service oAuth2Service
    ) {
        super(request);
        this.oAuth2Service = oAuth2Service;
    }

    @Operation(
            summary = "OAuth2 success response",
            description = """
                    Creates a new user account using the provided registration details.

                    - Validates the incoming request.
                    - Checks whether the auth code is exist.
                    - Generates access and refresh tokens.

                    Returns user details and authentication tokens.
                    """
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "User authentication response",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or validation failure",
                    content = @Content(
                            schema = @Schema(implementation = ApiResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "Unexpected server error",
                    content = @Content(
                            schema = @Schema(implementation = ApiResponse.class)
                    )
            )
    })
    @PostMapping("/exchange")
    public ResponseEntity<ApiResponse<AuthResponse>> exchangeCode(
            @RequestBody @Valid OAuth2CodeExchangeRequest request
    ) {
        AuthResponse response = oAuth2Service.exchangeCode(request);

        return buildResponse(
                ApiSuccessCode.OAUTH2_CODE_EXCHANGED,
                response,
                HttpStatus.OK
        );
    }
}
