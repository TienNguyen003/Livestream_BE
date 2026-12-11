package com.livestream.usersession.mapper;

import com.livestream.usersession.dto.request.UserSessionRequest;
import com.livestream.usersession.dto.response.UserSessionResponse;
import com.livestream.usersession.entity.UserSession;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserSessionMapper {
    UserSession toUserSession(UserSessionRequest request);

    UserSessionResponse toUserSessionResponse(UserSession userSession);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUserSession(@MappingTarget UserSession userSession, UserSessionRequest request);
}
