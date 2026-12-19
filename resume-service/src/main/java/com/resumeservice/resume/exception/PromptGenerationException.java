package com.resumeservice.resume.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when prompt formulation fails.
 */
@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class PromptGenerationException extends RuntimeException {

    public PromptGenerationException(String message) {
        super(message);
    }
}
