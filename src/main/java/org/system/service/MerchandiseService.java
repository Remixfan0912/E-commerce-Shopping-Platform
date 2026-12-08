package org.system.service;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.system.dao.CartDao;
import org.system.dao.MerchandiseDao;
import org.system.dto.Request.CreateMerchandiseRequest;
import org.system.dto.Request.MerchandiseUpdateInfoRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.MerchandiseResponse;
import org.system.exception.ApiException;
import org.system.model.Cart;
import org.system.model.Merchandise;

import java.util.List;

@Service
public class MerchandiseService {

    private final MerchandiseDao merchandiseDao;
    private final CartDao cartDao;

    @Autowired
    public MerchandiseService(MerchandiseDao merchandiseDao, CartDao cartDao) {
        this.merchandiseDao = merchandiseDao;
        this.cartDao = cartDao;
    }

    public Response<List<MerchandiseResponse>> listAll(String category) {
        List<Merchandise> list = (category == null || category.isBlank())
                ? merchandiseDao.findAll()
                : merchandiseDao.findByCategoryIgnoreCase(category);
        List<MerchandiseResponse> result = list.stream()
                .map(MerchandiseResponse::new)
                .toList();
        return Response.ok("成功取得商品列表", result);
    }

    public Response<MerchandiseResponse> findById(String id) {
        Merchandise m = merchandiseDao.findMerchandiseById(id)
                .orElseThrow(() -> ApiException.notFound("找不到商品"));
        return Response.ok("成功取得商品資訊", new MerchandiseResponse(m));
    }

    public Response<MerchandiseResponse> createMerchandise(CreateMerchandiseRequest req) {
        Merchandise merchandise = new Merchandise();
        BeanUtils.copyProperties(req, merchandise);
        Merchandise saved = merchandiseDao.save(merchandise);
        return Response.ok("成功上架商品", new MerchandiseResponse(saved));
    }

    public Response<MerchandiseResponse> deleteById(String id) {
        Merchandise m = merchandiseDao.findMerchandiseById(id)
                .orElseThrow(() -> ApiException.notFound("找不到商品"));

        List<Cart> cartList = cartDao.findAllByCartItemList_Merchandise(m);
        for (Cart c : cartList) {
            c.getCartItemList().removeIf(item -> item.getMerchandise().getId().equals(m.getId()));
            cartDao.save(c);
        }

        merchandiseDao.delete(m);
        return Response.ok("成功刪除商品", new MerchandiseResponse(m));
    }

    public Response<MerchandiseResponse> updateById(MerchandiseUpdateInfoRequest req, String id) {
        Merchandise merchandise = merchandiseDao.findById(id)
                .orElseThrow(() -> ApiException.notFound("找不到商品"));
        if (req.getName() != null) merchandise.setName(req.getName());
        if (req.getPrice() != null) merchandise.setPrice(req.getPrice());
        if (req.getStock() != null) merchandise.setStock(req.getStock());
        if (req.getDescription() != null) merchandise.setDescription(req.getDescription());
        if (req.getCategory() != null) merchandise.setCategory(req.getCategory());
        Merchandise saved = merchandiseDao.save(merchandise);
        return Response.ok("成功更新商品", new MerchandiseResponse(saved));
    }
}





