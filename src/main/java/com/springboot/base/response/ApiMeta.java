package com.springboot.base.response;

import java.time.Instant;

/**
 * Request metadata — always present in every response.
 *
 * JSON shape:
 * {
 *   "timestamp": "2026-05-09T10:30:00Z",
 *   "traceId":   "a3f1c2d4-...",
 *   "path":      "/api/v1/users"
 * }
 */
public record ApiMeta(
		Instant timestamp,
		String traceId,
		String path
) {

	public static ApiMeta of(String traceId, String path) {
		return new ApiMeta(Instant.now(), traceId, path);
	}
}