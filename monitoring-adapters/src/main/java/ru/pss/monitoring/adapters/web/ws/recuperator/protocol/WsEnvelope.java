package ru.pss.monitoring.adapters.web.ws.recuperator.protocol;

import lombok.Data;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

@Data
public class WsEnvelope {
    private String action;
    private UUID uuid;
    private JsonNode data;
}

