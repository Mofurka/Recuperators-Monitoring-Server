package ru.pss.monitoring.adapters.web.ws.recuperator.handler;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.PongMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import ru.pss.monitoring.adapters.web.ws.recuperator.dispatcher.WsDispatcher;
import ru.pss.monitoring.adapters.web.ws.recuperator.dto.WsResponse;
import ru.pss.monitoring.adapters.web.ws.recuperator.protocol.WsEnvelope;
import ru.pss.monitoring.adapters.web.ws.recuperator.sender.WsRequestSender;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.SessionHolder;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.WsClientContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

/**
 * Обработчик WebSocket-сообщений для работы с клиентами рекуператоров.
 * <p>
 * Основные функции:
 * <ul>
 *   <li>Управление жизненным циклом WebSocket-соединений</li>
 *   <li>Различение типов входящих сообщений: запросы от клиента vs ответы на запросы сервера</li>
 *   <li>Перенаправление запросов клиентов в {@link WsDispatcher}</li>
 *   <li>Перенаправление ответов клиентов в {@link WsRequestSender}</li>
 *   <li>Обработка Pong-сообщений для keep-alive механизма</li>
 * </ul>
 * <p>
 * <strong>Протокол обмена:</strong>
 * <ul>
 *   <li>Запрос от клиента: содержит поле "action" ({@link WsEnvelope})</li>
 *   <li>Ответ на запрос сервера: содержит поле "status" ({@link WsResponse})</li>
 * </ul>
 *
 * @see WsDispatcher
 * @see WsRequestSender
 * @see SessionHolder
 */
@Component
@RequiredArgsConstructor
public class SocketMessageHandler extends TextWebSocketHandler {
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final WsDispatcher actionDispatcher;
    private final SessionHolder sessionHolder;
    private final WsRequestSender requestSender;

    /**
     * Вызывается после успешной установки WebSocket-соединения.
     * <p>
     * Регистрирует новое соединение клиента в {@link SessionHolder}.
     * Если клиент с таким ID уже подключён, соединение отклоняется.
     *
     * @param session WebSocket-сессия нового клиента
     * @throws Exception если не удалось зарегистрировать или закрыть соединение
     */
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


    /**
     * Обрабатывает входящие текстовые сообщения от клиентов.
     * <p>
     * Находит соответствующую сессию в {@link SessionHolder} и делегирует
     * обработку сообщения методу {@link #handleMessage}.
     *
     * @param session WebSocket-сессия, отправившая сообщение
     * @param textMessage текстовое сообщение от клиента
     * @throws Exception если произошла ошибка обработки
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage textMessage) throws Exception {
        sessionHolder.getBySession(session).ifPresentOrElse(
                entry -> handleMessage(session, textMessage, entry),
                () -> log.warn("Session not found in holder: {}", session.getId())
        );
    }

    /**
     * Обрабатывает сообщение от конкретного клиента.
     * <p>
     * Определяет тип входящего сообщения по наличию ключевых полей в JSON:
     * <ul>
     *   <li>Поле "status" → ответ на запрос сервера ({@link WsResponse}) → {@link WsRequestSender#handleResponse}</li>
     *   <li>Поле "action" → запрос от клиента ({@link WsEnvelope}) → {@link #handleClientRequest}</li>
     *   <li>Другие случаи → отправка сообщения об ошибке</li>
     * </ul>
     * <p>
     * Пустые сообщения обрабатываются специально: клиенту отправляется эмодзи 🤨
     *
     * @param session WebSocket-сессия
     * @param textMessage текстовое сообщение
     * @param entry запись клиента из {@link SessionHolder}
     */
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

        try {
            // Определяем тип сообщения: запрос от клиента (WsEnvelope) или ответ на запрос сервера (WsResponse)
            JsonNode root = objectMapper.readTree(message);

            // Если есть поле "status" - это ответ на наш запрос
            if (root.has("status")) {
                WsResponse<?> response = objectMapper.treeToValue(root, WsResponse.class);
                requestSender.handleResponse(response);
                log.debug("Handled response from clientId={}, uuid={}", entry.clientId(), response.getUuid());
            }
            // Иначе это запрос от клиента
            else if (root.has("action")) {
                WsEnvelope env = objectMapper.treeToValue(root, WsEnvelope.class);
                handleClientRequest(session, env, entry);
            }
            else {
                log.warn("Unknown message format from clientId={}: {}", entry.clientId(), message);
                sendErrorResponse(session, null, "Unknown message format");
            }

        } catch (Exception e) {
            log.error("Error handling message from clientId={}: {}", entry.clientId(), e.getMessage(), e);
            sendErrorResponse(session, null, "Invalid message format: " + e.getMessage());
        }
    }

    /**
     * Обрабатывает запрос от клиента.
     * <p>
     * Передаёт запрос в {@link WsDispatcher} для выполнения соответствующего действия.
     * Результат оборачивается в {@link WsResponse} и отправляется обратно клиенту.
     * В случае ошибки отправляется ответ с статусом ERROR.
     *
     * @param session WebSocket-сессия
     * @param env конверт запроса от клиента
     * @param entry запись клиента из {@link SessionHolder}
     */
    private void handleClientRequest(WebSocketSession session, WsEnvelope env, SessionHolder.Entry entry) {
        try {
            Object result = actionDispatcher.dispatch(env, entry.context());

            WsResponse<?> resp = WsResponse.builder()
                    .uuid(env.getUuid())
                    .status(WsResponse.Status.OK)
                    .data(result)
                    .build();

            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(resp)));

        } catch (Exception e) {
            log.error("Error handling client request from clientId={}: {}", entry.clientId(), e.getMessage(), e);
            sendErrorResponse(session, env.getUuid(), e.getMessage());
        }
    }

    /**
     * Отправляет ответ об ошибке клиенту.
     * <p>
     * Создаёт {@link WsResponse} со статусом ERROR и сообщением об ошибке.
     * Если не удаётся отправить ответ об ошибке, ошибка логируется.
     *
     * @param session WebSocket-сессия для отправки ответа
     * @param uuid UUID исходного запроса (может быть {@code null})
     * @param errorMessage текст сообщения об ошибке
     */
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

    /**
     * Обрабатывает Pong-сообщение от клиента.
     * <p>
     * Обновляет время последнего Pong для keep-alive механизма.
     * Используется для определения активности соединения.
     *
     * @param session WebSocket-сессия
     * @param message Pong-сообщение
     * @throws Exception если произошла ошибка обработки
     */
    @Override
    protected void handlePongMessage(WebSocketSession session, PongMessage message) throws Exception {
        sessionHolder.updatePong(session);
        log.trace("Received pong from session: {}", session.getId());
    }

    /**
     * Вызывается после закрытия WebSocket-соединения.
     * <p>
     * Выполняет очистку:
     * <ul>
     *   <li>Отменяет все ожидающие запросы для клиента ({@link WsRequestSender#cancelPendingRequests})</li>
     *   <li>Удаляет сессию из {@link SessionHolder}</li>
     * </ul>
     *
     * @param session закрытая WebSocket-сессия
     * @param status статус закрытия соединения
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessionHolder.getBySession(session).ifPresent(entry -> {
            requestSender.cancelPendingRequests(entry.clientId());
        });
        sessionHolder.remove(session);
        log.info("WS disconnected sessionId={}, status={}", session.getId(), status);
    }

}

