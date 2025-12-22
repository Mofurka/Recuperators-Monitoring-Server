# WebSocket Server-to-Client Request Mechanism

- p.s. Документация, JavaDoc и большинство комментариев написаны нейросетью на основе анализа кода
- Все классы снабжены подробными JavaDoc комментариями для облегчения понимания и поддержки кода

## Обзор

Реализован механизм для отправки запросов от сервера к клиенту через WebSocket с ожиданием ответа.

## Архитектура

### Компоненты

1. **WsRequest<T>** - класс запроса от сервера к клиенту
   - `uuid` - уникальный идентификатор запроса
   - `action` - тип действия/команды
   - `data` - данные запроса

2. **WsRequestSender** - основной компонент для отправки запросов
   - Отправляет запросы клиентам через WebSocket
   - Ожидает ответы с настраиваемым таймаутом
   - Управляет очередью ожидающих ответов

3. **WsRequestException** - исключение при ошибках отправки/получения

4. **SocketMessageHandler** (обновлён)
   - Различает входящие сообщения: запросы от клиента vs ответы на запросы сервера
   - Перенаправляет ответы в WsRequestSender

## Протокол обмена

### Запрос от сервера к клиенту

```json
{
  "uuid": "123e4567-e89b-12d3-a456-426614174000",
  "action": "GET_STATUS",
  "data": {
    "param1": "value1"
  }
}
```

### Ответ от клиента серверу

```json
{
  "uuid": "123e4567-e89b-12d3-a456-426614174000",
  "status": "OK",
  "data": {
    "result": "success"
  }
}
```

Поля `status`:
- `OK` - успешный ответ
- `ERROR` - ошибка на стороне клиента
- `BUSY` - клиент занят

## Использование

### Базовое использование

```java
@Service
@RequiredArgsConstructor
public class MyService {
    private final WsRequestSender requestSender;
    
    public void sendRequestToClient(String clientId) {
        // Простой запрос без данных
        MyResponse response = requestSender.sendAndWait(
            clientId,                   // ID клиента
            "GET_INFO",                 // action
            null,                       // данные запроса (можно null)
            Duration.ofSeconds(5),      // таймаут
            MyResponse.class            // тип ожидаемого ответа
        );
        
        System.out.println("Received: " + response);
    }
}
```

### Запрос с данными

```java
public void sendCommandToClient(String clientId, String command) {
    CommandRequest request = new CommandRequest(command);
    
    CommandResult result = requestSender.sendAndWait(
        clientId,
        "EXECUTE_COMMAND",
        request,                        // данные запроса
        Duration.ofSeconds(10),
        CommandResult.class
    );
    
    if (result.success()) {
        System.out.println("Command output: " + result.output());
    }
}

record CommandRequest(String command) {}
record CommandResult(boolean success, String output, int exitCode) {}
```

### Использование готового WsRequest

```java
public void sendCustomRequest(String clientId) {
    WsRequest<MyData> request = WsRequest.<MyData>builder()
        .action("CUSTOM_ACTION")
        .data(new MyData("value"))
        .build();
    
    MyResponse response = requestSender.sendAndWait(
        clientId,
        request,
        Duration.ofSeconds(5),
        MyResponse.class
    );
}
```

### Обработка ошибок

```java
public void safeRequest(String clientId) {
    try {
        StatusResponse response = requestSender.sendAndWait(
            clientId,
            "GET_STATUS",
            null,
            Duration.ofSeconds(5),
            StatusResponse.class
        );
        
        // Обработка ответа
        
    } catch (WsRequestException e) {
        // Обработка ошибок:
        // - Клиент не найден или соединение закрыто
        // - Таймаут ожидания ответа
        // - Клиент вернул ошибку (status = ERROR)
        // - Другие ошибки
        
        log.error("Request failed: {}", e.getMessage());
    }
}
```

## Пример сервиса

См. `WsRequestService.java` для полного примера использования.

## Мониторинг

```java
@Service
@RequiredArgsConstructor
public class MonitoringService {
    private final WsRequestSender requestSender;
    
    public int getPendingRequestsCount() {
        return requestSender.getPendingRequestsCount();
    }
}
```

## Ограничения и рекомендации

1. **Таймауты**: Всегда устанавливайте разумный таймаут (обычно 5-30 секунд)

2. **Обработка ошибок**: Всегда оборачивайте вызовы в try-catch

3. **Пул потоков**: WsRequestSender использует ScheduledExecutorService с 2 потоками для таймаутов

4. **Закрытие соединений**: При закрытии соединения все ожидающие запросы автоматически отменяются

5. **Уникальность UUID**: Каждый запрос получает уникальный UUID автоматически

6. **Поток выполнения**: Метод `sendAndWait` блокирует поток до получения ответа или таймаута

## Диаграмма последовательности

```
Сервер                     WebSocket                    Клиент
  |                            |                           |
  |--sendAndWait()------------>|                           |
  |   (создаётся Future)       |                           |
  |                            |--WsRequest--------------->|
  |                            |  {uuid, action, data}     |
  |   (ожидание с таймаутом)   |                           |
  |                            |                           |--обработка
  |                            |<-WsResponse---------------|
  |                            |  {uuid, status, data}     |
  |<--Future.complete()--------|                           |
  |   (возврат результата)     |                           |
  |                            |                           |
```
