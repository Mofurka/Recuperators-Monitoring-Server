package ru.pss.monitoring.adapters.web.ws.recuperator.interceptor;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class SocketHandshakeInterceptor implements HandshakeInterceptor {

    @Override
    public boolean beforeHandshake(@NonNull ServerHttpRequest request,@NonNull ServerHttpResponse response,@NonNull WebSocketHandler wsHandler,@NonNull Map<String, Object> attributes) {
        var path = request.getURI().getPath();
        var clientId = path.substring(path.lastIndexOf('/') + 1);
        if (clientId.isBlank()) {
            return false;
        }
        attributes.put("clientId", clientId);
        return true;
    }

    @Override
    public void afterHandshake(@NonNull ServerHttpRequest request, @NonNull ServerHttpResponse response,@NonNull WebSocketHandler wsHandler, @Nullable Exception exception) {
        // Just a placeholder
    }
}
