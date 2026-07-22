package cn.tripcrm.common.spring.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import cn.tripcrm.common.exception.BadRequestException;
import cn.tripcrm.common.exception.ConflictException;
import cn.tripcrm.common.exception.ResourceNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommonRestExceptionHandlerTest {
  private static final String INTERNAL_SERVER_ERROR_MESSAGE = "Internal server error.";

  private final CommonRestExceptionHandler handler = new CommonRestExceptionHandler();

  @Mock private MethodArgumentNotValidException validationException;

  @Mock private BindingResult bindingResult;

  @Test
  void mapsConflictToHttpConflict() {
    assertThat(handler.handleConflict(new ConflictException("duplicate")).getStatusCode())
        .isEqualTo(HttpStatus.CONFLICT);
  }

  @Test
  void mapsNotFoundToHttpNotFound() {
    assertThat(
            handler.handleNotFound(new ResourceNotFoundException("User", 7L)).getBody().message())
        .isEqualTo("User with id 7 was not found.");
  }

  @Test
  void mapsBadRequestToHttpBadRequest() {
    assertThat(handler.handleBadRequest(new BadRequestException("invalid")).getStatusCode())
        .isEqualTo(HttpStatus.BAD_REQUEST);
  }

  @Test
  void mapsValidationErrorsToFirstFieldMessage() {
    when(validationException.getBindingResult()).thenReturn(bindingResult);
    when(bindingResult.getFieldErrors())
        .thenReturn(java.util.List.of(new FieldError("user", "email", "must not be blank")));

    ErrorResponse response = handler.handleValidation(validationException).getBody();

    assertThat(response.message()).isEqualTo("email must not be blank");
  }

  @Test
  void mapsRuntimeExceptionToHttpInternalServerError() {
    ResponseEntity<ErrorResponse> response =
        handler.handleRuntimeException(new IllegalStateException("boom"));

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody().message()).isEqualTo(INTERNAL_SERVER_ERROR_MESSAGE);
  }

  @Test
  void mapsExceptionToHttpInternalServerError() {
    ResponseEntity<ErrorResponse> response = handler.handleException(new Exception("boom"));

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody().message()).isEqualTo(INTERNAL_SERVER_ERROR_MESSAGE);
  }
}
