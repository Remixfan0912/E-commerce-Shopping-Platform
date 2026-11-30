package org.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.system.dto.Request.CreateMerchandiseRequest;
import org.system.dto.Request.MerchandiseUpdateInfoRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.MerchandiseResponse;
import org.system.model.User;
import org.system.service.MerchandiseService;
import org.system.service.UserService;

@RestController
public class MerchandiseController {

    private final MerchandiseService merchandiseService;
    private final UserService userService;

    @Autowired
    public MerchandiseController(MerchandiseService merchandiseService, UserService userService) {
        this.merchandiseService = merchandiseService;
        this.userService = userService;
    }

    @GetMapping("/products/{categoryId}")
    public Response<Page<MerchandiseResponse>> getProds(
            @PathVariable String categoryId,
            @RequestParam(defaultValue = "0") int page) {
        return merchandiseService.findByCategory(categoryId, page);
    }

    @PostMapping("/products")
    public Response<MerchandiseResponse> list(
            @RequestBody CreateMerchandiseRequest createMerchandiseRequest,
            @RequestHeader("Authorization") String authHeader) {
        User user = userService.getCurrentUser(authHeader);
        return merchandiseService.listMerchandise(createMerchandiseRequest, user);
    }

    @DeleteMapping("/products/{merchandiseId}")
    public Response<MerchandiseResponse> deleteById(@PathVariable String merchandiseId) {
        return merchandiseService.deleteById(merchandiseId);
    }

    @PatchMapping("/products/{merchandiseId}")
    public Response<MerchandiseResponse> updateById(@RequestBody MerchandiseUpdateInfoRequest req, @PathVariable String merchandiseId) {
        return merchandiseService.updateById(req, merchandiseId);
    }

}


