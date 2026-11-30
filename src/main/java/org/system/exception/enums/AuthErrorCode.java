package org.system.exception.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum AuthErrorCode implements ErrorCode{

    USER_PERMISSION_DENIED("UserPermissionDenied", HttpStatus.FORBIDDEN),
    UNAUTHORIZED("Unauthorized", HttpStatus.UNAUTHORIZED);

    private final String errorMessage;
    private final HttpStatus httpStatus;

    AuthErrorCode(String errorMessage, HttpStatus httpStatus){
        this.errorMessage = errorMessage;
        this.httpStatus = httpStatus;
    }

}

