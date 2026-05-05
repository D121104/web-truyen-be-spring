package com.webtruyen.bespring.controller.buyhistories;

import com.webtruyen.bespring.dto.buyhistories.CreateBuyHistoryRequest;
import com.webtruyen.bespring.dto.buyhistories.UpdateBuyHistoryRequest;
import com.webtruyen.bespring.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.buyhistories.BuyHistoriesService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/buy.histories")
public class BuyHistoriesController {

    private final BuyHistoriesService buyHistoriesService;

    @PostMapping
    public ApiResponse<Object> create(@RequestBody CreateBuyHistoryRequest createBuyHistoryRequest) {
        return ApiResponse.<Object>builder()
                .code(201)
                .message("Tạo lịch sử mua thành công")
                .data(buyHistoriesService.create(createBuyHistoryRequest))
                .build();
    }

    @GetMapping
    public ApiResponse<Object> findAll() {
        return ApiResponse.<Object>builder()
                .message("Lấy danh sách lịch sử mua thành công")
                .data(buyHistoriesService.findAll())
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<Object> findOne(@PathVariable String id) {
        return ApiResponse.<Object>builder()
                .message("Lấy thông tin lịch sử mua thành công")
                .data(buyHistoriesService.findOne(id))
                .build();
    }

    @PatchMapping("/{id}")
    public ApiResponse<Object> update(@PathVariable String id, @RequestBody UpdateBuyHistoryRequest updateBuyHistoryRequest) {
        return ApiResponse.<Object>builder()
                .message("Cập nhật lịch sử mua thành công")
                .data(buyHistoriesService.update(id, updateBuyHistoryRequest))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> remove(@PathVariable String id) {
        return ApiResponse.<Object>builder()
                .message("Xóa lịch sử mua thành công")
                .data(buyHistoriesService.remove(id))
                .build();
    }
}