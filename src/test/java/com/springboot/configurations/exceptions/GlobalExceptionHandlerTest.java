package com.springboot.configurations.exceptions;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

public class GlobalExceptionHandlerTest {

    @Test
    public void testMapErrorCodeToHttpStatus() throws Exception {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        Method method = GlobalExceptionHandler.class.getDeclaredMethod("mapErrorCodeToHttpStatus", ErrorCode.class);
        method.setAccessible(true);

        // 404 mappings
        assertEquals(HttpStatus.NOT_FOUND, method.invoke(handler, ErrorCode.RESOURCE_NOT_FOUND));
        assertEquals(HttpStatus.NOT_FOUND, method.invoke(handler, ErrorCode.API_ENDPOINT_NOT_FOUND));

        // 400 mappings
        assertEquals(HttpStatus.BAD_REQUEST, method.invoke(handler, ErrorCode.VALIDATION_ERROR));
        assertEquals(HttpStatus.BAD_REQUEST, method.invoke(handler, ErrorCode.BAD_REQUEST));

        // 401 mappings
        assertEquals(HttpStatus.UNAUTHORIZED, method.invoke(handler, ErrorCode.AUTH_INVALID_CREDENTIALS));
        assertEquals(HttpStatus.UNAUTHORIZED, method.invoke(handler, ErrorCode.AUTH_TOKEN_EXPIRED));
        assertEquals(HttpStatus.UNAUTHORIZED, method.invoke(handler, ErrorCode.AUTH_TOKEN_INVALID));

        // 403 mappings
        assertEquals(HttpStatus.FORBIDDEN, method.invoke(handler, ErrorCode.AUTH_ACCESS_DENIED));
        assertEquals(HttpStatus.FORBIDDEN, method.invoke(handler, ErrorCode.AUTH_FORBIDDEN));

        // 500 mappings
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, method.invoke(handler, ErrorCode.INTERNAL_SERVER_ERROR));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, method.invoke(handler, ErrorCode.DATABASE_ERROR));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, method.invoke(handler, ErrorCode.CACHE_ERROR));

        // 409 mappings
        assertEquals(HttpStatus.CONFLICT, method.invoke(handler, ErrorCode.USER_USERNAME_TAKEN));
        assertEquals(HttpStatus.CONFLICT, method.invoke(handler, ErrorCode.USER_EMAIL_TAKEN));
    }
}
