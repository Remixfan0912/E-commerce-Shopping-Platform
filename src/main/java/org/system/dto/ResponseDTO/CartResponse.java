package org.system.dto.ResponseDTO;

import lombok.Data;
import org.system.model.Cart;
import org.system.model.CartItem;

import java.util.ArrayList;
import java.util.List;
@Data
public class CartResponse {

    private String id;
    private UserResponse userResponse;
    private List<CartItemResponse> cartItemResponsesList = new ArrayList<>();

    public CartResponse(Cart cart){
        this.id = cart.getId();
        this.userResponse = new UserResponse(cart.getUser());
        for (CartItem ci : cart.getCartItemList()){
            cartItemResponsesList.add(new CartItemResponse(ci));
        }
    }
}
