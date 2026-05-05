package com.webtruyen.bespring.controller.users;

import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.security.CurrentUser;
import com.webtruyen.bespring.dto.users.ChangePasswordRequest;
import com.webtruyen.bespring.dto.users.CreateUserRequest;
import com.webtruyen.bespring.dto.users.UpdateUserRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import com.webtruyen.bespring.service.users.UsersService;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UsersController {

    private final UsersService usersService;

    @org.springframework.beans.factory.annotation.Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @PostMapping
    public ApiResponse<Object> create(@Valid @RequestBody CreateUserRequest createUserRequest) {
        return ApiResponse.<Object>builder()
                .code(201)
                .message("Tạo người dùng thành công")
                .data(usersService.create(createUserRequest))
                .build();
    }

    @GetMapping
    public ApiResponse<Object> findAll(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.<Object>builder()
                .message("Lấy danh sách người dùng thành công")
                .data(usersService.findAll(queryParams))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<Object> findOne(@PathVariable String id) {
        return ApiResponse.<Object>builder()
                .message("Lấy thông tin người dùng thành công")
                .data(usersService.findOne(id))
                .build();
    }

    @PatchMapping
    public ApiResponse<Object> update(@Valid @RequestBody UpdateUserRequest updateUserRequest) {
        return ApiResponse.<Object>builder()
                .message("Cập nhật người dùng thành công")
                .data(usersService.update(updateUserRequest))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> remove(@PathVariable String id) {
        return ApiResponse.<Object>builder()
                .message("Xóa người dùng thành công")
                .data(usersService.remove(id))
                .build();
    }

    @GetMapping("/password/forgot-password")
    public ModelAndView forgotPassword(@RequestParam("token") String token) {
        boolean result = usersService.forgotPassword(token);
        if (result) {
            ModelAndView modelAndView = new ModelAndView("forgot-password");
            modelAndView.addObject("redirectUrl", frontendUrl + "/login");
            return modelAndView;
        }
        return new ModelAndView("forgot-password");
    }

    @PostMapping("/change-password/{userId}")
    public ApiResponse<Object> changePassword(@PathVariable String userId,
                                      @AuthenticationPrincipal CurrentUser currentUser,
                                      @Valid @RequestBody ChangePasswordRequest request) {
        return ApiResponse.<Object>builder()
                .message("Đổi mật khẩu thành công")
                .data(usersService.changePassword(currentUser, request))
                .build();
    }

    @PatchMapping("/unfollow-book/{userId}")
    public ApiResponse<Object> unfollowBook(@PathVariable String userId, @RequestBody Map<String, String> body) {
        return ApiResponse.<Object>builder()
                .message("Bỏ theo dõi truyện thành công")
                .data(usersService.unfollowBook(userId, body.get("bookId")))
                .build();
    }

    @PatchMapping("/follow-book/{userId}")
    public ApiResponse<Object> followBook(@PathVariable String userId, @RequestBody Map<String, String> body) {
        return ApiResponse.<Object>builder()
                .message("Theo dõi truyện thành công")
                .data(usersService.followBook(userId, body.get("bookId")))
                .build();
    }
}