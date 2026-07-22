package cn.tripcrm.common.spring.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import cn.tripcrm.common.exception.BadRequestException;
import cn.tripcrm.common.exception.ConflictException;
import cn.tripcrm.common.exception.ResourceNotFoundException;

@RestControllerAdvice
public class CommonRestExceptionHandler {
  private static final String INTERNAL_SERVER_ERROR_MESSAGE = "Internal server error.";

  /**
   * Maps missing resources to HTTP 404 responses.
   *
   * @param exception missing resource exception
   * @return HTTP response body and status
   */
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(new ErrorResponse(exception.getMessage()));
  }

  /**
   * Maps resource conflicts to HTTP 409 responses.
   *
   * @param exception conflict exception
   * @return HTTP response body and status
   */
  @ExceptionHandler(ConflictException.class)
  public ResponseEntity<ErrorResponse> handleConflict(ConflictException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(new ErrorResponse(exception.getMessage()));
  }

  /**
   * Maps bad requests to HTTP 400 responses.
   *
   * @param exception bad request exception
   * @return HTTP response body and status
   */
  @ExceptionHandler(BadRequestException.class)
  public ResponseEntity<ErrorResponse> handleBadRequest(BadRequestException exception) {
    return ResponseEntity.badRequest().body(new ErrorResponse(exception.getMessage()));
  }

  /**
   * Maps validation failures to HTTP 400 responses.
   *
   * @param exception validation exception
   * @return HTTP response body and status
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
    String message =
        exception.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(error -> error.getField() + " " + error.getDefaultMessage())
            .orElse("Request validation failed.");

    return ResponseEntity.badRequest().body(new ErrorResponse(message));
  }

  /**
   * Maps unexpected runtime failures to HTTP 500 responses.
   *
   * @param exception runtime exception
   * @return HTTP response body and status
   */
  @ExceptionHandler(RuntimeException.class)
  public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException exception) {
    return internalServerError();
  }

  /**
   * Maps unexpected checked failures to HTTP 500 responses.
   *
   * @param exception exception
   * @return HTTP response body and status
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleException(Exception exception) {
    return internalServerError();
  }

  private ResponseEntity<ErrorResponse> internalServerError() {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(new ErrorResponse(INTERNAL_SERVER_ERROR_MESSAGE));
  }
}
