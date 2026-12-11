package com.livestream.common.config;

import com.livestream.common.security.CustomJwtDecoder;
import com.livestream.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WebSocketAuthChannelInterceptor implements ChannelInterceptor {

    private final CustomJwtDecoder customJwtDecoder;
    private final UserRepository userRepository;
    private final JwtAuthenticationConverter jwtAuthenticationConverter;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = firstNativeHeader(accessor, "Authorization");
            if (authHeader == null) {
                authHeader = firstNativeHeader(accessor, "authorization");
            }
            if (authHeader != null && !authHeader.isBlank()) {
                String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;
                try {
                    Jwt jwt = customJwtDecoder.decode(token);
                    Authentication authentication = jwtAuthenticationConverter.convert(jwt);
                    if (authentication == null) {
                        authentication = new UsernamePasswordAuthenticationToken(jwt.getSubject(), null);
                    }
                    accessor.setUser(authentication);
                } catch (JwtException ex) {
                    throw new IllegalArgumentException("Invalid WebSocket token");
                }
            }
            // No token: allow connection for backward compatibility (chat clients).
            return message;
        }

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            String destination = accessor.getDestination();
            if (destination != null && destination.startsWith("/topic/signal/")) {
                String targetUserId = destination.substring("/topic/signal/".length());
                Authentication authentication = (Authentication) accessor.getUser();
                if (authentication == null || authentication.getName() == null) {
                    throw new IllegalArgumentException("Unauthenticated signal subscription");
                }
                boolean allowed = userRepository.findByUsername(authentication.getName())
                        .map(user -> String.valueOf(user.getId()).equals(targetUserId))
                        .orElse(false);
                if (!allowed) {
                    throw new IllegalArgumentException("Forbidden signal subscription");
                }
            }
        }

        if (StompCommand.SEND.equals(accessor.getCommand())) {
            String destination = accessor.getDestination();
            if (destination != null && (destination.startsWith("/app/signal/") || destination.startsWith("/send/signal/"))) {
                Authentication authentication = (Authentication) accessor.getUser();
                if (authentication == null || authentication.getName() == null) {
                    throw new IllegalArgumentException("Unauthenticated signal send");
                }
            }
        }

        return message;
    }

    private String firstNativeHeader(StompHeaderAccessor accessor, String name) {
        String value = accessor.getFirstNativeHeader(name);
        return value != null ? value.trim() : null;
    }
}
