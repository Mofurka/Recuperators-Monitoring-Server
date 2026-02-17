package ru.pss.monitoring.domain.model.recuperator.meter_value;

public record PhaseData(
        double voltage,        // Напряжение в В
        double amperage,       // Сила тока в А
        double activePower,    // Активная мощность в Вт
        double reactivePower,  // Реактивная мощность в ВАр
        double cosPhi         // Косинус фи
) {

}

