package com.eligetunumero.web.raffle.domain.exception;

public class InvalidPrizeImage extends RuntimeException {

    public InvalidPrizeImage(String url) {
        super("La URL de la imagen del premio no es válida: " + url);
    }
}
