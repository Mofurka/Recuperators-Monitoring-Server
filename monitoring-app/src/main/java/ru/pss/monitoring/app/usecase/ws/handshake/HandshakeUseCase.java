package ru.pss.monitoring.app.usecase.ws.handshake;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.info.BuildProperties;
import org.springframework.stereotype.Service;
import ru.pss.monitoring.domain.model.version.Version;
import ru.pss.monitoring.domain.model.ws.HandshakeRequest;
import ru.pss.monitoring.domain.model.ws.HandshakeResponse;

@Service
@RequiredArgsConstructor
public class HandshakeUseCase {
    private final BuildProperties buildProperties;

    public HandshakeResponse handle(HandshakeRequest payload) {
        var serverVersion = new Version(buildProperties.getVersion());
        return new HandshakeResponse(serverVersion, 80);
    }
}
