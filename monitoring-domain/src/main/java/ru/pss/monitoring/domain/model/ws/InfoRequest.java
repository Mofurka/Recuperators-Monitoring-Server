package ru.pss.monitoring.domain.model.ws;

import ru.pss.monitoring.domain.model.recuperator.meter_value.MeterValue;
import ru.pss.monitoring.domain.model.recuperator.meter_value.RecuperatorState;
import ru.pss.monitoring.domain.model.version.Version;

public record InfoRequest(
        Version version,
        MeterValue meterValue,
        RecuperatorState recuperatorValue
) {
}
