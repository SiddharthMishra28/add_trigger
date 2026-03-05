package com.example.adfrunner.exception;

/** Errors while reading/writing ADLS resources. */
public class AdlsException extends RuntimeException {
  public AdlsException(String message, Throwable cause) {
    super(message, cause);
  }
}
