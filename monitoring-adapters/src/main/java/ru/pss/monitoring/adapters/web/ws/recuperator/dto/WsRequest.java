package ru.pss.monitoring.adapters.web.ws.recuperator.dto;

import lombok.Builder;
import lombok.Data;
import ru.pss.monitoring.adapters.web.ws.recuperator.actions.Actions;

import java.util.UUID;

/**
 * Запрос от сервера к клиенту через WebSocket.
 * <p>
 * Используется для отправки команд и запросов от сервера клиентам.
 * Каждый запрос имеет уникальный UUID для сопоставления с ответом.
 * <p>
 * Пример JSON-представления:
 * <pre>{@code
 * {
 *   "uuid": "123e4567-e89b-12d3-a456-426614174000",
 *   "action": "GET_STATUS",
 *   "data": {
 *     "param1": "value1"
 *   },
 *   "reqeuestTimeMillis": 5000
 * }
 * }</pre>
 * <p>
 * Пример создания запроса:
 * <pre>{@code
 * WsRequest<MyData> request = WsRequest.<MyData>builder()
 *     .action(Actions.CUSTOM_ACTION)
 *     .data(new MyData("value"))
 *     .reqeuestTimeMillis(5000L)
 *     .build();
 * }</pre>
 *
 * @param <T> тип данных, передаваемых в запросе
 * @see WsResponse
 * @see ru.pss.monitoring.adapters.web.ws.recuperator.actions.Actions
 */
@Data
@Builder
public class WsRequest<T> {

    /**
     * Уникальный идентификатор запроса.
     * <p>
     * Генерируется автоматически при создании объекта через builder.
     * Используется для сопоставления запроса с ответом от клиента.
     */
    @Builder.Default
    private UUID uuid = UUID.randomUUID();

    /**
     * Тип действия/команды, которую нужно выполнить на клиенте.
     * <p>
     * Определяет, какую операцию должен выполнить клиент
     * (например, GET_STATUS, EXECUTE_COMMAND, и т.д.).
     *
     * @see ru.pss.monitoring.adapters.web.ws.recuperator.actions.Actions
     */
    private Actions action;

    /**
     * Данные запроса.
     * <p>
     * Произвольные данные, необходимые для выполнения команды на клиенте.
     * Может быть {@code null}, если команда не требует дополнительных параметров.
     */
    private T data;

    /**
     * Время ожидания ответа в миллисекундах.
     * <p>
     * Опциональное поле, которое может использоваться клиентом
     * для определения, сколько времени есть на обработку запроса.
     * <p>
     * <strong>Примечание:</strong> В имени поля опечатка (reqeuest вместо request),
     * которая сохранена для обратной совместимости.
     */
    private Long reqeuestTimeMillis;
}

