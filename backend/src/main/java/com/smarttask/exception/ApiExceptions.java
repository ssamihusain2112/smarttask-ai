package com.smarttask.exception;

/** Small, specific exceptions mapped to HTTP codes in GlobalExceptionHandler. */
public final class ApiExceptions {
    private ApiExceptions() {}
    public static class NotFoundException extends RuntimeException { public NotFoundException(String m) { super(m); } }
    public static class ConflictException extends RuntimeException { public ConflictException(String m) { super(m); } }
    public static class BadRequestException extends RuntimeException { public BadRequestException(String m) { super(m); } }
    public static class UnauthorizedException extends RuntimeException { public UnauthorizedException(String m) { super(m); } }
    public static class AiUnavailableException extends RuntimeException { public AiUnavailableException(String m) { super(m); } }
}
