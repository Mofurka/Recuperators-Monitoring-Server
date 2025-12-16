package ru.pss.monitoring.adapters.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.pss.monitoring.adapters.persistence.jpa.JpaRecuperatorInfoRepository;
import ru.pss.monitoring.adapters.persistence.mapper.MeterValueMapper;
import ru.pss.monitoring.adapters.persistence.mapper.RecuperatorInfoMapper;
import ru.pss.monitoring.adapters.persistence.mapper.RecuperatorStateMapper;
import ru.pss.monitoring.app.usecase.ws.info.InfoRequest;
import ru.pss.monitoring.app.usecase.ws.info.RecuperatorInfoPort;


@Component
@RequiredArgsConstructor
public class RecuperatorInfoPersistenceAdapter implements RecuperatorInfoPort {
    private static final Logger log = LoggerFactory.getLogger(RecuperatorInfoPersistenceAdapter.class);

    private final JpaRecuperatorInfoRepository jpaRepository;
    private final RecuperatorInfoMapper mapper;
    private final MeterValueMapper meterValueMapper;
    private final RecuperatorStateMapper recuperatorStateMapper;

    @Override
    @Transactional
    public void save(String clientId, InfoRequest request) {
        log.debug("Saving recuperator info for clientId={}", clientId);

        // Проверяем, существует ли уже запись
        var existingEntity = jpaRepository.findById(clientId);

        if (existingEntity.isPresent()) {
            // Обновляем существующую запись
            log.debug("Updating existing entity for clientId={}", clientId);
            var entity = existingEntity.get();
            updateEntity(entity, request);
            jpaRepository.save(entity);
        } else {
            // Создаём новую запись
            log.debug("Creating new entity for clientId={}", clientId);
            var entity = mapper.toEntity(request, clientId);
            jpaRepository.save(entity);
        }

        log.trace("Entity saved/updated for clientId={}", clientId);
    }

    private void updateEntity(ru.pss.monitoring.domain.model.entities.RecuperatorInfoEntity entity, InfoRequest request) {
        // Обновляем версию
        entity.setVersion(request.version().toString());

        // Обновляем meter value
        if (request.meterValue() != null) {
            if (entity.getMeterValue() != null) {
                // Обновляем существующую сущность
                meterValueMapper.updateEntity(entity.getMeterValue(), request.meterValue());
            } else {
                // Создаём новую сущность, если её не было
                entity.setMeterValue(meterValueMapper.toEntity(request.meterValue()));
            }
        }

        if (request.recuperatorValue() != null) {
            if (entity.getRecuperatorState() != null) {
                recuperatorStateMapper.updateEntity(entity.getRecuperatorState(), request.recuperatorValue());
            } else {
                entity.setRecuperatorState(recuperatorStateMapper.toEntity(request.recuperatorValue()));
            }
        }
    }
}

