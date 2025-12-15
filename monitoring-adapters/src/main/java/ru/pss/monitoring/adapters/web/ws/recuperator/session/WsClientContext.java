package ru.pss.monitoring.adapters.web.ws.recuperator.session;

import lombok.Builder;

@Builder
public record WsClientContext(
        String clientId
) {

}

