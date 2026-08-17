# Spring Interview Prep

[← Назад к общему файлу](java-backend-interview-prep.md)

Цель файла: подготовка по Spring и Spring Boot для Java Backend Developer interview.

Фокус: Spring Core, IoC/DI, аннотации, bean lifecycle/scopes, Spring Boot, Spring MVC, JPA/Hibernate, transactions, Spring Security basics. Файл вынесен отдельно от Databases, чтобы Spring topics можно было читать без прокрутки материала по SQL/NoSQL.

## Структура файла

1. [Spring Core: IoC, DI, Bean](#1-spring-core-ioc-di-bean)
2. [Основные Spring-аннотации](#2-основные-spring-аннотации)
3. [Bean lifecycle](#3-bean-lifecycle)
4. [Bean scopes](#4-bean-scopes)
5. [Spring Boot](#5-spring-boot)
6. [Spring MVC](#6-spring-mvc)
7. [Spring Data JPA and Hibernate](#7-spring-data-jpa-and-hibernate)
8. [Transactions](#8-transactions)
9. [Spring Security basics](#9-spring-security-basics)

## II. Spring & Spring Boot

### 1. Spring Core: IoC, DI, Bean

#### IoC

`Inversion of Control` - принцип, при котором управление созданием объектов и связыванием зависимостей передается контейнеру.

Без IoC объект сам создает зависимости:

```java
class OrderService {
    private final PaymentClient paymentClient = new PaymentClient();
}
```

Со Spring объект получает зависимость извне:

```java
class OrderService {
    private final PaymentClient paymentClient;

    OrderService(PaymentClient paymentClient) {
        this.paymentClient = paymentClient;
    }
}
```

Такой код проще тестировать, расширять и конфигурировать.

#### Spring container

Spring container - часть Spring Framework, которая создает objects, хранит их как beans, внедряет зависимости и управляет их lifecycle.

Упрощенно:

```text
Spring container:
  1. читает configuration;
  2. находит bean definitions;
  3. создает bean objects;
  4. связывает dependencies;
  5. вызывает lifecycle callbacks;
  6. отдает готовые beans приложению.
```

Bean definitions могут появляться не только из `@Configuration` classes.

Основные источники:

```text
1. @Configuration + @Bean methods
2. component scanning: @Component, @Service, @Repository, @Controller, @RestController
3. Spring Boot auto-configuration
4. imported configuration / starters / infrastructure
```

Например:

```java
@Service
public class PaymentService {
}
```

Этот class не находится внутри `@Configuration`. Но если он лежит в package, который попадает под `@ComponentScan`, Spring найдет его при старте приложения и создаст bean definition.

Упрощенно:

```text
@SpringBootApplication
  -> включает @ComponentScan
  -> Spring сканирует package приложения и subpackages
  -> находит classes с @Component/@Service/@Repository/@Controller
  -> создает bean definitions
  -> создает bean objects
  -> внедряет dependencies
```

Пример структуры:

```text
tj.freedom.payment
+-- PaymentApplication
+-- service
|   +-- PaymentService @Service
+-- repository
|   +-- PaymentRepository @Repository
+-- controller
    +-- PaymentController @RestController
```

Если `PaymentApplication` находится в package `tj.freedom.payment`, Spring Boot по умолчанию сканирует этот package и все subpackages. Поэтому `PaymentService`, `PaymentRepository`, `PaymentController` станут beans.

`@Configuration` нужен, когда developer хочет явно описать bean вручную:

```java
@Configuration
public class PaymentConfig {

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
```

Коротко:

```text
@Configuration + @Bean = ручное объявление bean.
@Component/@Service/@Repository/... = автоматическое обнаружение bean через component scanning.
Auto-configuration = Spring Boot сам добавляет типичные infrastructure beans.
```

Например, если есть service:

```java
@Service
public class OrderService {
    private final PaymentClient paymentClient;

    public OrderService(PaymentClient paymentClient) {
        this.paymentClient = paymentClient;
    }
}
```

Spring container:

1. находит `OrderService` через component scanning;
2. понимает, что для constructor нужен `PaymentClient`;
3. находит или создает bean `PaymentClient`;
4. создает `OrderService` и передает dependency в constructor;
5. хранит готовый `OrderService` как Spring bean.

Container реализует IoC: не `OrderService` управляет созданием dependencies, а Spring container.

#### DI

`Dependency Injection` - способ передать объекту его зависимости.

Основные варианты DI:

- constructor injection;
- setter injection;
- field injection.

Для production-кода обычно предпочтителен constructor injection:

```java
@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final PaymentClient paymentClient;

    public OrderService(OrderRepository orderRepository,
                        PaymentClient paymentClient) {
        this.orderRepository = orderRepository;
        this.paymentClient = paymentClient;
    }
}
```

Преимущества constructor injection:

- зависимости явно видны;
- можно использовать `final` поля;
- объект нельзя создать в неполном состоянии;
- проще писать unit-тесты без Spring-контекста.

Field injection через `@Autowired` короче, но скрывает зависимости, усложняет тестирование и не позволяет сделать поля `final`.

#### Bean

`Bean` - объект, который создан и управляется Spring IoC container.

Bean можно зарегистрировать через stereotype annotation:

```java
@Service
public class UserService {
}
```

`@Component` - базовая stereotype annotation. `@Service`, `@Repository`, `@Controller` и `@RestController` тоже являются component stereotypes: Spring может найти такие классы при component scanning и создать для них beans.

Или через `@Bean` в configuration class:

```java
@Configuration
public class AppConfig {
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
```

`@Bean` удобно использовать для объектов из сторонних библиотек или для явной настройки.

#### ApplicationContext

`ApplicationContext` - основной Spring container interface, через который приложение работает с beans и infrastructure Spring.

Он умеет:

- хранить bean definitions;
- создавать и отдавать beans;
- внедрять dependencies;
- управлять lifecycle beans;
- читать environment/properties;
- публиковать application events;
- работать с resources;
- поддерживать internationalization через messages.

В Spring Boot `ApplicationContext` создается при запуске приложения.

```java
SpringApplication.run(PaymentServiceApplication.class, args);
```

Упрощенно это означает:

```text
создать ApplicationContext
прочитать configuration
создать beans
запустить embedded web server, если это web application
```

Можно получить bean из context вручную:

```java
ApplicationContext context = SpringApplication.run(App.class, args);
OrderService orderService = context.getBean(OrderService.class);
```

Но в обычном application code так почти не делают. Обычно зависимости получают через constructor injection:

```java
@Service
public class OrderFacade {
    private final OrderService orderService;

    public OrderFacade(OrderService orderService) {
        this.orderService = orderService;
    }
}
```

Важно понимать: `ApplicationContext` - это Spring container в практическом смысле. Он хранит и управляет beans, а application code обычно не дергает его напрямую.

### 2. Основные Spring-аннотации

#### Stereotype annotations

`@Component` - базовая аннотация для Spring-managed component.

`@Service` - компонент бизнес-логики. Технически почти то же самое, что `@Component`, но лучше выражает роль класса.

`@Repository` - компонент доступа к данным. Дополнительно участвует в translation persistence exceptions в Spring.

`@Controller` - MVC controller, обычно возвращает view.

`@RestController` - объединяет `@Controller` и `@ResponseBody`, поэтому методы возвращают данные прямо в HTTP response body, обычно JSON.

#### Configuration annotations

`@Configuration` - класс с bean definitions.

`@Bean` - метод, результат которого регистрируется как bean.

`@ComponentScan` - указывает, где Spring должен искать classes с `@Component`, `@Service`, `@Repository`, `@Controller`, `@Configuration` и другими component annotations.

`@SpringBootApplication` уже включает `@ComponentScan`.

По умолчанию Spring Boot сканирует package, где находится application class, и все его subpackages. Это не обязательно весь module и не весь classpath.

Пример:

```java
package kz.banking.payment;

@SpringBootApplication
public class PaymentServiceApplication {
}
```

Spring будет сканировать:

```text
kz.banking.payment
kz.banking.payment.controller
kz.banking.payment.service
kz.banking.payment.repository
kz.banking.payment.config
```

Но классы в соседнем или внешнем package Spring по умолчанию не найдет:

```text
kz.banking.common
kz.other.notification
```

Если нужно добавить другие packages, можно указать их явно:

```java
@SpringBootApplication(scanBasePackages = {
        "kz.banking.payment",
        "kz.banking.common"
})
public class PaymentServiceApplication {
}
```

Практическое правило: main application class лучше держать в корневом package приложения, чтобы controllers, services, repositories, configs и clients лежали ниже него и попадали в component scanning естественно.

`@SpringBootApplication` включает в себя:

- `@Configuration`;
- `@EnableAutoConfiguration`;
- `@ComponentScan`.

#### EnableAutoConfiguration

`@EnableAutoConfiguration` включает Spring Boot auto-configuration.

Идея: Spring Boot смотрит на classpath, properties и уже объявленные beans, а потом автоматически создает типичные infrastructure beans.

Пример: если в dependencies есть `spring-boot-starter-web`, Spring Boot понимает, что это web application, и настраивает:

- embedded web server, например Tomcat;
- Spring MVC infrastructure;
- `DispatcherServlet`;
- JSON serialization через Jackson, если Jackson есть в classpath;
- default error handling.

Если есть `spring-boot-starter-data-jpa`, database driver и datasource properties, Spring Boot может настроить:

- `DataSource`;
- JPA/Hibernate infrastructure;
- `EntityManagerFactory`;
- `TransactionManager`;
- Spring Data repositories support.

Если есть `spring-boot-starter-data-redis`, Spring Boot может создать Redis-related beans на основе properties:

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
```

Auto-configuration обычно работает через conditions:

- class есть в classpath;
- property включена или имеет нужное значение;
- bean еще не объявлен вручную;
- application type подходит, например web/non-web.

Важный принцип: user-defined beans usually win. Если разработчик сам объявил bean, auto-configuration часто отступает и не создает дефолтный bean.

Пример:

```java
@Bean
public ObjectMapper objectMapper() {
    return new ObjectMapper().findAndRegisterModules();
}
```

Если такой `ObjectMapper` объявлен явно, Spring Boot не должен создавать конкурирующий default `ObjectMapper` в обычном сценарии.

Иногда auto-configuration нужно отключить:

```java
@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
public class PaymentServiceApplication {
}
```

Так делают, если dependency есть в classpath, но конкретная auto-configuration приложению не нужна.

Важно понимать: `@EnableAutoConfiguration` не "магия", а набор готовых conditional configurations. Spring Boot пытается настроить стандартную infrastructure по dependencies и properties, а разработчик может переопределить или отключить часть этой настройки.

#### Injection annotations

`@Autowired` - внедрение зависимости по типу. В современных Spring-приложениях при одном constructor его можно не писать.

`@Qualifier` - уточняет, какой bean внедрить, если кандидатов несколько.

```java
public NotificationService(@Qualifier("emailSender") MessageSender sender) {
    this.sender = sender;
}
```

`@Primary` - задает bean по умолчанию, если есть несколько кандидатов одного типа.

`@Value` - внедряет значение из properties или environment.

```java
@Value("${app.retry-count}")
private int retryCount;
```

Для группы настроек лучше использовать `@ConfigurationProperties`, потому что это типобезопаснее и удобнее тестировать.

### 3. Bean lifecycle

Жизненный цикл bean в упрощенном виде:

1. Spring создает объект.
2. Внедряет зависимости.
3. Вызывает aware callbacks, если bean реализует специальные interfaces.
4. Вызывает `BeanPostProcessor` before initialization.
5. Вызывает initialization callbacks.
6. Вызывает `BeanPostProcessor` after initialization.
7. Bean используется приложением.
8. При shutdown вызываются destroy callbacks.

Проще: bean lifecycle - это путь объекта от "обычного Java object" до "готового Spring bean", который можно внедрять в controllers/services.

Пример:

```java
@Service
public class PaymentService {

    public PaymentService() {
        System.out.println("constructor");
    }

    @PostConstruct
    public void init() {
        System.out.println("init");
    }

    @PreDestroy
    public void close() {
        System.out.println("destroy");
    }
}
```

Что происходит:

```text
1. Spring нашел bean definition
   Например через @Service, @Bean или autoconfiguration.

2. Spring создает объект
   Вызывает constructor.

3. Spring внедряет dependencies
   Через constructor, fields или setters.

4. Spring дает bean доступ к container infrastructure
   Например если bean реализует ApplicationContextAware.
   В обычном backend-коде это встречается редко.

5. BeanPostProcessor before initialization
   Spring infrastructure может обработать bean до init.

6. Initialization callbacks
   Вызывается @PostConstruct, InitializingBean.afterPropertiesSet()
   или initMethod у @Bean.

7. BeanPostProcessor after initialization
   Здесь часто создаются proxies.
   Например @Transactional, @Async, @Cacheable могут работать через proxy.

8. Bean готов
   Его можно внедрять в другие beans и использовать.

9. Shutdown
   При остановке context вызываются @PreDestroy, DisposableBean.destroy()
   или destroyMethod у @Bean.
```

Коротко для интервью:

```text
constructor -> dependencies -> @PostConstruct -> proxy creation -> bean is ready -> @PreDestroy on shutdown
```

Практический смысл:

- constructor - минимальная инициализация объекта;
- dependency injection - Spring передает зависимости;
- `@PostConstruct` - init после внедрения зависимостей;
- proxy - Spring добавляет поведение вроде transactions/cache/async;
- `@PreDestroy` - закрыть ресурсы перед shutdown.

Важный нюанс: `@Transactional`, `@Async`, `@Cacheable` часто работают через proxy, который создается Spring infrastructure после создания bean.

```text
PaymentService object
        |
        v
Transactional proxy
        |
        v
другие beans получают proxy как PaymentService
```

В обычном backend-коде чаще всего нужно знать `@PostConstruct`, `@PreDestroy` и то, что proxy-based features вроде `@Transactional` начинают работать не в constructor, а когда bean уже создан и обернут Spring infrastructure.

#### Initialization

Варианты выполнить код после создания bean:

```java
@PostConstruct
public void init() {
    // initialization logic
}
```

Или:

```java
@Bean(initMethod = "init")
public SomeClient someClient() {
    return new SomeClient();
}
```

#### Destroy

Варианты выполнить код при уничтожении bean:

```java
@PreDestroy
public void close() {
    // release resources
}
```

Или:

```java
@Bean(destroyMethod = "close")
public SomeClient someClient() {
    return new SomeClient();
}
```

#### BeanPostProcessor

`BeanPostProcessor` позволяет вмешаться в создание bean до и после initialization. На этом механизме основана часть Spring-инфраструктуры, например обработка annotations и создание proxies.

Важно понимать, что многие Spring-возможности работают не магически, а через container lifecycle и post-processors.

### 4. Bean scopes

#### singleton

`singleton` - scope по умолчанию. На один Spring container создается один экземпляр bean.

Важно: singleton bean не означает Java Singleton pattern. Это один объект в рамках Spring context, а не глобальный singleton в JVM.

Singleton beans должны быть stateless или потокобезопасными, потому что один экземпляр используется разными request threads.

Обычно один запущенный Spring Boot application имеет один основной Spring container, то есть один `ApplicationContext`.

Упрощенно:

```text
java process
+-- Spring Boot application
    +-- ApplicationContext / Spring container
        +-- UserService singleton bean
        +-- PaymentService singleton bean
        +-- OrderController singleton bean
```

Поэтому для обычного Spring Boot backend:

```text
singleton scope = один экземпляр bean на один запущенный application instance.
```

Пример:

```java
@Service
public class PaymentService {
}
```

В одном запущенном `payment-service` обычно будет один объект `PaymentService`, и его будут использовать разные request threads.

Если запустить два экземпляра приложения, например два Docker containers, это уже два разных Spring containers:

```text
payment-service container 1
+-- ApplicationContext
    +-- PaymentService bean #1

payment-service container 2
+-- ApplicationContext
    +-- PaymentService bean #2
```

В одной JVM теоретически можно создать несколько `ApplicationContext`, но в обычном Spring Boot backend чаще есть один основной context.

#### prototype

`prototype` - Spring создает новый экземпляр при каждом запросе bean из container.

Spring создает prototype bean и внедряет зависимости, но не управляет полным lifecycle после выдачи объекта так же полно, как для singleton.

#### web scopes

В web-приложениях есть дополнительные scopes:

- `request` - один bean на HTTP request;
- `session` - один bean на HTTP session;
- `application` - один bean на ServletContext.

Для REST backend чаще всего используются singleton beans. Request/session scopes нужны реже и должны применяться осознанно.

### 5. Spring Boot

#### Что дает Spring Boot

Spring Boot упрощает создание production-ready Spring-приложений.

Основные возможности:

- autoconfiguration;
- starters;
- embedded server;
- externalized configuration;
- profiles;
- actuator;
- удобный запуск как обычного Java-приложения.

#### Autoconfiguration

Autoconfiguration настраивает beans на основе classpath, properties и уже существующих beans.

Например, если в classpath есть `spring-boot-starter-web`, Spring Boot настраивает web infrastructure: embedded Tomcat, Spring MVC, Jackson и related beans.

`Classpath` - это список мест, где JVM и Spring ищут classes во время запуска приложения.

Проще:

```text
classpath = твой compiled code + подключенные jar libraries
```

Например, в Spring Boot приложении туда попадают:

```text
target/classes
spring-web.jar
spring-webmvc.jar
jackson-databind.jar
tomcat-embed-core.jar
hibernate-core.jar
postgresql.jar
...
```

Когда проект подключает dependency, Maven/Gradle скачивает нужные libraries, и их classes оказываются в classpath.

Например:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

Этот starter подтягивает web-related jars. После этого Spring Boot видит в classpath classes Spring MVC, Jackson и embedded Tomcat.

Упрощенно autoconfiguration рассуждает так:

```text
Есть DispatcherServlet? -> можно настроить Spring MVC.
Есть ObjectMapper?      -> можно настроить JSON через Jackson.
Есть Tomcat classes?    -> можно поднять embedded Tomcat.
```

Autoconfiguration использует conditional annotations:

- `@ConditionalOnClass` - класс есть в classpath;
- `@ConditionalOnMissingBean` - пользователь еще не объявил свой bean;
- `@ConditionalOnProperty` - property имеет нужное значение;
- `@ConditionalOnWebApplication` - приложение является web application.

Если разработчик объявляет свой bean, autoconfiguration часто отступает из-за `@ConditionalOnMissingBean`.

#### Starters

Starter - удобная dependency, которая подтягивает готовый набор dependencies для типичного сценария.

Термины рядом:

```text
dependency = то, что проект подключает в Maven/Gradle
library    = jar/code, который эта dependency приносит
```

На практике в разговоре часто говорят "starter подтягивает libraries" или "starter подтягивает dependencies" - смысл почти один: проект получает нужные jar-файлы и integration code через dependency management.

Starter сам тоже является dependency. Но его главная роль - подтянуть набор transitive dependencies, а они уже приносят много `.jar` files в classpath.

Пример:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

Разработчик подключает одну dependency - `spring-boot-starter-web`, но Maven/Gradle подтягивает через нее другие dependencies:

```text
spring-boot-starter-web
+-- spring-web
+-- spring-webmvc
+-- spring-boot-starter-tomcat
|   +-- embedded Tomcat jars
+-- spring-boot-starter-json
|   +-- Jackson jars
+-- other Spring/Boot dependencies
```

Коротко:

```text
starter dependency     = удобная dependency-пакет.
transitive dependencies = зависимости, которые она подтягивает.
libraries / jars        = код, который реально появляется в classpath.
```

Примеры:

- `spring-boot-starter-web`;
- `spring-boot-starter-data-jpa`;
- `spring-boot-starter-security`;
- `spring-boot-starter-validation`;
- `spring-boot-starter-test`;
- `spring-boot-starter-actuator`.

Starter не содержит всю логику сам по себе. Он в основном подключает согласованный набор dependencies/libraries и включает autoconfiguration.

Точный набор transitive dependencies зависит от версии Spring Boot, но для интервью полезно понимать типичную картину.

`spring-boot-starter-web` - для классического REST/Web MVC приложения.

Обычно подтягивает:

- Spring MVC;
- embedded Tomcat как servlet container по умолчанию;
- Jackson для JSON serialization/deserialization;
- validation/web infrastructure и базовые Spring Boot dependencies.

Что это дает на практике:

- можно писать `@RestController`;
- HTTP request попадает в `DispatcherServlet`;
- JSON body автоматически превращается в DTO через Jackson;
- приложение можно запустить как executable jar со встроенным Tomcat.

`spring-boot-starter-data-jpa` - для работы с relational database через JPA.

Обычно подтягивает:

- Spring Data JPA;
- Hibernate как JPA provider по умолчанию;
- Spring ORM;
- transaction infrastructure.

Что это дает на практике:

- можно писать `JpaRepository`;
- использовать `@Entity`, `@Id`, `@ManyToOne`;
- Spring Boot может настроить `DataSource`, `EntityManagerFactory`, `TransactionManager`;
- методы repository получают готовую реализацию от Spring Data.

Важно: database driver обычно подключают отдельно, например PostgreSQL:

```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
</dependency>
```

`spring-boot-starter-security` - для authentication/authorization и security filter chain.

Обычно подтягивает:

- Spring Security core;
- web security support;
- crypto/password encoding support;
- integration с Spring Boot autoconfiguration.

Что это дает на практике:

- появляется security filter chain перед controllers;
- можно настраивать доступ к endpoints;
- можно использовать `SecurityFilterChain`, `PasswordEncoder`, method security;
- без собственной настройки Spring Boot может включить default security behavior.

`spring-boot-starter-validation` - для Bean Validation.

Обычно подтягивает:

- Jakarta Validation API;
- Hibernate Validator как реализацию;
- integration с Spring MVC и configuration properties.

Что это дает на практике:

- можно ставить `@Valid` на request DTO;
- использовать annotations вроде `@NotNull`, `@NotBlank`, `@Size`, `@Email`;
- Spring MVC автоматически проверяет входящий request и возвращает validation errors.

Пример:

```java
public record CreateUserRequest(
        @NotBlank String name,
        @Email String email
) {
}
```

`spring-boot-starter-test` - для тестирования Spring Boot applications.

Обычно подтягивает:

- JUnit Jupiter;
- Spring Test;
- AssertJ;
- Mockito;
- Hamcrest;
- JSONAssert / JsonPath и другие test utilities.

Что это дает на практике:

- можно писать `@SpringBootTest`;
- можно использовать test slices вроде `@WebMvcTest`, `@DataJpaTest`;
- можно мокать зависимости через Mockito;
- можно проверять HTTP layer через MockMvc, если он есть в test setup.

`spring-boot-starter-actuator` - для production-ready observability endpoints.

Обычно подтягивает:

- Spring Boot Actuator;
- health/info endpoints;
- metrics integration через Micrometer;
- infrastructure для operational endpoints.

Что это дает на практике:

- `/actuator/health` показывает состояние приложения;
- `/actuator/info` может показывать build/app info;
- metrics можно отдавать в monitoring system;
- readiness/liveness probes можно использовать в Kubernetes.

Коротко:

```text
starter-web        -> REST/MVC, Tomcat, Jackson.
starter-data-jpa   -> JPA repositories, Hibernate, transactions.
starter-security   -> security filters, authentication/authorization.
starter-validation -> @Valid, @NotNull, Hibernate Validator.
starter-test       -> JUnit, Mockito, Spring Test, test slices.
starter-actuator   -> health, metrics, info, operational endpoints.
```

#### Embedded server

Spring Boot web-приложение обычно запускается как executable jar со встроенным server.

В этом контексте `server` - это программа, которая слушает сетевой порт, принимает requests от clients и возвращает responses.

Упрощенно:

```text
client/browser/Postman
        |
        | HTTP request
        v
server
        |
        | HTTP response
        v
client/browser/Postman
```

Когда запускается:

```bash
java -jar payment-service.jar
```

внутри приложения поднимается embedded web server, например Tomcat. Он слушает порт, например `localhost:8080`, принимает HTTP requests и передает их дальше в Spring MVC:

```text
HTTP client
  -> Tomcat server
  -> DispatcherServlet
  -> Controller
  -> Service
  -> Repository
  -> response назад
```

Коротко:

```text
server = тот, кто принимает запросы.
client = тот, кто отправляет запросы.
```

Важно: слово `server` может означать разные уровни:

```text
physical/virtual server      = машина, где запущено приложение.
web server/application server = программа, которая принимает HTTP requests.
Spring Boot embedded server   = Tomcat/Jetty/Undertow внутри jar.
business service              = само приложение, например payment-service.
```

В фразе "Spring Boot web-приложение запускается со встроенным server" имеется в виду именно web server внутри приложения: Tomcat, Jetty или Undertow. Он нужен, чтобы приложение могло принимать HTTP requests.

По умолчанию для servlet stack используется Tomcat. Также можно использовать Jetty или Undertow. Для reactive stack используется Netty.

Порт и server-настройки задаются через configuration:

```yaml
server:
  port: 8080
  servlet:
    context-path: /api
```

#### Configuration

Spring Boot поддерживает externalized configuration через:

- `application.yml`;
- `application.properties`;
- environment variables;
- command-line arguments;
- profiles;
- config server или external secret storage в более сложных системах.

Пример `application.yml`:

```yaml
app:
  retry-count: 3
  timeout: 5s
```

Для typed configuration лучше использовать `@ConfigurationProperties`:

```java
@ConfigurationProperties(prefix = "app")
public record AppProperties(int retryCount, Duration timeout) {
}
```

#### Profiles

Profiles позволяют включать разные настройки или beans для разных окружений.

```yaml
spring:
  profiles:
    active: local
```

Пример:

```java
@Profile("dev")
@Bean
public PaymentClient fakePaymentClient() {
    return new FakePaymentClient();
}
```

Не стоит собирать отдельный jar под каждое окружение. Обычно artifact один, а конфигурация отличается.

#### Actuator

Actuator добавляет production endpoints:

- `/actuator/health` - состояние приложения;
- `/actuator/info` - информация о приложении;
- `/actuator/metrics` - метрики;
- `/actuator/loggers` - управление уровнями логирования;
- `/actuator/mappings` - mappings;
- `/actuator/beans` - beans;
- `/actuator/threaddump` - thread dump;
- `/actuator/heapdump` - heap dump.

В production нельзя бездумно открывать все actuator endpoints наружу. Нужны ограничения доступа и аккуратная настройка exposure.

### 6. Spring MVC

#### DispatcherServlet

`DispatcherServlet` - front controller в Spring MVC. Он принимает HTTP request и направляет его к подходящему handler method.

Он находится перед обычными controllers. То есть HTTP request сначала попадает не напрямую в `UserController`, а в web server и Spring MVC infrastructure, где центральной точкой является `DispatcherServlet`.

Упрощенно:

```text
Client
  -> embedded Tomcat / servlet container
  -> DispatcherServlet
  -> HandlerMapping
  -> HandlerAdapter
  -> UserController.getUser(...)
```

Controller method - это конечный handler для конкретного route, но выбор и вызов этого method делает Spring MVC через `DispatcherServlet`.

Упрощенный flow:

1. HTTP request приходит в `DispatcherServlet`.
2. `HandlerMapping` находит controller method.
3. `HandlerAdapter` вызывает method.
4. Spring выполняет binding request parameters/body.
5. Выполняется validation, если включена.
6. Method возвращает response object или view name.
7. `HttpMessageConverter` сериализует response, например в JSON.
8. Клиент получает HTTP response.

#### Controller method annotations

```java
@RestController
@RequestMapping("/api/users")
public class UserController {
    @GetMapping("/{id}")
    public UserDto getUser(@PathVariable Long id) {
        return userService.getUser(id);
    }

    @PostMapping
    public UserDto createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }
}
```

Основные annotations:

- `@RequestMapping` - общий mapping;
- `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping` - HTTP method mappings;
- `@PathVariable` - значение из URL path;
- `@RequestParam` - query parameter;
- `@RequestBody` - тело запроса;
- `@ResponseBody` - объект пишется в response body;
- `@RequestHeader` - HTTP header;
- `@CookieValue` - cookie.

#### @RequestMapping

Базовая annotation для mapping. Можно указать `path`, `method`, `params`, `headers`, `produces`, `consumes`.

```java
@RequestMapping(value = "/api/accounts", method = RequestMethod.GET)
public List<AccountDto> list() {
    return accountService.list();
}
```

На практике `@RequestMapping` чаще вешают на class, чтобы задать общий path prefix, а на методах используют более короткие specialized annotations:

```java
@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    @GetMapping("/{id}")
    public AccountDto getAccount(@PathVariable Long id) { ... }
}
```

#### @GetMapping, @PostMapping, @PutMapping, @PatchMapping, @DeleteMapping

Это shortcut-annotations поверх `@RequestMapping(method = ...)`. `@GetMapping("/{id}")` эквивалентен `@RequestMapping(value = "/{id}", method = RequestMethod.GET)`.

Смысл конкретного method - REST convention, а не техническое ограничение: `GET` для чтения без side effects, `POST` обычно для создания и неидемпотентен, `PUT` для полной замены ресурса и идемпотентен, `PATCH` для частичного обновления, `DELETE` для удаления. Подробнее про идемпотентность - в разделе [Idempotency](04-rest-testing.md).

#### @PathVariable

Значение из сегмента URL path, то есть часть самого адреса, а не query string.

```java
@GetMapping("/{id}")
public AccountDto getAccount(@PathVariable Long id) {
    return accountService.getAccount(id);
}
```

Если имя параметра метода совпадает с именем в path template (`{id}` -> `Long id`), явное имя можно не указывать. Если отличается, нужно указать имя вручную: `@PathVariable("accountId") Long id`.

`@PathVariable` по умолчанию обязателен, но это выглядит иначе, чем ошибка биндинга: если ожидаемый сегмент пути отсутствует, request просто не совпадет с шаблоном route, и Spring вернет `404 Not Found`, а не `400 Bad Request`.

#### @RequestParam

Query parameter из URL, например `?page=0&size=20`.

```java
@GetMapping
public List<AccountDto> list(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "20") int size) {
    return accountService.list(page, size);
}
```

Частый вопрос на собеседовании: можно ли использовать `@RequestParam` в `POST` request? Да. Query parameters - это часть URL, а не часть тела запроса, поэтому они не зависят от HTTP method. Query string работает одинаково в `GET`, `POST`, `PUT`, `PATCH`, `DELETE`.

```java
@PostMapping("/{id}/confirm")
public void confirmPayment(@PathVariable Long id,
                            @RequestParam boolean force) {
    // POST /api/payments/42/confirm?force=true
}
```

`@RequestParam` и `@RequestBody` можно использовать одновременно в одном методе: они читают разные части request - query string и тело.

```java
@PostMapping
public PaymentDto createPayment(@RequestParam boolean urgent,
                                 @RequestBody CreatePaymentRequest request) {
    return paymentService.create(request, urgent);
}
```

По умолчанию `@RequestParam` обязателен. Если параметр отсутствует и не задан `defaultValue`, Spring вернет `400 Bad Request` еще до вызова controller method. Сделать необязательным можно через `required = false` или обернув тип в `Optional`.

#### @RequestBody

Тело запроса, обычно JSON, которое `HttpMessageConverter` десериализует в Java object.

```java
@PostMapping
public AccountDto createAccount(@RequestBody CreateAccountRequest request) {
    return accountService.create(request);
}
```

Важные нюансы:

- в одном controller method может быть только один параметр с `@RequestBody` - тело запроса читается как единый поток один раз, второй `@RequestBody` технически нечем будет заполнить;
- `@RequestBody` естественно сочетается с `POST`/`PUT`/`PATCH`, где есть смысловое тело запроса. Для `GET`/`DELETE` тело не является частью REST convention, поэтому на практике его не используют, даже если конкретный HTTP client технически способен его отправить;
- если тело отсутствует либо не соответствует структуре DTO, Spring вернет `400 Bad Request`.

#### @ResponseBody

Говорит Spring, что возвращаемое значение метода нужно сериализовать прямо в response body через `HttpMessageConverter`, а не трактовать как имя view.

```java
@Controller
public class LegacyAccountController {
    @GetMapping("/legacy/accounts/{id}")
    @ResponseBody
    public AccountDto getAccount(@PathVariable Long id) {
        return accountService.getAccount(id);
    }
}
```

Важный нюанс: `@RestController` - это `@Controller` + `@ResponseBody`, примененный автоматически ко всем handler methods класса. Поэтому в обычном REST controller с `@RestController` явно писать `@ResponseBody` на каждом методе не нужно - он нужен только в `@Controller`, где часть методов возвращает view name (например, для server-side rendering), а часть должна отдавать JSON напрямую.

#### @RequestHeader

Значение конкретного HTTP header.

```java
@GetMapping("/{id}")
public AccountDto getAccount(@PathVariable Long id,
                              @RequestHeader("X-Request-Id") String requestId) {
    return accountService.getAccount(id);
}
```

Можно получить сразу все headers:

```java
@GetMapping
public List<AccountDto> list(@RequestHeader HttpHeaders headers) {
    return accountService.list();
}
```

По умолчанию `@RequestHeader` обязателен. Если заголовок важен для бизнес-логики (например, `Idempotency-Key`, request id для трассировки), но клиент может его не прислать, стоит явно указывать `required = false` или `defaultValue`.

#### @CookieValue

Значение конкретной cookie из request.

```java
@GetMapping("/profile")
public UserDto getProfile(@CookieValue(value = "sessionId", required = false) String sessionId) {
    return userService.getBySession(sessionId);
}
```

В stateless REST API с JWT-based auth cookies используются реже, чем headers (`Authorization: Bearer ...`). `@CookieValue` чаще встречается в приложениях с session-based auth или там, где токен хранится в httpOnly cookie.

#### Частые вопросы про controller annotations

- Можно ли использовать `@RequestParam` в `POST`/`PUT`/`DELETE` request? Да, query parameters не зависят от HTTP method.
- Можно ли одновременно использовать `@RequestParam` и `@RequestBody` в одном методе? Да, они читают разные части request.
- Можно ли иметь два `@RequestBody` параметра в одном методе? Нет, тело запроса читается только один раз.
- Что произойдет, если `@PathVariable` не совпадает с сегментом в `@GetMapping`? Route не будет matched, вернется `404`, а не ошибка биндинга параметра.
- Что произойдет, если обязательный `@RequestParam`/`@RequestHeader` отсутствует в request? Spring вернет `400 Bad Request` еще до вызова controller method.

#### DTO

Для REST API обычно используют DTO, а не возвращают JPA entities напрямую.

Причины:

- API contract отделен от database model;
- меньше риска случайно отдать лишние поля;
- проще версионировать API;
- меньше проблем с lazy-loading и bidirectional relations;
- удобнее валидировать входные данные.

#### Validation

Для validation используют Bean Validation.

```java
public record CreateUserRequest(
        @NotBlank String name,
        @Email String email
) {
}
```

В controller нужно добавить `@Valid`:

```java
@PostMapping
public UserDto create(@Valid @RequestBody CreateUserRequest request) {
    return userService.create(request);
}
```

Validation должна проверять формат и простые ограничения входных данных. Бизнес-правила обычно остаются в service layer.

#### Exception handling

`@ControllerAdvice` позволяет централизованно обрабатывать exceptions.

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handle(UserNotFoundException exception) {
        return new ErrorResponse("USER_NOT_FOUND", exception.getMessage());
    }
}
```

Так controller остается чище, а ошибки API имеют единый формат.

#### HttpMessageConverter

`HttpMessageConverter` преобразует request/response body.

Например, Jackson converter превращает JSON в Java object и Java object в JSON.

Если JSON не соответствует DTO, Spring может вернуть `400 Bad Request`.

### 7. Spring Data JPA and Hibernate

#### ORM

`ORM` (`Object-Relational Mapping`) - подход, который связывает object model в Java с relational database model.

Упрощенно:

```text
Java class  -> database table
object      -> table row
field       -> table column
reference   -> relationship / foreign key
```

Пример:

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    private Long id;

    private String name;
}
```

Такой class можно связать с таблицей:

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY,
    name TEXT NOT NULL
);
```

ORM позволяет работать с Java objects, а не писать SQL для каждой простой CRUD-операции вручную.

Плюсы:

- меньше boilerplate SQL для типичных CRUD operations;
- mapping между tables и objects описан в одном месте;
- есть dirty checking, lazy loading, transaction integration;
- проще писать repository layer для стандартных операций.

Минусы:

- можно забыть, что под капотом все равно выполняется SQL;
- возможны N+1 queries;
- lazy loading может неожиданно сходить в database;
- сложные queries иногда лучше писать явно через JPQL/native SQL.

Важно понимать: ORM не заменяет знание SQL. Hibernate генерирует SQL, но разработчик должен понимать, какие queries реально уходят в database.

#### JPA и Hibernate

`JPA` - specification для ORM в Java. Она описывает annotations, entity lifecycle, persistence context, queries и transaction integration на уровне стандарта.

`Specification` означает, что JPA сама по себе не является конкретной ORM-библиотекой. Это стандарт: набор interfaces, annotations и правил, которым должна соответствовать реализация.

Примеры того, что задает JPA:

- как помечать entity через `@Entity`;
- как обозначать primary key через `@Id`;
- как работать с `EntityManager`;
- что такое persistence context;
- как писать JPQL queries;
- как entity участвует в transaction.

`Hibernate` - одна из самых популярных реализаций JPA. Именно Hibernate чаще всего реально выполняет mapping, tracks entities и генерирует SQL в Spring Boot приложениях.

Spring Data JPA упрощает работу с JPA через repositories и query methods.

#### Entity

Entity - объект, который отображается на таблицу базы данных.

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
}
```

Entity должен иметь no-args constructor как минимум `protected`, потому что JPA provider создает объекты через reflection/proxy mechanisms.

#### Repository

```java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
```

`JpaRepository` дает готовые CRUD-операции, pagination, sorting и batch operations.

Spring Data умеет строить query по имени метода:

```java
List<User> findByStatusAndCreatedAtAfter(UserStatus status, Instant createdAt);
```

Для сложных запросов можно использовать `@Query`, JPQL, native SQL или вынести query logic в отдельный adapter/custom repository.

#### Persistence Context

Persistence Context - контекст, в котором JPA отслеживает managed entities.

Если entity managed, Hibernate отслеживает изменения и может автоматически отправить `UPDATE` при flush.

```java
@Transactional
public void renameUser(Long id, String name) {
    User user = userRepository.findById(id)
            .orElseThrow();
    user.setName(name);
}
```

Явный `save` здесь может быть не нужен, потому что entity managed внутри transaction. Но в реальном коде важно понимать границы transaction и состояние entity.

#### Entity states

Основные состояния entity:

- transient - новый объект, не связан с persistence context;
- managed - объект отслеживается persistence context;
- detached - объект был managed, но context уже закрыт;
- removed - объект помечен на удаление.

#### Relationships

Основные связи:

- `@OneToOne`;
- `@OneToMany`;
- `@ManyToOne`;
- `@ManyToMany`.

Пример:

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id")
private User user;
```

#### Owning side, `@JoinColumn` и `mappedBy`

`@JoinColumn` ставится на owning side - сторону, которая управляет foreign key в базе.

Для связи `OneToMany / ManyToOne` owning side обычно `ManyToOne`, потому что foreign key лежит в таблице many-side.

Пример:

```text
users
-----
id

orders
------
id
user_id -- FK на users.id
```

Значит связь хранится в таблице `orders`, и owning side находится в `Order`:

```java
@Entity
class Order {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
```

Обратная сторона не владеет связью и использует `mappedBy`:

```java
@Entity
class User {
    @OneToMany(mappedBy = "user")
    private List<Order> orders = new ArrayList<>();
}
```

`mappedBy = "user"` означает: связь уже описана полем `user` в entity `Order`.

Важно не ставить `@JoinColumn` на обе стороны bidirectional-связи. Иначе получится две конкурирующие инструкции mapping для одной связи. В bidirectional `OneToMany / ManyToOne` обычно правильно так:

```text
@JoinColumn - на ManyToOne side
mappedBy - на OneToMany side
```

Для `OneToOne` правило такое же: `@JoinColumn` ставится там, где находится foreign key.

```java
@Entity
class UserProfile {
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}

@Entity
class User {
    @OneToOne(mappedBy = "user")
    private UserProfile profile;
}
```

Для `ManyToMany` обычно используется join table:

```java
@Entity
class Student {
    @ManyToMany
    @JoinTable(
            name = "student_courses",
            joinColumns = @JoinColumn(name = "student_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id")
    )
    private Set<Course> courses = new HashSet<>();
}

@Entity
class Course {
    @ManyToMany(mappedBy = "courses")
    private Set<Student> students = new HashSet<>();
}
```

Здесь owning side - сторона с `@JoinTable`.

Можно сделать unidirectional `@OneToMany` с `@JoinColumn`:

```java
@Entity
class User {
    @OneToMany
    @JoinColumn(name = "user_id")
    private List<Order> orders = new ArrayList<>();
}
```

В этом случае `Order` не знает про `User`, но Hibernate все равно использует колонку `user_id` в таблице `orders`.

Важный нюанс: здесь owning side с точки зрения JPA находится на стороне `User.orders`, хотя физически foreign key лежит в таблице `orders`.

```text
Java/JPA side:
User.orders управляет association, потому что там стоит @JoinColumn.

Database side:
orders.user_id хранит foreign key.
```

То есть `Order` не становится owning side автоматически только потому, что колонка `user_id` физически находится в таблице `orders`. В JPA owning side - это сторона, которая управляет relationship mapping. В bidirectional связи это обычно сторона без `mappedBy`.

Сравнение:

```java
@Entity
class User {
    @OneToMany(mappedBy = "user")
    private List<Order> orders = new ArrayList<>();
}

@Entity
class Order {
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
```

В bidirectional варианте owning side - `Order.user`, потому что именно там стоит `@JoinColumn`, а `User.orders` - inverse side через `mappedBy`.

Коротко:

```text
Unidirectional @OneToMany + @JoinColumn:
- FK в БД: orders.user_id
- owning side в JPA: User.orders

Bidirectional @OneToMany(mappedBy) + @ManyToOne:
- FK в БД: orders.user_id
- owning side в JPA: Order.user
```

На практике для обычной бизнес-связи часто удобнее явно иметь `@ManyToOne` на стороне `Order`.

`ManyToMany` в production-коде часто лучше моделировать через отдельную entity-связку, если у связи появляются свои поля: дата создания, статус, роль и т.д.

#### FetchType LAZY и EAGER

`LAZY` загружает связанную сущность при обращении.

`EAGER` загружает связь сразу.

Для коллекций обычно используется `LAZY`. `EAGER` может неожиданно тащить большой граф объектов и ухудшать performance.

Типичная ошибка: вернуть entity наружу после закрытия transaction и получить `LazyInitializationException` при обращении к lazy field.

#### Cascade

Cascade определяет, какие операции распространяются с родительской entity на дочернюю.

Примеры:

- `PERSIST`;
- `MERGE`;
- `REMOVE`;
- `REFRESH`;
- `DETACH`;
- `ALL`.

Смысл:

```text
PERSIST = сохранять child вместе с parent.
MERGE   = обновлять child вместе с parent.
REMOVE  = удалять child вместе с parent.
REFRESH = перечитать child из БД вместе с parent.
DETACH  = отсоединить child от persistence context вместе с parent.
ALL     = все операции выше.
```

Cascade выбирается по ownership/lifecycle, а не "на всякий случай".

##### Когда cascade уместен

Если child реально принадлежит parent и не имеет смысла отдельно, cascade часто полезен.

Пример:

```text
Order
+-- OrderItem
```

`OrderItem` без `Order` обычно не нужен. В таком случае часто можно:

```java
@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
private List<OrderItem> items = new ArrayList<>();
```

Что это дает:

- создали `Order` с items -> items тоже сохраняются;
- удалили `Order` -> items тоже удаляются;
- убрали item из collection -> item удаляется через `orphanRemoval`.

Другие похожие примеры:

```text
Invoice -> InvoiceLine
Questionnaire -> QuestionnaireAnswer
Document -> DocumentFileMetadata
```

##### Когда cascade опасен

Если child самостоятельный или shared между разными parents, `REMOVE` и `ALL` опасны.

Пример:

```text
User
+-- Role
```

`Role` может использоваться многими users. Поэтому так делать опасно:

```java
@ManyToMany(cascade = CascadeType.ALL)
private Set<Role> roles;
```

Почему плохо: удаление user может попытаться удалить role, которая нужна другим users.

Опасные связи для `REMOVE` / `ALL`:

```text
User -> Role
Product -> Category
Student -> Course
Employee -> Department
```

Для таких связей cascade часто не ставят вообще или ставят только очень ограниченно.

##### Частые практические варианты

`CascadeType.PERSIST` используют, когда нужно сохранить новый child вместе с parent, но удаление и обновление хотят контролировать отдельно.

```java
@OneToMany(mappedBy = "application", cascade = CascadeType.PERSIST)
private List<ApplicationDocument> documents = new ArrayList<>();
```

`CascadeType.MERGE` может быть нужен при merge detached object graph, но в обычном backend-коде часто стараются обновлять aggregate явно внутри transaction.

`CascadeType.REMOVE` используют только если child действительно принадлежит parent и не используется отдельно.

`CascadeType.ALL` удобно для aggregate-like модели, где parent полностью управляет lifecycle children.

`REFRESH` и `DETACH` в обычном backend-коде встречаются редко. На собеседовании обычно важнее уверенно объяснить `PERSIST`, `MERGE`, `REMOVE`, `ALL` и риск удаления shared entities.

Практическое правило:

```text
Если child является частью parent lifecycle - можно рассматривать ALL + orphanRemoval.
Если child самостоятельный или shared - cascade REMOVE/ALL лучше не ставить.
Если нужно только сохранить новый child вместе с parent - PERSIST.
```

Interview wording:

```text
Cascade выбирается по ownership/lifecycle. Если дочерняя entity не имеет смысла
без родителя, например OrderItem без Order, можно использовать cascade ALL и
orphanRemoval. Если entity shared, например Role, Category, Course, cascade REMOVE
или ALL опасны, потому что можно удалить данные, используемые другими объектами.
```

#### orphanRemoval

`orphanRemoval = true` удаляет дочерний объект, если он был убран из коллекции родителя.

Это не то же самое, что cascade remove. Cascade remove срабатывает при удалении родителя, а orphanRemoval - при разрыве связи с дочерним объектом.

#### N+1 problem

N+1 возникает, когда приложение делает один запрос за списком сущностей, а потом по одному дополнительному запросу для связей каждой сущности.

Пример:

```java
List<Order> orders = orderRepository.findAll();
for (Order order : orders) {
    System.out.println(order.getUser().getName());
}
```

Если `user` lazy, Hibernate может сделать 1 запрос за orders и N запросов за users.

Способы решения:

- `join fetch` в JPQL;
- `@EntityGraph`;
- batch fetching;
- DTO projection;
- пересмотреть границы запроса и модель чтения.

`join fetch` явно загружает нужную связь одним SQL join.

```java
@Query("""
        select o
        from Order o
        join fetch o.user
        where o.status = :status
        """)
List<Order> findByStatusWithUser(OrderStatus status);
```

Это хорошо подходит, когда для конкретного use case точно нужен `user` вместе с `orders`.

`@EntityGraph` позволяет описать, какие associations нужно загрузить для конкретного repository method, не переписывая query вручную.

```java
@EntityGraph(attributePaths = "user")
List<Order> findByStatus(OrderStatus status);
```

Batch fetching не делает один большой join, но уменьшает количество запросов: Hibernate может загрузить связанные `users` пачками, например не по одному, а по 50 id за раз.

```java
@BatchSize(size = 50)
@ManyToOne(fetch = FetchType.LAZY)
private User user;
```

DTO projection полезна для read endpoints, когда нужен не полный entity graph, а конкретные поля для ответа.

```java
@Query("""
        select new com.example.OrderView(o.id, u.name, o.createdAt)
        from Order o
        join o.user u
        where o.status = :status
        """)
List<OrderView> findOrderViews(OrderStatus status);
```

Не стоит решать N+1 простым переводом связей в `EAGER`. Это может спрятать проблему в одном месте и создать новые лишние загрузки в других сценариях. Лучше выбирать способ загрузки под конкретный query/use case.

#### Projections

Projection позволяет загрузить только нужные поля.

```java
public interface UserSummary {
    Long getId();
    String getName();
}
```

DTO/projection полезны для read endpoints, где не нужен полный entity graph.

### 8. Transactions

#### @Transactional

`@Transactional` задает transaction boundary.

Обычно annotation ставят на service layer, потому что именно service method выражает бизнес-операцию.

```java
@Service
public class TransferService {
    @Transactional
    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        Account from = accountRepository.findById(fromAccountId).orElseThrow();
        Account to = accountRepository.findById(toAccountId).orElseThrow();

        from.withdraw(amount);
        to.deposit(amount);
    }
}
```

Если метод завершился успешно, transaction commit. Если выброшено unchecked exception, transaction rollback по умолчанию.

#### Как работает `@Transactional`

В типичном Spring Boot приложении `@Transactional` работает через Spring AOP proxy.

Упрощенный flow:

1. Другой bean вызывает transactional method.
2. Вызов попадает не сразу в target object, а в proxy.
3. Proxy открывает transaction через `PlatformTransactionManager`.
4. Выполняется реальный method.
5. Если method завершился успешно, proxy делает commit.
6. Если method бросил exception, proxy решает, нужен rollback или commit.

Пример:

```java
@Service
public class PaymentService {
    @Transactional
    public void createPayment(CreatePaymentCommand command) {
        paymentRepository.save(Payment.create(command));
    }
}
```

Когда controller вызывает `paymentService.createPayment(...)`, он обычно вызывает proxy. Поэтому Spring успевает открыть transaction до входа в method.

#### Что такое AOP

`AOP` (`Aspect-Oriented Programming`) - подход, при котором общая техническая логика выносится отдельно от бизнес-методов и применяется "снаружи" к нужным method calls.

Такую общую логику часто называют cross-cutting concerns:

- transactions;
- security checks;
- logging;
- metrics/tracing;
- caching;
- retry/audit.

Без AOP business method быстро смешивается с infrastructure code:

```java
public void createPayment(CreatePaymentCommand command) {
    transactionManager.begin();
    try {
        paymentRepository.save(Payment.create(command));
        transactionManager.commit();
    } catch (RuntimeException ex) {
        transactionManager.rollback();
        throw ex;
    }
}
```

С AOP business method остается сфокусированным на бизнес-операции:

```java
@Transactional
public void createPayment(CreatePaymentCommand command) {
    paymentRepository.save(Payment.create(command));
}
```

А transaction logic Spring выполняет вокруг вызова method через proxy.

Основные термины:

- aspect - модуль с cross-cutting logic;
- advice - что выполнить: before/after/around;
- join point - место выполнения, обычно method call;
- pointcut - правило, к каким methods применять advice.

Для `@Transactional` Spring использует around advice: до вызова method открывает transaction, после вызова делает commit или rollback.

Коротко:

```text
AOP позволяет добавить technical behavior вокруг business method без ручного кода в каждом method.
@Transactional - типичный пример AOP в Spring.
```

#### Что такое proxy

Proxy - объект-заместитель, который Spring ставит перед реальным bean.

Упрощенно:

```text
Controller -> PaymentService proxy -> real PaymentService
```

Controller думает, что вызывает обычный `PaymentService`, но фактически вызов сначала попадает в proxy. Proxy может выполнить дополнительную логику до и после реального method call.

Для `@Transactional` это выглядит примерно так:

```java
public void createPayment() {
    transactionManager.begin();

    try {
        realPaymentService.createPayment();
        transactionManager.commit();
    } catch (RuntimeException ex) {
        transactionManager.rollback();
        throw ex;
    }
}
```

Это не реальный Spring-код, а упрощенная схема. Смысл в том, что transaction открывается не внутри твоего метода, а вокруг его вызова.

Такой же proxy-based подход Spring использует не только для transactions, но и для других cross-cutting concerns: security, caching, metrics, logging.

Основные варианты proxy:

- JDK dynamic proxy - proxy создается по interface;
- CGLIB/class-based proxy - proxy создается как subclass от concrete class.

Какой proxy используется:

- JDK dynamic proxy работает, когда bean используется через interface. Proxy implements interface.
- CGLIB/class-based proxy работает через subclass. Proxy extends concrete class.

В Spring Boot часто используется class-based proxy, потому что обычно включена настройка:

```properties
spring.aop.proxy-target-class=true
```

Пример class-based proxy:

```java
@Service
public class PaymentService {
    @Transactional
    public void pay() {
    }
}
```

Упрощенно Spring может создать proxy примерно как subclass:

```text
PaymentServiceProxy extends PaymentService
```

Если используется interface и JDK dynamic proxy:

```java
public interface PaymentService {
    void pay();
}

@Service
public class PaymentServiceImpl implements PaymentService {
    @Transactional
    public void pay() {
    }
}
```

Упрощенно:

```text
PaymentServiceProxy implements PaymentService
```

Если `spring.aop.proxy-target-class=false`, Spring старается использовать JDK dynamic proxy, когда есть interface. Если interface нет, нужен class-based proxy.

Главное понимать не внутреннюю реализацию proxy, а последствие: transactional behavior применяется, когда method call проходит через Spring proxy.

`@Service` сам по себе не означает, что bean обязательно будет proxy. Spring создает proxy, когда для bean есть дополнительное поведение, которое нужно применить вокруг вызова method.

Типичные причины создать proxy:

- `@Transactional`;
- `@Async`;
- `@Cacheable`;
- method security annotations, например `@PreAuthorize`;
- custom Spring AOP aspect.

Если service не использует такие механизмы, он может быть обычным Spring bean без proxy.

```java
@Service
public class UserService {
    public User getUser(Long id) {
        return userRepository.findById(id).orElseThrow();
    }
}
```

В этом примере `@Service` только регистрирует bean в Spring container. Transactional proxy не нужен, если нет `@Transactional` или другого aspect.

`@Transactional` можно ставить не только на method, но и на class:

```java
@Service
@Transactional
public class PaymentService {
    public void createPayment() {
        paymentRepository.save(...);
    }

    public void cancelPayment() {
        paymentRepository.save(...);
    }
}
```

В таком случае public methods класса становятся transactional по умолчанию, если на конкретном method не задана другая transaction configuration.

Коротко:

```text
@Service сам по себе не означает proxy.
@Transactional обычно означает proxy.
Другие AOP-аннотации тоже могут привести к proxy.
```

#### Rollback rules

По умолчанию Spring откатывает transaction при:

- `RuntimeException`;
- `Error`.

Checked exceptions по умолчанию не вызывают rollback, если явно не настроить:

```java
@Transactional(rollbackFor = IOException.class)
public void importFile() throws IOException {
}
```

#### Propagation

Propagation определяет, как метод участвует в существующей transaction.

Когда вызов проходит через transactional proxy, Spring читает настройки `@Transactional` и вызывает `PlatformTransactionManager`.

Упрощенно:

```text
Service proxy
  -> TransactionInterceptor
  -> PlatformTransactionManager.getTransaction(...)
  -> real service method
  -> commit/rollback
```

Как Spring понимает, есть ли уже transaction:

1. Transaction открывается и привязывается к текущему thread.
2. Spring хранит transaction context в `TransactionSynchronizationManager`.
3. Внутри этого context лежат resources, например JDBC `Connection` или JPA `EntityManager`.
4. Когда другой transactional method вызывается в том же thread через proxy, transaction manager проверяет этот context.
5. Если transaction уже есть, propagation решает: присоединиться к ней, создать новую, выполнить без transaction или бросить exception.

Важно: Spring обычно не "ищет transaction" глобально во всем приложении. Он смотрит на transaction resources, привязанные к текущему thread.

Пример:

```java
@Service
@RequiredArgsConstructor
public class PaymentService {
    private final AuditService auditService;

    @Transactional
    public void createPayment() {
        paymentRepository.save(...);
        auditService.saveAudit();
    }
}

@Service
public class AuditService {
    @Transactional
    public void saveAudit() {
        auditRepository.save(...);
    }
}
```

Если `createPayment()` открыл transaction, то `saveAudit()` с propagation `REQUIRED` увидит existing transaction в этом же thread и присоединится к ней.

Основные варианты:

- `REQUIRED` - использовать текущую transaction или создать новую. Это значение по умолчанию.
- `REQUIRES_NEW` - всегда создать новую transaction, приостановив текущую.
- `MANDATORY` - требовать существующую transaction.
- `SUPPORTS` - использовать transaction, если она есть, иначе работать без нее.
- `NOT_SUPPORTED` - выполнить без transaction.
- `NEVER` - ошибка, если transaction уже есть.
- `NESTED` - nested transaction через savepoint, если поддерживается.

Важно уверенно знать `REQUIRED` и `REQUIRES_NEW`, остальные - понимать на базовом уровне.

Практическая таблица:

| Propagation | Если transaction уже есть | Если transaction нет |
|---|---|---|
| `REQUIRED` | join existing transaction | create new transaction |
| `REQUIRES_NEW` | suspend existing, create new transaction | create new transaction |
| `MANDATORY` | join existing transaction | throw exception |
| `SUPPORTS` | join existing transaction | run without transaction |
| `NOT_SUPPORTED` | suspend existing, run without transaction | run without transaction |
| `NEVER` | throw exception | run without transaction |
| `NESTED` | create savepoint inside existing transaction | create new transaction |

`REQUIRES_NEW` полезен, когда нужно сохранить что-то независимо от основной transaction, например audit/log record.

```java
@Service
public class AuditService {
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveAudit() {
        auditRepository.save(...);
    }
}
```

Если основная transaction потом rollback, audit transaction может уже быть committed.

Но `REQUIRES_NEW` сработает только если вызов прошел через Spring proxy. При self-invocation внутри того же класса новое transaction behavior не применится.

Еще важный момент: transaction context привязан к thread. Если внутри transaction запустить `@Async`, `CompletableFuture` или новый `Thread`, новый thread не увидит transaction старого thread автоматически.

#### Isolation

Isolation определяет, насколько transaction изолирована от параллельных transactions.

Основные уровни:

- `READ_UNCOMMITTED` - возможны dirty reads;
- `READ_COMMITTED` - не видно uncommitted changes других transactions;
- `REPEATABLE_READ` - повторное чтение тех же строк дает тот же результат;
- `SERIALIZABLE` - максимальная изоляция, поведение как при последовательном выполнении.

Более высокий isolation снижает concurrency и может увеличивать locks/contention.

В Spring isolation level указывается в `@Transactional`:

```java
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void transferMoney() {
        // read/write database operations
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public List<Account> getAccountsSnapshot() {
        // repeated reads inside one transaction
    }
}
```

Частые варианты:

```java
@Transactional(isolation = Isolation.READ_UNCOMMITTED)
@Transactional(isolation = Isolation.READ_COMMITTED)
@Transactional(isolation = Isolation.REPEATABLE_READ)
@Transactional(isolation = Isolation.SERIALIZABLE)
```

`Isolation.DEFAULT` означает, что Spring использует isolation level database/datasource по умолчанию.

На практике `isolation` явно указывают не в каждом method, а только когда default behavior базы не подходит конкретному use case.

#### Read-only transactions

`@Transactional(readOnly = true)` полезен для read operations.

Он может дать provider/database подсказку для оптимизации и помогает выразить намерение. Но это не универсальная гарантия, что запись физически невозможна во всех случаях.

В коде это выглядит так:

```java
@Service
public class UserService {

    @Transactional(readOnly = true)
    public UserDto findUser(Long id) {
        return userRepository.findById(id)
                .map(UserDto::from)
                .orElseThrow();
    }

    @Transactional(
            isolation = Isolation.READ_COMMITTED,
            readOnly = true
    )
    public List<UserDto> findActiveUsers() {
        return userRepository.findActiveUsers();
    }
}
```

Типичное practical rule:

```text
Write operation: @Transactional
Read operation:  @Transactional(readOnly = true)
Custom isolation: only when there is a clear consistency reason.
```

#### Proxy limitation

Spring transactions обычно работают через proxy.

Это означает: transaction advice применяется, когда вызов приходит извне через Spring proxy.

Типичная проблема - self-invocation:

```java
@Service
public class UserService {
    public void outer() {
        inner();
    }

    @Transactional
    public void inner() {
        // database changes
    }
}
```

Если `outer` вызывает `inner` внутри того же класса, вызов идет через `this.inner()`, а не через Spring proxy. Поэтому `@Transactional` на `inner` не сработает, если transaction еще не была открыта внешним вызовом.

#### Два public `@Transactional` methods в одном class

То же самое важно для двух public methods:

```java
@Service
public class PaymentService {
    @Transactional
    public void createPayment() {
        saveAudit();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveAudit() {
        auditRepository.save(...);
    }
}
```

Если другой bean вызывает `createPayment()`, transaction для `createPayment` откроется. Но внутренний вызов `saveAudit()` не пройдет через proxy. Поэтому `REQUIRES_NEW` на `saveAudit()` не создаст новую transaction. Method выполнится внутри transaction `createPayment`, если она уже есть.

Если же другой bean напрямую вызовет `paymentService.saveAudit()`, вызов пройдет через proxy, и `REQUIRES_NEW` сработает.

Коротко:

```text
External call: otherBean -> paymentService.createPayment() -> proxy works.
Internal call: createPayment() -> this.saveAudit() -> proxy is bypassed.
```

Даже если оба methods `public`, visibility сама по себе не гарантирует отдельную transaction. Важно не только наличие `@Transactional`, но и то, проходит ли конкретный вызов через Spring proxy.

#### Visibility методов и `@Transactional`

На практике для service layer лучше ставить `@Transactional` на public methods, которые вызываются другими beans.

`private` method не может быть нормально перехвачен proxy-based AOP. Annotation на private method обычно не дает ожидаемого transactional behavior.

`protected` и package-private methods зависят от типа proxy и версии Spring. Начиная со Spring Framework 6, class-based proxy может применять transactions к protected/package-private methods. Но interface-based proxy работает через interface methods, а они должны быть public.

Почему `protected` и package-private могут сработать:

- `JDK dynamic proxy` работает через interface. Proxy object implements interface, поэтому перехватываются вызовы public methods, объявленных в этом interface.
- `CGLIB` / class-based proxy работает через subclass. Proxy object extends concrete class, поэтому может перехватывать методы, которые доступны subclass и могут быть overridden.

Из-за этого `protected` method теоретически может быть transactional с CGLIB proxy: subclass видит такой method и может обернуть вызов transaction advice. Package-private method тоже может работать с class-based proxy, если visibility позволяет proxy-классу его переопределить.

Но это не значит, что стоит проектировать transaction boundaries на `protected` или package-private methods. Поведение становится зависимым от proxy mode, версии Spring и того, как именно bean вызывается. Для JDK dynamic proxy такие methods не подходят, потому что interface methods должны быть public.

`private` method не срабатывает не просто потому, что "не public", а потому что private method не наследуется и не переопределяется subclass. CGLIB proxy не может поставить advice вокруг private method как around override. `final` method похожая проблема: его нельзя override, поэтому class-based proxy не сможет нормально перехватить его.

Короткая practical table:

| Method visibility | Proxy-based `@Transactional` behavior |
| --- | --- |
| `public` | Основной и самый безопасный вариант для service methods. Работает при внешнем вызове через proxy. |
| `protected` | Может работать с class-based proxy в Spring 6+, но не стоит делать на этом основной design. |
| package-private | Похожая ситуация: может работать с class-based proxy в Spring 6+, но зависит от proxy mode. |
| `private` | Не является нормальной transactional boundary при proxy-based AOP. |

Для interview и production-style кода безопасное правило:

```text
Transactional boundary держать на public service methods.
Private/protected helper methods не считать отдельными transaction boundaries.
```

Пример нормальной структуры:

```java
@Service
public class PaymentService {
    @Transactional
    public void createPayment(CreatePaymentCommand command) {
        Payment payment = buildPayment(command);
        paymentRepository.save(payment);
    }

    private Payment buildPayment(CreatePaymentCommand command) {
        return Payment.create(command);
    }
}
```

Здесь `private` method - просто helper внутри уже открытой transaction.

Если нужно, чтобы второй method имел отдельную transaction, лучше вынести его в другой Spring bean:

```java
@Service
public class PaymentService {
    private final AuditService auditService;

    @Transactional
    public void createPayment() {
        paymentRepository.save(...);
        auditService.saveAudit();
    }
}

@Service
public class AuditService {
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveAudit() {
        auditRepository.save(...);
    }
}
```

Теперь вызов `auditService.saveAudit()` идет через proxy другого bean, поэтому `REQUIRES_NEW` может сработать.

Другие варианты решения self-invocation:

- изменить boundary и оставить один внешний transactional method;
- вынести внутренний transactional method в отдельный service;
- использовать `TransactionTemplate` для явного программного transaction boundary;
- использовать AspectJ mode, если действительно нужны transactions на self-invocation, но это уже более продвинутая настройка.

### 9. Spring Security basics

#### Authentication и Authorization

Authentication - проверка, кто пользователь.

Authorization - проверка, что пользователю разрешено делать.

Основные термины:

- `Principal` - текущий пользователь;
- `Credentials` - учетные данные, например пароль или token;
- `Authorities` - права пользователя;
- `SecurityContext` - security information текущего execution context;
- `SecurityContextHolder` - место, откуда Spring Security получает текущий context.

#### Filter Chain

Spring Security работает через chain servlet filters.

Запрос проходит через фильтры, которые могут:

- извлечь credentials;
- проверить token/session;
- заполнить `SecurityContext`;
- проверить права доступа;
- отклонить запрос с `401` или `403`.

#### SecurityFilterChain

В современных Spring Security приложениях конфигурацию обычно задают через `SecurityFilterChain`.

```java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/actuator/health").permitAll()
                    .anyRequest().authenticated()
            )
            .build();
}
```

Для stateless REST API с JWT часто отключают CSRF, потому что CSRF в первую очередь актуален для browser session/cookie-based authentication. Для обычных web forms с cookie-session CSRF protection обычно нужен.

#### JWT basics

JWT - token, который обычно содержит claims о пользователе и подписан server-side secret/private key.

Типичный flow:

1. Пользователь логинится.
2. Сервер проверяет credentials.
3. Сервер выдает access token.
4. Клиент отправляет token в `Authorization: Bearer ...`.
5. Сервер проверяет подпись token и claims.
6. Spring Security создает authenticated principal.

Зачем token, если пользователь уже ввел login/password один раз:

HTTP stateless: каждый request независимый. Backend не помнит автоматически, что предыдущий request уже прошел login. Поэтому каждый protected request должен принести proof, что пользователь authenticated и его доступ еще действителен.

Плохой вариант - хранить login/password на frontend и отправлять их на каждый request:

```text
GET /api/accounts
login: user@example.com
password: qwerty
```

Так увеличивается риск утечки credentials. Поэтому frontend обычно хранит не password, а временный token.

Упрощенно:

```text
JWT = signed proof that user was authenticated
```

Клиент сохраняет token и отправляет его на каждый protected request:

```text
Authorization: Bearer <jwt>
```

Backend проверяет signature, expiration и claims. Если token valid, Spring Security строит authenticated principal без повторной проверки login/password.

Типичные claims:

```json
{
  "sub": "user-123",
  "roles": ["USER"],
  "exp": 1720000000
}
```

JWT не стоит хранить чувствительные данные, потому что payload обычно легко декодируется. Подпись защищает от изменения, но не скрывает содержимое.

Если token украли, им можно пользоваться до expiration, поэтому access token обычно делают short-lived. Частый pattern:

```text
access token  - короткий срок жизни, например минуты
refresh token - дольше живет и используется для получения нового access token
```

Где хранить token на frontend - отдельный security trade-off:

- memory - меньше риск XSS-доступа к token, но token пропадает при refresh page;
- `localStorage` - удобно, но опаснее при XSS;
- `httpOnly Secure SameSite` cookie - JavaScript не видит token, но нужно учитывать CSRF и cookie behavior.

#### Roles и authorities

`Role` - частный случай authority. В Spring роли часто имеют prefix `ROLE_`.

```java
@PreAuthorize("hasRole('ADMIN')")
public void deleteUser(Long id) {
}
```

Для более гибкой модели доступа можно использовать permissions/authorities:

```java
@PreAuthorize("hasAuthority('USER_DELETE')")
public void deleteUser(Long id) {
}
```

#### 401 и 403

`401 Unauthorized` - пользователь не аутентифицирован или credentials недействительны.

`403 Forbidden` - пользователь аутентифицирован, но у него нет прав на действие.

