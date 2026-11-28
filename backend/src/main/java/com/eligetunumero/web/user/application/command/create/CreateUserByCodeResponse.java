package com.eligetunumero.web.user.application.command.create;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateUserByCodeResponse {
    private String token;
}
