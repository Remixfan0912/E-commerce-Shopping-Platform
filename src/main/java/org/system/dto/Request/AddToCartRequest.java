package org.system.dto.Request;

import lombok.Data;

@Data
public class AddToCartRequest {
    private String merchandiseId;
    private Integer quantity;
}
