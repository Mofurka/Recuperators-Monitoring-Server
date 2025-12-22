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

/**
 * Хранилище активных WebSocket-сессий клиентов.
 * <p>
 * Управляет жизненным циклом WebSocket-соединений и обеспечивает
 * быстрый доступ к сессиям по различным ключам:
 * <ul>
 *   <li>По идентификатору клиента (clientId)</li>
 *   <li>По объекту WebSocketSession</li>
 *   <li>По идентификатору сессии (sessionId)</li>
 * </ul>
 * <p>
 * Основные функции:
 * <ul>
 *   <li>Регистрация новых WebSocket-соединений</li>
 *   <li>Отслеживание активности клиентов (last pong time)</li>
 *   <li>Отправка сообщений клиентам</li>
 *   <li>Управление отключениями клиентов</li>
 * </ul>
 * <p>
 * Потокобезопасен - использует {@link ConcurrentHashMap} для хранения данных.
 *
 * @see Entry
 * @see WsClientContext
 */
@Component
public class SessionHolder {

    /**
     * Имя атрибута сессии для хранения clientId.
     */
    private static final String ATTR_CLIENT_ID = "clientId";

    /**
     * Имя атрибута сессии для хранения времени последнего Pong-сообщения.
     */
    private static final String ATTR_LAST_PONG = "lastPong";

    /**
     * Основное хранилище сессий: clientId → Entry.
     * Обеспечивает быстрый доступ к сессиям по идентификатору клиента.
     */
    private final Map<String, Entry> sessions = new ConcurrentHashMap<>();

    /**
     * Обратный индекс: sessionId → clientId.
     * Используется для быстрого поиска clientId по объекту WebSocketSession.
     */
    private final Map<String, String> clientIdBySessionId = new ConcurrentHashMap<>();

    /**
     * Запись о клиентской сессии.
     * <p>
     * Содержит всю информацию, необходимую для работы с подключённым клиентом:
     * идентификатор, WebSocket-сессию и контекст клиента.
     *
     * @param clientId уникальный идентификатор клиента
     * @param session WebSocket-сессия клиента
     * @param context контекст клиента с дополнительными данными
     */
    public record Entry(
            String clientId,
            WebSocketSession session,
            WsClientContext context
    ) {}

    /**
     * Регистрирует новую WebSocket-сессию в хранилище.
     * <p>
     * Извлекает clientId из атрибутов сессии и создаёт новую запись {@link Entry}.
     * Если клиент с таким ID уже подключён, регистрация отклоняется.
     * <p>
     * При успешной регистрации:
     * <ul>
     *   <li>Инициализируется время последнего Pong (lastPong)</li>
     *   <li>Создаётся запись в обоих индексах (по clientId и sessionId)</li>
     * </ul>
     *
     * @param session WebSocket-сессия для регистрации
     * @param context контекст клиента
     * @return {@code true} если регистрация успешна, {@code false} если клиент уже подключён
     * @throws IllegalStateException если clientId отсутствует в атрибутах сессии
     */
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

    /**
     * Обновляет время последнего Pong-сообщения для сессии.
     * <p>
     * Используется для отслеживания активности клиента.
     * Вызывается при получении Pong-сообщения от клиента.
     *
     * @param session WebSocket-сессия, от которой получен Pong
     */
    public void updatePong(WebSocketSession session) {
        session.getAttributes().put(ATTR_LAST_PONG, Instant.now());
    }

    /**
     * Возвращает время последнего Pong-сообщения для сессии.
     * <p>
     * Используется для определения, активен ли клиент и не истёк ли
     * таймаут неактивности соединения.
     *
     * @param session WebSocket-сессия
     * @return время последнего Pong, или текущее время если информация отсутствует
     */
    public Instant getLastPong(WebSocketSession session) {
        Object lastPong = session.getAttributes().get(ATTR_LAST_PONG);
        return lastPong instanceof Instant ? (Instant) lastPong : Instant.now();
    }

    /**
     * Получает запись о сессии клиента по его идентификатору.
     *
     * @param clientId идентификатор клиента
     * @return {@link Optional} с записью клиента, или пустой Optional если клиент не найден
     */
    public Optional<Entry> getByClientId(String clientId) {
        return Optional.ofNullable(sessions.get(clientId));
    }

    /**
     * Получает запись о сессии по объекту WebSocketSession.
     * <p>
     * Использует обратный индекс для поиска clientId по sessionId,
     * затем проверяет соответствие сессии.
     *
     * @param session WebSocket-сессия
     * @return {@link Optional} с записью клиента, или пустой Optional если сессия не найдена
     */
    public Optional<Entry> getBySession(WebSocketSession session) {
        String clientId = clientIdBySessionId.get(session.getId());
        if (clientId == null) return Optional.empty();

        Entry entry = sessions.get(clientId);
        if (entry == null) return Optional.empty();

        return entry.session().getId().equals(session.getId())
                ? Optional.of(entry)
                : Optional.empty();
    }

    /**
     * Возвращает все активные записи о сессиях клиентов.
     * <p>
     * Используется для мониторинга, отправки broadcast-сообщений
     * или проверки таймаутов неактивности.
     *
     * @return коллекция всех активных записей
     */
    public Collection<Entry> getAllEntries() {
        return sessions.values();
    }

    /**
     * Удаляет сессию из хранилища.
     * <p>
     * Выполняет очистку обоих индексов (по clientId и sessionId).
     * Вызывается при закрытии WebSocket-соединения или при ошибке отправки сообщения.
     *
     * @param session WebSocket-сессия для удаления
     */
    public void remove(WebSocketSession session) {
        String sessionId = session.getId();
        String clientId = clientIdBySessionId.remove(sessionId);
        if (clientId == null) return;

        Entry entry = sessions.get(clientId);
        if (entry != null && entry.session().getId().equals(sessionId)) {
            sessions.remove(clientId);
        }
    }

    /**
     * Отправляет JSON-сообщение клиенту по его идентификатору.
     * <p>
     * Проверяет, что:
     * <ul>
     *   <li>Клиент зарегистрирован в хранилище</li>
     *   <li>WebSocket-соединение открыто</li>
     *   <li>Сообщение успешно отправлено</li>
     * </ul>
     * <p>
     * Если соединение закрыто или произошла ошибка отправки,
     * сессия автоматически удаляется из хранилища.
     *
     * @param clientId идентификатор клиента-получателя
     * @param json JSON-строка для отправки
     * @return {@code true} если сообщение успешно отправлено, {@code false} в противном случае
     */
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

    /**
     * Извлекает идентификатор клиента из атрибутов WebSocket-сессии.
     *
     * @param session WebSocket-сессия
     * @return clientId или {@code null} если атрибут не установлен
     */
    private String extractClientId(WebSocketSession session) {
        Object v = session.getAttributes().get(ATTR_CLIENT_ID);
        return v == null ? null : v.toString();
    }
}
