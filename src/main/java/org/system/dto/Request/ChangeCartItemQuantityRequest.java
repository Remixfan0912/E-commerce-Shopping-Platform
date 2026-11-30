package org.system.dto.Request;

import lombok.Data;

@Data
public class ChangeCartItemQuantityRequest {
    private String cart_item_id;
    private Integer quantity;
}
