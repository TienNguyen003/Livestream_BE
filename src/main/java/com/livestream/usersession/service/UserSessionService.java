package com.livestream.usersession.service;

import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.usersession.dto.request.UserSessionRequest;
import com.livestream.usersession.dto.response.UserSessionResponse;
import com.livestream.usersession.entity.UserSession;
import com.livestream.usersession.mapper.UserSessionMapper;
import com.livestream.usersession.repository.UserSessionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserSessionService {
    UserSessionRepository userSessionRepository;
    UserSessionMapper userSessionMapper;

    public UserSessionResponse createUser(UserSessionRequest request) {
        UserSession userSession = userSessionRepository.findByUserId(request.getUserId());

        if (userSession == null) {
            userSession = userSessionMapper.toUserSession(request);
            return userSessionMapper.toUserSessionResponse(userSessionRepository.save(userSession));
        }

        userSessionMapper.updateUserSession(userSession, request);
        return userSessionMapper.toUserSessionResponse(userSessionRepository.save(userSession));
    }

    public List<UserSessionResponse> getAll() {
        return userSessionRepository.findAll().stream().map(userSessionMapper::toUserSessionResponse).toList();
    }

    public UserSessionResponse getUser(int id) {
        return userSessionMapper.toUserSessionResponse(userSessionRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_SESSION_NOT_FOUND)));
    }

    public UserSessionResponse updateUser(int id, UserSessionRequest request) {
        UserSession userSession = userSessionRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_SESSION_NOT_FOUND));

        userSessionMapper.updateUserSession(userSession, request);

        return userSessionMapper.toUserSessionResponse(userSessionRepository.save(userSession));
    }

    public void deleteUser(int id) {
        userSessionRepository.deleteById(id);
    }
}
