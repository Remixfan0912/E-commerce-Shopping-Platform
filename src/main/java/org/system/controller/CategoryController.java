package org.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.system.dto.Request.CategoryRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.CategoryResponse;
import org.system.service.CategoryService;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping("")
    public Response<CategoryResponse> addNewCategory(@RequestBody CategoryRequest categoryRequest) {
        return categoryService.createNewCategory(categoryRequest);
    }

    @GetMapping("/parent/{parent_id}")
    public Response<List<CategoryResponse>> getAllCategoryByParent_id(@PathVariable String parent_id) {
        return categoryService.findByParent_id(parent_id);
    }

    @GetMapping("/tree")
    public Response<List<CategoryResponse>> getTree() {
        return categoryService.getTree();
    }

    @GetMapping("/{category_id}")
    public Response<CategoryResponse> getCategoryById(@PathVariable String category_id) {
        return categoryService.findByCategoryId(category_id);
    }

}
