package com.resumeservice.resume.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when the generated resume content fails validation.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ResumeValidationException extends RuntimeException {

    public ResumeValidationException(String message) {
        super(message);
    }
}
