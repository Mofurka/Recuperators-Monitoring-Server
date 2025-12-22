package ru.pss.monitoring.domain.model.ws;

import ru.pss.monitoring.domain.model.version.Version;

public record HandshakeRequest (
    Version clientVersion
) {
}
