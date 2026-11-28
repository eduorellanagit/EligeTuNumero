package com.eligetunumero.web.user.domain.exception;

import com.eligetunumero.web.common.enums.UserStatus;

public class UserNotActive extends RuntimeException {

    public UserNotActive(Long id, UserStatus estado) {
        super("El usuario con id " + id + " está baneado (estado: " + estado + ")");
    }
}
