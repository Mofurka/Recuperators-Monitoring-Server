package ru.pss.monitoring.adapters.persistence.mapper;

import org.springframework.stereotype.Component;
import ru.pss.monitoring.domain.model.entities.PhaseDataEntity;
import ru.pss.monitoring.domain.model.recuperator.meter_value.PhaseData;
import ru.pss.monitoring.domain.model.recuperator.meter_value.Phases;

import java.util.List;

@Component
public class PhaseDataMapper {
    public PhaseDataEntity toEntity(PhaseData pd, String phaseNumber) {
        var entity =  PhaseDataEntity.builder()
                .phaseName(PhaseDataEntity.PhaseName.valueOf(phaseNumber))
                .voltage(pd.voltage())
                .amperage(pd.amperage())
                .activePower(pd.activePower())
                .reactivePower(pd.reactivePower())
                .cosPhi(pd.cosPhi());
        return entity.build();
    }

    public List<PhaseDataEntity> toEntityList(Phases p) {
        return List.of(
                toEntity(p.L1(), "L1"),
                toEntity(p.L2(), "L2"),
                toEntity(p.L3(), "L3")
        );
    }
}
