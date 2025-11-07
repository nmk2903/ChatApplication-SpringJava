package com.ChatApp.ChatApplicationProject.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    LOI_LA(555, "Lỗi lạ chưa phân loại", HttpStatus.INTERNAL_SERVER_ERROR),
    LOI_CODE(1000,"Chưa có Enum cho lỗi này" , HttpStatus.BAD_REQUEST),
    USER_DA_TON_TAI(1001, "User đã tồn tại", HttpStatus.BAD_REQUEST),
    USERNAME_KHONG_HOP_LE(1002, "Username không hợp lệ", HttpStatus.BAD_REQUEST),
    PASSWORD_KHONG_HOP_LE(1003, "Password không hợp lệ", HttpStatus.BAD_REQUEST),
    USER_KHONG_TON_TAI(1004, "User không tồn tại", HttpStatus.NOT_FOUND),
    USER_KHONG_XAC_THUC(1005, "User không xác thực được", HttpStatus.UNAUTHORIZED),
    USER_KHONG_CO_QUYEN(1006, "User không có quyen", HttpStatus.FORBIDDEN),
    GROUP_KHONG_TON_TAI(1007, "Group không tồn tại", HttpStatus.NOT_FOUND),
    SAI_TRUONG_DU_LIEU(1008, "Kiểm tra trường dữ liệu đúng chính xác với từng từ trong RequestModel", HttpStatus.BAD_REQUEST),
    KHONG_PHAI_GROUP_CHAT(1009, "Đây không phải là tin nhắn nhóm", HttpStatus.BAD_REQUEST),
    CHAT_KHONG_TON_TAI(1010,"Chat không tồn tại", HttpStatus.NOT_FOUND),
    POST_KHONG_TON_TAI(1011, "POST không tồn tại", HttpStatus.NOT_FOUND),
    ROLE_KHONG_TON_TAI(1012, "ROLE không tồn tại", HttpStatus.NOT_FOUND),
    ;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.statusCode = httpStatus;
    }

    private int code;
    private String message;
    private HttpStatusCode statusCode;
}
