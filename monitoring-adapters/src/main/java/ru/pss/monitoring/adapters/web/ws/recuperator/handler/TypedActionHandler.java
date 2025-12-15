package ru.pss.monitoring.adapters.web.ws.recuperator.handler;

import java.lang.reflect.ParameterizedType;

public abstract class TypedActionHandler<P, R>
        implements WsActionHandler<P, R> {

    private final Class<P> payloadType;

    @SuppressWarnings("unchecked")
    protected TypedActionHandler() {
        this.payloadType = (Class<P>)
                ((ParameterizedType) getClass()
                        .getGenericSuperclass())
                        .getActualTypeArguments()[0];
    }

    @Override
    public final Class<P> payloadType() {
        return payloadType;
    }
}

