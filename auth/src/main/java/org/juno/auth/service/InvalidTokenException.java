package org.juno.auth.service;

public class InvalidTokenException extends RuntimeException {

  public InvalidTokenException() {
    super("Invalid or expired token");
  }
}
