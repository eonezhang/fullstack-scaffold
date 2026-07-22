package cn.tripcrm.common.spring.web;

import java.nio.charset.StandardCharsets;

import org.springframework.boot.webflux.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

import cn.tripcrm.common.exception.BadRequestException;
import cn.tripcrm.common.exception.ConflictException;
import cn.tripcrm.common.exception.ResourceNotFoundException;
import cn.tripcrm.common.json.JsonUtils;

@Order(-2)
public class CommonReactiveExceptionHandler implements ErrorWebExceptionHandler {
  private static final String INTERNAL_SERVER_ERROR_MESSAGE = "Internal server error.";
  private static final String REQUEST_VALIDATION_FAILED_MESSAGE = "Request validation failed.";

  /**
   * Maps WebFlux request failures to standard REST error responses.
   *
   * @param exchange server exchange
   * @param exception request exception
   * @return response completion signal
   */
  @Override
  public Mono<Void> handle(ServerWebExchange exchange, Throwable exception) {
    if (exchange.getResponse().isCommitted()) {
      return Mono.error(exception);
    }

    exchange.getResponse().setStatusCode(resolveStatus(exception));
    exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

    byte[] responseBody =
        JsonUtils.toJson(new ErrorResponse(resolveMessage(exception)))
            .getBytes(StandardCharsets.UTF_8);
    DataBuffer dataBuffer = exchange.getResponse().bufferFactory().wrap(responseBody);
    return exchange.getResponse().writeWith(Mono.just(dataBuffer));
  }

  private HttpStatusCode resolveStatus(Throwable exception) {
    return switch (exception) {
      case ResourceNotFoundException ignored -> HttpStatus.NOT_FOUND;
      case ConflictException ignored -> HttpStatus.CONFLICT;
      case BadRequestException ignored -> HttpStatus.BAD_REQUEST;
      case WebExchangeBindException ignored -> HttpStatus.BAD_REQUEST;
      case ResponseStatusException statusException -> statusException.getStatusCode();
      default -> HttpStatus.INTERNAL_SERVER_ERROR;
    };
  }

  private String resolveMessage(Throwable exception) {
    return switch (exception) {
      case ResourceNotFoundException notFoundException -> notFoundException.getMessage();
      case ConflictException conflictException -> conflictException.getMessage();
      case BadRequestException badRequestException -> badRequestException.getMessage();
      case WebExchangeBindException bindException -> resolveValidationMessage(bindException);
      case ResponseStatusException statusException -> resolveStatusMessage(statusException);
      default -> INTERNAL_SERVER_ERROR_MESSAGE;
    };
  }

  private String resolveValidationMessage(WebExchangeBindException exception) {
    return exception.getFieldErrors().stream()
        .findFirst()
        .map(error -> error.getField() + " " + error.getDefaultMessage())
        .orElse(REQUEST_VALIDATION_FAILED_MESSAGE);
  }

  private String resolveStatusMessage(ResponseStatusException exception) {
    if (exception.getStatusCode().is5xxServerError()) {
      return INTERNAL_SERVER_ERROR_MESSAGE;
    }
    String reason = exception.getReason();
    if (reason == null || reason.isBlank()) {
      return exception.getStatusCode().toString();
    }
    return reason;
  }
}
