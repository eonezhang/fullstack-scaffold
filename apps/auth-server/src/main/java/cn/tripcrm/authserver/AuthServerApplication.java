package cn.tripcrm.authserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Starts the OAuth 2.1 and OpenID Connect authorization server. */
@SpringBootApplication
@EnableScheduling
public class AuthServerApplication {

  /**
   * Starts the application.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    SpringApplication.run(AuthServerApplication.class, args);
  }
}
