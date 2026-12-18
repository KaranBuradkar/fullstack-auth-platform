package com.authplatform.backend.config;

import com.authplatform.backend.common.filter.RequestIdFilter;
import com.authplatform.backend.oauth2.OAuth2FailureHandler;
import com.authplatform.backend.oauth2.OAuth2SuccessHandler;
import com.authplatform.backend.security.JwtAuthFilter;
import com.authplatform.backend.security.RestAccessDeniedHandler;
import com.authplatform.backend.security.RestAuthenticationEntryPoint;
import com.authplatform.backend.security.SecurityEndpoints;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final RequestIdFilter requestIdFilter;
    private final RestAccessDeniedHandler restAccessDeniedHandler;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    private final CorsConfigurationSource corsConfigurationSource;
    private final OAuth2SuccessHandler oAuth2SuccessHandler;
    private final OAuth2FailureHandler oAuth2FailureHandler;

    public SecurityConfig(
            RestAuthenticationEntryPoint restAuthenticationEntryPoint,
            RestAccessDeniedHandler restAccessDeniedHandler,
            JwtAuthFilter jwtAuthFilter, RequestIdFilter requestIdFilter,
            CorsConfigurationSource corsConfigurationSource,
            OAuth2SuccessHandler oAuth2SuccessHandler,
            OAuth2FailureHandler oAuth2FailureHandler
    ) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.restAuthenticationEntryPoint = restAuthenticationEntryPoint;
        this.restAccessDeniedHandler = restAccessDeniedHandler;
        this.requestIdFilter = requestIdFilter;
        this.corsConfigurationSource = corsConfigurationSource;
        this.oAuth2SuccessHandler = oAuth2SuccessHandler;
        this.oAuth2FailureHandler = oAuth2FailureHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .sessionManagement(session
                        -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Request Validator
                .authorizeHttpRequests(req -> {
                    req.requestMatchers(SecurityEndpoints.PUBLIC_URL_PATTERNS)
                            .permitAll()
                            .anyRequest().authenticated();
                })
                // OAuth2 provider success or fail
                .oauth2Login(a -> {
                    a.successHandler(oAuth2SuccessHandler);
                    a.failureHandler(oAuth2FailureHandler);
                })
                // Generate Request ID Filter
                .addFilterBefore(requestIdFilter, UsernamePasswordAuthenticationFilter.class)
                // Token validation filter
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                // any occurred exception handler
                .exceptionHandling(exception ->
                        exception
                                .authenticationEntryPoint(restAuthenticationEntryPoint)
                                .accessDeniedHandler(restAccessDeniedHandler)
                );

        return httpSecurity.build();
    }
}
