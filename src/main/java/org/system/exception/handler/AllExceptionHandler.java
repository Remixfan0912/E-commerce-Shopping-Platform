package org.system.exception.handler;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.system.dto.Response;
import org.system.exception.ApiException;

@RestControllerAdvice
public class AllExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Response<Void>> handleApiException(ApiException e) {
        return ResponseEntity
                .status(e.getStatus())
                .body(Response.error(e.getMessage()));
    }
}

