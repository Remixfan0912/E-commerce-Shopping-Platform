package org.system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.system.dao.CartDao;
import org.system.dao.MerchandiseDao;
import org.system.dto.Request.AddToCartRequest;
import org.system.dto.Request.ChangeCartItemQuantityRequest;
import org.system.dto.ResponseDTO.CartResponse;
import org.system.dto.Response;
import org.system.exception.ResourcesException;
import org.system.exception.enums.ResourceErrorCode;
import org.system.model.Cart;
import org.system.model.CartItem;
import org.system.model.Merchandise;
import org.system.model.User;
import org.system.service.Response.CartResponseEnum;

import java.util.Optional;

@Service
public class CartService {

    private final CartDao cartDao;
    private final MerchandiseDao merchandiseDao;

    @Autowired
    public CartService(CartDao cartDao, MerchandiseDao merchandiseDao){
        this.cartDao = cartDao;
        this.merchandiseDao = merchandiseDao;
    }

    public Response<CartResponse> findCartByUser(User user){

        Cart cart = cartDao.findCartByUser(user).orElseThrow(() -> ResourcesException.of(ResourceErrorCode.CART_NOT_FOUND));

        return new Response<>(CartResponseEnum.SUCCESSFULLY_FIND, new CartResponse(cart));
    }

    @Transactional(rollbackFor = Exception.class)
    public Response<CartResponse> addToCart(AddToCartRequest addToCartRequest, User user){

        //* 20 : 一般新增
        //* 200 : 成功移除商品(當移除數量>=購物車商品數量)
        //* 201 : 由於商品不存在，無法移除商品
        //* 21 : 加入數量超過stock

        Merchandise merchandise = merchandiseDao.findMerchandiseById(addToCartRequest.getMerchandiseId())
                .orElseThrow(() -> ResourcesException.of(ResourceErrorCode.MERCHANDISE_NOT_FOUND));

        if (merchandise.getOwner().getId().equals(user.getId())) return new Response<>(CartResponseEnum.CANNOT_ADD_OWN_MERCHANDISE);

        Cart cart = cartDao.findByUser(user)
                .orElseGet(() -> createNewCart(user));

        Optional<CartItem> existItem =
                cart.getCartItemList().stream()
                .filter(item -> item.getMerchandise().getId().equals(merchandise.getId()))
                .findFirst();

        return changeQuantityWorkFlow(cart, merchandise, existItem, addToCartRequest.getQuantity());
    }
    private Response<CartResponse> changeQuantityWorkFlow(Cart cart, Merchandise merchandise, Optional<CartItem> existItem, int change){
        int total = existItem.map(CartItem::getQuantity).orElse(0) + change;
        if (total > merchandise.getStock()) return new Response<>(CartResponseEnum.OUT_OF_STOCK, new CartResponse(cart));
        if (total <= 0){
            if (existItem.isPresent()){
                cart.getCartItemList().remove(existItem.get());
                Cart saved = cartDao.save(cart);
                return new Response<>(CartResponseEnum.SUCCESSFULLY_REMOVED, new CartResponse(saved));
            }
            else return new Response<>(CartResponseEnum.FAILED_REMOVED, new CartResponse(cart));
        }
        existItem.ifPresentOrElse(
                item -> {
                    item.setQuantity(total);
                    item.setCart(cart);
                },
                () -> {
                    CartItem cartItem = new CartItem();
                    cartItem.setCart(cart);
                    cartItem.setMerchandise(merchandise);
                    cartItem.setQuantity(total);
                    cart.getCartItemList().add(cartItem);
                }
        );
        Cart saved = cartDao.save(cart);
        return new Response<>(CartResponseEnum.SUCCESSFULLY_ADD, new CartResponse(saved));
    }

    private Cart createNewCart(User user) {
        Cart newCart = new Cart();
        newCart.setUser(user);
        return cartDao.save(newCart);
    }

    @Transactional(rollbackFor = Exception.class)
    public Response<CartResponse> changeCartItemQuantity(User user, ChangeCartItemQuantityRequest changeCartItemQuantityRequest){
        if (changeCartItemQuantityRequest.getCart_item_id() == null || changeCartItemQuantityRequest.getQuantity() == null) return new Response<>(CartResponseEnum.INVALID_PARAMETER);
        Cart cart = cartDao.findByUser(user).orElseThrow(() -> ResourcesException.of(ResourceErrorCode.CART_NOT_FOUND));
        CartItem  cartItem = cart.getCartItemList().stream()
                .filter(ci -> changeCartItemQuantityRequest.getCart_item_id().equals(ci.getId()))
                .findFirst()
                .orElseThrow(() -> ResourcesException.of(ResourceErrorCode.CART_ITEM_NOT_FOUND));

        int newQuantity = cartItem.getQuantity() + changeCartItemQuantityRequest.getQuantity();

        if (newQuantity > cartItem.getMerchandise().getStock()) {
            return new Response<>(CartResponseEnum.OUT_OF_STOCK, new CartResponse(cart));
        }

        if (newQuantity <= 0) {
            cart.getCartItemList().remove(cartItem);
            Cart savedCart = cartDao.save(cart);
            return new Response<>(CartResponseEnum.SUCCESSFULLY_REMOVED, new CartResponse(savedCart));
        }

        cartItem.setQuantity(newQuantity);
        Cart savedCart = cartDao.save(cart);
        return new Response<>(CartResponseEnum.SUCCESSFULLY_CHANGE_ITEM_QUANTITY, new CartResponse(savedCart));
    }

    @Transactional(rollbackFor = Exception.class)
    public Response<CartResponse> clearCart(User user){
        Cart cart = cartDao.findByUser(user).orElseThrow(() -> ResourcesException.of(ResourceErrorCode.CART_NOT_FOUND));
        if (cart.getCartItemList().isEmpty()) return new Response<>(CartResponseEnum.CART_IS_EMPTY, new CartResponse(cart));

        cart.getCartItemList().clear();
        Cart saved = cartDao.save(cart);
        return new Response<>(CartResponseEnum.SUCCESSFULLY_REMOVE_ALL_ITEM, new CartResponse(saved));
    }
}

