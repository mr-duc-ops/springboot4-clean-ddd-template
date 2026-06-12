package com.springboot.base.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

/**
 * Universal response envelope — every endpoint returns this.
 *
 * Success shape:
 * {
 *   "success": true,
 *   "message": "User created successfully",
 *   "data":    { ... },
 *   "error":   null,
 *   "meta":    { "timestamp": "...", "traceId": "...", "path": "/api/v1/users" }
 * }
 *
 * Error shape:
 * {
 *   "success": false,
 *   "message": "Validation failed",
 *   "data":    null,
 *   "error":   { "code": "VALIDATION_ERROR", "message": "...", "details": [...] },
 *   "meta":    { "timestamp": "...", "traceId": "...", "path": "/api/v1/users" }
 * }
 *
 * @param <T> payload type (use Void for responses with no body)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(

		boolean success,
		String message,
		T data,
		ApiError error,
		ApiMeta meta
) {

	public static <T> ResponseEntity<ApiResponse<T>> ok(
			String message, T data, HttpServletRequest request) {
		return build(HttpStatus.OK, message, data, null, request);
	}

	public static <T> ResponseEntity<ApiResponse<T>> created(
			String message, T data, HttpServletRequest request) {
		return build(HttpStatus.CREATED, message, data, null, request);
	}

	public static ResponseEntity<ApiResponse<Void>> noContent(
			String message, HttpServletRequest request) {
		return build(HttpStatus.OK, message, null, null, request);
	}

	public static <T> ResponseEntity<ApiResponse<T>> error(
			HttpStatus status, String message, ApiError apiError, HttpServletRequest request) {
		return build(status, message, null, apiError, request);
	}

	private static <T> ResponseEntity<ApiResponse<T>> build(
			HttpStatus status, String message, T data, ApiError error, HttpServletRequest request) {

		String traceId = UUID.randomUUID().toString();
		String path = request.getRequestURI();

		ApiResponse<T> response = new ApiResponse<>(
				error == null,
				message,
				data,
				error,
				ApiMeta.of(traceId, path)
		);

		return ResponseEntity.status(status).body(response);
	}
}