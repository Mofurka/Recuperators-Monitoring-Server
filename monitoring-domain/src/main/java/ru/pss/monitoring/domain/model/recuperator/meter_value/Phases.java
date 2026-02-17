package ru.pss.monitoring.domain.model.recuperator.meter_value;

public record Phases (
        PhaseData L1,
        PhaseData L2,
        PhaseData L3
) {

}
