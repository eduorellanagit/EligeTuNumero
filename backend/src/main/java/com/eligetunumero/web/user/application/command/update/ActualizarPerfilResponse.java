package com.eligetunumero.web.user.application.command.update;

import com.eligetunumero.web.user.domain.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class ActualizarPerfilResponse {
    private User user;
}
