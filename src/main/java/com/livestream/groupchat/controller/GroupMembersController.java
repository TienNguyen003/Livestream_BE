package com.livestream.groupchat.controller;

import com.livestream.common.response.ApiResponse;
import com.livestream.groupchat.dto.request.GroupChatMemberRequest;
import com.livestream.groupchat.dto.response.GroupChatMemberResponse;
import com.livestream.groupchat.service.GroupMembersService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}member-group")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GroupMembersController {
    GroupMembersService memberService;

    @PostMapping
    ApiResponse<GroupChatMemberResponse> create(@RequestBody @Valid GroupChatMemberRequest request) {
        return ApiResponse.<GroupChatMemberResponse>builder()
                .result(memberService.create(request))
                .build();
    }

    @GetMapping("/get")
    ApiResponse<List<GroupChatMemberResponse>> getAll() {
        return ApiResponse.<List<GroupChatMemberResponse>>builder()
                .result(memberService.getAll())
                .build();
    }

    @GetMapping("/by")
    ApiResponse<GroupChatMemberResponse> getBy(@RequestParam(name = "id", required = false) int id) {
        return ApiResponse.<GroupChatMemberResponse>builder()
                .result(memberService.get(id))
                .build();
    }

    @PutMapping()
    ApiResponse<GroupChatMemberResponse> update(@RequestBody @Valid GroupChatMemberRequest request, @RequestParam int id) {
        return ApiResponse.<GroupChatMemberResponse>builder()
                .result(memberService.update(request, id))
                .build();
    }

    @DeleteMapping
    ApiResponse<String> delete(@RequestParam(name = "id", required = false) int id) {
        memberService.delete(id);
        return ApiResponse.<String>builder()
                .result("Member has been deleted")
                .build();
    }
}
