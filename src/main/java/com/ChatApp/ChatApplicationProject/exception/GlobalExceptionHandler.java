package com.ChatApp.ChatApplicationProject.exception;

import com.ChatApp.ChatApplicationProject.dto.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(value = Exception.class)
    ResponseEntity<ApiResponse> handlingRuntimeException(RuntimeException e) {
        ApiResponse response = new ApiResponse();

        response.setCode(ErrorCode.LOI_LA.getCode());
        response.setMessage(ErrorCode.LOI_LA.getMessage());

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(value = AppException.class)
    ResponseEntity<ApiResponse> handlingAppException(AppException e) {
        ErrorCode error = e.getErrorCode();

        ApiResponse response = new ApiResponse();

        response.setCode(error.getCode());
        response.setMessage(error.getMessage());

        return ResponseEntity
                .status(error.getStatusCode())
                .body(response);
    }

    @ExceptionHandler(value = AccessDeniedException.class)
    ResponseEntity<ApiResponse> handlingAccessDeniedException(AccessDeniedException e) {
        ErrorCode error = ErrorCode.USER_KHONG_CO_QUYEN;

        return ResponseEntity.status(error.getStatusCode())
                .body(ApiResponse.builder()
                        .code(error.getCode())
                        .message(error.getMessage())
                        .build());
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse> handlingValidation(MethodArgumentNotValidException e){
        String key = e.getFieldError().getDefaultMessage();

        ErrorCode error = ErrorCode.LOI_CODE;

        try{
            error = ErrorCode.valueOf(key);
        }catch (IllegalArgumentException iae){

        }

        ApiResponse response = new ApiResponse();

        response.setCode(error.getCode());
        response.setMessage(error.getMessage());

        return ResponseEntity.badRequest().body(response);
    }
}
