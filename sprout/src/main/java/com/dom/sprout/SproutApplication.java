package com.dom.sprout;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point for the Sprout Spring Boot application. */
@SpringBootApplication
public class SproutApplication {

  /**
   * Starts the Sprout application.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    SpringApplication.run(SproutApplication.class, args);
  }
}
