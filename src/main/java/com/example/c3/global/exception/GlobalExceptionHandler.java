package com.example.c3.global.exception;

import com.example.c3.global.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.UUID;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    @ExceptionHandler(GeneralException.class)
    public ResponseEntity<?> handleGeneral(GeneralException ex, HttpServletRequest req) {
        String errorId = UUID.randomUUID().toString();
        log.warn("[{}] {} {} - {}", errorId, req.getMethod(), req.getRequestURI(), ex.toString());

        return ResponseEntity
                .status(ex.getErrorReasonHttpStatus().getHttpStatus())
                .body(ApiResponse.onFailure(ex.getErrorReason().getCode(), ex.getErrorReason().getMessage(), null));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public void handleNoResourceFound(NoResourceFoundException e) {
        // favicon 요청 등은 로그 생략
    }
}
