package ru.pss.monitoring.adapters.web.ws.recuperator.ping;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.PingMessage;
import org.springframework.web.socket.WebSocketSession;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.SessionHolder;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class WebSocketKeepAlive {

    private static final Duration PONG_TIMEOUT = Duration.ofSeconds(60);
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private final SessionHolder sessionHolder;

    @Scheduled(fixedDelayString = "PT15S")
    public void sendPing() {
        Instant now = Instant.now();

        sessionHolder.getAllEntries().forEach(entry -> {
            WebSocketSession session = entry.session();

            if (!session.isOpen()) {
                sessionHolder.remove(session);
                return;
            }

            Instant lastPong = sessionHolder.getLastPong(session);
            Duration sincePong = Duration.between(lastPong, now);

            if (sincePong.compareTo(PONG_TIMEOUT) > 0) {
                log.warn("Pong timeout for clientId={}, closing session", entry.clientId());
                closeSession(session);
                return;
            }

            try {
                session.sendMessage(new PingMessage());
            } catch (IOException e) {
                log.error("Failed to send ping to clientId={}: {}", entry.clientId(), e.getMessage());
                sessionHolder.remove(session);
            }
        });
    }


    private void closeSession(WebSocketSession session) {
        try {
            session.close(CloseStatus.PROTOCOL_ERROR.withReason("Pong timeout"));
        } catch (IOException e) {
            log.error("Failed to close session {}: {}", session.getId(), e.getMessage());
        } finally {
            sessionHolder.remove(session);
        }
    }
}

