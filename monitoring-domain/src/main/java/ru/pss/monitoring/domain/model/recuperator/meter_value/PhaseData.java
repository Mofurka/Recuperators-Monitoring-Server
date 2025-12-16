package ru.pss.monitoring.domain.model.recuperator.meter_value;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Value;


public record PhaseData(
        double voltage,        // Напряжение в В
        double amperage,       // Сила тока в А
        double activePower,    // Активная мощность в Вт
        double reactivePower,  // Реактивная мощность в ВАр
        double cosPhi         // Косинус фи
) {

}

