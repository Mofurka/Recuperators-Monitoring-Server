package ru.pss.monitoring.adapters.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pss.monitoring.app.usecase.ws.info.InfoRequest;
import ru.pss.monitoring.domain.model.entities.RecuperatorInfoEntity;

@Component
@RequiredArgsConstructor
public class RecuperatorInfoMapper {
    private final MeterValueMapper meterValueMapper;
    private final RecuperatorStateMapper recuperatorStateMapper;

    public RecuperatorInfoEntity toEntity(InfoRequest request, String id) {
        var entity = RecuperatorInfoEntity.builder()
                .id(id)
                .version(request.version().toString())
                .build();

        if (request.meterValue() != null) {
            entity.setMeterValue(meterValueMapper.toEntity(request.meterValue()));
        }

        if (request.recuperatorValue() != null) {
            entity.setRecuperatorState(recuperatorStateMapper.toEntity(request.recuperatorValue()));
        }

        return entity;
    }
}

