package br.com.odevpedro.foundation.core;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private final int statusCode;
    private final String error;
    private final String message;
    private final T data;

    private ApiResponse(int statusCode, String error, String message, T data) {
        this.statusCode = statusCode;
        this.error = error;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(200, null, null, data);
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(200, null, message, data);
    }

    public static <T> ApiResponse<T> created(T data) {
        return new ApiResponse<>(201, null, null, data);
    }

    public static <T> ApiResponse<T> error(int statusCode, String error, String message) {
        return new ApiResponse<>(statusCode, error, message, null);
    }

    public int getStatusCode() { return statusCode; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public T getData() { return data; }
}
