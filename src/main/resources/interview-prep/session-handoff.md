# Interview Prep Session Handoff

Дата последнего обновления: 2026-08-04.

## Цель

Основной входной файл для подготовки к Java Backend Developer interview:

```text
src/main/resources/interview-prep/java-backend-interview-prep.md
```

Java Core вынесен отдельно, чтобы не прокручивать весь общий материал при повторении Java basics и Multithreading:

```text
src/main/resources/interview-prep/01-java-core.md
```

Spring и Spring Boot вынесены во второй файл:

```text
src/main/resources/interview-prep/02-spring.md
```

Databases & Persistence вынесены в третий файл:

```text
src/main/resources/interview-prep/03-database.md
```

REST/Integration и Testing вынесены в четвертый файл:

```text
src/main/resources/interview-prep/04-rest-testing.md
```

Tools/DevOps/Observability и Architecture вынесены в пятый файл:

```text
src/main/resources/interview-prep/05-devops-architecture.md
```

Spring и Databases раньше были одним файлом `02-spring-database.md`; 2026-07-26 разделены на `02-spring.md` и `03-database.md`, а REST/Testing и DevOps/Architecture сдвинулись на `04-` и `05-` соответственно.

Материал должен быть практичным источником подготовки, а не энциклопедией. Важнее уметь объяснить тему на интервью, показать типичный backend use case, назвать частые ошибки и понимать базовые trade-offs.

## Текущая структура

Текущая структура:

- `01-java-core.md`:
  1. `I. Java Core`
- `02-spring.md`:
  1. `II. Spring & Spring Boot`
- `03-database.md`:
  1. `III. Databases & Persistence`
- `04-rest-testing.md`:
  1. `IV. REST, Integration & Messaging`
  2. `V. Testing`
- `05-devops-architecture.md`:
  1. `VI. Tools, DevOps & Observability Basics`
  2. `VII. Software Engineering & Architecture Basics`
- `java-backend-interview-prep.md`:
  1. ссылка на `01-java-core.md`
  2. ссылка на `02-spring.md` для Spring
  3. ссылка на `03-database.md` для Databases
  4. ссылка на `04-rest-testing.md` для REST/Integration
  5. ссылка на `04-rest-testing.md` для Testing
  6. ссылка на `05-devops-architecture.md` для Tools/DevOps/Observability
  7. ссылка на `05-devops-architecture.md` для Architecture

## Важные решения

- Общий вход и не-Java разделы находятся в `java-backend-interview-prep.md`.
- Java Core / Java basics / Multithreading находятся в `01-java-core.md`.
- Spring / Spring Boot находятся в `02-spring.md`.
- Databases / Persistence находятся в `03-database.md`.
- REST / Integration / Messaging / Testing находятся в `04-rest-testing.md`.
- Tools / DevOps / Observability / Architecture находятся в `05-devops-architecture.md`.
- Не создавать параллельные версии одного и того же материала; если раздел вынесен, редактировать вынесенный файл.
- Не использовать формулировки вроде `для middle` / `мидл`; материал должен быть нейтральным источником подготовки.
- Если нужно добавить углубленную тему, добавлять ее в соответствующий файл, но держать уровень практичным.
- `senior.md` пока не создавать и не начинать, пока пользователь явно не попросит.
- 2026-08-12: `java-backend-interview-prep.md`, `01-05-*.md` должны быть независимы от конкретных внешних проектов (`tj_online-banking`, `online-banking-backend0`, `tj_online-banking-broker-lab`) - не называть их по имени, не ссылаться на их внутреннюю структуру (реальные названия сервисов/топиков/доменов/репозиториев) как на источник примера. Эти проекты можно использовать только "для понимания" - то есть как источник для меня, чтобы вытащить общую практику и переписать ее в общем/вымышленном виде (generic service names типа `payment-service`, `order-service` - это нормально, если это просто иллюстративное название, а не отсылка "вот как сделано в реальном проекте X"). Ретроактивно применено к `04-rest-testing.md` и `05-devops-architecture.md`, где ранее были явные "Пример ... из `<project>`" секции.

## Стиль основного файла

- Кратко, практично, с примерами.
- Объяснять термины простым языком перед углублением.
- Добавлять типичные backend examples и interview wording.
- Не делать материал слишком академичным.
- Не уходить в полноценный senior-level system design без явной просьбы.
- Если пользователь говорит "отрази в файле", сразу редактировать соответствующий файл: Java Core / Multithreading -> `01-java-core.md`, Spring -> `02-spring.md`, Database -> `03-database.md`, REST / Integration / Testing -> `04-rest-testing.md`, Tools / DevOps / Architecture -> `05-devops-architecture.md`.

