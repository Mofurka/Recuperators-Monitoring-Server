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
 * и ожидания ответов с таймаутом.
 * <p>
 * Основные функции:
 * <ul>
 *   <li>Отправка запросов клиентам через WebSocket</li>
 *   <li>Ожидание ответов с настраиваемым таймаутом</li>
 *   <li>Управление очередью ожидающих ответов</li>
 *   <li>Обработка таймаутов и отмена запросов</li>
 * </ul>
 * <p>
 * Пример использования:
 * <pre>{@code
 * MyResponse response = requestSender.sendAndWait(
 *     "clientId",
 *     Actions.GET_STATUS,
 *     null,
 *     Duration.ofSeconds(5),
 *     MyResponse.class
 * );
 * }</pre>
 *
 * @see WsRequest
 * @see WsResponse
 * @see WsRequestException
 */
@Component
@RequiredArgsConstructor
public class WsRequestSender {
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final SessionHolder sessionHolder;

    /**
     * Хранилище ожидающих ответов от клиентов.
     * Ключ: UUID запроса, Значение: CompletableFuture с ответом
     */
    private final Map<UUID, CompletableFuture<WsResponse<?>>> pendingRequests = new ConcurrentHashMap<>();

    /**
     * Пул потоков для обработки таймаутов запросов.
     * Используется для отмены запросов, которые не получили ответ вовремя.
     */
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    /**
     * Отправляет запрос клиенту и ожидает ответ с указанным таймаутом.
     * <p>
     * Метод блокирует выполнение текущего потока до получения ответа или истечения таймаута.
     * Автоматически создаёт объект {@link WsRequest} с уникальным UUID.
     * <p>
     * Последовательность действий:
     * <ol>
     *   <li>Создание объекта запроса с уникальным UUID</li>
     *   <li>Регистрация запроса в очереди ожидания</li>
     *   <li>Отправка JSON-сообщения клиенту через WebSocket</li>
     *   <li>Ожидание ответа с настроенным таймаутом</li>
     *   <li>Десериализация ответа в требуемый тип</li>
     * </ol>
     *
     * @param <T> тип данных запроса
     * @param <R> тип данных ответа
     * @param clientId уникальный идентификатор клиента
     * @param action действие/команда, которую нужно выполнить (см. {@link Actions})
     * @param data данные запроса (может быть {@code null})
     * @param timeout максимальное время ожидания ответа
     * @param responseType класс для десериализации данных ответа
     * @return ответ от клиента, десериализованный в указанный тип
     * @throws WsRequestException если клиент не найден, соединение закрыто,
     *         истёк таймаут ожидания, клиент вернул ошибку, или произошла ошибка сериализации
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
     * Отправляет готовый объект запроса клиенту и ожидает ответ.
     * <p>
     * Использует уже созданный объект {@link WsRequest}, что позволяет более гибко
     * настроить параметры запроса. Метод блокирует выполнение до получения ответа.
     * <p>
     * Отличие от {@link #sendAndWait(String, Actions, Object, Duration, Class)}:
     * позволяет передать уже готовый объект запроса со всеми настройками.
     *
     * @param <T> тип данных запроса
     * @param <R> тип данных ответа
     * @param clientId уникальный идентификатор клиента
     * @param request объект запроса с настроенными параметрами
     * @param timeout максимальное время ожидания ответа
     * @param responseType класс для десериализации данных ответа
     * @return ответ от клиента, десериализованный в указанный тип
     * @throws WsRequestException если клиент не найден, соединение закрыто,
     *         истёк таймаут ожидания, клиент вернул ошибку, или произошла ошибка сериализации
     */
    public <T, R> R sendAndWait(String clientId, WsRequest<T> request, Duration timeout, Class<R> responseType) {
        UUID requestId = request.getUuid();
        CompletableFuture<WsResponse<?>> future = new CompletableFuture<>();

        // Регистрируем запрос в очереди ожидания ответа
        pendingRequests.put(requestId, future);

        try {
            // Сериализуем запрос в JSON и отправляем клиенту через WebSocket
            String json = objectMapper.writeValueAsString(request);
            boolean sent = sessionHolder.sendToClient(clientId, json);

            // Проверяем, что клиент найден и сообщение отправлено
            if (!sent) {
                pendingRequests.remove(requestId);
                throw new WsRequestException("Client not found or session closed: " + clientId);
            }

            log.debug("Request sent to client {}: action={}, uuid={}", clientId, request.getAction(), requestId);

            // Устанавливаем задачу для обработки таймаута
            ScheduledFuture<?> timeoutTask = scheduler.schedule(() -> {
                CompletableFuture<WsResponse<?>> f = pendingRequests.remove(requestId);
                if (f != null && !f.isDone()) {
                    f.completeExceptionally(new TimeoutException("Request timeout: " + requestId));
                }
            }, timeout.toMillis(), TimeUnit.MILLISECONDS);

            // Блокируем поток и ждём ответа от клиента
            WsResponse<?> response = future.get(timeout.toMillis() + 100, TimeUnit.MILLISECONDS);
            timeoutTask.cancel(false);

            // Проверяем статус ответа от клиента
            if (response.getStatus() == WsResponse.Status.ERROR) {
                throw new WsRequestException("Client returned error: " + response.getData());
            }

            // Десериализуем данные ответа в требуемый тип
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
     * Обрабатывает ответ от клиента на запрос сервера.
     * <p>
     * Вызывается из {@code SocketMessageHandler} когда приходит {@link WsResponse}.
     * Находит соответствующий ожидающий запрос по UUID и завершает его,
     * разблокируя поток, который ждёт ответа в методе {@link #sendAndWait}.
     * <p>
     * Если запрос с указанным UUID не найден в очереди ожидания,
     * регистрируется предупреждение в логе.
     *
     * @param response ответ от клиента с UUID запроса, статусом и данными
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
     * Возвращает количество запросов, ожидающих ответа от клиентов.
     * <p>
     * Полезно для мониторинга состояния системы и выявления проблем
     * с медленными или зависшими клиентами.
     *
     * @return количество запросов в очереди ожидания
     */
    public int getPendingRequestsCount() {
        return pendingRequests.size();
    }

    /**
     * Отменяет все ожидающие запросы для указанного клиента.
     * <p>
     * Вызывается при закрытии WebSocket-соединения или при обнаружении
     * недоступности клиента. Все ожидающие запросы завершаются с исключением.
     * <p>
     * <strong>Примечание:</strong> Текущая реализация отменяет ВСЕ запросы,
     * независимо от clientId. В будущем можно добавить связь UUID -> clientId
     * для более точной фильтрации.
     *
     * @param clientId идентификатор клиента (в текущей версии не используется)
     */
    public void cancelPendingRequests(String clientId) {
        // Отменяем все запросы (в будущем можно добавить фильтрацию по clientId)
        pendingRequests.forEach((uuid, future) -> {
            if (!future.isDone()) {
                future.completeExceptionally(new WsRequestException("Session closed"));
            }
        });
        pendingRequests.clear();
    }
}

