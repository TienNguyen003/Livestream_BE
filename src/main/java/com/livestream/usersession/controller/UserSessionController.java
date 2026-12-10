package com.livestream.usersession.controller;

import com.livestream.common.response.ApiResponse;
import com.livestream.usersession.dto.request.UserSessionRequest;
import com.livestream.usersession.dto.response.UserSessionResponse;
import com.livestream.usersession.service.UserSessionService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}user-session")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserSessionController {
    UserSessionService sessionService;

    @PostMapping
    ApiResponse<UserSessionResponse> create(@RequestBody @Valid UserSessionRequest request) {
        return ApiResponse.<UserSessionResponse>builder()
                .result(sessionService.createUser(request))
                .build();
    }

    @GetMapping
    ApiResponse<List<UserSessionResponse>> getAll() {
        return ApiResponse.<List<UserSessionResponse>>builder()
                .result(sessionService.getAll())
                .build();
    }

    @GetMapping("/by")
    ApiResponse<UserSessionResponse> getById(@RequestParam("id") int id) {
        return ApiResponse.<UserSessionResponse>builder()
                .result(sessionService.getUser(id))
                .build();
    }

    @PutMapping
    ApiResponse<UserSessionResponse> update(@RequestParam int id, @RequestBody @Valid UserSessionRequest request) {
        return ApiResponse.<UserSessionResponse>builder()
                .result(sessionService.updateUser(id, request))
                .build();
    }

    @DeleteMapping
    ApiResponse<String> delete(@RequestParam int id) {
        sessionService.deleteUser(id);
        return ApiResponse.<String>builder()
                .result("This user session has been deleted")
                .build();
    }
}
