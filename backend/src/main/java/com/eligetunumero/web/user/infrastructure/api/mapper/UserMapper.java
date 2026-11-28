package com.eligetunumero.web.user.infrastructure.api.mapper;

import com.eligetunumero.web.user.application.command.update.ActualizarPerfilRequest;
import com.eligetunumero.web.user.application.command.update.ActualizarPerfilResponse;
import com.eligetunumero.web.user.application.query.getUserByToken.GetUserByTokenResponse;
import com.eligetunumero.web.user.domain.entity.User;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.api.dto.ActualizarPerfilDto;
import com.eligetunumero.web.user.infrastructure.api.dto.UsuarioResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        imports = UserService.class
)
public interface UserMapper {

    ActualizarPerfilRequest mapperToActualizarRequest(String token, ActualizarPerfilDto actualizarDto);

    default UsuarioResponseDto mapperToUsuarioResponseDtoByGetByToken(GetUserByTokenResponse response) {
        return toUsuarioResponseDto(response.getUser());
    }

    default UsuarioResponseDto mapperToUsuarioResponseDtoByActualizarUser(ActualizarPerfilResponse response) {
        return toUsuarioResponseDto(response.getUser());
    }

    @Mapping(target = "perfilCompleto", expression = "java(UserService.isPerfilCompleto(user))")
    UsuarioResponseDto toUsuarioResponseDto(User user);


}
