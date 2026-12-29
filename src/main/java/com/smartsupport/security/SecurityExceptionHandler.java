package com.smartsupport.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartsupport.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.server.resource.BearerTokenErrors;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class SecurityExceptionHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;
    private final BearerTokenAuthenticationEntryPoint entryPoint = new BearerTokenAuthenticationEntryPoint();
    private final BearerTokenAccessDeniedHandler deniedHandler = new BearerTokenAccessDeniedHandler();

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException exception) throws IOException {
        // Keep decoder diagnostics out of the WWW-Authenticate challenge.
        if (exception instanceof OAuth2AuthenticationException oauth) {
            boolean invalidRequest = OAuth2ErrorCodes.INVALID_REQUEST.equals(oauth.getError().getErrorCode());
            exception = new OAuth2AuthenticationException(invalidRequest
                    ? BearerTokenErrors.invalidRequest("Invalid bearer request.")
                    : BearerTokenErrors.invalidToken("Invalid bearer token."));
        }

        entryPoint.commence(request, response, exception);
        writeError(request, response, response.getStatus() == HttpServletResponse.SC_BAD_REQUEST
                ? "Invalid bearer request." : "Authentication required.");
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException exception) throws IOException {
        deniedHandler.handle(request, response, exception);
        writeError(request, response, "Access denied.");
    }

    private void writeError(HttpServletRequest request, HttpServletResponse response,
                            String message) throws IOException {
        HttpStatus status = HttpStatus.valueOf(response.getStatus());
        ErrorResponse error = ErrorResponse.of(status, message, request.getRequestURI(), Map.of());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), error);
    }
}
