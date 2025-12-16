package ru.pss.monitoring.adapters.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pss.monitoring.domain.model.entities.MeterDataEntity;
import ru.pss.monitoring.domain.model.recuperator.meter_value.MeterData;


@Component
@RequiredArgsConstructor
public class MeterDataMapper {
    private final PhaseDataMapper phaseDataMapper;
    public MeterDataEntity toEntity(MeterData md) {
        var entity = MeterDataEntity.builder()
                .meterType(MeterDataEntity.MeterType.valueOf(md.meterType().name()))
                .sumActivePower(md.sumActivePower())
                .sumReactivePower(md.sumReactivePower())
                .totalPower(md.totalPower())
                .cosPhiSum(md.cosPhiSum())
                .build();

        if (md.phases() != null) {
            entity.setPhases(phaseDataMapper.toEntityList(md.phases()));
        }

        return entity;
    }
}
