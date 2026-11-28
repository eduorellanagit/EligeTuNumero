package com.eligetunumero.web.user.infrastructure.database.mapper;

import com.eligetunumero.web.user.domain.entity.User;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserEntityMapper {

    @Mapping(target = "rifas", ignore = true)
    UserEntity mapToUserEntity(User user);

    @Mapping(target = "rifas", ignore = true)
    User mapToUser(UserEntity userEntity);
}
