package ru.pss.monitoring.domain.handlers;

import ru.pss.monitoring.domain.model.ws.HandshakeRequest;
import ru.pss.monitoring.domain.model.ws.HandshakeResponse;

public interface HandshakeUseCasePort {
    HandshakeResponse handle(HandshakeRequest payload);
}
