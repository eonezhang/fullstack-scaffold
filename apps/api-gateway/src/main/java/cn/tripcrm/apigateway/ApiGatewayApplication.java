package cn.tripcrm.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts the reactive API Gateway application. */
@SpringBootApplication
public class ApiGatewayApplication {

  /**
   * Starts the API Gateway.
   *
   * @param args application arguments
   */
  public static void main(String[] args) {
    SpringApplication.run(ApiGatewayApplication.class, args);
  }
}
