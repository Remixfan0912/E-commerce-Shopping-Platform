package org.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.system.dto.Request.OrderRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.CostBreakdown;
import org.system.dto.ResponseDTO.OrderCheckoutResponse;
import org.system.dto.ResponseDTO.OrderResponse;
import org.system.model.User;
import org.system.service.OrderService;
import org.system.service.UserService;

import java.util.List;
import java.util.Map;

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

    @GetMapping("/pricing-options")
    public Response<Map<String, Map<String, String>>> getPricingOptions() {
        return orderService.getPricingOptions();
    }

    @PostMapping("/calculate")
    public Response<CostBreakdown> calculateOrderCost(
            @RequestParam String userId,
            @RequestBody OrderRequest orderRequest) {
        User user = userService.getUserOrThrow(userId);
        return orderService.calculateOrderCost(orderRequest, user);
    }

    @PostMapping("")
    public Response<OrderCheckoutResponse> createOrder(
            @RequestParam String userId,
            @RequestBody OrderRequest orderRequest) {
        User user = userService.getUserOrThrow(userId);
        return orderService.createOrder(orderRequest, user);
    }

    @GetMapping("")
    public Response<List<OrderResponse>> getUserOrder(@RequestParam String userId) {
        User user = userService.getUserOrThrow(userId);
        return orderService.getUserOrder(user);
    }

    @DeleteMapping("/{orderId}")
    public Response<OrderResponse> deleteOrder(@PathVariable String orderId) {
        return orderService.deleteOrder(orderId);
    }

}
