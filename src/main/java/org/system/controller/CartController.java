package org.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.system.dto.Request.AddToCartRequest;
import org.system.dto.Request.ChangeCartItemQuantityRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.CartResponse;
import org.system.model.User;
import org.system.service.CartService;
import org.system.service.UserService;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final UserService userService;

    @Autowired
    public CartController(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    @GetMapping("")
    public Response<CartResponse> getUserCart(@RequestParam String userId) {
        User user = userService.getUserOrThrow(userId);
        return cartService.findCartByUser(user);
    }

    @PostMapping("/items")
    public Response<CartResponse> addToCart(
            @RequestParam String userId,
            @RequestBody AddToCartRequest addToCartRequest) {
        User user = userService.getUserOrThrow(userId);
        return cartService.addToCart(addToCartRequest, user);
    }

    @PutMapping("/items")
    public Response<CartResponse> changeCartItemQuantity(
            @RequestParam String userId,
            @RequestBody ChangeCartItemQuantityRequest changeCartItemQuantityRequest) {
        User user = userService.getUserOrThrow(userId);
        return cartService.changeCartItemQuantity(user, changeCartItemQuantityRequest);
    }

    @DeleteMapping("/items")
    public Response<CartResponse> clearCart(@RequestParam String userId) {
        User user = userService.getUserOrThrow(userId);
        return cartService.clearCart(user);
    }

}