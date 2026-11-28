package com.eligetunumero.web.user.application.query.getUserByToken;

import com.eligetunumero.web.user.domain.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class GetUserByTokenResponse {
    private User user;
}
