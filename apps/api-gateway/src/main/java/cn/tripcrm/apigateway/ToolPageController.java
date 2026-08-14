package cn.tripcrm.apigateway;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes the tool page entrypoint to the static HTML asset. */
@Controller
public class ToolPageController {

  private static final URI TOOL_PAGE_URI = URI.create("/tool.html");

  /**
   * Redirects the browser to the static API tool page.
   *
   * @return redirect response to the tool page asset
   */
  @GetMapping("/tool")
  public ResponseEntity<Void> toolPage() {
    return ResponseEntity.status(HttpStatus.FOUND).location(TOOL_PAGE_URI).build();
  }
}
