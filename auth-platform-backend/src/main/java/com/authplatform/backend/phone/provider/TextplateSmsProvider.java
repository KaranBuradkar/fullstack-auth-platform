package com.authplatform.backend.phone.provider;

import com.authplatform.backend.common.response.ApiErrorCode;
import com.authplatform.backend.exception.SmsDeliveryException;
import com.authplatform.backend.phone.service.SmsService;
import com.authplatform.backend.phone.textplate.TextplateProperties;
import com.authplatform.backend.phone.util.PhoneNumberUtil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class TextplateSmsProvider implements SmsService {

    private static final String SEND_SMS_ENDPOINT = "/v1/send-sms";

    private static final Logger log =
            LoggerFactory.getLogger(TextplateSmsProvider.class);

    private final RestClient restClient;
    private final TextplateProperties properties;

    public TextplateSmsProvider(
            RestClient restClient,
            TextplateProperties properties
    ) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    public void sentOtp(String phoneNumber, String otp) {

        String normalizedNumber = PhoneNumberUtil
                .normalizeIndianNumber(phoneNumber);

        MultiValueMap<String, String> formData =
                new LinkedMultiValueMap<>();

        formData.add("mobileNumber", normalizedNumber);
        formData.add("templateId", properties.templateId());
        formData.add("otpValue", otp);
        formData.add("expiryValue", properties.otpExpiry());

        try {
            ResponseEntity<String> response = restClient.post()
                    .uri(properties.baseUrl() + SEND_SMS_ENDPOINT)
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + properties.apiToken()
                    )
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(formData)
                    .retrieve()
                    .toEntity(String.class);

            validateResponse(response);

            log.info("Textplate accepted the HTTP request. Status: {}",
                    response.getStatusCode());

        } catch (RestClientResponseException ex) {

            log.error(
                    "Textplate HTTP error. Status: {}, Response: {}",
                    ex.getStatusCode(),
                    ex.getResponseBodyAsString()
            );

            throw new SmsDeliveryException(
                    ApiErrorCode.OTP_FAILED_TO_SEND
            );

        } catch (ResourceAccessException ex) {

            log.error("Textplate connection failed: {}", ex.getMessage());

            throw new SmsDeliveryException(
                    ApiErrorCode.OTP_FAILED_TO_SEND
            );
        }
    }

    private void validateResponse(ResponseEntity<String> response) {

        if (response == null ||
                !response.getStatusCode().is2xxSuccessful()) {

            throw new SmsDeliveryException(
                    ApiErrorCode.OTP_FAILED_TO_SEND
            );
        }
    }
}