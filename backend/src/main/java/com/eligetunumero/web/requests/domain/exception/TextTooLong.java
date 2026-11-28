package com.eligetunumero.web.requests.domain.exception;

public class TextTooLong extends RuntimeException {

    public TextTooLong(int lonngitud) {
        super("La descripcion supera el limite de " + lonngitud + " permitidos");
    }

}
