package ru.pss.monitoring.domain.model.recuperator.meter_value;

import java.time.LocalDateTime;
import java.util.List;


public record MeterValue(
        LocalDateTime timestamp,
        List<MeterData> meters
) {

}

