package org.system.exception.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ResourceErrorCode implements ErrorCode{

    USER_NOT_FOUND("UserNotFoundError", HttpStatus.NOT_FOUND),
    MERCHANDISE_NOT_FOUND("MerchandiseNotFoundError", HttpStatus.NOT_FOUND),
    CART_NOT_FOUND("CartNotFoundError", HttpStatus.NOT_FOUND),
    CATEGORY_NOT_FOUND("CategoryNotFoundError", HttpStatus.NOT_FOUND),
    CART_ITEM_NOT_FOUND("CartItemNotFoundError", HttpStatus.NOT_FOUND),
    ORDER_NOT_FOUND("OrderNotFoundError", HttpStatus.NOT_FOUND),
    NOTIFICATION_NOT_FOUND("NotificationNotFoundError", HttpStatus.NOT_FOUND),
    ROLE_NOT_FOUND_ERROR("RoleNotFoundError", HttpStatus.NOT_FOUND);

    private final String errorMessage;
    private final HttpStatus httpStatus;

    ResourceErrorCode(String errorMessage, HttpStatus httpStatus){
        this.errorMessage = errorMessage;
        this.httpStatus = httpStatus;
    }

}

