package ru.pss.monitoring.adapters.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.pss.monitoring.domain.model.ws.InfoRequest;
import ru.pss.monitoring.domain.model.entities.RecuperatorInfoEntity;

/**
 * Маппер для преобразования данных информации о рекуператоре.
 * <p>
 * Преобразует объекты {@link InfoRequest} из слоя приложения
 * в JPA-сущности {@link RecuperatorInfoEntity} для сохранения в базе данных.
 * <p>
 * Координирует работу вложенных мапперов для преобразования связанных сущностей:
 * <ul>
 *   <li>{@link MeterValueMapper} - для данных счётчика</li>
 *   <li>{@link RecuperatorStateMapper} - для состояния рекуператора</li>
 * </ul>
 *
 * @see InfoRequest
 * @see RecuperatorInfoEntity
 * @see MeterValueMapper
 * @see RecuperatorStateMapper
 */
@Component
@RequiredArgsConstructor
public class RecuperatorInfoMapper {
    /**
     * Маппер для преобразования данных счётчика.
     */
    private final MeterValueMapper meterValueMapper;

    /**
     * Маппер для преобразования состояния рекуператора.
     */
    private final RecuperatorStateMapper recuperatorStateMapper;

    /**
     * Преобразует запрос с информацией о рекуператоре в JPA-сущность.
     * <p>
     * Создаёт новую сущность {@link RecuperatorInfoEntity} с указанным ID
     * и заполняет её данными из запроса. Связанные сущности (meter value,
     * recuperator state) создаются при наличии соответствующих данных в запросе.
     *
     * @param request объект запроса с данными о рекуператоре
     * @param id уникальный идентификатор рекуператора/клиента
     * @return новая JPA-сущность с заполненными данными
     */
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

