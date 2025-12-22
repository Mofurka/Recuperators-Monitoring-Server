package ru.pss.monitoring.adapters.web.ws.recuperator.sender;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.pss.monitoring.adapters.web.ws.recuperator.actions.Actions;

import java.time.Duration;

/**
 * Сервис-пример использования механизма отправки запросов от сервера к клиенту.
 * <p>
 * Демонстрирует типичные сценарии работы с {@link WsRequestSender}:
 * <ul>
 *   <li>Отправка запросов клиентам</li>
 *   <li>Обработка ответов</li>
 *   <li>Обработка ошибок и таймаутов</li>
 * </ul>
 *
 * @see WsRequestSender
 * @see WsRequestException
 */
@Service
@RequiredArgsConstructor
public class WsRequestService {
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final WsRequestSender requestSender;

    /**
     * Отправляет запрос статуса клиенту и возвращает ответ.
     * <p>
     * Пример использования {@link WsRequestSender} для отправки команды
     * переключения контактора клиенту с длительным таймаутом (60 секунд).
     * <p>
     * <strong>Важно:</strong> Метод блокирует выполнение до получения ответа
     * или истечения таймаута.
     *
     * @return ответ от клиента с информацией о статусе
     * @throws WsRequestException если клиент не отвечает или произошла ошибка
     */
    public StatusResponse requestStatus() {
        try {
            StatusResponse response = requestSender.sendAndWait(
                    "prostoSanya",
                    Actions.CONTACTOR_SWITCH,         // action - тип запроса
                    null,                  // data - данные запроса (null если не нужны)
                    Duration.ofSeconds(60), // timeout
                    StatusResponse.class   // тип ожидаемого ответа
            );

            log.info("Received status from client {}: {}", "prostoSanya", response);
            return response;

        } catch (WsRequestException e) {
            log.error("Failed to get status from client {}: {}", "prostoSanya", e.getMessage());
            throw e;
        }
    }


    // DTO классы для примера

    /**
     * DTO для ответа со статусом клиента.
     * <p>
     * Пример структуры ответа, которую может вернуть клиент
     * в ответ на запрос статуса.
     *
     * @param status      текстовое описание статуса клиента
     * @param uptime      время работы клиента в миллисекундах
     * @param connections количество активных соединений
     */
    public record StatusResponse(
            String status,
            long uptime,
            int connections
    ) {
    }

}

