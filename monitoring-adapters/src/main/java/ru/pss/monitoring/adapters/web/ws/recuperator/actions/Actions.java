package ru.pss.monitoring.adapters.web.ws.recuperator.actions;

import lombok.Getter;

/**
 * Перечисление типов действий (команд) в WebSocket-протоколе.
 * <p>
 * Определяет все возможные типы запросов, которые могут быть отправлены
 * между сервером и клиентом через WebSocket.
 * <p>
 * Каждое действие обрабатывается соответствующим {@link ru.pss.monitoring.adapters.web.ws.recuperator.handler.WsActionHandler}.
 *
 * @see ru.pss.monitoring.adapters.web.ws.recuperator.handler.WsActionHandler
 * @see ru.pss.monitoring.adapters.web.ws.recuperator.dispatcher.WsDispatcher
 */
@Getter
public enum Actions {
    /**
     * Запрос информации о рекуператоре.
     * <p>
     * Используется для получения текущего состояния, показаний счётчиков,
     * версии ПО и других параметров рекуператора.
     */
    INFO("INFO"),

    /**
     * Рукопожатие (handshake) при установке соединения.
     * <p>
     * Начальный обмен данными для идентификации клиента
     * и согласования параметров соединения.
     */
    HANDSHAKE("HANDSHAKE"),

    /**
     * Команда переключения контактора.
     * <p>
     * Используется для управления состоянием контактора рекуператора
     * (включение/выключение).
     */
    CONTACTOR_SWITCH("CONTACTOR_SWITCH");

    /**
     * Строковое представление имени действия.
     * Используется при сериализации/десериализации JSON.
     */
    private final String actionName;

    Actions(String actionName) {
        this.actionName = actionName;
    }

}
