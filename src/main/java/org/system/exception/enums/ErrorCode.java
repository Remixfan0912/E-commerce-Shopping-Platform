package org.system.exception.enums;

import org.springframework.http.HttpStatus;

public interface ErrorCode {
    String getErrorMessage();
    HttpStatus getHttpStatus();
}
