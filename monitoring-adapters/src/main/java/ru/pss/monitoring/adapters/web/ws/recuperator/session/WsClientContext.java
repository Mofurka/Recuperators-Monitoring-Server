package ru.pss.monitoring.adapters.web.ws.recuperator.session;

import lombok.Builder;

/**
 * Контекст WebSocket-клиента.
 * <p>
 * Хранит дополнительную информацию о подключённом клиенте,
 * которая может использоваться при обработке сообщений.
 * <p>
 * Текущая версия содержит только идентификатор клиента,
 * но может быть расширена дополнительными полями:
 * <ul>
 *   <li>Роль или уровень доступа клиента</li>
 *   <li>Метаданные клиента (версия, платформа, и т.д.)</li>
 *   <li>Время подключения</li>
 *   <li>Статистика обмена сообщениями</li>
 * </ul>
 *
 * @param clientId уникальный идентификатор клиента
 * @see SessionHolder
 */
@Builder
public record WsClientContext(
        String clientId
) {

}

