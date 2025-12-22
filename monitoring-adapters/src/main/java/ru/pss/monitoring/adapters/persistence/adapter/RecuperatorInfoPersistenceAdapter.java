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
import ru.pss.monitoring.domain.model.ws.InfoRequest;
import ru.pss.monitoring.domain.ports.RecuperatorInfoPort;

/**
 * Адаптер для сохранения информации о рекуператорах в базе данных.
 * <p>
 * Реализует порт {@link RecuperatorInfoPort} из слоя приложения,
 * обеспечивая персистентность данных о состоянии рекуператоров.
 * <p>
 * Основные функции:
 * <ul>
 *   <li>Сохранение новой информации о рекуператоре</li>
 *   <li>Обновление существующей информации о рекуператоре</li>
 *   <li>Управление связанными сущностями (meter value, recuperator state)</li>
 * </ul>
 * <p>
 * Использует паттерн Hexagonal Architecture (Ports & Adapters):
 * <ul>
 *   <li><strong>Port:</strong> {@link RecuperatorInfoPort}</li>
 *   <li><strong>Adapter:</strong> {@code RecuperatorInfoPersistenceAdapter}</li>
 * </ul>
 *
 * @see RecuperatorInfoPort
 * @see JpaRecuperatorInfoRepository
 */
@Component
@RequiredArgsConstructor
public class RecuperatorInfoPersistenceAdapter implements RecuperatorInfoPort {
    private static final Logger log = LoggerFactory.getLogger(RecuperatorInfoPersistenceAdapter.class);

    /**
     * JPA-репозиторий для работы с сущностями информации о рекуператорах.
     */
    private final JpaRecuperatorInfoRepository jpaRepository;

    /**
     * Маппер для преобразования между доменными моделями и JPA-сущностями.
     */
    private final RecuperatorInfoMapper mapper;

    /**
     * Маппер для преобразования данных счётчика (meter value).
     */
    private final MeterValueMapper meterValueMapper;

    /**
     * Маппер для преобразования состояния рекуператора.
     */
    private final RecuperatorStateMapper recuperatorStateMapper;

    /**
     * Сохраняет или обновляет информацию о рекуператоре в базе данных.
     * <p>
     * Логика работы:
     * <ul>
     *   <li>Если запись с указанным clientId существует → обновляет её</li>
     *   <li>Если запись не существует → создаёт новую</li>
     * </ul>
     * <p>
     * При обновлении существующей записи:
     * <ul>
     *   <li>Обновляется версия рекуператора</li>
     *   <li>Обновляются или создаются связанные сущности (meter value, recuperator state)</li>
     * </ul>
     * <p>
     * Метод выполняется в рамках транзакции для обеспечения консистентности данных.
     *
     * @param clientId уникальный идентификатор клиента/рекуператора
     * @param request объект с информацией о рекуператоре для сохранения
     * @see InfoRequest
     */
    @Override
    @Transactional
    public void save(String clientId, InfoRequest request) {
        log.debug("Saving recuperator info for clientId={}", clientId);

        // Ищем существующую запись в БД по clientId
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

    /**
     * Обновляет существующую сущность рекуператора новыми данными из запроса.
     * <p>
     * Обновляет следующие поля:
     * <ul>
     *   <li><strong>version</strong> - версия ПО рекуператора</li>
     *   <li><strong>meterValue</strong> - данные счётчика (обновляет существующую или создаёт новую сущность)</li>
     *   <li><strong>recuperatorState</strong> - состояние рекуператора (обновляет существующую или создаёт новую сущность)</li>
     * </ul>
     * <p>
     * Использует стратегию "update or create" для связанных сущностей:
     * если связанная сущность существует - обновляет её, иначе создаёт новую.
     *
     * @param entity существующая JPA-сущность для обновления
     * @param request объект с новыми данными
     */
    private void updateEntity(ru.pss.monitoring.domain.model.entities.RecuperatorInfoEntity entity, InfoRequest request) {
        // Обновляем версию ПО
        entity.setVersion(request.version().toString());

        // Обновляем или создаём данные счётчика
        if (request.meterValue() != null) {
            if (entity.getMeterValue() != null) {
                // Обновляем существующую сущность
                meterValueMapper.updateEntity(entity.getMeterValue(), request.meterValue());
            } else {
                // Создаём новую сущность, если её не было
                entity.setMeterValue(meterValueMapper.toEntity(request.meterValue()));
            }
        }

        // Обновляем или создаём состояние рекуператора
        if (request.recuperatorValue() != null) {
            if (entity.getRecuperatorState() != null) {
                // Обновляем существующую сущность
                recuperatorStateMapper.updateEntity(entity.getRecuperatorState(), request.recuperatorValue());
            } else {
                // Создаём новую сущность, если её не было
                entity.setRecuperatorState(recuperatorStateMapper.toEntity(request.recuperatorValue()));
            }
        }
    }
}

