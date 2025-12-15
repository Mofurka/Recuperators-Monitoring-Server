package ru.pss.monitoring.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;
import ru.pss.monitoring.adapters.web.ws.recuperator.interceptor.SocketHandshakeInterceptor;
import ru.pss.monitoring.adapters.web.ws.recuperator.handler.SocketMessageHandler;

import java.time.Duration;


@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final SocketMessageHandler socketMessageHandler;
    private final SocketHandshakeInterceptor socketHandshakeInterceptor;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry
                .addHandler(socketMessageHandler, "/socket/{uuid}")
                .addInterceptors(socketHandshakeInterceptor)
                .setAllowedOrigins("*");
    }

    @Bean
    public ServletServerContainerFactoryBean createWebSocketContainer() {
        ServletServerContainerFactoryBean container = new ServletServerContainerFactoryBean();
        container.setMaxSessionIdleTimeout(Duration.ofMinutes(5).toMillis());
        return container;
    }
}
