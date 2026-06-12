package com.springboot.base.response;

import com.springboot.configurations.exceptions.ErrorCode;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(

		ErrorCode code,

		String message,

		List<String> details
) {

	public static ApiError of(ErrorCode code, String message) {
		return new ApiError(code, message, null);
	}

	public static ApiError ofValidation(String message, List<String> details) {
		return new ApiError(ErrorCode.VALIDATION_ERROR, message, details);
	}
}