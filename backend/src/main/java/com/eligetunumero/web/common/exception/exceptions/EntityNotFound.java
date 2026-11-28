package com.eligetunumero.web.common.exception.exceptions;

public class EntityNotFound extends RuntimeException {

    public EntityNotFound(String entity, Object id) {
        super("La entidad: " + entity + " con este id: " + id + " no encontrada");
    }
}
