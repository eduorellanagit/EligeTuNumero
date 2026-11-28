package com.eligetunumero.web.user.domain.exception;

import com.eligetunumero.web.common.enums.UserStatus;

public class UserAlreadyDeactivated extends RuntimeException {

    public UserAlreadyDeactivated(Long id, UserStatus status) {
        super("El usuario con id " + id + " ya está desactivado (estado: " + status + ")");
    }

}
