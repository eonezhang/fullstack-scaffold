package cn.tripcrm.common.spring.web;

/**
 * Standard REST error response body.
 *
 * @param message user-facing error message
 */
public record ErrorResponse(String message) {}
