package ru.pss.monitoring.adapters.web.ws.recuperator.dto;

import lombok.Builder;
import lombok.Data;
import ru.pss.monitoring.adapters.web.ws.recuperator.actions.Actions;

import java.util.UUID;

/**
 * Server-to-client WebSocket request
 */
@Data
@Builder
public class WsRequest<T> {

    @Builder.Default
    private UUID uuid = UUID.randomUUID();

    private Actions action;

    private T data;

    private Long reqeuestTimeMillis;
}

