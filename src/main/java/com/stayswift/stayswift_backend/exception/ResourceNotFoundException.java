package com.stayswift.stayswift_backend.exception;

/** Thrown when something the client asked for doesn't exist → 404 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " not found with id " + id);
    }
}