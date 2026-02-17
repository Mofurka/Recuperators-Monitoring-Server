package ru.pss.monitoring.domain.model.recuperator.meter_value;

public record MeterData (
    MeterType meterType,
    double sumActivePower,    // Активная энергия в кВтч
    double sumReactivePower,  // Реактивная энергия в кВАрч
    double totalPower,        // Полная энергия в Вт
    double cosPhiSum,         // Суммарный косинус фи
    Phases phases            // L1, L2, L3
) {

}

