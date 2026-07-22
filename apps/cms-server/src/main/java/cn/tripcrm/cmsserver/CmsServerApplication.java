package cn.tripcrm.cmsserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Starts the issuer-validated CMS resource server. */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class CmsServerApplication {

  /**
   * Starts the CMS server.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    SpringApplication.run(CmsServerApplication.class, args);
  }
}
