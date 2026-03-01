package com.example.eventservice.exception;

public class ParticipationException extends RuntimeException {

    public ParticipationException(String message) {
        super(message);
    }

    public ParticipationException(String message, Throwable cause) {
        super(message, cause);
    }
}
