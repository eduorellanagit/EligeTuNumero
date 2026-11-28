package com.eligetunumero.web.common.exception.exceptions;

public class FileTooLarge extends RuntimeException {

    public FileTooLarge(long maxBytes) {
        super("El archivo no puede exceder los bytes: " + maxBytes);
    }
}
