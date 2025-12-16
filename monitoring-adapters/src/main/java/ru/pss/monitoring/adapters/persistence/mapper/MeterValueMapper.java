package ru.pss.monitoring.adapters.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pss.monitoring.domain.model.entities.MeterDataEntity;
import ru.pss.monitoring.domain.model.entities.MeterValueEntity;
import ru.pss.monitoring.domain.model.recuperator.meter_value.MeterValue;

@Component
@RequiredArgsConstructor
public class MeterValueMapper {
    private final MeterDataMapper meterDataMapper;

    public MeterValueEntity toEntity(MeterValue mv) {
        var entity = MeterValueEntity.builder()
                .timestamp(mv.timestamp())
                .meters(mv.meters().stream()
                        .map(meterDataMapper::toEntity)
                        .toList()
                );
        return entity.build();
    }
}
