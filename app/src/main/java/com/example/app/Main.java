package com.example.app;

/** Minimal application entry point for the Gradle Java scaffold. */
public final class Main {
  private static final String READY_MESSAGE = "Java Gradle Scaffold is ready.";

  private Main() {
    throw new UnsupportedOperationException("Utility class must not be instantiated.");
  }

  public static void main(String[] args) {
    System.out.println(readyMessage());
  }

  static String readyMessage() {
    return READY_MESSAGE;
  }
}
