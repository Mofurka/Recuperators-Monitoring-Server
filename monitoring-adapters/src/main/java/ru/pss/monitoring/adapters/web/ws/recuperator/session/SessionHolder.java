package ru.pss.monitoring.adapters.web.ws.recuperator.session;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionHolder {

    private static final String ATTR_CLIENT_ID = "clientId";
    private static final String ATTR_LAST_PONG = "lastPong";

    private final Map<String, Entry> sessions = new ConcurrentHashMap<>();
    private final Map<String, String> clientIdBySessionId = new ConcurrentHashMap<>();

    public record Entry(
            String clientId,
            WebSocketSession session,
            WsClientContext context
    ) {}

    public boolean register(WebSocketSession session, WsClientContext context) {
        String clientId = extractClientId(session);
        if (clientId == null || clientId.isBlank()) {
            throw new IllegalStateException("clientId is missing in WS session attributes");
        }

        session.getAttributes().put(ATTR_LAST_PONG, Instant.now());

        Entry entry = new Entry(clientId, session, context);
        Entry existing = sessions.putIfAbsent(clientId, entry);

        if (existing == null) {
            clientIdBySessionId.put(session.getId(), clientId);
            return true;
        }
        return false;
    }

    public void updatePong(WebSocketSession session) {
        session.getAttributes().put(ATTR_LAST_PONG, Instant.now());
    }

    public Instant getLastPong(WebSocketSession session) {
        Object lastPong = session.getAttributes().get(ATTR_LAST_PONG);
        return lastPong instanceof Instant ? (Instant) lastPong : Instant.now();
    }

    public Optional<Entry> getByClientId(String clientId) {
        return Optional.ofNullable(sessions.get(clientId));
    }

    public Optional<Entry> getBySession(WebSocketSession session) {
        String clientId = clientIdBySessionId.get(session.getId());
        if (clientId == null) return Optional.empty();

        Entry entry = sessions.get(clientId);
        if (entry == null) return Optional.empty();

        return entry.session().getId().equals(session.getId())
                ? Optional.of(entry)
                : Optional.empty();
    }

    public Collection<Entry> getAllEntries() {
        return sessions.values();
    }

    public void remove(WebSocketSession session) {
        String sessionId = session.getId();
        String clientId = clientIdBySessionId.remove(sessionId);
        if (clientId == null) return;

        Entry entry = sessions.get(clientId);
        if (entry != null && entry.session().getId().equals(sessionId)) {
            sessions.remove(clientId);
        }
    }

    public boolean sendToClient(String clientId, String json) {
        Entry entry = sessions.get(clientId);
        if (entry == null) return false;

        WebSocketSession s = entry.session();
        if (!s.isOpen()) {
            remove(s);
            return false;
        }

        try {
            s.sendMessage(new TextMessage(json));
            return true;
        } catch (IOException e) {
            remove(s);
            return false;
        }
    }

    private String extractClientId(WebSocketSession session) {
        Object v = session.getAttributes().get(ATTR_CLIENT_ID);
        return v == null ? null : v.toString();
    }
}
