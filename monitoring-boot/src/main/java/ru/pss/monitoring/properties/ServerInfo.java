package ru.pss.monitoring.properties;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.info.BuildProperties;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ServerInfo {
    private final BuildProperties buildProperties;

    public String getVersion() {
        return buildProperties.getVersion();
    }
}
