package com.eligetunumero.web.user.infrastructure.api;

import com.eligetunumero.web.user.infrastructure.api.dto.ActualizarPerfilDto;
import com.eligetunumero.web.user.infrastructure.api.dto.DataUserDto;
import com.eligetunumero.web.user.infrastructure.api.dto.UsuarioResponseDto;
import org.springframework.http.ResponseEntity;


public interface UserApi {

    ResponseEntity<Void> login ();
    ResponseEntity<Void> callback (String code, String state, String stateGuardado);

    ResponseEntity<UsuarioResponseDto> getUserByToken (String token);
    ResponseEntity<UsuarioResponseDto> userUpdated (String authorization, ActualizarPerfilDto body);

    ResponseEntity<DataUserDto> getDataUser (String token);
    ResponseEntity<Void> desactivar (String authorization);

}
