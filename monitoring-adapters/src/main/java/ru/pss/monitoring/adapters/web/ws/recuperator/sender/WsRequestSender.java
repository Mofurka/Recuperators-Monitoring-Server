package ru.pss.monitoring.adapters.web.ws.recuperator.sender;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ru.pss.monitoring.adapters.web.ws.recuperator.actions.Actions;
import ru.pss.monitoring.adapters.web.ws.recuperator.dto.WsRequest;
import ru.pss.monitoring.adapters.web.ws.recuperator.dto.WsResponse;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.SessionHolder;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

/**
 * Компонент для отправки запросов от сервера к клиенту через WebSocket
 * и ожидания ответов с таймаутом
 */
@Component
@RequiredArgsConstructor
public class WsRequestSender {
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final SessionHolder sessionHolder;

    // Хранилище ожидающих ответов: UUID запроса -> CompletableFuture с ответом
    private final Map<UUID, CompletableFuture<WsResponse<?>>> pendingRequests = new ConcurrentHashMap<>();

    // Пул потоков для таймаутов
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    /**
     * Отправить запрос клиенту и дождаться ответа
     *
     * @param clientId ID клиента
     * @param action действие (тип запроса)
     * @param data данные запроса
     * @param timeout таймаут ожидания ответа
     * @param responseType класс ожидаемого типа ответа
     * @return ответ от клиента
     * @throws WsRequestException если клиент не найден, таймаут или ошибка
     */
    public <T, R> R sendAndWait(String clientId, Actions action, T data, Duration timeout, Class<R> responseType) {
        WsRequest<T> request = WsRequest.<T>builder()
                .action(action)
                .data(data)
                .reqeuestTimeMillis(timeout.toMillis())
                .build();

        return sendAndWait(clientId, request, timeout, responseType);
    }

    /**
     * Отправить запрос клиенту и дождаться ответа
     *
     * @param clientId ID клиента
     * @param request объект запроса
     * @param timeout таймаут ожидания ответа
     * @param responseType класс ожидаемого типа ответа
     * @return ответ от клиента
     * @throws WsRequestException если клиент не найден, таймаут или ошибка
     */
    public <T, R> R sendAndWait(String clientId, WsRequest<T> request, Duration timeout, Class<R> responseType) {
        UUID requestId = request.getUuid();
        CompletableFuture<WsResponse<?>> future = new CompletableFuture<>();

        pendingRequests.put(requestId, future);

        try {
            // Отправляем запрос клиенту
            String json = objectMapper.writeValueAsString(request);
            boolean sent = sessionHolder.sendToClient(clientId, json);

            if (!sent) {
                pendingRequests.remove(requestId);
                throw new WsRequestException("Client not found or session closed: " + clientId);
            }

            log.debug("Request sent to client {}: action={}, uuid={}", clientId, request.getAction(), requestId);

            // Устанавливаем таймаут
            ScheduledFuture<?> timeoutTask = scheduler.schedule(() -> {
                CompletableFuture<WsResponse<?>> f = pendingRequests.remove(requestId);
                if (f != null && !f.isDone()) {
                    f.completeExceptionally(new TimeoutException("Request timeout: " + requestId));
                }
            }, timeout.toMillis(), TimeUnit.MILLISECONDS);

            // Ждём ответа
            WsResponse<?> response = future.get(timeout.toMillis() + 100, TimeUnit.MILLISECONDS);
            timeoutTask.cancel(false);

            // Обрабатываем ответ
            if (response.getStatus() == WsResponse.Status.ERROR) {
                throw new WsRequestException("Client returned error: " + response.getData());
            }

            // Конвертируем данные в нужный тип
            if (response.getData() == null) {
                return null;
            }

            return objectMapper.convertValue(response.getData(), responseType);

        } catch (TimeoutException e) {
            pendingRequests.remove(requestId);
            log.warn("Request timeout for client {}: action={}, uuid={}", clientId, request.getAction(), requestId);
            throw new WsRequestException("Request timeout", e);
        } catch (InterruptedException e) {
            pendingRequests.remove(requestId);
            Thread.currentThread().interrupt();
            throw new WsRequestException("Request interrupted", e);
        } catch (ExecutionException e) {
            pendingRequests.remove(requestId);
            throw new WsRequestException("Request failed", e.getCause());
        } catch (Exception e) {
            pendingRequests.remove(requestId);
            throw new WsRequestException("Failed to send request", e);
        }
    }

    /**
     * Обработать ответ от клиента на запрос сервера
     * Вызывается из SocketMessageHandler когда приходит WsResponse
     *
     * @param response ответ от клиента
     */
    public void handleResponse(WsResponse<?> response) {
        UUID requestId = response.getUuid();
        CompletableFuture<WsResponse<?>> future = pendingRequests.remove(requestId);

        if (future != null) {
            future.complete(response);
            log.debug("Response received for request: uuid={}, status={}", requestId, response.getStatus());
        } else {
            log.warn("Received response for unknown request: uuid={}", requestId);
        }
    }

    /**
     * Получить количество ожидающих ответов запросов
     */
    public int getPendingRequestsCount() {
        return pendingRequests.size();
    }

    /**
     * Отменить все ожидающие запросы (например, при закрытии соединения)
     */
    public void cancelPendingRequests(String clientId) {
        // Отменяем все запросы (в реальности нужно фильтровать по clientId,
        // но для простоты можно добавить связь UUID -> clientId если нужно)
        pendingRequests.forEach((uuid, future) -> {
            if (!future.isDone()) {
                future.completeExceptionally(new WsRequestException("Session closed"));
            }
        });
        pendingRequests.clear();
    }
}

