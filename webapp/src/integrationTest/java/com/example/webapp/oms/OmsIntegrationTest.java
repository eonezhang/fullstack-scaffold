package com.example.webapp.oms;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class OmsIntegrationTest {
  private static final String ORDERS_PATH = "/api/oms/orders";
  private static final String JSON_CONTENT_TYPE = "application/json";
  private static final String ORDER_STATUS_PLACED = "\"status\" : \"PLACED\"";
  private static final String ORDER_STATUS_PAID = "\"status\" : \"PAID\"";
  private static final String TOTAL_AMOUNT = "\"totalAmount\" : 39.98";
  private static final String PAYMENT_TRANSACTION = "\"transactionId\" : \"txn-api-1\"";
  private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();
  private static final Pattern ID_PATTERN = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");

  @Container
  @SuppressWarnings("resource")
  private static final PostgreSQLContainer POSTGRES =
      new PostgreSQLContainer("postgres:16-alpine")
          .withDatabaseName("webapp")
          .withUsername("postgres")
          .withPassword("postgres");

  @LocalServerPort private int port;

  @DynamicPropertySource
  static void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
    registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
  }

  @Test
  void placesOrderAndProcessesPayment() throws Exception {
    HttpResponse<String> orderResponse = sendJson(ORDERS_PATH, "POST", placeOrderBody());
    long orderId = extractId(orderResponse.body());
    assertCreatedOrder(orderResponse);

    HttpResponse<String> paymentResponse =
        sendJson(paymentPath(orderId), "POST", paymentBody("txn-api-1"));
    assertPaidOrder(paymentResponse, PAYMENT_TRANSACTION);

    HttpResponse<String> fetchedOrderResponse = sendJson(ORDERS_PATH + "/" + orderId, "GET", null);
    assertPaidOrder(fetchedOrderResponse, PAYMENT_TRANSACTION);
  }

  @Test
  void rejectsDuplicatePaymentTransaction() throws Exception {
    HttpResponse<String> orderResponse = sendJson(ORDERS_PATH, "POST", placeOrderBody());
    long orderId = extractId(orderResponse.body());
    assertThat(orderResponse.statusCode()).isEqualTo(201);

    HttpResponse<String> firstPaymentResponse =
        sendJson(paymentPath(orderId), "POST", paymentBody("txn-api-dup"));
    assertThat(firstPaymentResponse.statusCode()).isEqualTo(200);

    HttpResponse<String> duplicatePaymentResponse =
        sendJson(paymentPath(orderId), "POST", paymentBody("txn-api-dup"));
    assertThat(duplicatePaymentResponse.statusCode()).isEqualTo(409);
    assertThat(duplicatePaymentResponse.body()).contains("already been processed");
  }

  private HttpResponse<String> sendJson(String path, String method, String body)
      throws IOException, InterruptedException {
    HttpRequest.Builder requestBuilder =
        HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + path))
            .header("Content-Type", JSON_CONTENT_TYPE);

    if (body == null) {
      requestBuilder.method(method, HttpRequest.BodyPublishers.noBody());
    } else {
      requestBuilder.method(method, HttpRequest.BodyPublishers.ofString(body));
    }

    return HTTP_CLIENT.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
  }

  private long extractId(String responseBody) {
    Matcher matcher = ID_PATTERN.matcher(responseBody);
    assertThat(matcher.find()).isTrue();
    return Long.parseLong(matcher.group(1));
  }

  private String placeOrderBody() {
    return """
    {
      "customerId": 9001,
      "currency": "USD",
      "items": [
        {
          "sku": "SKU-BAG",
          "itemName": "Travel Bag",
          "quantity": 2,
          "unitPrice": 19.99
        }
      ]
    }
    """;
  }

  private String paymentBody(String transactionId) {
    return """
    {%n\
      "amount": 39.98,%n\
      "currency": "USD",%n\
      "method": "CARD",%n\
      "transactionId": "%s"%n\
    }%n\
    """
        .formatted(transactionId);
  }

  private String paymentPath(long orderId) {
    return ORDERS_PATH + "/" + orderId + "/payments";
  }

  private void assertCreatedOrder(HttpResponse<String> response) {
    assertThat(response.statusCode()).isEqualTo(201);
    assertThat(response.body()).contains(ORDER_STATUS_PLACED, TOTAL_AMOUNT);
  }

  private void assertPaidOrder(HttpResponse<String> response, String transactionFragment) {
    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.body()).contains(ORDER_STATUS_PAID, TOTAL_AMOUNT, transactionFragment);
  }
}
