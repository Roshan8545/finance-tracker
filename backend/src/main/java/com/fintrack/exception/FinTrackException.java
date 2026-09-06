package com.fintrack.exception;

/**
 * Base unchecked exception for FinTrack domain errors.
 */
public class FinTrackException extends RuntimeException {

    public FinTrackException(String message) {
        super(message);
    }

    public FinTrackException(String message, Throwable cause) {
        super(message, cause);
    }
}
