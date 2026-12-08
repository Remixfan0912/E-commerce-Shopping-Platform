package org.system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.system.dao.CartDao;
import org.system.dao.MerchandiseDao;
import org.system.dao.OrderDao;
import org.system.dto.Request.OrderRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.OrderResponse;
import org.system.exception.ApiException;
import org.system.model.Cart;
import org.system.model.CartItem;
import org.system.model.Merchandise;
import org.system.model.Order;
import org.system.model.User;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderDao orderDao;
    private final MerchandiseDao merchandiseDao;
    private final CartDao cartDao;

    @Autowired
    public OrderService(OrderDao orderDao, MerchandiseDao merchandiseDao, CartDao cartDao) {
        this.orderDao = orderDao;
        this.merchandiseDao = merchandiseDao;
        this.cartDao = cartDao;
    }

    @Transactional(rollbackFor = Exception.class)
    public Response<List<OrderResponse>> createOrder(OrderRequest orderRequest, User user) {
        Cart cart = cartDao.findCartByUser(user)
                .orElseThrow(() -> ApiException.notFound("找不到購物車"));

        List<CartItem> cartItemList = new ArrayList<>();
        for (String cartItemId : orderRequest.getCartItemList()) {
            CartItem cartItem = cart.getCartItemList().stream()
                    .filter(item -> item.getId().equals(cartItemId))
                    .findFirst()
                    .orElseThrow(() -> ApiException.notFound("找不到購物車項目"));
            if (cartItem.getQuantity() > cartItem.getMerchandise().getStock()) {
                throw ApiException.badRequest("商品庫存不足: " + cartItem.getMerchandise().getName());
            }
            cartItemList.add(cartItem);
        }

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
        return Response.ok("成功建立訂單", orderList);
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
}