package com.resumeservice.resume.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when the LLM service experiences errors or times out.
 */
@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class LlmGenerationException extends RuntimeException {

    public LlmGenerationException(String message) {
        super(message);
    }

    public LlmGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
