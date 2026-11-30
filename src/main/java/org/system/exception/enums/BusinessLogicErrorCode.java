package org.system.exception.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum BusinessLogicErrorCode implements ErrorCode{

    REGISTRATION_ACCOUNT_ALREADY_EXIST("Account already exists", HttpStatus.CONFLICT),
    RESET_PASSWORD_UNMATCH("Wrong old password", HttpStatus.BAD_REQUEST),
    LOGIN_WRONG_ACCOUNT_OR_PASSWORD("Wrong account or password", HttpStatus.UNAUTHORIZED),
    REDIRECT_UPDATE_PASSWORD_UNMATCH("Password unmatch", HttpStatus.BAD_REQUEST),

    CREATE_ORDER_OUT_OF_STOCK("Merchandise is out of stock", HttpStatus.BAD_REQUEST),
    CREATE_ORDER_ALREADY_EXISTS("Order already exists", HttpStatus.CONFLICT),
    ORDER_STATUS_ERROR("Order status error", HttpStatus.BAD_REQUEST),

    FAILED_SEND_MAIL("Failed to send mail to the user", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String errorMessage;
    private final HttpStatus httpStatus;

    BusinessLogicErrorCode(String errorMessage, HttpStatus httpStatus){
        this.errorMessage = errorMessage;
        this.httpStatus = httpStatus;
    }
}


