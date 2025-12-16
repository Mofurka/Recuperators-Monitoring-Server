package ru.pss.monitoring.adapters.web.ws.recuperator.protocol;

import lombok.Data;
import ru.pss.monitoring.adapters.web.ws.recuperator.actions.Actions;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

@Data
public class WsEnvelope {
    private Actions action;
    private UUID uuid;
    private JsonNode data;
}

