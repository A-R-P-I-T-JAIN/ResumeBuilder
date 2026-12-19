package com.resumeservice.resume.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when communication with the Profile Service fails.
 */
@ResponseStatus(HttpStatus.BAD_GATEWAY)
public class ProfileServiceException extends RuntimeException {

    public ProfileServiceException(String message) {
        super(message);
    }

    public ProfileServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
