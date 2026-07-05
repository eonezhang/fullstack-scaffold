package cn.tripcrm.common.exception;

public class ConflictException extends ApplicationException {
  private static final long serialVersionUID = 1L;

  public ConflictException(String message) {
    super(message);
  }
}
