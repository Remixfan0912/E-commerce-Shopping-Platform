package org.system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.system.dao.CartDao;
import org.system.dao.MerchandiseDao;
import org.system.dao.OrderDao;
import org.system.dto.Request.OrderRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.CostBreakdown;
import org.system.dto.ResponseDTO.OrderCheckoutResponse;
import org.system.dto.ResponseDTO.OrderResponse;
import org.system.exception.ApiException;
import org.system.model.Cart;
import org.system.model.CartItem;
import org.system.model.Merchandise;
import org.system.model.Order;
import org.system.model.User;
import org.system.pricing.fee.DeliveryFeePolicy;
import org.system.pricing.discount.DiscountStrategy;
import org.system.pricing.calculator.PriceCalculator;
import org.system.pricing.PricingStrategyResolver;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final OrderDao orderDao;
    private final MerchandiseDao merchandiseDao;
    private final CartDao cartDao;
    private final PriceCalculator priceCalculator;
    private final PricingStrategyResolver pricingStrategyResolver;

    @Autowired
    public OrderService(
            OrderDao orderDao,
            MerchandiseDao merchandiseDao,
            CartDao cartDao,
            PriceCalculator priceCalculator,
            PricingStrategyResolver pricingStrategyResolver) {
        this.orderDao = orderDao;
        this.merchandiseDao = merchandiseDao;
        this.cartDao = cartDao;
        this.priceCalculator = priceCalculator;
        this.pricingStrategyResolver = pricingStrategyResolver;
    }

    /**
     * 試算訂單費用（不扣庫存、不清除購物車）
     */
    @Transactional(readOnly = true)
    public Response<CostBreakdown> calculateOrderCost(OrderRequest orderRequest, User user) {
        Cart cart = cartDao.findCartByUser(user)
                .orElseThrow(() -> ApiException.notFound("找不到購物車"));

        List<CartItem> cartItemList = resolveAndValidateCartItems(cart, orderRequest);
        CostBreakdown breakdown = calculateCost(cartItemList, orderRequest);

        return Response.ok("成功試算訂單金額", breakdown);
    }

    /**
     * 建立訂單並回傳訂單明細與費用試算結果（小計、折扣、運費、總金額）
     */
    @Transactional(rollbackFor = Exception.class)
    public Response<OrderCheckoutResponse> createOrder(OrderRequest orderRequest, User user) {
        Cart cart = cartDao.findCartByUser(user)
                .orElseThrow(() -> ApiException.notFound("找不到購物車"));

        List<CartItem> cartItemList = resolveAndValidateCartItems(cart, orderRequest);
        CostBreakdown costBreakdown = calculateCost(cartItemList, orderRequest);

        List<OrderResponse> orderList = new ArrayList<>();
        for (CartItem cartItem : cartItemList) {
            Merchandise merchandise = cartItem.getMerchandise();

            Order order = new Order();
            order.setMerchandise(merchandise);
            order.setUser(user);
            order.setQuantity(cartItem.getQuantity());
            Order saved = orderDao.save(order);
            orderList.add(new OrderResponse(saved));

            merchandise.setStock(merchandise.getStock() - cartItem.getQuantity());
            merchandiseDao.save(merchandise);
        }

        cart.getCartItemList().removeAll(cartItemList);
        cartDao.save(cart);

        OrderCheckoutResponse checkoutResponse = new OrderCheckoutResponse(orderList, costBreakdown);
        return Response.ok("成功建立訂單", checkoutResponse);
    }

    public Response<Map<String, Map<String, String>>> getPricingOptions() {
        Map<String, Map<String, String>> options = new LinkedHashMap<>();
        options.put("discounts", pricingStrategyResolver.getAvailableDiscounts());
        options.put("deliveryPolicies", pricingStrategyResolver.getAvailableDeliveryPolicies());
        return Response.ok("成功取得折扣與運費方案", options);
    }

    public Response<List<OrderResponse>> getUserOrder(User user) {
        List<OrderResponse> orderResponseList = orderDao.findAllByUser(user).stream()
                .map(OrderResponse::new)
                .toList();
        return Response.ok("成功取得訂單列表", orderResponseList);
    }

    @Transactional(rollbackFor = Exception.class)
    public Response<OrderResponse> deleteOrder(String orderId) {
        Order order = orderDao.findById(orderId)
                .orElseThrow(() -> ApiException.notFound("找不到訂單"));

        if (order.getStatus() == Order.STATUS.CANCELED) {
            return Response.ok("訂單已取消", new OrderResponse(order));
        }

        if (order.getStatus() == Order.STATUS.UNPAID) {
            Merchandise merchandise = order.getMerchandise();
            merchandise.setStock(merchandise.getStock() + order.getQuantity());
            merchandiseDao.save(merchandise);
        }

        order.setStatus(Order.STATUS.CANCELED);
        Order saved = orderDao.save(order);
        return Response.ok("成功取消訂單", new OrderResponse(saved));
    }

    private List<CartItem> resolveAndValidateCartItems(Cart cart, OrderRequest orderRequest) {
        if (orderRequest == null || orderRequest.getCartItemList() == null || orderRequest.getCartItemList().isEmpty()) {
            throw ApiException.badRequest("請選擇至少一項購物車商品");
        }

        List<CartItem> cartItemList = new ArrayList<>();
        for (String cartItemId : orderRequest.getCartItemList()) {
            CartItem cartItem = cart.getCartItemList().stream()
                    .filter(item -> item.getId().equals(cartItemId))
                    .findFirst()
                    .orElseThrow(() -> ApiException.notFound("找不到購物車項目: " + cartItemId));
            if (cartItem.getQuantity() > cartItem.getMerchandise().getStock()) {
                throw ApiException.badRequest("商品庫存不足: " + cartItem.getMerchandise().getName());
            }
            cartItemList.add(cartItem);
        }
        return cartItemList;
    }

    private CostBreakdown calculateCost(List<CartItem> cartItemList, OrderRequest orderRequest) {
        DiscountStrategy discountStrategy = pricingStrategyResolver.resolveDiscount(orderRequest.getDiscountCode());
        DeliveryFeePolicy deliveryFeePolicy = pricingStrategyResolver.resolveDeliveryFee(orderRequest.getDeliveryType());
        return priceCalculator.calculate(cartItemList, discountStrategy, deliveryFeePolicy);
    }
}
