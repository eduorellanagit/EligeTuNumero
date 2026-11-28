package com.eligetunumero.web.raffle.domain.port;

import org.springframework.web.multipart.MultipartFile;

public interface AlmacenamientoR2 {

    String guardar(MultipartFile archivo);
    boolean esUrlPropia (String url);

}
