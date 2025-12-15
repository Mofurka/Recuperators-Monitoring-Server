package ru.pss.monitoring.adapters.web.ws.recuperator.handler;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import ru.pss.monitoring.adapters.web.ws.recuperator.dispatcher.WsDispatcher;
import ru.pss.monitoring.adapters.web.ws.recuperator.protocol.WsEnvelope;
import ru.pss.monitoring.adapters.web.ws.recuperator.dto.WsResponse;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.SessionHolder;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.WsClientContext;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SocketMessageHandler extends TextWebSocketHandler {
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final WsDispatcher actionDispatcher;
    private final SessionHolder sessionHolder;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String clientId = (String) session.getAttributes().get("clientId");

        WsClientContext ctx = new WsClientContext(clientId);

        boolean registered = sessionHolder.register(session, ctx);
        if (!registered) {
            log.warn("WS rejected: clientId already connected [{}]", clientId);
            session.close(CloseStatus.POLICY_VIOLATION.withReason("Client already connected"));
            return;
        }

        log.info("WS connected clientId={}, sessionId={}", clientId, session.getId());
    }


    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage textMessage) throws Exception {
        sessionHolder.getBySession(session).ifPresentOrElse(
                entry -> handleMessage(session, textMessage, entry),
                () -> log.warn("Session not found in holder: {}", session.getId())
        );
    }

    private void handleMessage(WebSocketSession session, TextMessage textMessage, SessionHolder.Entry entry) {
        String message = textMessage.getPayload();
        if (message.isBlank()) {
            log.warn("Received blank message from session: {}", session.getId());
            try {
                session.sendMessage(new TextMessage("🤨")); // Send eyebrow raise emoji as a response 🤨
            } catch (IOException e) {
                log.error("Failed to send response for blank message: {}", e.getMessage());
            }
            return;
        }
        WsEnvelope env = objectMapper.readValue(message, WsEnvelope.class);
        try {

            Object result = actionDispatcher.dispatch(env, entry.context());

            WsResponse<?> resp = WsResponse.builder()
                    .uuid(env.getUuid())
                    .status(WsResponse.Status.OK)
                    .data(result)
                    .build();

            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(resp)));

        } catch (Exception e) {
            log.error("Error handling message from clientId={}: {}", entry.clientId(), e.getMessage(), e);
            sendErrorResponse(session, env.getUuid(), e.getMessage());
        }
    }

    private void sendErrorResponse(WebSocketSession session, UUID uuid, String errorMessage) {
        try {
            WsResponse<?> resp = WsResponse.builder()
                    .uuid(uuid)
                    .status(WsResponse.Status.ERROR)
                    .data(Map.of("error", errorMessage))
                    .build();

            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(resp)));
        } catch (Exception ex) {
            log.error("Failed to send error response: {}", ex.getMessage());
        }
    }

    @Override
    protected void handlePongMessage(org.springframework.web.socket.WebSocketSession session, org.springframework.web.socket.PongMessage message) throws Exception {
        sessionHolder.updatePong(session);
        log.trace("Received pong from session: {}", session.getId());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessionHolder.remove(session);
        log.info("WS disconnected sessionId={}, status={}", session.getId(), status);
    }

}