## Последние крупные изменения

- Java Core вынесен из `java-backend-interview-prep.md` в отдельный файл `01-java-core.md`; в общем файле оставлена ссылка.
- Spring & Spring Boot и Databases & Persistence вынесены из `java-backend-interview-prep.md` в отдельный файл `02-spring-database.md`; в общем файле оставлены ссылки.
- REST & Integration и Testing вынесены из `java-backend-interview-prep.md` в отдельный файл `03-rest-testing.md`; в общем файле оставлены ссылки.
- Tools/DevOps/Observability и Architecture вынесены из `java-backend-interview-prep.md` в отдельный файл `04-devops-architecture.md`; в общем файле оставлены ссылки.
- 2026-07-26: `02-spring-database.md` разделен на `02-spring.md` (Spring & Spring Boot) и `03-database.md` (Databases & Persistence); `03-rest-testing.md` и `04-devops-architecture.md` переименованы в `04-rest-testing.md` и `05-devops-architecture.md`; все ссылки в `java-backend-interview-prep.md` и внутренние cross-links обновлены.
- В Multithreading добавлен `Compare-And-Swap (CAS)` отдельным уровнем (11) перед Atomic classes: механизм CAS, retry loop у `AtomicInteger`, ABA problem, CAS vs `synchronized`.
- В `wait/notify and Lock` добавлено объяснение семантики `wait()`/`notify()`/`notifyAll()` (wait set, повторный захват monitor) и пример bounded queue producer/consumer.
- В Databases добавлен раздел `Views`: обычный view vs materialized view, updatable views, view как security layer.
- В Spring MVC каждая controller annotation (`@RequestMapping`, `@Get/Post/Put/Patch/DeleteMapping`, `@PathVariable`, `@RequestParam`, `@RequestBody`, `@ResponseBody`, `@RequestHeader`, `@CookieValue`) разобрана отдельно с примерами и частыми вопросами (например, `@RequestParam` работает в POST, т.к. это часть URL, а не тела).
- В Isolation levels уточнено, что Dirty/Non-repeatable/Phantom read - это anomalies, а не isolation levels; добавлена таблица-связка isolation level -> какие anomalies допускает, включая PostgreSQL-специфику `REPEATABLE READ`.
- В REST basics добавлен вводный блок "Что такое протокол и HTTP" (перед API and integration styles) и блок "HTTP-механика vs REST-правила" с примером RPC-style vs REST-style на одинаковой HTTP-механике.
- Проанализирован `tj_online-banking-broker-lab`: в Kafka/RabbitMQ добавлен реальный пример совместного использования (`payment-service` -> Kafka event -> `notification-service` -> RabbitMQ command -> `mail-service`), включая in-memory idempotency guard и почему event идет через Kafka, а command - через RabbitMQ; в Testing basics добавлен честный пример реального банковского backend без единого теста; в DevOps добавлен третий real-project пример CI/CD (`.template.yml` shared job templates, path-based triggers, manual-gated prod deploy, production-hardened Dockerfile, encrypted Config Server).
- В Java Core расширены темы: `JRE` vs `JVM`, runtime memory JVM, heap/stack, `GC Roots`, reachable objects, `String Pool`, `new String`, pass-by-value, `hashCode`, `synchronized` vs `volatile`.
- В ООП добавлено определение ООП, связь 4 принципов ООП с `SOLID`, а также уточнение: `SOLID` не то же самое, что базовые принципы ООП.
- В generics объяснен принцип `PECS`: `? extends` для producer/read, `? super` для consumer/write.
- В Spring добавлены пояснения по beans, stereotype annotations, `@Component`, `@Service`, `@Repository`, `@Controller`, `@RestController`, `@ComponentScan`, `@SpringBootApplication`, `@EnableAutoConfiguration`.
- В REST/Integration расширены REST basics, RPC, SOAP, WSDL, HEAD/OPTIONS, webhooks/callbacks.
- В Redis добавлены key-value explanation, in-memory RAM, key type, TTL examples и production-like TTL ranges.
- В Databases расширены ORM/JPA/Hibernate, pagination, `LIMIT`/`OFFSET`, NoSQL/key-value/document distinctions.
- В Maven/Gradle добавлен подробный разбор Maven sidebar: lifecycle phases, plugins, dependencies.
- Добавлен подробный разбор примерного multi-module `pom.xml`: `parent`, `modules`, `properties`, `dependencies`, `build/plugins`, `spring-boot-maven-plugin`, `flyway-maven-plugin`.
- В Docker добавлено объяснение `docker-compose` как альтернативы ручному запуску нескольких `docker run`.
- В CI/CD добавлен разбор `projects/tj_online-banking`: GitLab CI, `.template.yml`, service `ci.yml`, Maven build, Docker build/push, Kubernetes deploy, Nexus.
- В CI/CD добавлен разбор `projects/online-banking-backend0`: явный pipeline config не найден, но есть Maven/Nexus/Docker/config-service признаки вероятного внешнего CI/CD.
- В Microservices добавлено: microservices vs Feign vs Spring Cloud, что используется в проектах (`OpenFeign`, `Config Server`, Spring Cloud BOM, частично LoadBalancer).
- Обсуждали AWS: в текущих проектах явных AWS-признаков не видно; больше похоже на private/on-prem infrastructure: GitLab CI, Nexus, Kubernetes, Config Server, Graylog.
- 2026-08-04: раздел `14. Multithreading and Concurrency Basics` в `01-java-core.md` переструктурирован по просьбе пользователя (был непонятен). Вместо 13 разрозненных "Уровень N" - вводный блок "Зачем это нужно на бэкенде" + 12 пронумерованных тематических блоков (process/thread/concurrency -> Runnable/Callable/Future -> shared mutable state/race condition -> synchronized -> volatile -> synchronized vs volatile -> wait/notify/Lock -> ExecutorService -> CompletableFuture -> CAS -> atomic classes/concurrent collections -> deadlock/pitfalls). Содержание не потеряно, убраны повторяющиеся "Коротко"-врезки и дублирующиеся объяснения одних и тех же идей.
- 2026-08-12: в `04-rest-testing.md` пробовали добавить в `10. Kafka basics` подраздел с разбором отдельного package `kafkalab` (6 levels: basic send, partition key, consumer groups, manual ack, retry+DLT, batch listener) из `tj_online-banking-broker-lab`. Пользователь попросил убрать: см. новое правило в "Важные решения" про независимость файлов от структуры внешних проектов.

