package org.system.service.Response;

import lombok.Data;
import lombok.Getter;

@Getter
public enum OrderResponseEnum implements ResponseEnum{

    SUCCESSFULLY_GET_USER_ORDER("400", "Successfully get user's order"),
    SUCCESSFULLY_CANCELED_USER_ORDER("401", "Successfully canceled user's order"),
    SUCCESSFULLY_CREATE_ORDER("402", "Successfully created order"),
    ORDER_ALREADY_CANCELED("410", "The order is already been canceled");

    private final String rc;
    private final String rm;

    OrderResponseEnum(String rc, String rm){
        this.rc = rc;
        this.rm = rm;
    }
}

