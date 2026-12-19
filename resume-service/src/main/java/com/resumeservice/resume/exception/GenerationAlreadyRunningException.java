package com.resumeservice.resume.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a user requests generation on a resume that is already in GENERATING state.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class GenerationAlreadyRunningException extends RuntimeException {

    public GenerationAlreadyRunningException(String message) {
        super(message);
    }
}
