package com.rutik.auth.user;

public class InvalidCredentialsException extends UserException{
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
