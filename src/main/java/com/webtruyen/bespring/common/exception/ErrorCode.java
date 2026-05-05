package com.webtruyen.bespring.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    // Hệ thống
    UNCATEGORIZED_EXCEPTION(9999, "Lỗi hệ thống không xác định", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(1001, "Dữ liệu yêu cầu không hợp lệ", HttpStatus.BAD_REQUEST),

    // Xác thực
    INVALID_CREDENTIALS(1101, "Tên đăng nhập hoặc mật khẩu không đúng", HttpStatus.UNAUTHORIZED),
    ACCOUNT_NOT_ACTIVE(1102, "Tài khoản chưa được kích hoạt", HttpStatus.FORBIDDEN),
    INVALID_REFRESH_TOKEN(1103, "Token làm mới không hợp lệ", HttpStatus.UNAUTHORIZED),
    EMAIL_REQUIRED(1104, "Email là bắt buộc", HttpStatus.BAD_REQUEST),
    TOKEN_INVALID(1105, "Token không hợp lệ", HttpStatus.BAD_REQUEST),
    INVALID_EMAIL(1106, "Email không hợp lệ", HttpStatus.BAD_REQUEST),

    // Người dùng
    EMAIL_ALREADY_EXISTS(1201, "Email đã tồn tại", HttpStatus.CONFLICT),
    USER_NOT_FOUND(1202, "Không tìm thấy người dùng", HttpStatus.NOT_FOUND),
    CODE_EXPIRED(1203, "Mã kích hoạt đã hết hạn", HttpStatus.BAD_REQUEST),
    INVALID_ACTIVATION_CODE(1204, "Mã kích hoạt không hợp lệ", HttpStatus.BAD_REQUEST),
    INCORRECT_PASSWORD(1205, "Mật khẩu không đúng", HttpStatus.BAD_REQUEST),

    // Truyện
    BOOK_NOT_FOUND(1301, "Không tìm thấy truyện", HttpStatus.NOT_FOUND),
    GROUP_ID_REQUIRED(1302, "Mã nhóm dịch là bắt buộc", HttpStatus.BAD_REQUEST),

    // Chương
    CHAPTER_NOT_FOUND(1401, "Không tìm thấy chương", HttpStatus.NOT_FOUND),
    CHAPTER_ID_REQUIRED(1402, "Mã chương là bắt buộc", HttpStatus.BAD_REQUEST),
    CHAPTER_ALREADY_BOUGHT(1403, "Bạn đã mua chương này rồi", HttpStatus.CONFLICT),
    INSUFFICIENT_BALANCE(1404, "Số dư không đủ để mua chương này", HttpStatus.BAD_REQUEST),

    // Thể loại
    CATEGORY_NOT_FOUND(1501, "Không tìm thấy thể loại", HttpStatus.NOT_FOUND),
    CATEGORY_ALREADY_EXISTS(1502, "Thể loại đã tồn tại", HttpStatus.CONFLICT),

    // Bình luận
    COMMENT_NOT_FOUND(1601, "Không tìm thấy bình luận", HttpStatus.NOT_FOUND),
    PARENT_COMMENT_NOT_FOUND(1602, "Không tìm thấy bình luận gốc", HttpStatus.NOT_FOUND),
    COMMENT_DELETE_FORBIDDEN(1603, "Bạn không có quyền xóa bình luận này", HttpStatus.FORBIDDEN),

    // Nhóm dịch
    GROUP_NAME_ALREADY_EXISTS(1701, "Tên nhóm dịch đã tồn tại", HttpStatus.CONFLICT),
    GROUP_NOT_FOUND(1702, "Không tìm thấy nhóm dịch", HttpStatus.NOT_FOUND),

    // OTP
    OTP_ALREADY_EXISTS(1801, "Mã OTP đã tồn tại", HttpStatus.CONFLICT),

    // Thanh toán
    PAYMENT_NOT_FOUND(1901, "Không tìm thấy giao dịch thanh toán", HttpStatus.NOT_FOUND),
    PAYMENT_REQUEST_FAILED(1902, "Yêu cầu thanh toán thất bại", HttpStatus.BAD_REQUEST),
    PAYMENT_CHECK_FAILED(1903, "Kiểm tra thanh toán thất bại", HttpStatus.BAD_REQUEST),
    PAYMENT_NOT_COMPLETED(1904, "Thanh toán chưa hoàn tất", HttpStatus.BAD_REQUEST),
    PAYMENT_AMOUNT_MISMATCH(1905, "Số tiền thanh toán không khớp — giao dịch bị từ chối", HttpStatus.BAD_REQUEST),

    // Lịch sử mua
    BUY_HISTORY_NOT_FOUND(2101, "Không tìm thấy lịch sử mua", HttpStatus.NOT_FOUND),

    // Tải lên
    UPLOAD_FAILED(2001, "Tải lên thất bại", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus statusCode;
}
