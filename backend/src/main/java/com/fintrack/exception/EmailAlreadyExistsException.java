package com.fintrack.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class EmailAlreadyExistsException extends FinTrackException {

    public EmailAlreadyExistsException(String email) {
        super(String.format("Email '%s' is already registered in FinTrack", email));
    }
}
