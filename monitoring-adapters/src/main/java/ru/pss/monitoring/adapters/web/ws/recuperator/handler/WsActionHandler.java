package ru.pss.monitoring.adapters.web.ws.recuperator.handler;

import ru.pss.monitoring.adapters.web.ws.recuperator.actions.Actions;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.WsClientContext;

/**
 * Интерфейс обработчика WebSocket-действия (команды).
 * <p>
 * Каждый обработчик отвечает за обработку конкретного типа действия ({@link Actions})
 * и имеет типизированные входные и выходные данные.
 * <p>
 * Все реализации этого интерфейса автоматически регистрируются в {@link ru.pss.monitoring.adapters.web.ws.recuperator.dispatcher.WsDispatcher}
 * через Spring component scanning.
 * <p>
 * Пример реализации:
 * <pre>{@code
 * @Component
 * public class InfoActionHandler implements WsActionHandler<InfoRequest, InfoResponse> {
 *
 *     @Override
 *     public Actions action() {
 *         return Actions.INFO;
 *     }
 *
 *     @Override
 *     public Class<InfoRequest> payloadType() {
 *         return InfoRequest.class;
 *     }
 *
 *     @Override
 *     public InfoResponse handle(InfoRequest payload, WsClientContext ctx) {
 *         // логика обработки
 *         return new InfoResponse(...);
 *     }
 * }
 * }</pre>
 *
 * @param <P> тип входных данных (payload)
 * @param <R> тип результата (response)
 * @see ru.pss.monitoring.adapters.web.ws.recuperator.dispatcher.WsDispatcher
 * @see Actions
 */
public interface WsActionHandler<P, R> {

    /**
     * Возвращает тип действия, которое обрабатывает этот handler.
     * <p>
     * Используется диспетчером для маршрутизации запросов.
     *
     * @return тип действия
     */
    Actions action();

    /**
     * Возвращает класс типа входных данных.
     * <p>
     * Используется для десериализации JSON-данных запроса в правильный тип.
     *
     * @return класс типа payload
     */
    Class<P> payloadType();

    /**
     * Обрабатывает запрос клиента.
     * <p>
     * Основная бизнес-логика обработчика. Вызывается диспетчером
     * после десериализации данных запроса.
     *
     * @param payload данные запроса (может быть {@code null})
     * @param ctx контекст клиента
     * @return результат обработки запроса
     */
    R handle(P payload, WsClientContext ctx);
}
