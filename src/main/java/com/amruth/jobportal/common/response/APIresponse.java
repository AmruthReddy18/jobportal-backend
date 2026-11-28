package com.amruth.jobportal.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record APIresponse<T>(
        boolean success,
        String message,
        T data,
        Instant timestamp
) {

    public static <T> APIresponse<T> success(T data) {
        return new APIresponse<>(true, "Success", data, Instant.now());
    }

    public static <T> APIresponse<T> success(String message, T data) {
        return new APIresponse<>(true, message, data, Instant.now());
    }
}