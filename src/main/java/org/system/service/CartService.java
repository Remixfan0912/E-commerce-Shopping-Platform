package org.system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.system.dao.CartDao;
import org.system.dao.MerchandiseDao;
import org.system.dto.Request.AddToCartRequest;
import org.system.dto.Request.ChangeCartItemQuantityRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.CartResponse;
import org.system.exception.ApiException;
import org.system.model.Cart;
import org.system.model.CartItem;
import org.system.model.Merchandise;
import org.system.model.User;

import java.util.Optional;

@Service
public class CartService {

    private final CartDao cartDao;
    private final MerchandiseDao merchandiseDao;

    @Autowired
    public CartService(CartDao cartDao, MerchandiseDao merchandiseDao) {
        this.cartDao = cartDao;
        this.merchandiseDao = merchandiseDao;
    }

    public Response<CartResponse> findCartByUser(User user) {
        Cart cart = cartDao.findCartByUser(user)
                .orElseGet(() -> createNewCart(user));
        return Response.ok("成功取得購物車", new CartResponse(cart));
    }

    @Transactional(rollbackFor = Exception.class)
    public Response<CartResponse> addToCart(AddToCartRequest request, User user) {
        Merchandise merchandise = merchandiseDao.findMerchandiseById(request.getMerchandiseId())
                .orElseThrow(() -> ApiException.notFound("找不到商品"));

        Cart cart = cartDao.findByUser(user)
                .orElseGet(() -> createNewCart(user));

        Optional<CartItem> existItem = cart.getCartItemList().stream()
                .filter(item -> item.getMerchandise().getId().equals(merchandise.getId()))
                .findFirst();

        int total = existItem.map(CartItem::getQuantity).orElse(0) + request.getQuantity();
        if (total > merchandise.getStock()) {
            throw ApiException.badRequest("商品庫存不足");
        }

        if (total <= 0) {
            if (existItem.isPresent()) {
                cart.getCartItemList().remove(existItem.get());
                Cart saved = cartDao.save(cart);
                return Response.ok("已從購物車移除商品", new CartResponse(saved));
            }
            throw ApiException.badRequest("商品不存在於購物車中");
        }

        existItem.ifPresentOrElse(
                item -> item.setQuantity(total),
                () -> {
                    CartItem cartItem = new CartItem();
                    cartItem.setCart(cart);
                    cartItem.setMerchandise(merchandise);
                    cartItem.setQuantity(total);
                    cart.getCartItemList().add(cartItem);
                }
        );

        Cart saved = cartDao.save(cart);
        return Response.ok("成功加入購物車", new CartResponse(saved));
    }

    @Transactional(rollbackFor = Exception.class)
    public Response<CartResponse> changeCartItemQuantity(User user, ChangeCartItemQuantityRequest request) {
        if (request.getCart_item_id() == null || request.getQuantity() == null) {
            throw ApiException.badRequest("參數不得為空");
        }

        Cart cart = cartDao.findByUser(user)
                .orElseThrow(() -> ApiException.notFound("找不到購物車"));

        CartItem cartItem = cart.getCartItemList().stream()
                .filter(ci -> request.getCart_item_id().equals(ci.getId()))
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("找不到購物車項目"));

        int newQuantity = cartItem.getQuantity() + request.getQuantity();
        if (newQuantity > cartItem.getMerchandise().getStock()) {
            throw ApiException.badRequest("商品庫存不足");
        }

        if (newQuantity <= 0) {
            cart.getCartItemList().remove(cartItem);
            Cart savedCart = cartDao.save(cart);
            return Response.ok("已移除購物車項目", new CartResponse(savedCart));
        }

        cartItem.setQuantity(newQuantity);
        Cart savedCart = cartDao.save(cart);
        return Response.ok("成功更新商品數量", new CartResponse(savedCart));
    }

    @Transactional(rollbackFor = Exception.class)
    public Response<CartResponse> clearCart(User user) {
        Cart cart = cartDao.findByUser(user)
                .orElseThrow(() -> ApiException.notFound("找不到購物車"));

        cart.getCartItemList().clear();
        Cart saved = cartDao.save(cart);
        return Response.ok("已清空購物車", new CartResponse(saved));
    }

    private Cart createNewCart(User user) {
        Cart newCart = new Cart();
        newCart.setUser(user);
        return cartDao.save(newCart);
    }
}

