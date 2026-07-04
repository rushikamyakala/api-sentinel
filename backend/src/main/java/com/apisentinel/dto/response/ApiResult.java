package com.apisentinel.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResult<T> {
    private boolean success;
    private String message;
    private T data;
    private Object errors;
    @Builder.Default
    private Instant timestamp = Instant.now();

    public static <T> ApiResult<T> success(T data) {
        return ApiResult.<T>builder().success(true).data(data).build();
    }

    public static <T> ApiResult<T> success(String message, T data) {
        return ApiResult.<T>builder().success(true).message(message).data(data).build();
    }

    public static <T> ApiResult<T> error(String message) {
        return ApiResult.<T>builder().success(false).message(message).build();
    }

    public static <T> ApiResult<T> error(String message, Object errors) {
        return ApiResult.<T>builder().success(false).message(message).errors(errors).build();
    }
}
