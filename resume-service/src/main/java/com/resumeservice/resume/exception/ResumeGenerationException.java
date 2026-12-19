package com.resumeservice.resume.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when resume generation fails or encounters errors.
 */
@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class ResumeGenerationException extends RuntimeException {

    public ResumeGenerationException(String message) {
        super(message);
    }

    public ResumeGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
