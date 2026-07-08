package cn.tripcrm.common.exception;

public class ResourceNotFoundException extends ApplicationException {
  private static final long serialVersionUID = 1L;

  public ResourceNotFoundException(String resourceName, Long id) {
    super(resourceName + " with id " + id + " was not found.");
  }
}
