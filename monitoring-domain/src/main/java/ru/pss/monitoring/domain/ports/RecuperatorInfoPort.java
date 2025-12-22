package ru.pss.monitoring.domain.ports;

import ru.pss.monitoring.domain.model.ws.InfoRequest;

public interface RecuperatorInfoPort {
    void save(String clientId, InfoRequest request);
}

