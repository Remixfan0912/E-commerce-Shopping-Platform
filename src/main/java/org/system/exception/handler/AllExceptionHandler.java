package org.system.exception.handler;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.system.exception.AuthException;
import org.system.exception.BusinessLogicException;
import org.system.exception.ResourcesException;
import org.system.exception.enums.ErrorCode;

@RestControllerAdvice
public class AllExceptionHandler {

    @ExceptionHandler({BusinessLogicException.class})
    public ResponseEntity<?> logicException(BusinessLogicException e){
        return getResponseEntity(e.getBusinessLogicErrorCode());
    }

    @ExceptionHandler({ResourcesException.class})
    public ResponseEntity<?> resourcesException(ResourcesException e){
        return getResponseEntity(e.getResourceErrorCode());
    }

    @ExceptionHandler({AuthException.class})
    public ResponseEntity<?> authException(AuthException e){
        return getResponseEntity(e.getAuthErrorCode());
    }

    private ResponseEntity<?> getResponseEntity(ErrorCode errorCode){
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(errorCode.getErrorMessage());
    }
}

