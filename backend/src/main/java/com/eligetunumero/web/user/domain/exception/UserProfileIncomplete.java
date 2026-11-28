package com.eligetunumero.web.user.domain.exception;

public class UserProfileIncomplete extends RuntimeException {

    public UserProfileIncomplete(Long id) {
        super("El usuario con id " + id + " tiene un perfil incompleto");
    }
}
