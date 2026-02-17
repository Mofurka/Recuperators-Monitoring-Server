package ru.pss.monitoring.domain.handlers;

import ru.pss.monitoring.domain.model.ws.InfoRequest;
import ru.pss.monitoring.domain.model.ws.InfoResponse;

public interface InfoUseCasePort {
    InfoResponse handle(String clientId, InfoRequest request);
}
