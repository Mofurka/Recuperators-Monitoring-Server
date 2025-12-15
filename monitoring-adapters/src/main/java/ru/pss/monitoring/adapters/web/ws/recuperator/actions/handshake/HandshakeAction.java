package ru.pss.monitoring.adapters.web.ws.recuperator.actions.handshake;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ru.pss.monitoring.adapters.web.ws.recuperator.handler.TypedActionHandler;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.WsClientContext;
import ru.pss.monitoring.app.usecase.ws.handshake.HandshakeRequest;
import ru.pss.monitoring.app.usecase.ws.handshake.HandshakeResponse;
import ru.pss.monitoring.app.usecase.ws.handshake.HandshakeUseCase;

@Component
@RequiredArgsConstructor
public class HandshakeAction extends TypedActionHandler<HandshakeRequest, HandshakeResponse> {
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final HandshakeUseCase handshakeUseCase;

    @Override
    public String action() {
        return "HANDSHAKE";
    }

    @Override
    public HandshakeResponse handle(HandshakeRequest payload, WsClientContext ctx) {
        log.info("Handling HANDSHAKE action for clientId={}", ctx.clientId());
        return handshakeUseCase.handle(payload);
    }


}