## Удаленные разделы

- Из Testing удален подраздел `Что не нужно тестировать`.
- Из Integration удален `Common integration pitfalls`.
- Из Observability удален `Common operational pitfalls`.
- Из Architecture удалены:
  - `Code quality basics`;
  - `Clean code basics`;
  - `Refactoring basics`;
  - `Layered architecture`;
  - `DTO, entity and domain boundaries`;
  - `Coupling and cohesion`.

После удаления Architecture сейчас начинается с:

1. `Design patterns basics`
2. `Monolith vs microservices basics`

## Последние вопросы пользователя

- Пользователь уточнял GC reachability: объект обычно в heap, reference может лежать в stack/static/JNI/etc.; GC идет по цепочке references от GC Roots.
- Пользователь уточнял SOLID: это design principles, не то же самое, что 4 принципа ООП.
- Пользователь уточнял `String Pool`: не все строки в pool; `new String("java")` создает отдельный heap object, literal находится в pool.
- Пользователь уточнял `? extends` / `? super`: объяснять через `Producer Extends, Consumer Super`.
- Пользователь уточнял Spring stereotype annotations: stereotype означает роль класса для Spring component scanning.

## Практика работы с соседними проектами

Для фактического разбора использовать локальные проекты:

```text
C:\Users\eleuzhans\Desktop\freedom\projects\projects\tj_online-banking
C:\Users\eleuzhans\Desktop\freedom\projects\projects\online-banking-backend0
C:\Users\eleuzhans\Desktop\freedom\projects\projects\tj_online-banking-broker-lab
```

`tj_online-banking-broker-lab` - это тот же тип production monorepo (`online-banking-taj`, Freedom Bank Tajikistan), что и `tj_online-banking`, но с отдельной веткой-лабораторией (`BROKER_LAB.md`) для практики Kafka/RabbitMQ/Redis/MongoDB поверх реального `payment-service`. "Broker" в названии - про message broker, не про финансового брокера.

Важно:

- В `online-banking-backend0` есть незакоммиченные изменения пользователя; не трогать их.
- При поиске использовать `rg`.
- Если нужно анализировать CI/CD, сначала смотреть реальные `.gitlab-ci.yml`, `ci.yml`, `.template.yml`, `Dockerfile`, `k8s*.yml`, `pom.xml`.
- Не делать вывод "это AWS", если в конфиге видны только внутренние домены/IP, Nexus, Kubernetes, Graylog.
