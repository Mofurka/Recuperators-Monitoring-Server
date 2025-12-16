package ru.pss.monitoring.adapters.web.ws.recuperator.actions;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ru.pss.monitoring.adapters.persistence.jpa.JpaRecuperatorInfoRepository;
import ru.pss.monitoring.adapters.persistence.mapper.RecuperatorInfoMapper;
import ru.pss.monitoring.adapters.persistence.mapper.RecuperatorStateMapper;
import ru.pss.monitoring.adapters.web.ws.recuperator.handler.TypedActionHandler;
import ru.pss.monitoring.adapters.web.ws.recuperator.session.WsClientContext;
import ru.pss.monitoring.app.usecase.ws.info.InfoRequest;

@Component
@RequiredArgsConstructor
public class InfoAction extends TypedActionHandler<InfoRequest, Void> {
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final RecuperatorInfoMapper recuperatorInfoMapper;
    private final JpaRecuperatorInfoRepository recuperatorInfoRepository;
    @Override
    public String action() {
        return "INFO";
    }

    @Override
    public Void handle(InfoRequest payload, WsClientContext ctx) {
        log.info("Handling INFO action for clientId={}", ctx.clientId());
        log.info("Received InfoRequest: {}", payload);
        var entity = recuperatorInfoMapper.toEntity(payload, ctx.clientId());
        log.info("Mapped RecuperatorInfoEntity: {}", entity);
        recuperatorInfoRepository.save(entity);
        return null;
    }
}
