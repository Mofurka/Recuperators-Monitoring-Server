package ru.pss.monitoring.domain.model.ws;

import ru.pss.monitoring.domain.model.version.Version;

public record HandshakeResponse(
    Version serverVersion,
    int transformationCoefficient
) {
}
