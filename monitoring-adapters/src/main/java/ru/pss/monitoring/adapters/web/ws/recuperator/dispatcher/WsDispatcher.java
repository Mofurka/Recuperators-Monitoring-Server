package ru.pss.monitoring.adapters.web.ws.recuperator.dispatcher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ru.pss.monitoring.adapters.web.ws.recuperator.actions.Actions;
import ru.pss.monitoring.adapters.web.ws.recuperator.handler.WsActionHandler;
import ru.pss.monitoring.adapters.web.ws.recuperator.protocol.WsEnvelope;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.WsClientContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Диспетчер WebSocket-действий (команд).
 * <p>
 * Маршрутизирует входящие запросы от клиентов к соответствующим обработчикам
 * на основе типа действия ({@link Actions}).
 * <p>
 * Основные функции:
 * <ul>
 *   <li>Регистрация всех доступных обработчиков действий ({@link WsActionHandler})</li>
 *   <li>Маршрутизация запросов к нужному обработчику по типу действия</li>
 *   <li>Десериализация данных запроса в типизированные объекты</li>
 *   <li>Вызов обработчика с типобезопасными параметрами</li>
 * </ul>
 * <p>
 * При инициализации Spring автоматически находит все бины типа {@link WsActionHandler}
 * и регистрирует их в диспетчере. Если обнаружены дублирующиеся действия,
 * выбрасывается {@link IllegalStateException}.
 *
 * @see WsActionHandler
 * @see Actions
 * @see WsEnvelope
 */
@Component
public class WsDispatcher {
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper mapper;

    /**
     * Карта зарегистрированных обработчиков: тип действия → обработчик.
     */
    private final Map<Actions, WsActionHandler<?, ?>> handlers;

    /**
     * Конструктор диспетчера.
     * <p>
     * Spring автоматически инжектит все найденные бины типа {@link WsActionHandler}
     * и создаёт карту обработчиков по типам действий.
     * <p>
     * При обнаружении дублирующихся обработчиков для одного действия
     * выбрасывается {@link IllegalStateException}.
     *
     * @param mapper Jackson ObjectMapper для десериализации данных
     * @param list список всех обработчиков действий
     * @throws IllegalStateException если найдены дублирующиеся обработчики для одного действия
     */
    public WsDispatcher(ObjectMapper mapper, List<WsActionHandler<?, ?>> list) {
        this.mapper = mapper;
        this.handlers = list.stream().collect(Collectors.toMap(
                WsActionHandler::action,
                Function.identity(),
                (a, b) -> { throw new IllegalStateException("Dublяcate!: " + a.action()); }
        ));
        log.info("-".repeat(50));
        log.info("WS Dispatcher initialized with actions: {}", handlers.keySet());
        log.info("-".repeat(50));
    }

    /**
     * Выполняет диспетчеризацию входящего запроса к соответствующему обработчику.
     * <p>
     * Находит обработчик по типу действия из конверта запроса,
     * десериализует данные в нужный тип и вызывает обработчик.
     *
     * @param env конверт с запросом от клиента
     * @param ctx контекст клиента
     * @return результат выполнения обработчика
     * @throws IllegalArgumentException если действие не зарегистрировано
     */
    public Object dispatch(WsEnvelope env, WsClientContext ctx) {
        WsActionHandler<?, ?> raw = handlers.get(env.getAction());
        if (raw == null) throw new IllegalArgumentException("Unknown action: " + env.getAction());

        return invokeTyped(raw, env.getData(), ctx);
    }

    /**
     * Выполняет типобезопасный вызов обработчика.
     * <p>
     * Десериализует JSON-данные в тип, ожидаемый обработчиком,
     * и вызывает метод {@link WsActionHandler#handle} с правильными типами.
     *
     * @param <P> тип параметра (payload) обработчика
     * @param <R> тип результата обработчика
     * @param h обработчик действия
     * @param data JSON-данные запроса
     * @param ctx контекст клиента
     * @return результат выполнения обработчика
     */
    private <P, R> R invokeTyped(WsActionHandler<P, R> h, JsonNode data, WsClientContext ctx) {
        P payload = (data == null || data.isNull())
                ? null
                : mapper.convertValue(data, h.payloadType());
        return h.handle(payload, ctx);
    }
}
