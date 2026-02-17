package ru.pss.monitoring.adapters.web.ws.recuperator.actions;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ru.pss.monitoring.adapters.web.ws.recuperator.handler.TypedActionHandler;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.WsClientContext;
import ru.pss.monitoring.domain.handlers.HandshakeUseCasePort;
import ru.pss.monitoring.domain.model.ws.HandshakeRequest;
import ru.pss.monitoring.domain.model.ws.HandshakeResponse;

/**
 * Обработчик действия HANDSHAKE - рукопожатие при установке соединения.
 * <p>
 * Обрабатывает начальный обмен данными между сервером и клиентом
 * при установке WebSocket-соединения. Рукопожатие используется для:
 * <ul>
 *   <li>Идентификации клиента</li>
 *   <li>Согласования версии протокола</li>
 *   <li>Обмена начальной конфигурацией</li>
 *   <li>Валидации прав доступа</li>
 * </ul>
 * <p>
 * Обычно вызывается первым после установки WebSocket-соединения.
 * Делегирует бизнес-логику в {@link HandshakeUseCasePort}.
 *
 * @see HandshakeUseCasePort
 * @see HandshakeRequest
 * @see HandshakeResponse
 * @see Actions#HANDSHAKE
 */
@Component
@RequiredArgsConstructor
public class HandshakeAction extends TypedActionHandler<HandshakeRequest, HandshakeResponse> {
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    /**
     * Use case для обработки рукопожатия.
     */
    private final HandshakeUseCasePort handshakeUseCase;

    /**
     * Возвращает тип действия, обрабатываемого этим handler'ом.
     *
     * @return {@link Actions#HANDSHAKE}
     */
    @Override
    public Actions action() {
        return Actions.HANDSHAKE;
    }

    /**
     * Обрабатывает запрос HANDSHAKE от клиента.
     * <p>
     * Логирует запрос и передаёт обработку в {@link HandshakeUseCasePort}.
     * Возвращает ответ с информацией о сервере и подтверждением соединения.
     *
     * @param payload данные рукопожатия от клиента
     * @param ctx контекст клиента с идентификатором
     * @return ответ с информацией о сервере
     */
    @Override
    public HandshakeResponse handle(HandshakeRequest payload, WsClientContext ctx) {
        log.info("Handling HANDSHAKE action for clientId={}", ctx.clientId());
        return handshakeUseCase.handle(payload);
    }


}
