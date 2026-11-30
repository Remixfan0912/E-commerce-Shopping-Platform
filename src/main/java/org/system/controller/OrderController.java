package org.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.system.dto.Request.OrderRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.OrderResponse;
import org.system.model.User;
import org.system.service.OrderService;
import org.system.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    @Autowired
    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @PostMapping("")
    public Response<List<OrderResponse>> createOrder(
            @RequestBody OrderRequest orderRequest,
            @RequestHeader("Authorization") String authHeader) {
        User user = userService.getCurrentUser(authHeader);
        return orderService.createOrder(orderRequest, user);
    }

    @GetMapping("")
    public Response<List<OrderResponse>> getUserOrder(@RequestHeader("Authorization") String authHeader) {
        User user = userService.getCurrentUser(authHeader);
        return orderService.getUserOrder(user);
    }

    @DeleteMapping("/{orderId}")
    public Response<OrderResponse> deleteOrder(@PathVariable String orderId) {
        return orderService.deleteOrder(orderId);
    }

}
