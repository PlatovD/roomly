package io.github.platovd.roomly.web.http;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record BaseDto<T>(
        boolean success,
        T data,
        ApiError error
) {
    public static <T> BaseDto<T> ok(T data) {
        return new BaseDto<>(true, data, null);
    }

    public static <T> BaseDto<T> error(ApiError error) {
        return new BaseDto<>(false, null, error);
    }
}
