package ru.pss.monitoring.app.usecase.ws.info;

public interface RecuperatorInfoPort {
    void save(String clientId, InfoRequest request);
}

