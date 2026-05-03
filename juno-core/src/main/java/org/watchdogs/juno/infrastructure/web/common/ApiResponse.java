package org.watchdogs.juno.infrastructure.web.common;

import lombok.Getter;
import lombok.Setter;

/**
 * Generic HTTP response wrapper for all Juno API controller endpoints.
 * <p>
 *  This class provides a consistent response envelope across the entire API so that clients always receive the same
 *  top-level structure regardless of the endpoint or data type returned
 * </p>
 */
@Getter
public class ApiResponse<T> {
	private final int status;
	private final String message;
	private final T data;
	private final Object metadata;

	public ApiResponse(int status, String message, T data, Object metadata) {
		this.status = status;
		this.message = message;
		this.data = data;
		this.metadata = metadata;
	}

	public static <T> ApiResponse<T> success(int status, String message, T data) {
		return new ApiResponse<>(status, message, data, null);
	}

	public static <T> ApiResponse<T> error(int status, String message) {
		return new ApiResponse<>(status, message, null, null);
	}
}

