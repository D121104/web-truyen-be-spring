package com.webtruyen.bespring.common.response;

public record ApiResponse(int code, String message, Object data) {
    public static ApiResponse ok(Object data) {
        return new ApiResponse(200, "success", data);
    }

    public static ApiResponse ok(String message, Object data) {
        return new ApiResponse(200, message, data);
    }

    public static ApiResponse error(int code, String message) {
        return new ApiResponse(code, message, null);
    }
}
