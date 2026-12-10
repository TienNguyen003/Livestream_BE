package com.livestream.usersession.mapper;

import com.livestream.usersession.dto.request.UserSessionRequest;
import com.livestream.usersession.dto.response.UserSessionResponse;
import com.livestream.usersession.entity.UserSession;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserSessionMapper {
    UserSession toUserSession(UserSessionRequest request);

    UserSessionResponse toUserSessionResponse(UserSession userSession);

    void updateUserSession(@MappingTarget UserSession userSession, UserSessionRequest request);
}
