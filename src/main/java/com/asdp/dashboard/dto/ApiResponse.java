package com.asdp.dashboard.dto;

/**
 * Standard response envelope for every endpoint in this service. The ASDP
 * architecture standard mandates the AIF- header contract and /v1/ versioning
 * but does not mandate a body envelope, so this shape is our own decision -
 * documented here and in the PRD so it stays consistent across every route.
 */
public record ApiResponse<T>(String status, T data, ApiError error) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>("success", data, null);
    }

    public static <T> ApiResponse<T> error(ApiError error) {
        return new ApiResponse<>("error", null, error);
    }
}
