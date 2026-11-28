package com.eligetunumero.web.requests.domain.exception;

import com.eligetunumero.web.common.enums.RequestsType;

public class InvalidRequestType extends RuntimeException {

    public InvalidRequestType(RequestsType type) {
        super("No se pueden crear solicitudes de tipo " + type + " con este punto final");
    }

}
