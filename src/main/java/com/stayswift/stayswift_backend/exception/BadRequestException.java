package com.stayswift.stayswift_backend.exception;

/** Thrown when the client sends values that make no sense (e.g. latitude 500) → 400 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}