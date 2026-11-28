package com.eligetunumero.web.user.domain.exception;

public class InvalidToken extends RuntimeException {

    public InvalidToken(Throwable cause) {
        super("Token invalido", cause);
    }
}
