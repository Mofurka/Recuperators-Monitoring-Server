package ru.pss.monitoring.app.usecase.ws.info;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.pss.monitoring.domain.handlers.InfoUseCasePort;
import ru.pss.monitoring.domain.model.ws.InfoRequest;
import ru.pss.monitoring.domain.model.ws.InfoResponse;
import ru.pss.monitoring.domain.ports.RecuperatorInfoPort;

@Service
@RequiredArgsConstructor
public class InfoUseCase implements InfoUseCasePort {
    private static final Logger log = LoggerFactory.getLogger(InfoUseCase.class);

    private final RecuperatorInfoPort recuperatorInfoPort;

    /**
     * Обрабатывает запрос на сохранение информации о рекуператоре
     *
     * @param clientId идентификатор клиента
     * @param request данные рекуператора
     * @return пустой ответ
     */
    @Override
    public InfoResponse handle(String clientId, InfoRequest request) {
        log.info("Processing INFO request for clientId={}, version={}", clientId, request.version());

        validateRequest(request);

        recuperatorInfoPort.save(clientId, request);

        log.debug("Successfully saved info for clientId={}", clientId);
        return new InfoResponse();
    }

    private void validateRequest(InfoRequest request) {
        if (request.version() == null) {
            throw new IllegalArgumentException("Version cannot be null");
        }
    }
}
