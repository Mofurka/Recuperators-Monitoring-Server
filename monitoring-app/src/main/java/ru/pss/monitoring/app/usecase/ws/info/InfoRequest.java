package ru.pss.monitoring.app.usecase.ws.info;

import ru.pss.monitoring.domain.model.version.Version;

public record InfoRequest(
        Version version,

) {
}
