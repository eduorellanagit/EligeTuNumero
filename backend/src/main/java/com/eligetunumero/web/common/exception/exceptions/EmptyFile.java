package com.eligetunumero.web.common.exception.exceptions;

public class EmptyFile extends RuntimeException {

    public EmptyFile() {
        super("El archivo está vacío");
    }
}
