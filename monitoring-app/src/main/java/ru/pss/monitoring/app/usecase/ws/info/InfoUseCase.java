package ru.pss.monitoring.app.usecase.ws.info;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InfoUseCase {



    public InfoResponse handle(InfoRequest payload) {
        return new InfoResponse();
    }
}
