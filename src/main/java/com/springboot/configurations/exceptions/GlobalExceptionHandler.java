
package com.springboot.configurations.exceptions;

import com.springboot.base.response.ApiError;
import com.springboot.base.response.ApiResponse;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.stream.Collectors;
import java.util.logging.Logger;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;

/**
 * Global exception handler — single place where all exceptions are
 * caught, logged, and converted to ApiResponse error envelopes.
 *
 * Order of handlers: most specific → least specific.
 * Unhandled exceptions fall through to the catch-all at the bottom.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = Logger.getLogger(GlobalExceptionHandler.class.getName());

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiResponse<Void>> handleUnreadableBody(
			HttpMessageNotReadableException ex, HttpServletRequest request) {

		log.warning("[VALIDATION] Malformed request body: " + ex.getMessage() + " | path=" + request.getRequestURI());

		return ApiResponse.error(
				HttpStatus.BAD_REQUEST,
				"Malformed request body. Please check the provided information and try again!",
				ApiError.of(ErrorCode.BAD_REQUEST, "Malformed JSON request body"),
				request
		);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Void>> handleValidationException(
			MethodArgumentNotValidException ex, HttpServletRequest request) {

		List<String> details = ex.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage())
				.collect(Collectors.toList());

		log.warning("[VALIDATION] Bean validation failed: " + details + " | path=" + request.getRequestURI());

		return ApiResponse.error(
				HttpStatus.BAD_REQUEST,
				"Validation failed for the request. Please check the provided information and try again!",
				ApiError.ofValidation("Validation failed", details),
				request
		);
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ApiResponse<Void>> handleMissingParam(
			MissingServletRequestParameterException ex, HttpServletRequest request) {

		String detail = "Required parameter '" + ex.getParameterName() + "' is missing";
		log.warning("[VALIDATION] Missing parameter: " + detail + " | path=" + request.getRequestURI());

		return ApiResponse.error(
				HttpStatus.BAD_REQUEST,
				"Missing required information in the request. Please add the missing details!",
				ApiError.ofValidation("Missing parameter", List.of(detail)),
				request
		);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(
			MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

		String detail = "Parameter '" + ex.getName() + "' must be of type "
				+ (ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown");

		log.warning("[VALIDATION] Type mismatch: " + detail + " | path=" + request.getRequestURI());

		return ApiResponse.error(
				HttpStatus.BAD_REQUEST,
				"Type mismatch: the data you provided does not match the expected format. Please check and try again!",
				ApiError.ofValidation("Type mismatch", List.of(detail)),
				request
		);
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleNoRoute(
			NoResourceFoundException ex, HttpServletRequest request) {

		log.info("[NOT_FOUND] Invalid API endpoint: " + request.getMethod()
				+ " " + request.getRequestURI());

		return ApiResponse.error(
				HttpStatus.NOT_FOUND,
				"The requested endpoint does not exist or has been changed.",
				ApiError.of(ErrorCode.API_ENDPOINT_NOT_FOUND,
						"No endpoint: " + request.getMethod() + " " + request.getRequestURI()),
				request
		);
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ApiResponse<Void>> handleMethodNotAllowed(
			HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {

		log.warning("[METHOD_NOT_ALLOWED] Method " + ex.getMethod()
				+ " not supported | path=" + request.getRequestURI());

		return ApiResponse.error(
				HttpStatus.METHOD_NOT_ALLOWED,
				"HTTP method not allowed for this request.",
				ApiError.of(ErrorCode.VALIDATION_ERROR,
						"Method '" + ex.getMethod() + "' is not supported for this endpoint"),
				request
		);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolation(
			DataIntegrityViolationException ex, HttpServletRequest request) {

		log.severe("[DATABASE_CONFLICT] Integrity violation: " + ex.getMessage() + " | path=" + request.getRequestURI());

		return ApiResponse.error(
				HttpStatus.CONFLICT,
				"The information you provided already exists in the system. Please check again!",
				ApiError.of(ErrorCode.USER_USERNAME_TAKEN, "Data integrity violation"),
				request
		);
	}

	@ExceptionHandler({ ExpiredJwtException.class, JwtException.class })
	public ResponseEntity<ApiResponse<Void>> handleJwtExceptions(
			JwtException ex, HttpServletRequest request) {

		log.warning("[AUTH] JWT validation failed: " + ex.getMessage() + " | path=" + request.getRequestURI());

		ErrorCode code = ex instanceof ExpiredJwtException ? ErrorCode.AUTH_TOKEN_EXPIRED : ErrorCode.AUTH_TOKEN_INVALID;
		String userMessage = ex instanceof ExpiredJwtException
				? "Your session has expired. Please log in again."
				: "The authentication request is invalid. Please log in again.";

		return ApiResponse.error(
				HttpStatus.UNAUTHORIZED,
				userMessage,
				ApiError.of(code, ex.getMessage()),
				request
		);
	}

	
	@ExceptionHandler(AppException.class)
	public ResponseEntity<ApiResponse<Void>> handleAppException(
			AppException ex, HttpServletRequest request) {

		// Map error codes to appropriate HTTP status codes
		HttpStatus status = mapErrorCodeToHttpStatus(ex.getErrorCode());
		
		log.warning("[APP_EXCEPTION] " + ex.getErrorCode() + ": " + ex.getMessage() 
				+ " | path=" + request.getRequestURI());

		return ApiResponse.error(
				status,
				ex.getMessage(),
				ApiError.of(ex.getErrorCode(), ex.getMessage()),
				request
		);
	}

	/**
	 * Map domain error codes to HTTP status codes.
	 * 
	 * This is the single source of truth for error code to HTTP status mapping.
	 * Ensures consistent HTTP responses across all endpoints.
	 */
	private HttpStatus mapErrorCodeToHttpStatus(ErrorCode code) {
        switch (code) {
            case RESOURCE_NOT_FOUND:
            case API_ENDPOINT_NOT_FOUND:
                return HttpStatus.NOT_FOUND;
            case VALIDATION_ERROR:
            case BAD_REQUEST:
                return HttpStatus.BAD_REQUEST;
            case AUTH_INVALID_CREDENTIALS:
            case AUTH_TOKEN_EXPIRED:
            case AUTH_TOKEN_INVALID:
                return HttpStatus.UNAUTHORIZED;
            case AUTH_ACCESS_DENIED:
            case AUTH_FORBIDDEN:
                return HttpStatus.FORBIDDEN;
            case INTERNAL_SERVER_ERROR:
            case DATABASE_ERROR:
            case CACHE_ERROR:
                return HttpStatus.INTERNAL_SERVER_ERROR;
            case USER_USERNAME_TAKEN:
            case USER_EMAIL_TAKEN:
                return HttpStatus.CONFLICT;
            default:
                return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Void>> handleUnexpected(
			Exception ex, HttpServletRequest request) {

		log.severe("[INTERNAL_ERROR] Unhandled exception at "
				+ request.getMethod() + " " + request.getRequestURI()
				+ " | " + ex.getClass().getName() + ": " + ex.getMessage());
		ex.printStackTrace();

		return ApiResponse.error(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"The system is currently busy. Please try again in a few minutes!",
				ApiError.of(
						ErrorCode.INTERNAL_SERVER_ERROR,
						"Internal server error. Please try again later."
				),
				request
		);
	}

	@ExceptionHandler(RedisConnectionFailureException.class)
	public ResponseEntity<ApiResponse<Void>> handleRedisFailure(
			RedisConnectionFailureException ex, HttpServletRequest request) {

		log.severe("[CACHE_ERROR] Redis connection failed | path=" + request.getRequestURI() 
				+ " | error=" + ex.getMessage());

		return ApiResponse.error(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"The leaderboard system is currently unavailable. You can still play the game normally!",
				ApiError.of(ErrorCode.CACHE_ERROR, "Redis is unavailable"),
				request
		);
	}
    
}