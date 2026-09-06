package com.fintrack.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class InvalidTokenException extends FinTrackException {

    public InvalidTokenException(String message) {
        super(message);
    }
}
