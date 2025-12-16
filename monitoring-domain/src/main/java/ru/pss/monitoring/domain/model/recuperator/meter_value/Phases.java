package ru.pss.monitoring.domain.model.recuperator.meter_value;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Value;

public record Phases (
        PhaseData L1,
        PhaseData L2,
        PhaseData L3
) {

}
