package ru.pss.monitoring.adapters.web.ws.recuperator.sender;

/**
 * Исключение при отправке запроса от сервера к клиенту через WebSocket.
 * <p>
 * Выбрасывается в следующих случаях:
 * <ul>
 *   <li>Клиент не найден или соединение закрыто</li>
 *   <li>Превышен таймаут ожидания ответа</li>
 *   <li>Клиент вернул ошибку (status = ERROR)</li>
 *   <li>Ошибка при сериализации/десериализации данных</li>
 *   <li>Другие ошибки отправки или получения ответа</li>
 * </ul>
 */
public class WsRequestException extends RuntimeException {

    /**
     * Создаёт исключение с указанным сообщением
     *
     * @param message текст сообщения об ошибке
     */
    public WsRequestException(String message) {
        super(message);
    }

    /**
     * Создаёт исключение с указанным сообщением и причиной
     *
     * @param message текст сообщения об ошибке
     * @param cause причина исключения
     */
    public WsRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}

