package ru.pss.monitoring.adapters.web.ws.recuperator.sender;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.pss.monitoring.adapters.web.ws.recuperator.actions.Actions;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class WsRequestService {
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final WsRequestSender requestSender;

    public StatusResponse requestStatus() {
        try {
            StatusResponse response = requestSender.sendAndWait(
                    "prostoSanya",
                    Actions.CONTACTOR_SWITCH,         // action - тип запроса
                    null,                  // data - данные запроса (null если не нужны)
                    Duration.ofSeconds(60), // timeout
                    StatusResponse.class   // тип ожидаемого ответа
            );

            log.info("Received status from client {}: {}", "prostoSanya", response);
            return response;

        } catch (WsRequestException e) {
            log.error("Failed to get status from client {}: {}", "prostoSanya", e.getMessage());
            throw e;
        }
    }


    // DTO классы для примера

    public record StatusResponse(
            String status,
            long uptime,
            int connections
    ) {}

}

