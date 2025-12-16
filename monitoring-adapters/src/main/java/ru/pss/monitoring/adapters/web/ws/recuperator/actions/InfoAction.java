package ru.pss.monitoring.adapters.web.ws.recuperator.actions;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ru.pss.monitoring.adapters.web.ws.recuperator.handler.TypedActionHandler;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.WsClientContext;
import ru.pss.monitoring.app.usecase.ws.info.InfoRequest;
import ru.pss.monitoring.app.usecase.ws.info.InfoResponse;
import ru.pss.monitoring.app.usecase.ws.info.InfoUseCase;

@Component
@RequiredArgsConstructor
public class InfoAction extends TypedActionHandler<InfoRequest, InfoResponse> {
    private static final Logger log = LoggerFactory.getLogger(InfoAction.class);

    private final InfoUseCase infoUseCase;

    @Override
    public Actions action() {
        return Actions.INFO;
    }

    @Override
    public InfoResponse handle(InfoRequest payload, WsClientContext ctx) {
        log.info("Handling INFO action for clientId={}", ctx.clientId());

        return infoUseCase.handle(ctx.clientId(), payload);
    }
}
