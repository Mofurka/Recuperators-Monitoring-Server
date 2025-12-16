package ru.pss.monitoring.adapters.web.ws.recuperator.sender;

/**
 * Исключение при отправке запроса от сервера к клиенту через WebSocket
 */
public class WsRequestException extends RuntimeException {

    public WsRequestException(String message) {
        super(message);
    }

    public WsRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}

