package org.system.service;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.system.dao.*;
import org.system.dto.Request.CreateMerchandiseRequest;
import org.system.dto.Request.MerchandiseUpdateInfoRequest;
import org.system.dto.ResponseDTO.MerchandiseResponse;
import org.system.dto.Response;
import org.system.exception.ResourcesException;
import org.system.exception.enums.ResourceErrorCode;
import org.system.model.*;

import java.util.ArrayList;
import java.util.List;

import org.system.service.Response.MerchandiseResponseEnum;

@Service
public class MerchandiseService {

    private final MerchandiseDao merchandiseDao;
    private final CategoryDao categoryDao;
    private final CartDao cartDao;

    @Autowired
    public MerchandiseService(MerchandiseDao merchandiseDao, CategoryDao categoryDao, CartDao cartDao){
        this.merchandiseDao = merchandiseDao;
        this.categoryDao = categoryDao;
        this.cartDao = cartDao;
    }

    public Response<MerchandiseResponse> listMerchandise(CreateMerchandiseRequest createMerchandiseRequest, User user){
        Merchandise merchandise = new Merchandise();
        BeanUtils.copyProperties(createMerchandiseRequest, merchandise);
        Category category = categoryDao.findCategoryById(createMerchandiseRequest.getCategory_id()).orElseThrow(() -> ResourcesException.of(ResourceErrorCode.MERCHANDISE_NOT_FOUND));

        merchandise.setCategory(category);
        merchandise.setOwner(user);

        Merchandise saved = merchandiseDao.save(merchandise);
        MerchandiseResponse merchandiseResponse = new MerchandiseResponse(saved);

        return new Response<>(MerchandiseResponseEnum.SUCCESSFULLY_PUBLISH, merchandiseResponse);
    }

    public Response<Page<MerchandiseResponse>> findByCategory(String category_id, int page){
        Category category = categoryDao.findCategoryById(category_id)
                .orElseThrow(() -> ResourcesException.of(ResourceErrorCode.CATEGORY_NOT_FOUND));

        List<Category> leafCategories = new ArrayList<>();
        collectAllCategoriesByIds(category, leafCategories);

        Pageable pageable = PageRequest.of(page, 2, Sort.by("id").ascending());
        Page<MerchandiseResponse> p = merchandiseDao.findByCategoryIn(leafCategories, pageable).map(MerchandiseResponse::new);
        return new Response<>(MerchandiseResponseEnum.SUCCESSFULLY_FIND_BY_CATEGORY, p);
    }

    public Response<MerchandiseResponse> deleteById(String id){
        return merchandiseDao.findMerchandiseById(id).map(m -> {
            MerchandiseResponse merchandiseResponse = new MerchandiseResponse(m);

            List<Cart> cartList = cartDao.findAllByCartItemList_Merchandise(m);
            for (Cart c : cartList){
                c.getCartItemList().removeIf(item -> item.getMerchandise().getId().equals(m.getId()));
                cartDao.save(c);
            }

            merchandiseDao.delete(m);
            return new Response<>(MerchandiseResponseEnum.SUCCESSFULLY_DELETE, merchandiseResponse);

        }).orElseThrow(() -> ResourcesException.of(ResourceErrorCode.MERCHANDISE_NOT_FOUND));
    }

    public Response<MerchandiseResponse> updateById(MerchandiseUpdateInfoRequest req, String id){
        Merchandise merchandise = merchandiseDao.findById(id).orElseThrow(() -> ResourcesException.of(ResourceErrorCode.MERCHANDISE_NOT_FOUND));
        if (req.getName() != null) merchandise.setName(req.getName());
        if (req.getPrice() != null) merchandise.setPrice(req.getPrice());
        if (req.getStock() != null) merchandise.setStock(req.getStock());
        if (req.getDescription() != null) merchandise.setDescription(req.getDescription());
        Merchandise saved = merchandiseDao.save(merchandise);
        return new Response<>(MerchandiseResponseEnum.SUCCESSFULLY_UPDATE, new MerchandiseResponse(saved));
    }

    private void collectAllCategoriesByIds(Category category, List<Category> childrenCategory){
        if (category.getChildren().isEmpty()){
            childrenCategory.add(category);
        }else{
            for (Category child : category.getChildren()){
                collectAllCategoriesByIds(child, childrenCategory);
            }
        }
    }
}





