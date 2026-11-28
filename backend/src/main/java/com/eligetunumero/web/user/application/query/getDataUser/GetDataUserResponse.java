package com.eligetunumero.web.user.application.query.getDataUser;

import com.eligetunumero.web.user.infrastructure.api.dto.DataUserDto;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetDataUserResponse {
    private DataUserDto dataUser;
}
