package com.stayswift.stayswift_backend.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/** The single JSON format used for every error in StaySwift */
@JsonInclude(JsonInclude.Include.NON_NULL)   // hide fieldErrors when there are none
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
}