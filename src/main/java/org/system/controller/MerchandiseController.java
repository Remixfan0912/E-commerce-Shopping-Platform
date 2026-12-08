package org.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.system.dto.Request.CreateMerchandiseRequest;
import org.system.dto.Request.MerchandiseUpdateInfoRequest;
import org.system.dto.Response;
import org.system.dto.ResponseDTO.MerchandiseResponse;
import org.system.service.MerchandiseService;

import java.util.List;

@RestController
@RequestMapping("/products")
public class MerchandiseController {

    private final MerchandiseService merchandiseService;

    @Autowired
    public MerchandiseController(MerchandiseService merchandiseService) {
        this.merchandiseService = merchandiseService;
    }

    @GetMapping("")
    public Response<List<MerchandiseResponse>> listAll(@RequestParam(required = false) String category) {
        return merchandiseService.listAll(category);
    }

    @GetMapping("/{merchandiseId}")
    public Response<MerchandiseResponse> findById(@PathVariable String merchandiseId) {
        return merchandiseService.findById(merchandiseId);
    }

    @PostMapping("")
    public Response<MerchandiseResponse> create(@RequestBody CreateMerchandiseRequest request) {
        return merchandiseService.createMerchandise(request);
    }

    @PatchMapping("/{merchandiseId}")
    public Response<MerchandiseResponse> updateById(@RequestBody MerchandiseUpdateInfoRequest req, @PathVariable String merchandiseId) {
        return merchandiseService.updateById(req, merchandiseId);
    }

    @DeleteMapping("/{merchandiseId}")
    public Response<MerchandiseResponse> deleteById(@PathVariable String merchandiseId) {
        return merchandiseService.deleteById(merchandiseId);
    }
}


