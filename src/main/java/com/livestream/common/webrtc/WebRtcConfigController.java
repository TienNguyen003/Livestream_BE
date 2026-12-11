package com.livestream.common.webrtc;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${api.prefix}webrtc")
public class WebRtcConfigController {

    @Value("${webrtc.turn.urls:}")
    private String turnUrls;

    @Value("${webrtc.turn.username:}")
    private String turnUsername;

    @Value("${webrtc.turn.credential:}")
    private String turnCredential;

    @GetMapping("/ice-config")
    public Map<String, Object> iceConfig() {
        List<Map<String, Object>> iceServers = new ArrayList<>();

        Map<String, Object> stunGoogle = new HashMap<>();
        stunGoogle.put("urls", List.of("stun:stun.l.google.com:19302"));
        iceServers.add(stunGoogle);

        Map<String, Object> stunTwilio = new HashMap<>();
        stunTwilio.put("urls", List.of("stun:global.stun.twilio.com:3478?transport=udp"));
        iceServers.add(stunTwilio);

        if (turnUrls != null && !turnUrls.isBlank()) {
            Map<String, Object> turn = new HashMap<>();
            List<String> urls = java.util.Arrays.stream(turnUrls.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .toList();
            turn.put("urls", urls);
            if (turnUsername != null && !turnUsername.isBlank()) {
                turn.put("username", turnUsername);
            }
            if (turnCredential != null && !turnCredential.isBlank()) {
                turn.put("credential", turnCredential);
            }
            iceServers.add(turn);
        }

        return Map.of("iceServers", iceServers);
    }
}
