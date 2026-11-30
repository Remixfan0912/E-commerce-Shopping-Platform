package org.system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.system.dao.CategoryDao;
import org.system.dto.Request.CategoryRequest;
import org.system.dto.ResponseDTO.CategoryResponse;
import org.system.dto.Response;
import org.system.exception.ResourcesException;
import org.system.exception.enums.ResourceErrorCode;
import org.system.model.Category;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.system.service.Response.CategoryResponseEnum;

@Service
public class CategoryService {

    private final CategoryDao categoryDao;

    @Autowired
    public CategoryService(CategoryDao categoryDao){
        this.categoryDao = categoryDao;
    }

    public Response<CategoryResponse> findByCategoryId(String id){
        return categoryDao.findCategoryById(id)
                .map(category -> {
                    CategoryResponse categoryResponse = new CategoryResponse(category);
                    return new Response<>(CategoryResponseEnum.SUCCESSFULLY_FIND_CATEGORY, categoryResponse);
                }).orElseThrow(() -> ResourcesException.of(ResourceErrorCode.CATEGORY_NOT_FOUND));
    }

    public Response<CategoryResponse> createNewCategory(CategoryRequest categoryRequest){
        Category category = new Category();
        category.setName(categoryRequest.getName());

        if (categoryRequest.getParent_id() != null){
            category.setParent(categoryDao.getReferenceById(categoryRequest.getParent_id()));
        }else{
            category.setParent(null);
        }

        Category saved = categoryDao.save(category);

        CategoryResponse categoryResponse = new CategoryResponse(saved);

        return new Response<>(CategoryResponseEnum.SUCCESSFULLY_CREATE_CATEGORY, categoryResponse);
    }

    public Response<List<CategoryResponse>> findByParent_id(String parent_id){
        List<CategoryResponse> categoryResponseList = new ArrayList<>();
        List<Category> categoryList = categoryDao.findCategoryByParent(
                categoryDao.findCategoryById(parent_id)
                        .orElseThrow(() -> ResourcesException.of(ResourceErrorCode.CATEGORY_NOT_FOUND))
        );

        for (Category c : categoryList) categoryResponseList.add(new CategoryResponse(c));

        return new Response<>(CategoryResponseEnum.SUCCESSFULLY_FIND_BY_PARENT, categoryResponseList);
    }

    public Response<List<CategoryResponse>> getTree(){
        return getTreeS();
    }

    private Response<List<CategoryResponse>> getTreeS(){

        List<Category> categoryList = categoryDao.findAll();
        Map<String, CategoryResponse> categoryResponseMap = new HashMap<>();

        categoryList.forEach(c -> categoryResponseMap.put(c.getId(), new CategoryResponse(c)));

        List<CategoryResponse> rootList = new ArrayList<>();
        for (Category c : categoryList){
            CategoryResponse currentDTO = categoryResponseMap.get(c.getId());
            String parentId = currentDTO.getParent_id();
            if (parentId == null){
                rootList.add(currentDTO);
            } else {
                CategoryResponse parentDTO = categoryResponseMap.get(parentId);
                if (parentDTO != null) {
                    parentDTO.getChildren().add(currentDTO);
                } else {
                    rootList.add(currentDTO);
                }
            }
        }

        return new Response<>(CategoryResponseEnum.SUCCESSFULLY_GET_TREE, rootList);

    }

}
