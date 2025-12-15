package ru.pss.monitoring.adapters.web.ws.recuperator.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class WsResponse<T> {

    private UUID uuid;

    private Status status;

    private T data;

    public enum Status {
        OK,
        ERROR,
        BUSY
    }
}

