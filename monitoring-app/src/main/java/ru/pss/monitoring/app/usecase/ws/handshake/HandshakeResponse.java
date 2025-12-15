package ru.pss.monitoring.app.usecase.ws.handshake;

import ru.pss.monitoring.domain.model.version.Version;

public record HandshakeResponse(
    Version serverVersion,
    int transformationCoefficient
) {
}
