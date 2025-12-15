package ru.pss.monitoring.app.usecase.ws.handshake;

import ru.pss.monitoring.domain.model.version.Version;

public record HandshakeRequest (
    Version clientVersion
) {
}
