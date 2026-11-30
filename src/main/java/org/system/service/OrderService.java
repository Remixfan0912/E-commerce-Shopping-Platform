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
import org.system.exception.BusinessLogicException;
import org.system.exception.ResourcesException;
import org.system.exception.enums.BusinessLogicErrorCode;
import org.system.exception.enums.ResourceErrorCode;
import org.system.model.Cart;
import org.system.model.CartItem;
import org.system.model.Merchandise;
import org.system.model.Order;
import org.system.model.User;
import org.system.service.Response.OrderResponseEnum;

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
                .orElseThrow(() -> ResourcesException.of(ResourceErrorCode.CART_NOT_FOUND));

        List<CartItem> cartItemList = new ArrayList<>();

        for (String cartItemId : orderRequest.getCartItemList()) {
            CartItem cartItem = cart.getCartItemList().stream()
                    .filter(item -> item.getId().equals(cartItemId))
                    .findFirst()
                    .orElseThrow(() -> ResourcesException.of(ResourceErrorCode.CART_ITEM_NOT_FOUND));
            Merchandise merchandise = cartItem.getMerchandise();
            if (cartItem.getQuantity() > merchandise.getStock())
                throw BusinessLogicException.of(BusinessLogicErrorCode.CREATE_ORDER_OUT_OF_STOCK);
            cartItemList.add(cartItem);
        }

        return createOrderWorkFlow(user, cart, cartItemList);
    }

    private Response<List<OrderResponse>> createOrderWorkFlow(User user, Cart cart, List<CartItem> cartItemList) {

        List<OrderResponse> orderList = new ArrayList<>();
        List<CartItem> removeItemList = new ArrayList<>();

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

            removeItemList.add(cartItem);
        }

        cart.getCartItemList().removeAll(removeItemList);
        cartDao.save(cart);
        return new Response<>(OrderResponseEnum.SUCCESSFULLY_CREATE_ORDER, orderList);
    }

    public Response<List<OrderResponse>> getUserOrder(User user) {
        List<Order> orderList = orderDao.findAllByUser(user);
        List<OrderResponse> orderResponseList = new ArrayList<>();
        for (Order o : orderList) orderResponseList.add(new OrderResponse(o));
        return new Response<>(OrderResponseEnum.SUCCESSFULLY_GET_USER_ORDER, orderResponseList);
    }

    @Transactional(rollbackFor = Exception.class)
    public Response<OrderResponse> deleteOrder(String orderId) {
        Order order = orderDao.findById(orderId).orElseThrow(() -> ResourcesException.of(ResourceErrorCode.ORDER_NOT_FOUND));

        if (order.getStatus() == Order.STATUS.CANCELED) return new Response<>(OrderResponseEnum.ORDER_ALREADY_CANCELED, new OrderResponse(order));
        if (order.getStatus() == Order.STATUS.UNPAID) merchandiseDao.save(restock(order));

        order.setStatus(Order.STATUS.CANCELED);
        Order saved = orderDao.save(order);

        return new Response<>(OrderResponseEnum.SUCCESSFULLY_CANCELED_USER_ORDER, new OrderResponse(saved));
    }

    private Merchandise restock(Order order) {
        Merchandise merchandise = order.getMerchandise();
        merchandise.setStock(merchandise.getStock() + order.getQuantity());
        return merchandise;
    }

}