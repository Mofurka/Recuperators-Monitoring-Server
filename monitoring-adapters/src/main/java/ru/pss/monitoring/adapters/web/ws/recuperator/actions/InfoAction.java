package ru.pss.monitoring.adapters.web.ws.recuperator.actions;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ru.pss.monitoring.adapters.web.ws.recuperator.handler.TypedActionHandler;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.WsClientContext;
import ru.pss.monitoring.domain.handlers.InfoUseCasePort;
import ru.pss.monitoring.domain.model.ws.InfoRequest;
import ru.pss.monitoring.domain.model.ws.InfoResponse;

/**
 * Обработчик действия INFO - получение информации о рекуператоре.
 * <p>
 * Обрабатывает запросы клиентов на получение текущего состояния рекуператора,
 * включая:
 * <ul>
 *   <li>Версию ПО рекуператора</li>
 *   <li>Показания счётчиков (meter values)</li>
 *   <li>Состояние рекуператора (recuperator state)</li>
 *   <li>Другие параметры работы</li>
 * </ul>
 * <p>
 * Делегирует бизнес-логику в {@link InfoUseCasePort} согласно принципам
 * Hexagonal Architecture (Ports & Adapters).
 *
 * @see InfoUseCasePort
 * @see InfoRequest
 * @see InfoResponse
 * @see Actions#INFO
 */
@Component
@RequiredArgsConstructor
public class InfoAction extends TypedActionHandler<InfoRequest, InfoResponse> {
    private static final Logger log = LoggerFactory.getLogger(InfoAction.class);

    /**
     * Use case для обработки запросов информации о рекуператоре.
     */
    private final InfoUseCasePort infoUseCase;

    /**
     * Возвращает тип действия, обрабатываемого этим handler'ом.
     *
     * @return {@link Actions#INFO}
     */
    @Override
    public Actions action() {
        return Actions.INFO;
    }

    /**
     * Обрабатывает запрос INFO от клиента.
     * <p>
     * Логирует запрос и передаёт обработку в {@link InfoUseCasePort}.
     * Полученная информация сохраняется в базу данных для дальнейшего анализа.
     *
     * @param payload данные запроса с информацией о рекуператоре
     * @param ctx контекст клиента с идентификатором
     * @return ответ с подтверждением обработки
     */
    @Override
    public InfoResponse handle(InfoRequest payload, WsClientContext ctx) {
        log.info("Handling INFO action for clientId={}", ctx.clientId());

        return infoUseCase.handle(ctx.clientId(), payload);
    }
}
