package com.webtruyen.bespring.controller.users;

import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.security.CurrentUser;
import com.webtruyen.bespring.dto.users.ChangePasswordRequest;
import com.webtruyen.bespring.dto.users.CreateUserRequest;
import com.webtruyen.bespring.dto.users.UpdateUserRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import com.webtruyen.bespring.service.users.UsersService;

import java.util.Map;

@RestController
@RequestMapping("/users")
public class UsersController {

    private final UsersService usersService;

    public UsersController(UsersService usersService) {
        this.usersService = usersService;
    }

    @PostMapping
    public ApiResponse create(@Valid @RequestBody CreateUserRequest createUserRequest) {
        return ApiResponse.ok(usersService.create(createUserRequest));
    }

    @GetMapping
    public ApiResponse findAll(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.ok(usersService.findAll(queryParams));
    }

    @GetMapping("/{id}")
    public ApiResponse findOne(@PathVariable String id) {
        return ApiResponse.ok(usersService.findOne(id));
    }

    @PatchMapping
    public ApiResponse update(@Valid @RequestBody UpdateUserRequest updateUserRequest) {
        return ApiResponse.ok(usersService.update(updateUserRequest));
    }

    @DeleteMapping("/{id}")
    public ApiResponse remove(@PathVariable String id) {
        return ApiResponse.ok(usersService.remove(id));
    }

    @GetMapping("/password/forgot-password")
    public ModelAndView forgotPassword(@RequestParam("token") String token) {
        boolean result = usersService.forgotPassword(token);
        if (result) {
            ModelAndView modelAndView = new ModelAndView("forgot-password");
            modelAndView.addObject("redirectUrl", "http://localhost:3000/login");
            return modelAndView;
        }
        return new ModelAndView("forgot-password");
    }

    @PostMapping("/change-password/{userId}")
    public ApiResponse changePassword(@PathVariable String userId,
                                      @AuthenticationPrincipal CurrentUser currentUser,
                                      @Valid @RequestBody ChangePasswordRequest request) {
        return ApiResponse.ok(usersService.changePassword(currentUser, request));
    }

    @PatchMapping("/unfollow-book/{userId}")
    public ApiResponse unfollowBook(@PathVariable String userId, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(usersService.unfollowBook(userId, body.get("bookId")));
    }

    @PatchMapping("/follow-book/{userId}")
    public ApiResponse followBook(@PathVariable String userId, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(usersService.followBook(userId, body.get("bookId")));
    }
}