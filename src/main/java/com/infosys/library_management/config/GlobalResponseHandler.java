package com.infosys.library_management.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.infosys.library_management.dto.payload.ApiResponse;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice(basePackages = {"com.infosys.library_management.controller", "com.infosys.library_management.exception"})
public class GlobalResponseHandler implements ResponseBodyAdvice<Object> {

    private final ObjectMapper objectMapper;

    public GlobalResponseHandler() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // Skip if already wrapped (prevents double wrapping)
        return !returnType.getParameterType().equals(ApiResponse.class);
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        
        // If returning an error or void (null body), or already an ApiResponse somehow
        if (body instanceof ApiResponse) {
            return body;
        }

        int status = 200;
        if (response instanceof ServletServerHttpResponse servletResponse) {
            status = servletResponse.getServletResponse().getStatus();
        }

        String message = (status >= 200 && status < 300) ? "Success" : "Error";

        // Special handling for Strings to avoid ClassCastException in StringHttpMessageConverter
        if (body instanceof String) {
            ApiResponse<Object> apiResponse = ApiResponse.builder()
                    .status(status)
                    .message(message)
                    .data(body)
                    .time(LocalDateTime.now())
                    .build();
            try {
                // We serialize it manually since Spring expects a String
                return objectMapper.writeValueAsString(apiResponse);
            } catch (JsonProcessingException e) {
                return body; // Fallback
            }
        }

        return ApiResponse.builder()
                .status(status)
                .message(message)
                .data(body)
                .time(LocalDateTime.now())
                .build();
    }
}
