package com.eligetunumero.web.common.exception.exceptions;

public class UnsupportedFileFormat extends RuntimeException {

    public UnsupportedFileFormat(String contentType) {
        super("No se permite el formato de archivo: " + contentType);
    }
}
