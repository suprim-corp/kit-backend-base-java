package dev.suprim.kit.web.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import dev.suprim.kit.exception.ApiStatus;

import static java.util.Objects.isNull;

@Builder
public record BaseResponse<T>(
		@Schema(description = "Response code", example = "1")
		int code,

		@Schema(description = "Response message", example = "Success!")
		String message,

		@Schema(description = "Response data")
		T data
) {
	public BaseResponse {
		if (code == 0) {
			code = ApiStatus.SUCCESS.getCode();
		}
		if (isNull(message)) {
			message = ApiStatus.get(code)
					.map(ApiStatus::getMessage)
					.orElse(null);
		}
	}

	public BaseResponse() {
		this(ApiStatus.SUCCESS.getCode(), ApiStatus.SUCCESS.getMessage(), null);
	}

	public BaseResponse(T data) {
		this(ApiStatus.SUCCESS.getCode(), ApiStatus.SUCCESS.getMessage(), data);
	}

	public BaseResponse(ApiStatus code) {
		this(code.getCode(), code.getMessage(), null);
	}

	public BaseResponse(ApiStatus code, String message) {
		this(code.getCode(), message, null);
	}

	public BaseResponse(ApiStatus code, T data) {
		this(code.getCode(), code.getMessage(), data);
	}

	public BaseResponse(ApiStatus code, String message, T data) {
		this(code.getCode(), message, data);
	}

	public static <T> BaseResponse<T> success() {
		return new BaseResponse<>(ApiStatus.SUCCESS.getCode(), ApiStatus.SUCCESS.getMessage(), null);
	}

	public static <T> BaseResponse<T> success(T data) {
		return new BaseResponse<>(ApiStatus.SUCCESS.getCode(), ApiStatus.SUCCESS.getMessage(), data);
	}
}