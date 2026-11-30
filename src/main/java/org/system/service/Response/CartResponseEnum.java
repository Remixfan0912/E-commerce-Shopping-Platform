package org.system.service.Response;

import lombok.Getter;

@Getter
public enum CartResponseEnum implements ResponseEnum{

    SUCCESSFULLY_FIND("200", "Successfully find user's cart"),
    SUCCESSFULLY_ADD("201", "Successfully added item into user's cart"),
    SUCCESSFULLY_REMOVED("202", "Successfully removed item from user's cart"),
    SUCCESSFULLY_CHANGE_ITEM_QUANTITY("203", "Successfully change item's quantity from user's cart"),
    SUCCESSFULLY_REMOVE_ALL_ITEM("204", "Successfully removed all items from user's cart"),

    CART_IS_EMPTY("210", "The cart is empty"),
    OUT_OF_STOCK("211", "Run out of stock"),
    FAILED_REMOVED("212", "Failed to remove item from user's cart"),
    CANNOT_ADD_OWN_MERCHANDISE("213", "Cannot add own merchandise to cart"),
    INVALID_PARAMETER("214", "Invalid request parameters");


    private final String rc;
    private final String rm;

    CartResponseEnum(String rc, String rm){
        this.rc = rc;
        this.rm = rm;
    }
}
