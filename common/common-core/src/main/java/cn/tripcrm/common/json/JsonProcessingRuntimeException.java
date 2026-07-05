package cn.tripcrm.common.json;

public class JsonProcessingRuntimeException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  public JsonProcessingRuntimeException(String message, Throwable cause) {
    super(message, cause);
  }
}
