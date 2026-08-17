# REST, Integration and Testing Interview Prep

[← Назад к общему файлу](java-backend-interview-prep.md)

Цель файла: подготовка по REST, integration, messaging и testing для Java Backend Developer interview.

Фокус: REST basics, HTTP methods/statuses, request/response design, idempotency, pagination, API versioning, sync/async integration, Kafka, RabbitMQ, caching, webhooks, JUnit, Mockito, Spring Boot tests, controller/repository tests и test design.

## Структура файла

1. [REST, Integration & Messaging](#iv-rest-integration--messaging)
   - [REST basics](#1-rest-basics)
   - [HTTP methods](#2-http-methods)
   - [HTTP status codes](#3-http-status-codes)
   - [Request and response design](#4-request-and-response-design)
   - [Idempotency](#5-idempotency)
   - [Pagination, filtering and sorting](#6-pagination-filtering-and-sorting)
   - [API versioning and compatibility](#7-api-versioning-and-compatibility)
   - [Synchronous integration](#8-synchronous-integration)
   - [Asynchronous integration](#9-asynchronous-integration)
   - [Kafka basics](#10-kafka-basics)
   - [RabbitMQ basics](#11-rabbitmq-basics)
   - [Caching basics](#12-caching-basics)
   - [Webhooks and callbacks](#13-webhooks-and-callbacks)
2. [Testing](#v-testing)
   - [Testing basics](#1-testing-basics)
   - [JUnit 5 basics](#2-junit-5-basics)
   - [Mockito](#3-mockito)
   - [Spring Boot testing](#4-spring-boot-testing)
   - [Testing REST controllers](#5-testing-rest-controllers)
   - [Repository and database tests](#6-repository-and-database-tests)
   - [Test design](#7-test-design)

## IV. REST, Integration & Messaging

### 1. REST basics

#### Что такое протокол и HTTP

`Протокол` - набор правил, о которых заранее договорились две стороны, чтобы понимать друг друга: в каком формате передавать данные, в каком порядке и что означает каждая часть сообщения.

В сети протоколы работают слоями, упрощенно:

```text
HTTP - как обмениваться "запрос -> ответ" (application layer)
TCP  - как надежно доставить байты по порядку (transport layer)
IP   - как байты добираются от машины к машине (network layer)
```

`TCP` гарантирует доставку и порядок байт, но ничего не знает про "запросы" и "ресурсы" - это уже задача уровня выше.

`HTTP` (`HyperText Transfer Protocol`) - протокол уровня приложения, который описывает, как клиент и сервер обмениваются сообщениями "запрос - ответ" поверх TCP-соединения.

В HTTP/1.1 запрос и ответ - текстовые сообщения. Упрощенный пример запроса:

```text
GET /api/users/10 HTTP/1.1
Host: example.com
Accept: application/json

```

И ответа:

```text
HTTP/1.1 200 OK
Content-Type: application/json
Content-Length: 27

{"id":10,"name":"Aruzhan"}
```

HTTP определяет:

- формат запроса: method (`GET`/`POST`/...) + URL + headers + пустая строка + body;
- формат ответа: status line (`HTTP/1.1 200 OK`) + headers + body;
- базовую семантику методов и статус-кодов.

Но HTTP не определяет, что означает конкретный URL в конкретном приложении - это уже решение проектировщика API.

Коротко:

```text
Protocol - общее понятие: правила обмена сообщениями (TCP, HTTP, SMTP, FTP - все протоколы).
HTTP     - конкретный протокол уровня приложения для запрос/ответ обмена.
REST     - архитектурный стиль, как осмысленно использовать HTTP для CRUD-операций над ресурсами.
```

#### API and integration styles

`API` - это contract, через который один client или service взаимодействует с другим service.

Пример:

```text
Frontend -> Backend: get user by id
payment-service -> customer-service: get customer data
payment-service -> Kafka: publish PaymentCreated event
```

REST - не единственный способ строить API и integration. Частые варианты:

- `REST` - HTTP API вокруг ресурсов, часто с JSON;
- `RPC` - вызов удаленной операции или метода;
- `SOAP` - XML-based protocol со строгим contract;
- `GraphQL` - клиент сам описывает, какие данные и поля ему нужны;
- `gRPC` - быстрый contract-based RPC, часто для service-to-service communication;
- `Messaging` - асинхронное взаимодействие через Kafka, RabbitMQ или другой broker.

Messaging обычно не является REST. REST - это direct synchronous HTTP request/response:

```text
client -> HTTP request -> service
client <- HTTP response <- service
```

Messaging идет через broker:

```text
producer -> broker/topic/queue -> consumer
```

Например:

```text
payment-service -> Kafka topic payment-events -> notification-service
```

`payment-service` не вызывает `notification-service` напрямую. Он публикует message/event в Kafka или RabbitMQ, а consumer читает его позже.

Иногда broker или gateway может принимать messages через HTTP API. Например:

```text
Service A -> HTTP endpoint -> Kafka
```

Технически первый hop идет через HTTP, но integration style все равно messaging, если основной contract - message/event, broker, topic/queue и producer/consumer.

В backend interview важно не путать эти подходы. REST - это не "любой HTTP endpoint", а конкретный resource-oriented стиль проектирования API.

#### Что такое REST

REST - архитектурный стиль для проектирования HTTP API вокруг ресурсов.

В REST API обычно работают не с действиями в URL, а с ресурсами:

```text
GET    /api/users/10
POST   /api/users
PUT    /api/users/10
DELETE /api/users/10
```

Плохой стиль:

```text
POST /api/createUser
POST /api/deleteUser
```

Такой API больше похож на RPC over HTTP, а не на resource-oriented REST.

#### HTTP-механика vs REST-правила

Важно не путать две разные вещи: сам механизм HTTP-запроса (URL, method, headers, body, query params) и REST как способ его использовать.

`HTTP` дает набор инструментов: любой URL, любой метод, любые headers и body. `HTTP` сам по себе не диктует, что означает конкретный URL - это решает разработчик API.

`REST` - это правила, как осмысленно использовать эти инструменты: URL называет ресурс, а не действие; метод определяет операцию над ресурсом; ответ - представление состояния ресурса.

Возьмем одинаковые "физические" инструменты HTTP - `POST`, URL, JSON body - и используем их по-разному:

```text
RPC-style (не REST):
POST /api/createUser
Body: {"name": "Aruzhan"}

REST-style:
POST /api/users
Body: {"name": "Aruzhan"}
```

Механика запроса одинаковая: тот же метод, тот же протокол, тот же JSON body. Разница только в том, что в первом случае URL описывает действие (`createUser`), а во втором - ресурс (`/users`, коллекция), а смысл "создать" берется из семантики метода `POST`, а не из текста URL.

Коротко: URL/headers/body/params - это HTTP, доступный любому стилю API. REST - это про то, как вы называете URL и что означает метод, плюс дополнительные constraints: stateless, client-server separation, cacheability, uniform interface, layered system.

#### RPC, SOAP and WSDL

`RPC` - подход, где клиент вызывает удаленную процедуру или метод. Фокус не на ресурсе, а на действии:

```text
POST /api/createUser
POST /api/calculateCommission
POST /api/closeAccount
```

REST и HTTP-based RPC оба могут работать через HTTP request на URL. Разница не в наличии URL, а в стиле contract.

REST:

```text
GET  /api/accounts/123
POST /api/accounts
PATCH /api/accounts/123
```

URL описывает resource, а HTTP method описывает действие над resource.

RPC over HTTP:

```text
POST /api/closeAccount
POST /api/calculateCommission
POST /api/transferMoney
```

URL или request body описывает action/method. Часто используется `POST`, а операция зашита в названии endpoint.

Сравнение:

```text
REST:
PATCH /api/accounts/123
body: { "status": "CLOSED" }

RPC-like:
POST /api/closeAccount
body: { "accountId": "123" }
```

Оба варианта могут идти через HTTP URL, но contract отличается:

```text
REST = resource-oriented HTTP API
RPC over HTTP = action-oriented HTTP API
```

RPC over HTTP не всегда плохой. Он может быть нормальным выбором для command-like operations, внутренних API или случаев, где модель "ресурс + HTTP method" выглядит искусственно. Но если API называют REST, обычно ожидают resource-oriented design.

`SOAP` - XML-based protocol для интеграций, часто встречается в enterprise, banking и legacy systems. SOAP messages обычно отправляются поверх HTTP, но сам подход отличается от REST: contract строже, payload XML, операции описываются явно.

`WSDL` - XML-документ, который описывает SOAP service contract:

- какие операции доступны;
- какие request/response messages используются;
- какие типы данных ожидаются;
- где находится endpoint.

По WSDL можно сгенерировать client/server code, поэтому SOAP-интеграции часто contract-first.

Упрощенно:

```text
REST:      resource-oriented HTTP API, often JSON
RPC:       action/method-oriented remote calls
SOAP:      XML protocol with strict contract
WSDL:      contract description for SOAP service
GraphQL:   query language where client requests needed fields
gRPC:      contract-based RPC over HTTP/2 with protobuf
Messaging: asynchronous communication through broker
```

На interview нужно уметь объяснить, что REST, RPC, SOAP, GraphQL, gRPC и messaging - разные стили интеграции. REST не равен "любой HTTP JSON endpoint", а messaging не становится REST только потому, что где-то используется HTTP transport или gateway. SOAP/WSDL все еще могут встречаться в банковских и enterprise-интеграциях.

#### Resource

Resource - сущность или концепция, с которой работает API: user, order, account, payment.

URL должен обозначать ресурс:

```text
/api/users
/api/users/{id}
/api/orders/{id}/items
```

Для вложенных ресурсов важно не делать URL слишком глубокими. Если вложенность растет, часто лучше выделить самостоятельный endpoint с фильтрами.

#### Stateless

REST API должен быть stateless: каждый запрос содержит всю информацию, нужную серверу для обработки.

Например, authentication token отправляется в каждом request, а сервер не должен полагаться на состояние предыдущего request.

Stateless API проще масштабировать горизонтально, потому что любой instance приложения может обработать запрос.

#### Representation

Клиент работает не напрямую с объектом в базе, а с representation ресурса, обычно JSON.

```json
{
  "id": 10,
  "email": "john@example.com",
  "name": "John"
}
```

DTO в API - это representation, а не обязательно копия database entity.

### 2. HTTP methods

#### GET

`GET` получает ресурс и не должен менять состояние сервера.

```text
GET /api/users/10
```

`GET` должен быть safe и idempotent.

#### HEAD

`HEAD` похож на `GET`, но сервер возвращает только headers без response body.

```text
HEAD /api/users/10
```

Это полезно, когда клиенту нужно проверить metadata ресурса: существует ли ресурс, какой `Content-Length`, `ETag`, `Last-Modified`, cache headers.

`HEAD` должен быть safe и idempotent. По смыслу он не должен менять состояние сервера.

#### POST

`POST` обычно создает новый ресурс или запускает операцию, которая не является простой заменой ресурса.

```text
POST /api/users
```

`POST` не считается idempotent по умолчанию: повтор запроса может создать два ресурса.

#### PUT

`PUT` обычно полностью заменяет ресурс по известному URI.

```text
PUT /api/users/10
```

`PUT` idempotent: повтор одного и того же запроса должен привести к тому же итоговому состоянию.

Пример с order и order items:

```text
Order 1 -> many OrderItem
```

Если API принимает полный заказ вместе с пунктами заказа:

```text
PUT /api/orders/10
```

```json
{
  "customerId": 5,
  "items": [
    {
      "id": 100,
      "productId": 1,
      "quantity": 3
    },
    {
      "productId": 2,
      "quantity": 1
    }
  ]
}
```

То contract может означать: привести order в базе к состоянию из request body.

Возможная логика:

```text
item 100 есть в базе -> обновить quantity
item без id -> добавить новый item
item есть в базе, но отсутствует в request -> удалить из order
```

Но новый item при `PUT` требует аккуратного contract, потому что `PUT` должен оставаться idempotent. Повтор одинакового `PUT` не должен создавать duplicate items.

Плохой результат:

```text
1-й PUT -> created item 101
2-й PUT -> created item 102
```

Нормальные варианты contract:

1. Клиент присылает стабильный `id` или `clientItemId`, и backend по нему понимает, что item уже был создан.
2. `PUT /api/orders/{id}` обновляет только существующие items, а новый item без `id` возвращает `400 Bad Request`.
3. Добавление item делается отдельным endpoint:

```text
POST /api/orders/10/items
```

4. Backend делает full replace коллекции items по body, но тогда нужно аккуратно решить, что происходит с ids, audit/history и foreign keys.

Для изменения одного пункта заказа часто понятнее отдельные endpoints:

```text
POST   /api/orders/10/items       - добавить item
PUT    /api/orders/10/items/100   - полностью заменить item
PATCH  /api/orders/10/items/100   - частично изменить item
DELETE /api/orders/10/items/100   - удалить item
```

Interview wording:

```text
Если PUT обновляет весь order как полную representation, новый item в body может означать add.
Но нужно сохранить idempotency: повтор того же PUT не должен создавать duplicate items.
Поэтому API должен явно определить contract: clientItemId, запрет новых items в PUT,
отдельный POST для добавления или full replace коллекции.
```

#### PATCH

`PATCH` частично обновляет ресурс.

```text
PATCH /api/users/10
```

Например, можно изменить только `name`, не отправляя весь объект.

#### DELETE

`DELETE` удаляет ресурс.

```text
DELETE /api/users/10
```

`DELETE` idempotent по смыслу итогового состояния: после первого и повторного вызова ресурс отсутствует. Но response status может отличаться: первый раз `204`, повторно `404`.

#### OPTIONS

`OPTIONS` запрашивает, какие HTTP methods и возможности доступны для ресурса или endpoint.

```text
OPTIONS /api/users/10
```

Response может содержать header `Allow`:

```text
Allow: GET, PUT, DELETE, OPTIONS
```

На практике `OPTIONS` часто встречается в browser CORS preflight requests. Browser перед основным request может отправить `OPTIONS`, чтобы проверить, разрешены ли method, headers и origin.

Для обычного REST API достаточно понимать: `OPTIONS` не выполняет business operation, а используется для проверки возможностей endpoint/CORS.

### 3. HTTP status codes

#### 2xx Success

`200 OK` - успешный запрос с response body.

`201 Created` - ресурс создан. Часто используется после `POST`.

`202 Accepted` - запрос принят, но обработка будет выполнена позже.

`204 No Content` - запрос успешен, response body нет. Часто используется для `DELETE`.

#### 3xx Redirection

`301 Moved Permanently` - ресурс переехал навсегда.

`302 Found` - временный redirect.

Для backend REST interview обычно достаточно понимать, что 3xx связан с redirect/cache semantics и реже используется в JSON API.

#### 4xx Client errors

`400 Bad Request` - некорректный request: синтаксис, validation, неверный формат.

`401 Unauthorized` - пользователь не аутентифицирован или token недействителен.

`403 Forbidden` - пользователь аутентифицирован, но нет прав.

`404 Not Found` - ресурс не найден.

`409 Conflict` - конфликт состояния, например optimistic lock conflict или попытка создать duplicate resource.

`422 Unprocessable Entity` - request синтаксически корректен, но не проходит бизнес-валидацию. Используется не во всех API, иногда вместо него возвращают `400`.

`429 Too Many Requests` - rate limit exceeded.

#### 5xx Server errors

`500 Internal Server Error` - непредвиденная ошибка сервера.

`502 Bad Gateway` - gateway получил некорректный response от upstream.

`503 Service Unavailable` - сервис временно недоступен.

`504 Gateway Timeout` - upstream не ответил вовремя.

Важно не возвращать `500` для ожидаемых бизнес-ошибок вроде "пользователь не найден" или "недостаточно средств".

### 4. Request and response design

#### DTO

Request DTO и response DTO лучше разделять.

```java
public record CreateUserRequest(
        String name,
        String email
) {
}

public record UserResponse(
        Long id,
        String name,
        String email
) {
}
```

Причины:

- request и response часто имеют разные поля;
- в response есть generated fields: `id`, `createdAt`, status;
- в request нельзя принимать server-managed поля;
- проще развивать API без привязки к entity.

#### Naming

В JSON обычно используют единый naming style, например `camelCase`:

```json
{
  "createdAt": "2026-06-22T05:00:00Z"
}
```

Важно не смешивать `snake_case`, `camelCase` и разные форматы дат в одном API без причины.

#### Error response

API должен иметь единый формат ошибок.

Пример:

```json
{
  "code": "USER_NOT_FOUND",
  "message": "User not found",
  "traceId": "7b9d..."
}
```

Для validation errors полезно возвращать список полей:

```json
{
  "code": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "fields": [
    {
      "field": "email",
      "message": "must be a valid email"
    }
  ]
}
```

В production response не должен раскрывать stack trace, SQL, internal class names, secrets или детали инфраструктуры.

#### Date/time format

Для API часто используют ISO-8601:

```text
2026-06-22T05:00:00Z
```

Если это момент времени события, лучше передавать UTC instant или явно указывать timezone.

### 5. Idempotency

#### Что такое идемпотентность

Операция idempotent, если повторное выполнение с теми же данными не меняет итоговое состояние сверх первого выполнения.

Примеры:

- `GET /users/10` - idempotent;
- `PUT /users/10` с тем же body - idempotent;
- `DELETE /users/10` - idempotent по итоговому состоянию;
- `POST /payments` обычно не idempotent без дополнительных механизмов.

#### Зачем это нужно

В распределенных системах клиент может не понять, выполнился запрос или нет:

- timeout;
- network error;
- gateway error;
- connection reset после обработки на сервере.

Если клиент повторит платежный запрос без идемпотентности, можно списать деньги дважды.

#### Idempotency-Key

Для небезопасных операций часто используют idempotency key.

```text
POST /api/payments
Idempotency-Key: 8f7e-...
```

Сервер сохраняет ключ и результат операции. При повторном запросе с тем же ключом возвращает тот же результат, а не выполняет операцию повторно.

Хранить idempotency key бесконечно обычно не нужно: задают TTL, например несколько часов или дней в зависимости от бизнес-процесса.

#### Где нужна идемпотентность

- платежи;
- создание заявок;
- операции с балансом;
- callback/webhook обработчики;
- message consumers;
- imports/synchronization jobs.

### 6. Pagination, filtering and sorting

#### Offset pagination

Простой вариант:

```text
GET /api/orders?page=0&size=20
```

Или:

```text
GET /api/orders?limit=20&offset=0
```

`limit` обычно означает, сколько records вернуть.

`offset` означает, сколько records пропустить.

Например:

```text
limit=20&offset=0   -> первая страница
limit=20&offset=20  -> вторая страница
limit=20&offset=40  -> третья страница
```

Плюсы:

- просто реализовать;
- удобно для UI с номерами страниц.

Минусы:

- большие offset могут быть медленными;
- при изменении данных между запросами возможны дубликаты или пропуски.

#### Cursor/keyset pagination

Cursor pagination использует указатель на последнюю запись.

```text
GET /api/orders?limit=20&cursor=eyJjcmVhdGVkQXQiOiIyMDI2...
```

Или keyset:

```text
GET /api/orders?limit=20&createdBefore=2026-06-22T05:00:00Z
```

Плюсы:

- лучше работает на больших данных;
- стабильнее при вставках новых записей.

Минусы:

- сложнее перейти на произвольную страницу;
- нужен стабильный порядок сортировки.

#### Filtering

Пример:

```text
GET /api/orders?status=PAID&from=2026-01-01&to=2026-06-01
```

Фильтры должны быть понятны и соответствовать индексам/реальным query patterns. Не стоит давать произвольную фильтрацию по всем полям без учета производительности и безопасности.

#### Sorting

Пример:

```text
GET /api/orders?sort=createdAt,desc
```

Важно ограничивать список полей, по которым разрешена сортировка. Иначе можно получить медленные запросы или раскрыть внутренние детали модели.

### 7. API versioning and compatibility

#### Зачем версионировать API

API меняется со временем. Versioning помогает развивать контракт и не ломать существующих клиентов.

Распространенные варианты:

- version in path: `/api/v1/users`;
- version in header: `Accept: application/vnd.company.v1+json`;
- backward-compatible evolution без явной версии.

Достаточно уверенно понимать path versioning и backward compatibility.

#### Backward-compatible changes

Обычно безопаснее:

- добавить новое optional поле в response;
- добавить новый endpoint;
- добавить optional request parameter;
- расширить enum, если клиенты готовы к unknown values.

#### Breaking changes

Опасные изменения:

- удалить поле из response;
- переименовать поле;
- изменить тип поля;
- сделать optional поле обязательным;
- изменить semantics status codes;
- поменять формат даты.

Если breaking change неизбежен, лучше вводить новую версию API и поддерживать старую во время migration period.

### 8. Synchronous integration

#### HTTP clients

Синхронная интеграция означает, что сервис ждет response от другого сервиса.

В Spring-приложениях можно встретить:

- `RestTemplate` - старый blocking client, все еще встречается в проектах;
- `WebClient` - современный client, поддерживает reactive API, но может использоваться и в blocking стиле;
- OpenFeign - declarative HTTP client.

#### Timeouts

У каждого external call должны быть timeouts:

- connection timeout;
- read/response timeout.

Без timeout поток может зависнуть слишком долго и исчерпать thread pool.

#### Retries

Retries полезны для временных ошибок, но опасны без ограничений.

Нужно учитывать:

- retry count;
- backoff;
- retry только для безопасных/idempotent операций;
- не retry бизнес-ошибок `400/403/404`;
- риск усилить нагрузку на падающий сервис.

#### Circuit breaker

Circuit breaker временно прекращает вызовы к проблемному сервису, если ошибок слишком много.

Состояния:

- closed - вызовы идут обычно;
- open - вызовы быстро отклоняются;
- half-open - часть пробных вызовов проверяет, восстановился ли сервис.

Достаточно понимать идею. Детальная настройка Resilience4j - уже ближе к advanced/senior уровню.

#### Fallback

Fallback - запасной сценарий при ошибке зависимости.

Примеры:

- вернуть cached data;
- вернуть degraded response без части данных;
- поставить задачу в очередь;
- показать временную недоступность операции.

Fallback не должен скрывать критичные ошибки там, где нужна строгая consistency.

### 9. Asynchronous integration

#### Зачем нужна асинхронность

Асинхронная интеграция через message broker помогает:

- развязать сервисы по времени;
- сгладить пики нагрузки;
- обработать операцию позже;
- повысить устойчивость к временной недоступности consumer;
- строить event-driven flows.

Пример: после создания заказа сервис публикует событие `OrderCreated`, а notification-service отправляет сообщение пользователю асинхронно.

#### Очередь и topic

Queue обычно распределяет сообщения между consumers: одно сообщение обрабатывает один consumer.

Topic/pub-sub позволяет нескольким независимым subscribers получить одно и то же событие.

В Kafka topic разделен на partitions, а consumer group определяет, как consumers делят partitions между собой.

#### Event vs Command

Event описывает факт, который уже произошел:

```text
OrderCreated
PaymentConfirmed
UserRegistered
```

Command просит выполнить действие:

```text
CreatePayment
SendEmail
ReserveStock
```

Event обычно называют в прошедшем времени, command - в повелительной форме.

### 10. Kafka basics

#### Основные понятия

`Producer` отправляет messages в Kafka.

`Consumer` читает messages.

`Topic` - логическая категория messages.

`Partition` - часть topic. Порядок сообщений гарантируется внутри одной partition, но не между всеми partitions topic.

`Consumer group` - группа consumers, которые совместно читают topic. Одну partition в рамках group читает только один consumer одновременно.

`Offset` - позиция consumer в partition.

#### Partition key

Key определяет, в какую partition попадет message.

Если нужно сохранить порядок событий по одному заказу, используют стабильный key:

```text
key = orderId
```

Тогда события одного заказа попадут в одну partition и будут прочитаны по порядку.

#### Delivery semantics

Важно понимать базовые варианты:

- at-most-once - сообщение может потеряться, но не будет обработано повторно;
- at-least-once - сообщение не должно потеряться, но может быть обработано повторно;
- exactly-once - более сложная гарантия, требует правильной настройки producer/consumer/transactions и не отменяет необходимость думать об идемпотентности бизнес-операции.

На практике consumer часто должен быть idempotent, потому что повторная доставка возможна.

#### Consumer lag

Consumer lag - сколько сообщений consumer group отстает от конца topic.

Большой lag может означать:

- consumer не успевает обрабатывать messages;
- consumer упал;
- слишком мало partitions/consumers;
- downstream dependency тормозит;
- появились тяжелые messages.

#### Retry и DLQ

Если обработка message падает, возможны варианты:

- retry с backoff;
- отправка в retry topic;
- отправка в dead-letter queue/topic;
- ручной разбор проблемных messages.

Нельзя бесконечно ретраить poison message в основном потоке, блокируя всю partition.

### 11. RabbitMQ basics

#### Основные понятия

`Producer` отправляет message.

`Exchange` принимает message и маршрутизирует его.

`Queue` хранит message до обработки.

`Consumer` читает message из queue.

`Binding` связывает exchange и queue.

#### Exchange types

`direct` - routing по точному routing key.

`fanout` - отправляет message во все связанные queues.

`topic` - routing по pattern, например `order.*`.

`headers` - routing по headers.

#### Acknowledgement

Consumer подтверждает успешную обработку через ack.

Если consumer умер до ack, broker может вернуть message в queue и отдать другому consumer.

Как и в Kafka, обработчик должен быть готов к повторной доставке.

#### Пример: Kafka + RabbitMQ вместе в одном flow

Частый практический сценарий в event-driven backend: Kafka и RabbitMQ используются одновременно, каждый под свою задачу. Удобно разобрать его на конкретном потоке, чтобы увидеть разницу между ними не только в теории.

Поток:

```text
order-service
  -> публикует OrderCreatedEvent (KafkaTemplate)
  -> Kafka topic "order.created.v1" (несколько partitions, key = orderId)
        |
        v
notification-service
  -> @KafkaListener читает order.created.v1
  -> idempotency guard по eventId
  -> RabbitTemplate.convertAndSend(exchange, routingKey, command)
        |
        v
mail-service
  -> @RabbitListener читает queue "notification.email"
  -> отправляет письмо
```

Почему именно так, а не наоборот:

- **Kafka используется для domain event** (`OrderCreatedEvent`) - факт "заказ создан" может быть интересен нескольким consumers сразу, важен порядок по `orderId` (поэтому key = orderId, события одного заказа идут в одну partition), и событие может быть replay-нуто позже, если появится новый consumer.
- **RabbitMQ используется для command** (`SendEmailCommand`) - это конкретная задача "отправь именно это письмо", а не факт о домене. Задача должна быть выполнена ровно одним consumer, а не разослана всем.

Такой flow явно показывает типичную проблему consumer redelivery: Kafka guarantees обычно at-least-once, поэтому один и тот же event может прийти повторно. Самый простой способ защититься - idempotency guard по `eventId`:

```java
if (!processedEventIds.add(event.eventId())) {
    log.info("Skipping duplicate event: {}", event.eventId());
    return;
}
```

Важный нюанс: такой guard работает надежно только если он backed durable storage (база данных, Redis), а не in-memory коллекцией процесса. In-memory set не защитит от повторной обработки при перезапуске service или при нескольких инстансах consumer'а.

Топик и очередь обычно настраивают декларативно как Spring beans (`NewTopic` для Kafka, `DirectExchange`/`Queue`/`Binding` для RabbitMQ), а не создают вручную через CLI - так инфраструктура messaging версионируется вместе с кодом.

### 12. Caching basics

#### Зачем нужен cache

Cache хранит результат дорогой операции, чтобы не выполнять ее каждый раз.

Cache может снижать:

- latency;
- нагрузку на database;
- нагрузку на external services.

Типичные кандидаты для cache:

- справочники: currencies, countries, banks, branches;
- настройки и feature flags;
- профили пользователя, если допустима небольшая stale data;
- access rights/permissions с коротким TTL;
- результат внешнего HTTP-вызова;
- expensive read queries;
- rate limit counters;
- OTP/session-like temporary data, если это спроектировано как temporary state.

Плохие кандидаты:

- баланс счета, если нужна строгая актуальность;
- результат платежа, если stale data может привести к ошибочному действию;
- данные без понятной invalidation strategy;
- большие списки без лимитов;
- ошибки внешних сервисов без очень короткого TTL и явного решения.

#### Что обычно используют

В Spring Boot backend часто встречаются:

- Redis - distributed cache и temporary key-value storage;
- Caffeine - быстрый local in-memory cache внутри JVM;
- Ehcache - local/JCache-compatible cache, часто встречается в legacy или enterprise;
- Hazelcast/Infinispan - distributed in-memory data grid;
- Memcached - простой distributed key-value cache, сейчас в Java/Spring проектах встречается реже Redis.

На практике чаще всего достаточно уверенно понимать Redis и local cache вроде Caffeine.

#### Local cache

Local cache находится внутри приложения.

Примеры: Caffeine, in-memory map с ограничениями.

Плюсы:

- очень быстрый;
- не требует network call.

Минусы:

- у каждого instance свой cache;
- сложнее invalidation;
- при restart cache очищается.

Пример use case: редко меняющийся справочник валют внутри одного service instance.

Spring dependency для Caffeine:

```xml
<dependency>
    <groupId>com.github.ben-manes.caffeine</groupId>
    <artifactId>caffeine</artifactId>
</dependency>
```

Пример настройки:

```yaml
spring:
  cache:
    type: caffeine
    cache-names:
      - currencies
    caffeine:
      spec: maximumSize=1000,expireAfterWrite=10m
```

#### Distributed cache

Distributed cache общий для нескольких instances.

Частый пример: Redis.

Плюсы:

- общий cache между instances;
- можно использовать TTL;
- подходит для shared state, rate limits, locks в простых сценариях.

Минусы:

- network latency;
- Redis становится отдельной зависимостью;
- нужно думать о consistency и fallback.

Пример use case: несколько instances `payment-service` читают один и тот же справочник банков. Если один instance прогрел cache, остальные тоже могут использовать эти данные.

Spring dependency для Redis cache:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
```

Пример настройки:

```yaml
spring:
  cache:
    type: redis
  data:
    redis:
      host: localhost
      port: 6379
```

Важно: Redis - это отдельный server/process. Dependency только дает Java client и Spring integration, но не запускает Redis.

#### Spring Cache annotations

Spring Cache дает abstraction поверх разных cache providers: Redis, Caffeine, Ehcache и других.

Чтобы включить caching:

```java
@Configuration
@EnableCaching
public class CacheConfig {
}
```

`@Cacheable` сначала проверяет cache. Если значение есть, method body не выполняется.

```java
@Service
public class CurrencyService {
    @Cacheable(cacheNames = "currencies", key = "#code")
    public CurrencyDto getCurrency(String code) {
        return currencyClient.getCurrency(code);
    }
}
```

Первый вызов:

```text
getCurrency("USD") -> external service -> put to cache
```

Следующий вызов:

```text
getCurrency("USD") -> return from cache
```

`@CacheEvict` удаляет значение из cache, обычно после изменения данных.

```java
@CacheEvict(cacheNames = "currencies", key = "#code")
public void updateCurrency(String code, UpdateCurrencyRequest request) {
    currencyRepository.update(code, request);
}
```

`@CachePut` всегда выполняет method и кладет результат в cache.

```java
@CachePut(cacheNames = "currencies", key = "#result.code")
public CurrencyDto refreshCurrency(String code) {
    return currencyClient.getCurrency(code);
}
```

На interview важно сказать: cache annotation работает через Spring proxy, поэтому self-invocation имеет похожие ограничения, как у `@Transactional`.

#### TTL

TTL - время жизни cache entry.

Слишком короткий TTL снижает пользу cache. Слишком длинный TTL повышает риск stale data.

#### Cache invalidation

Основные подходы:

- TTL-based expiration;
- explicit eviction при изменении данных;
- write-through;
- cache-aside.

Cache-aside:

1. Приложение смотрит в cache.
2. Если miss - читает из database.
3. Кладет результат в cache.
4. Возвращает клиенту.

Spring `@Cacheable` обычно реализует cache-aside pattern за разработчика: сначала lookup в cache, при miss - выполнение method и сохранение результата.

#### Cache pitfalls

- stale data;
- cache stampede, когда много запросов одновременно идут в database после expiration;
- хранение слишком больших объектов;
- отсутствие лимитов памяти;
- caching ошибок без осторожности;
- использование cache как primary source of truth без проектирования.

### 13. Webhooks and callbacks

#### Что это

Webhook - HTTP callback, который внешний сервис вызывает при наступлении события.

Слово `hook` в программировании означает точку, куда можно "подцепиться", чтобы получить реакцию на событие. `Webhook` - это такой hook через web/HTTP.

Технически webhook - обычный HTTP request. Но слово `webhook` описывает роль этого request в интеграции: внешний сервис уведомляет нас о событии через заранее известный URL.

Пример: платежный провайдер отправляет callback о результате платежа.

```text
POST /api/payment-callbacks/provider-x
```

#### Webhook vs polling

Без webhook наш сервис мог бы постоянно спрашивать provider о статусе:

```text
our-service -> provider
GET /payments/123/status
```

Это называется polling.

С webhook provider сам вызывает наш endpoint, когда событие произошло:

```text
provider -> our-service
POST /api/payment-callbacks/provider-x
```

Упрощенно:

```text
Polling: our service repeatedly asks provider for changes.
Webhook: provider calls our service when event happens.
```

#### Отправитель и получатель

Для отправляющей стороны webhook выглядит как обычный outbound HTTP call:

```text
payment-provider -> POST https://our-bank.kz/api/payment-callbacks/provider-x
```

Provider:

1. собирает payload;
2. добавляет headers, signature, timestamp;
3. отправляет HTTP request;
4. получает response;
5. может повторить request, если не получил successful response.

Для принимающей стороны webhook - обычный controller endpoint, но с повышенными требованиями к надежности и безопасности.

Пример Spring Boot controller:

```java
@RestController
@RequestMapping("/api/payment-callbacks")
public class PaymentCallbackController {
    private final PaymentCallbackService paymentCallbackService;

    public PaymentCallbackController(PaymentCallbackService paymentCallbackService) {
        this.paymentCallbackService = paymentCallbackService;
    }

    @PostMapping("/provider-x")
    public ResponseEntity<Void> handleProviderXCallback(
            @RequestHeader("X-Signature") String signature,
            @RequestHeader("X-Timestamp") String timestamp,
            @RequestBody ProviderXPaymentCallback request
    ) {
        paymentCallbackService.handleProviderXCallback(signature, timestamp, request);
        return ResponseEntity.ok().build();
    }
}
```

Controller принимает HTTP request, а основную проверку и бизнес-логику лучше держать в service layer.

Типичный flow:

```text
1. Наш backend создал payment у provider.
2. Provider обработал payment.
3. Provider отправил POST callback на наш endpoint.
4. Controller принял request.
5. Service проверил signature, idempotency, payment id и status transition.
6. Backend обновил payment status.
7. Controller вернул 200 OK.
8. Если provider не получил успешный response, он может повторить callback.
```

#### Что важно проверять

- подпись callback;
- timestamp/nonce для защиты от replay attacks;
- idempotency обработки;
- соответствие payment/order id;
- финальный статус операции;
- логирование trace/correlation id.

#### Повторная доставка

Многие провайдеры повторяют webhook, если не получили успешный response.

Обработчик webhook должен быть idempotent: повторный callback не должен повторно списывать деньги, дублировать уведомления или ломать статус.

## V. Testing

### 1. Testing basics

#### Зачем нужны тесты

Тесты помогают проверять поведение кода и снижать риск регрессий при изменениях.

Важно понимать, что тесты нужны не только для "проверить, что метод работает", но и как safety net для refactoring, bug fixes и развития бизнес-логики.

Хороший тест:

- проверяет observable behavior, а не внутренние детали реализации;
- быстро и стабильно выполняется;
- понятно падает, если поведение сломалось;
- не зависит от порядка запуска других тестов.

#### Unit tests

Unit test проверяет небольшой участок кода изолированно: метод, класс или небольшую группу классов.

Пример: тест сервиса без Spring context, с mocked repository:

```java
class UserServiceTest {
    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserService userService = new UserService(userRepository);

    @Test
    void shouldReturnUserWhenUserExists() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(new User(1L, "John")));

        UserDto result = userService.getUser(1L);

        assertEquals("John", result.name());
    }
}
```

Unit tests обычно быстрые и хорошо подходят для проверки business logic.

#### Integration tests

Integration test проверяет взаимодействие нескольких компонентов:

- service + database;
- controller + Spring MVC;
- repository + real SQL;
- application + external dependency stub.

Такие тесты медленнее unit tests, но лучше ловят ошибки конфигурации, SQL, mappings, transactions и Spring wiring.

#### End-to-end tests

End-to-end test проверяет полный пользовательский или системный flow через все слои.

Например:

1. Клиент отправляет request на создание платежа.
2. Backend сохраняет payment.
3. Отправляет событие.
4. Клиент получает финальный статус.

E2E tests дают высокую уверенность, но обычно дорогие, медленные и хрупкие. Обычно их должно быть меньше, чем unit и integration tests.

#### Test pyramid

Test pyramid - идея, что в проекте обычно должно быть:

- много быстрых unit tests;
- меньше integration tests;
- еще меньше end-to-end tests.

Если большинство проверок находится только в тяжелых E2E tests, feedback loop становится медленным, а failures сложнее диагностировать.

#### Реальный пример отсутствия тестов

На практике встречаются реальные production-сервисы банковского backend, в которых нет ни одного unit/integration теста: нет `src/test/java`, нет зависимостей `junit`/`mockito`/`testcontainers` в `pom.xml`, а Maven build stage в CI явно собирается с `-DskipTests`.

Это не гипотетический "плохой пример", а обычная ситуация в реальных работающих сервисах. На интервью такой кейс полезно уметь обсуждать честно, а не только в терминах "как правильно": отсутствие тестов - технический долг, который увеличивает стоимость каждого изменения (нет быстрой проверки регрессий, вся уверенность держится на manual QA и ручном review), но сервис при этом продолжает работать в production. Хороший ответ на интервью - не "тесты обязательны всегда", а способность объяснить, какие риски это создает и с чего начать покрытие (обычно с самых критичных денежных операций и с уровня unit tests для бизнес-логики, не с E2E).

### 2. JUnit 5 basics

#### @Test

`@Test` помечает test method.

```java
@Test
void shouldCalculateTotalPrice() {
    BigDecimal total = calculator.total(List.of(
            new Item("Book", BigDecimal.valueOf(10)),
            new Item("Pen", BigDecimal.valueOf(2))
    ));

    assertEquals(BigDecimal.valueOf(12), total);
}
```

#### Assertions

Частые assertions:

- `assertEquals`;
- `assertTrue` / `assertFalse`;
- `assertNull` / `assertNotNull`;
- `assertThrows`;
- `assertAll`.

Пример проверки exception:

```java
@Test
void shouldRejectNegativeAmount() {
    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> account.deposit(BigDecimal.valueOf(-10))
    );

    assertEquals("Amount must be positive", exception.getMessage());
}
```

#### BeforeEach и AfterEach

`@BeforeEach` выполняется перед каждым test method.

`@AfterEach` выполняется после каждого test method.

```java
class OrderServiceTest {
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService();
    }
}
```

Не стоит складывать слишком много логики в setup: тест становится сложнее читать, потому что важные данные спрятаны далеко от проверки.

#### Parameterized tests

Parameterized test позволяет прогнать один test method на разных input values.

```java
@ParameterizedTest
@ValueSource(strings = {"", " ", "\t"})
void shouldRejectBlankName(String name) {
    assertThrows(ValidationException.class, () -> validator.validateName(name));
}
```

Это удобно для validation rules, calculations и edge cases.

### 3. Mockito

#### Mock и stub

Mock object имитирует dependency в тесте.

Stub - настройка поведения mock object для конкретного вызова.

```java
when(userRepository.findById(1L))
        .thenReturn(Optional.of(user));
```

Mockito полезен, когда нужно изолировать тестируемую бизнес-логику от database, network, broker или другого внешнего компонента.

#### verify

`verify` проверяет, что dependency была вызвана нужным образом.

```java
verify(notificationService).sendWelcomeEmail(user.getEmail());
```

`verify` особенно полезен для side effects: отправка уведомления, публикация события, вызов внешнего клиента.

Но не стоит проверять каждый внутренний вызов без необходимости. Такой тест начинает повторять implementation и ломается при harmless refactoring.

#### ArgumentCaptor

`ArgumentCaptor` помогает проверить объект, который был передан в mock.

```java
ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

verify(userRepository).save(captor.capture());

User savedUser = captor.getValue();
assertEquals("john@example.com", savedUser.getEmail());
```

Это полезно, когда метод создает новый объект внутри себя и передает его дальше.

#### Common Mockito pitfalls

- мокать class under test вместо dependencies;
- мокать value objects, DTO, entities без необходимости;
- использовать слишком много `verify`;
- строить тест вокруг private implementation details;
- поднимать Spring context там, где достаточно plain unit test.

### 4. Spring Boot testing

#### @SpringBootTest

`@SpringBootTest` поднимает полный Spring application context.

```java
@SpringBootTest
class OrderServiceIntegrationTest {
    @Autowired
    private OrderService orderService;
}
```

Это полезно для проверки wiring, configuration, transactions и взаимодействия нескольких Spring components.

Минус: такие тесты медленнее. Не стоит использовать `@SpringBootTest` для каждого unit test.

#### Test slices

Spring Boot дает test slices, которые поднимают только часть context.

`@WebMvcTest` - тестирует web layer: controllers, MVC infrastructure, serialization, validation.

`@DataJpaTest` - тестирует JPA repositories, entity mappings и database interaction.

`@JsonTest` - тестирует JSON serialization/deserialization.

Slice tests обычно быстрее и точнее показывают, в каком слое проблема.

#### @MockBean

`@MockBean` заменяет bean в Spring context на Mockito mock.

```java
@WebMvcTest(UserController.class)
class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;
}
```

Это удобно, когда controller нужно тестировать отдельно от service layer.

#### Когда нужен Spring context

Spring context нужен, если тест проверяет:

- dependency injection и configuration;
- Spring MVC behavior;
- validation annotations;
- security filters;
- transactions;
- repository mappings;
- application properties.

Если тест проверяет обычную business logic класса, чаще лучше создать объект напрямую и не поднимать Spring.

### 5. Testing REST controllers

#### MockMvc

`MockMvc` позволяет тестировать Spring MVC controllers без запуска real HTTP server.

```java
@WebMvcTest(UserController.class)
class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void shouldReturnUser() throws Exception {
        when(userService.getUser(1L))
                .thenReturn(new UserResponse(1L, "John"));

        mockMvc.perform(get("/api/users/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John"));
    }
}
```

#### Что проверять в controller tests

- status code;
- response body;
- headers, если они важны;
- validation errors;
- mapping path variables и query parameters;
- authentication/authorization behavior, если включен security layer.

Controller test не должен глубоко проверять business logic service layer. Его задача - проверить HTTP contract и web behavior.

#### Validation errors

Для request validation важно проверить не только happy path, но и invalid input.

```java
mockMvc.perform(post("/api/users")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
                {
                  "name": "",
                  "email": "bad-email"
                }
                """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
```

### 6. Repository and database tests

#### @DataJpaTest

`@DataJpaTest` поднимает JPA-related context и обычно работает внутри transaction, которая откатывается после теста.

```java
@DataJpaTest
class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldFindByEmail() {
        userRepository.save(new User("john@example.com"));

        Optional<User> result = userRepository.findByEmail("john@example.com");

        assertTrue(result.isPresent());
    }
}
```

Repository tests полезны для проверки:

- custom queries;
- entity mappings;
- constraints;
- projections;
- optimistic locking;
- migrations compatibility.

#### H2 vs real database

H2 удобен и быстрый, но может отличаться от PostgreSQL/MySQL по SQL dialect, types, indexes, locking и constraints.

Если production использует PostgreSQL, критичные repository/integration tests лучше запускать на PostgreSQL, например через Testcontainers.

#### Testcontainers basics

Testcontainers позволяет поднять real dependency в Docker для тестов.

Пример: PostgreSQL container для integration tests.

Плюсы:

- тест ближе к production database;
- можно проверить реальные SQL features;
- меньше сюрпризов из-за отличий in-memory database.

Минусы:

- тесты медленнее;
- нужен Docker;
- важна аккуратная настройка lifecycle containers.

Достаточно понимать, зачем Testcontainers нужны и когда они лучше H2.

### 7. Test design

#### Arrange, Act, Assert

Популярная структура теста:

1. Arrange - подготовить данные и mocks.
2. Act - вызвать тестируемое действие.
3. Assert - проверить результат.

```java
@Test
void shouldApplyDiscountForPremiumUser() {
    User user = new User(UserType.PREMIUM);
    Order order = new Order(BigDecimal.valueOf(100));

    BigDecimal result = discountService.calculate(user, order);

    assertEquals(BigDecimal.valueOf(90), result);
}
```

Такая структура делает тесты читаемыми и помогает быстро понять сценарий.

#### Test naming

Название теста должно объяснять сценарий и ожидаемый результат.

Хорошие варианты:

```java
shouldReturn404WhenUserNotFound()
shouldRejectPaymentWhenBalanceIsInsufficient()
shouldPublishEventAfterOrderCreated()
```

Плохой вариант:

```java
test1()
testUser()
check()
```

#### Deterministic tests

Тест должен давать одинаковый результат при каждом запуске.

Источники нестабильности:

- real current time;
- random values без fixed seed;
- shared mutable state;
- dependency on test execution order;
- network calls to real external services;
- sleep-based ожидания.

Для времени лучше внедрять `Clock`, а не вызывать `Instant.now()` напрямую внутри business logic.
