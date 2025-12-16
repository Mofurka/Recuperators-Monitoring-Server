package ru.pss.monitoring.adapters.web.ws.recuperator.dispatcher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ru.pss.monitoring.adapters.web.ws.recuperator.actions.Actions;
import ru.pss.monitoring.adapters.web.ws.recuperator.handler.WsActionHandler;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.WsClientContext;
import ru.pss.monitoring.adapters.web.ws.recuperator.protocol.WsEnvelope;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class WsDispatcher {
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper mapper;
    private final Map<Actions, WsActionHandler<?, ?>> handlers;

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

    public Object dispatch(WsEnvelope env, WsClientContext ctx) {
        WsActionHandler<?, ?> raw = handlers.get(env.getAction());
        if (raw == null) throw new IllegalArgumentException("Unknown action: " + env.getAction());

        return invokeTyped(raw, env.getData(), ctx);
    }

    private <P, R> R invokeTyped(WsActionHandler<P, R> h, JsonNode data, WsClientContext ctx) {
        P payload = (data == null || data.isNull())
                ? null
                : mapper.convertValue(data, h.payloadType());
        return h.handle(payload, ctx);
    }
}
