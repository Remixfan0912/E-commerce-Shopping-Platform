package org.system.dto.ResponseDTO;

import lombok.Data;
import org.system.model.CartItem;

@Data
public class CartItemResponse {

    private String id;
    private String cart_id;
    private MerchandiseResponse merchandiseResponse;
    private Integer quantity;

    public CartItemResponse(CartItem cartItem){
        this.id = cartItem.getId();
        this.cart_id = cartItem.getCart().getId();
        this.merchandiseResponse = new MerchandiseResponse(cartItem.getMerchandise());
        this.quantity = cartItem.getQuantity();
    }
}
