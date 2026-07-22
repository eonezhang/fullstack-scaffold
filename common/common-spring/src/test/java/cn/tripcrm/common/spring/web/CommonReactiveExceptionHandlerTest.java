package cn.tripcrm.common.spring.web;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

import cn.tripcrm.common.exception.BadRequestException;
import cn.tripcrm.common.exception.ResourceNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;

class CommonReactiveExceptionHandlerTest {
  private static final String INTERNAL_SERVER_ERROR_BODY =
      "{\"message\":\"Internal server error.\"}";

  private final CommonReactiveExceptionHandler handler = new CommonReactiveExceptionHandler();

  @Test
  void mapsNotFoundToHttpNotFound() {
    MockServerWebExchange exchange = exchange();

    handler.handle(exchange, new ResourceNotFoundException("User", 7L)).block();

    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    assertThat(exchange.getResponse().getBodyAsString().block())
        .isEqualTo("{\"message\":\"User with id 7 was not found.\"}");
  }

  @Test
  void mapsBadRequestToHttpBadRequest() {
    MockServerWebExchange exchange = exchange();

    handler.handle(exchange, new BadRequestException("invalid")).block();

    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(exchange.getResponse().getBodyAsString().block())
        .isEqualTo("{\"message\":\"invalid\"}");
  }

  @Test
  void mapsRuntimeExceptionToHttpInternalServerError() {
    MockServerWebExchange exchange = exchange();

    handler.handle(exchange, new IllegalStateException("boom")).block();

    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(exchange.getResponse().getBodyAsString().block())
        .isEqualTo(INTERNAL_SERVER_ERROR_BODY);
  }

  @Test
  void mapsExceptionToHttpInternalServerError() {
    MockServerWebExchange exchange = exchange();

    handler.handle(exchange, new Exception("boom")).block();

    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(exchange.getResponse().getBodyAsString().block())
        .isEqualTo(INTERNAL_SERVER_ERROR_BODY);
  }

  private MockServerWebExchange exchange() {
    return MockServerWebExchange.from(MockServerHttpRequest.get("/test").build());
  }
}
