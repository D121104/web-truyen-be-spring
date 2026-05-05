package com.webtruyen.bespring.controller.buyhistories;

import com.webtruyen.bespring.dto.buyhistories.CreateBuyHistoryRequest;
import com.webtruyen.bespring.dto.buyhistories.UpdateBuyHistoryRequest;
import com.webtruyen.bespring.common.response.ApiResponse;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.buyhistories.BuyHistoriesService;

@RestController
@RequestMapping("/buy.histories")
public class BuyHistoriesController {

    private final BuyHistoriesService buyHistoriesService;

    public BuyHistoriesController(BuyHistoriesService buyHistoriesService) {
        this.buyHistoriesService = buyHistoriesService;
    }

    @PostMapping
    public ApiResponse create(@RequestBody CreateBuyHistoryRequest createBuyHistoryRequest) {
        return ApiResponse.ok(buyHistoriesService.create(createBuyHistoryRequest));
    }

    @GetMapping
    public ApiResponse findAll() {
        return ApiResponse.ok(buyHistoriesService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse findOne(@PathVariable String id) {
        return ApiResponse.ok(buyHistoriesService.findOne(id));
    }

    @PatchMapping("/{id}")
    public ApiResponse update(@PathVariable String id, @RequestBody UpdateBuyHistoryRequest updateBuyHistoryRequest) {
        return ApiResponse.ok(buyHistoriesService.update(id, updateBuyHistoryRequest));
    }

    @DeleteMapping("/{id}")
    public ApiResponse remove(@PathVariable String id) {
        return ApiResponse.ok(buyHistoriesService.remove(id));
    }
}