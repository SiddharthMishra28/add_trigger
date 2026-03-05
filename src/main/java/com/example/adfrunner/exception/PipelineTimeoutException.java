package com.example.adfrunner.exception;

/** Timeout while waiting for pipeline completion. */
public class PipelineTimeoutException extends RuntimeException {
  public PipelineTimeoutException(String message) {
    super(message);
  }
}
