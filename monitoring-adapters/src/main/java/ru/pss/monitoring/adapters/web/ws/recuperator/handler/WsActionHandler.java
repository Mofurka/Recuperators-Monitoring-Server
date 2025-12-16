package ru.pss.monitoring.adapters.web.ws.recuperator.handler;

import ru.pss.monitoring.adapters.web.ws.recuperator.actions.Actions;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.WsClientContext;

public interface WsActionHandler<P, R> {
    Actions action();
    Class<P> payloadType();
    R handle(P payload, WsClientContext ctx);
}
