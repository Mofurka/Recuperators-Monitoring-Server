package ru.pss.monitoring.adapters.web.ws.recuperator.protocol;

import lombok.Data;
import ru.pss.monitoring.adapters.web.ws.recuperator.actions.Actions;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

/**
 * Конверт (envelope) для WebSocket-сообщения от клиента к серверу.
 * <p>
 * Обёртка для всех входящих запросов от клиентов. Содержит тип действия,
 * уникальный идентификатор запроса и данные в виде JSON.
 * <p>
 * Пример JSON-представления:
 * <pre>{@code
 * {
 *   "action": "INFO",
 *   "uuid": "123e4567-e89b-12d3-a456-426614174000",
 *   "data": {
 *     "param1": "value1"
 *   }
 * }
 * }</pre>
 * <p>
 * Отличие от {@link ru.pss.monitoring.adapters.web.ws.recuperator.dto.WsRequest}:
 * <ul>
 *   <li>{@code WsEnvelope} - запрос от клиента к серверу</li>
 *   <li>{@code WsRequest} - запрос от сервера к клиенту</li>
 * </ul>
 *
 * @see ru.pss.monitoring.adapters.web.ws.recuperator.dto.WsRequest
 * @see ru.pss.monitoring.adapters.web.ws.recuperator.dto.WsResponse
 * @see Actions
 */
@Data
public class WsEnvelope {
    /**
     * Тип действия/команды, которую нужно выполнить.
     */
    private Actions action;

    /**
     * Уникальный идентификатор запроса.
     * Используется для сопоставления ответа с запросом.
     */
    private UUID uuid;

    /**
     * Данные запроса в виде JSON-узла.
     * Будут десериализованы в конкретный тип обработчиком действия.
     */
    private JsonNode data;
}

