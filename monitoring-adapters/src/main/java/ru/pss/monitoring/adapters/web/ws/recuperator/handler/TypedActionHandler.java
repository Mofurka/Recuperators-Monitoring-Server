package ru.pss.monitoring.adapters.web.ws.recuperator.handler;

import java.lang.reflect.ParameterizedType;

/**
 * Абстрактный базовый класс для типизированных обработчиков WebSocket-действий.
 * <p>
 * Упрощает создание обработчиков, автоматически извлекая тип payload
 * из generic-параметров класса с помощью рефлексии.
 * <p>
 * Вместо ручной реализации метода {@link WsActionHandler#payloadType()},
 * достаточно просто унаследоваться от этого класса с нужными типами:
 * <pre>{@code
 * @Component
 * public class MyAction extends TypedActionHandler<MyRequest, MyResponse> {
 *
 *     @Override
 *     public Actions action() {
 *         return Actions.MY_ACTION;
 *     }
 *
 *     @Override
 *     public MyResponse handle(MyRequest payload, WsClientContext ctx) {
 *         // логика обработки
 *         return new MyResponse(...);
 *     }
 * }
 * }</pre>
 * <p>
 * Класс автоматически определит, что {@code payloadType() = MyRequest.class}.
 *
 * @param <P> тип входных данных (payload)
 * @param <R> тип результата (response)
 * @see WsActionHandler
 */
public abstract class TypedActionHandler<P, R>
        implements WsActionHandler<P, R> {

    /**
     * Тип входных данных, извлечённый из generic-параметров класса.
     */
    private final Class<P> payloadType;

    /**
     * Конструктор, извлекающий тип payload через рефлексию.
     * <p>
     * Использует {@link ParameterizedType} для получения фактических
     * типовых аргументов наследуемого класса.
     */
    @SuppressWarnings("unchecked")
    protected TypedActionHandler() {
        this.payloadType = (Class<P>)
                ((ParameterizedType) getClass()
                        .getGenericSuperclass())
                        .getActualTypeArguments()[0];
    }

    /**
     * Возвращает класс типа входных данных.
     * <p>
     * Реализация финальная, так как тип определяется автоматически.
     *
     * @return класс типа payload
     */
    @Override
    public final Class<P> payloadType() {
        return payloadType;
    }
}

