package com.livestream.chataction.controller;

import com.livestream.chataction.service.ChatActionService; import com.livestream.common.response.ApiResponse; import lombok.RequiredArgsConstructor; import org.springframework.web.bind.annotation.*; import java.util.Map;

@RestController @RequestMapping("${api.prefix}chat") @RequiredArgsConstructor
public class ChatActionController {
    private final ChatActionService service;

    @PostMapping("/block") ApiResponse<String> block(@RequestBody Map<String,Object> body){ service.block(((Number)body.get("chatId")).longValue(), ((Number)body.getOrDefault("chatType",0)).intValue()); return ApiResponse.<String>builder().result("ok").build(); }
    @DeleteMapping("/block/{chatId}") ApiResponse<String> unblock(@PathVariable long chatId, @RequestParam(defaultValue="0") int chatType){ service.unblock(chatId,chatType); return ApiResponse.<String>builder().result("ok").build(); }
    @PostMapping("/archive") ApiResponse<String> archive(@RequestBody Map<String,Object> body){ service.archive(((Number)body.get("chatId")).longValue(), ((Number)body.getOrDefault("chatType",0)).intValue()); return ApiResponse.<String>builder().result("ok").build(); }
    @DeleteMapping("/archive/{chatId}") ApiResponse<String> unarchive(@PathVariable long chatId, @RequestParam(defaultValue="0") int chatType){ service.unarchive(chatId,chatType); return ApiResponse.<String>builder().result("ok").build(); }
    @PostMapping("/report") ApiResponse<String> report(@RequestBody Map<String,Object> body){ service.report(body); return ApiResponse.<String>builder().result("ok").build(); }
}
