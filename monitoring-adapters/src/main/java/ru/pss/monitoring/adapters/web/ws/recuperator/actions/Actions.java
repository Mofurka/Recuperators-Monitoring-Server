package ru.pss.monitoring.adapters.web.ws.recuperator.actions;

import lombok.Getter;

@Getter
public enum Actions {
    INFO("INFO"),
    HANDSHAKE("HANDSHAKE"),
    CONTACTOR_SWITCH("CONTACTOR_SWITCH");

    private final String actionName;

    Actions(String actionName) {
        this.actionName = actionName;
    }

}
