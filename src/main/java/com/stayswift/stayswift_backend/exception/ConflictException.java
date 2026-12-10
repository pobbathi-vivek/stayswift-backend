package com.stayswift.stayswift_backend.exception;

/** Thrown when the request clashes with existing data (e.g. duplicate room number) → 409 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}