package com.sg.oamcp.demo.api.dto;

/**
 * Result of a tool invocation surfaced to the UI. {@code status} is one of {@code success} or
 * {@code error}. On error, {@code errorCode} mirrors the {@code McpError.code} from the chain so
 * the UI can pick a badge.
 */
public record InvokeResultDto(
        String status,
        String body,
        String errorCode,
        String errorMessage,
        Integer httpStatus,
        long durationMs) {

    public static InvokeResultDto success(String body, long durationMs) {
        return new InvokeResultDto("success", body, null, null, null, durationMs);
    }

    public static InvokeResultDto error(
            String code, String message, Integer httpStatus, String body, long durationMs) {
        return new InvokeResultDto("error", body, code, message, httpStatus, durationMs);
    }
}
