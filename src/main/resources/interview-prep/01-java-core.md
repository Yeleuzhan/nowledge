# Java Core Interview Prep

[← Назад к общему файлу](java-backend-interview-prep.md)

Цель файла: подготовка по Java basics / Java Core для Java Backend Developer interview.

Фокус: JVM, память, GC, ООП, SOLID, collections, exceptions, generics, Java 8+ features и multithreading. Этот файл вынесен отдельно, потому что Java Core и особенно Multithreading требуют частого повторения без прокрутки всего общего материала.

## Структура файла

1. [JVM, JDK, JRE](#1-jvm-jdk-jre)
2. [Память JVM: Heap, Stack, Metaspace](#2-память-jvm-heap-stack-metaspace)
3. [Garbage Collection](#3-garbage-collection)
4. [ООП](#4-ооп)
5. [SOLID](#5-solid)
6. [Интерфейсы и абстрактные классы](#6-интерфейсы-и-абстрактные-классы)
7. [equals, hashCode, toString](#7-equals-hashcode-tostring)
8. [Immutable objects](#8-immutable-objects)
9. [String, StringBuilder, StringBuffer](#9-string-stringbuilder-stringbuffer)
10. [Collections Framework](#10-collections-framework)
11. [Exceptions](#11-exceptions)
12. [Generics](#12-generics)
13. [Java 8+ features](#13-java-8-features)
14. [Multithreading and Concurrency Basics](#14-multithreading-and-concurrency-basics)

## I. Java Core

### 1. JVM, JDK, JRE

#### Что это

`JDK` - набор для разработки Java-приложений. Включает компилятор `javac`, стандартные библиотеки, инструменты диагностики и runtime.

`JRE` - среда выполнения Java-приложений. Нужна, чтобы запускать уже скомпилированный Java-код. JRE включает JVM и стандартные runtime libraries, которые нужны обычной Java-программе: `String`, collections, IO, time API, threads и другие базовые классы.

`JVM` - виртуальная машина Java. Это engine, который загружает `.class` файлы, проверяет байт-код, управляет памятью и выполняет программу.

Упрощенно:

```text
JDK = tools for development + runtime
JRE = JVM + standard runtime libraries
JVM = engine that executes Java bytecode
```

Или так:

```text
JDK
├─ javac, jar, javadoc, jcmd and other tools
└─ runtime parts
   ├─ JVM
   └─ standard libraries
```

Классическая формулировка: для запуска Java-приложения нужен JRE, для разработки - JDK. В современных Java-версиях отдельный standalone JRE встречается реже: часто устанавливают JDK и запускают приложение через `java -jar app.jar` или собирают custom runtime image через `jlink`.

#### Как запускается Java-программа

1. Разработчик пишет `.java` файл.
2. `javac` компилирует его в байт-код `.class`.
3. JVM загружает классы через class loading mechanism.
4. JVM интерпретирует байт-код и/или компилирует горячие участки кода через JIT.
5. JVM управляет памятью и периодически запускает Garbage Collector.

#### Важные нюансы

- JVM обеспечивает кроссплатформенность: один и тот же байт-код может выполняться на разных ОС при наличии подходящей JVM.
- JIT-компиляция ускоряет выполнение часто вызываемых участков кода.
- Для разработки обычно нужен JDK. Это может быть OpenJDK, Eclipse Temurin, Oracle JDK, Azul Zulu и другие дистрибутивы.

### 2. Память JVM: Heap, Stack, Metaspace

#### JVM process memory

Когда запускается Java-приложение, операционная система создает процесс `java`/JVM и выделяет ему оперативную память. Внутри этой памяти JVM организует разные runtime areas:

```text
RAM
└─ java process / JVM
   ├─ Heap
   ├─ Stack for thread-1
   ├─ Stack for thread-2
   ├─ Metaspace
   ├─ Code Cache
   └─ other native memory
```

JVM не забирает всю RAM машины. Размер heap можно ограничивать настройками:

```bash
java -Xms512m -Xmx2g -jar app.jar
```

`-Xms` - начальный размер heap.

`-Xmx` - максимальный размер heap.

Важно: общий расход памяти JVM может быть больше, чем `-Xmx`, потому что кроме heap есть stacks потоков, metaspace, code cache, direct buffers и другая native memory.

#### Heap

`Heap` - общая для всех потоков область памяти, где хранятся объекты и массивы. Heap управляется Garbage Collector.

Типичная логическая структура heap:

- `Young Generation` - область для новых объектов.
- `Eden` - место, куда обычно попадают новые объекты.
- `Survivor spaces` - области для объектов, переживших несколько сборок мусора.
- `Old Generation` - область для долгоживущих объектов.

#### Stack

`Stack` создается отдельно для каждого потока. В стеке хранятся stack frames вызванных методов: локальные переменные, ссылки на объекты, operand stack и служебная информация.

Важно: сами объекты обычно лежат в heap, а в stack лежат ссылки на них.

#### Metaspace

`Metaspace` хранит метаданные загруженных классов: информацию о классах, методах, полях, аннотациях и runtime constant pool. Начиная с Java 8, Metaspace заменил PermGen и находится в native memory, а не внутри heap.

#### String Pool

`String Pool` - область для хранения строковых литералов и interned strings. В современных версиях Java string pool находится в heap.

#### Типичные ошибки памяти

- `StackOverflowError` - чаще всего бесконечная или слишком глубокая рекурсия.
- `OutOfMemoryError: Java heap space` - heap не хватает для объектов.
- `OutOfMemoryError: Metaspace` - слишком много загруженных классов или classloader leak.

### 3. Garbage Collection

#### Что это

`Garbage Collection` - механизм автоматического управления памятью. GC находит объекты, которые больше недостижимы из live references, и освобождает занимаемую ими память.

GC не гарантирует отсутствие memory leak. В Java memory leak возможен, если объект логически уже не нужен, но на него все еще есть достижимая ссылка.

#### Как GC понимает, что объект можно удалить

`GC Roots` - стартовые точки, откуда Garbage Collector начинает искать живые объекты.

GC не знает, "нужен ли объект бизнес-логике". Он проверяет достижимость: можно ли добраться до объекта по цепочке references от GC Roots.

Обычные Java objects находятся в heap. GC проверяет, есть ли путь references от GC Roots до object в heap.

Пример:

```java
User user = new User();
```

Упрощенно:

```text
Stack текущего thread:
user ----reference----> User object in Heap
```

Локальная переменная `user` находится в stack frame текущего method и хранит reference на объект в heap. Сам объект `new User()` лежит в heap.

GC начинает обход от `GC Roots`:

- локальные переменные активных потоков;
- статические поля классов;
- JNI references;
- системные ссылки JVM.

Если объект достижим из GC Roots, он считается живым. Если недостижим - может быть удален.

Пример:

```java
public void process() {
    User user = userRepository.findById(1L);
    sendNotification(user);
}
```

Пока method выполняется, local variable `user` находится в stack активного thread и является частью reachable graph. Объект `User` в heap считается живым, потому что до него можно добраться от GC Root через local variable.

После выхода из method local variable исчезает из stack frame:

```java
public void process() {
    User user = new User();
}
```

Если больше нигде нет reference на этот `User`, объект становится unreachable. Это значит, что нет пути от GC Roots до объекта в heap, и GC может удалить его при следующей сборке.

Важно: если reference все еще есть, GC не удалит объект, даже если бизнес-логике он уже не нужен.

```java
private static final List<User> USERS = new ArrayList<>();

public void addUser() {
    USERS.add(new User());
}
```

`USERS` - static field, поэтому он достижим от GC Roots. Все объекты внутри списка тоже остаются достижимыми. Если список бесконечно растет и не очищается, это может стать memory leak.

#### Основные виды сборок

- `Minor GC` - сборка young generation.
- `Major GC` - сборка old generation. Термин зависит от конкретного GC и контекста.
- `Full GC` - более тяжелая сборка, часто затрагивает всю heap и может включать Metaspace.

Многие сборки включают `Stop-The-World` паузы, когда application threads временно останавливаются.

#### Основные сборщики

- `Serial GC` - простой однопоточный GC, подходит для маленьких приложений.
- `Parallel GC` - ориентирован на throughput, использует несколько потоков.
- `G1 GC` - универсальный сборщик по умолчанию во многих современных Java-версиях, старается контролировать паузы.
- `ZGC` и `Shenandoah` - low-latency GC для приложений, где важны короткие паузы.

Достаточно понимать назначение сборщиков и базовые различия. Глубокий GC tuning - отдельная advanced/senior тема.

#### Базовые настройки памяти

- `-Xms` - начальный размер heap.
- `-Xmx` - максимальный размер heap.
- `-XX:MaxMetaspaceSize` - ограничение Metaspace.

#### Примеры memory leak в Java

- бесконечно растущий `Map`/cache без eviction;
- listeners/callbacks, которые не отписываются;
- неправильное использование `ThreadLocal`;
- static collections, удерживающие объекты;
- classloader leaks в приложениях с динамической загрузкой классов.

### 4. ООП

`ООП` (`Object-Oriented Programming`) - подход к проектированию программ, где система моделируется через объекты.

Объект объединяет:

- состояние - данные объекта;
- поведение - методы, которые работают с этим состоянием.

Основная идея ООП: группировать связанные данные и поведение вместе, скрывать внутренние детали и работать через понятные public contracts.

Четыре базовых принципа ООП:

- encapsulation;
- inheritance;
- polymorphism;
- abstraction.

#### Класс и объект

`Класс` - шаблон, который описывает состояние и поведение.

`Объект` - конкретный экземпляр класса в памяти.

#### Инкапсуляция

Инкапсуляция скрывает внутреннее состояние объекта и дает контролируемый доступ через публичный API.

Пример:

```java
public class Account {
    private BigDecimal balance = BigDecimal.ZERO;

    public void deposit(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        balance = balance.add(amount);
    }
}
```

Смысл не только в `private` полях, а в защите инвариантов объекта.

#### Модификаторы доступа

Модификаторы доступа определяют, откуда можно обращаться к классу, полю, методу или конструктору.

| Модификатор | Доступ внутри класса | Доступ внутри пакета | Доступ в наследнике из другого пакета | Доступ отовсюду |
| --- | --- | --- | --- | --- |
| `private` | Да | Нет | Нет | Нет |
| package-private | Да | Да | Нет | Нет |
| `protected` | Да | Да | Да | Нет |
| `public` | Да | Да | Да | Да |

`private` используется для скрытия деталей реализации внутри класса.

Package-private - доступ без явного модификатора. Он виден только внутри того же package. Часто полезен для внутренней реализации модуля и тестов в том же package.

`protected` виден внутри package и в наследниках. Важно: наследник из другого package получает доступ через наследование, а не как обычный внешний клиент класса.

`public` делает API доступным всем. Для публичных классов и методов нужно особенно внимательно проектировать контракт, потому что их сложнее менять без риска сломать внешний код.

Для top-level классов доступны только `public` и package-private. `private` и `protected` могут быть у вложенных классов, полей, методов и конструкторов.

#### Наследование

Наследование позволяет одному классу расширять другой. Оно полезно для реальной иерархии типов, но может приводить к сильной связанности.

Наследование - это отношение `is-a`: один тип является частным случаем другого.

```java
abstract class Payment {
    abstract BigDecimal fee();
}

class CardPayment extends Payment {
    BigDecimal fee() {
        return amount.multiply(new BigDecimal("0.015"));
    }
}
```

`CardPayment is a Payment`.

Наследование полезно, когда есть настоящая иерархия типов и общий contract. Но оно создает сильную связанность: дочерний класс зависит от деталей родителя, а изменение base class может повлиять на всех наследников.

В backend-сервисах часто предпочитают composition over inheritance: class использует dependency через поле, а не наследуется от нее.

```java
class OrderService {
    private final PaymentClient paymentClient;
}
```

Такой подход снижает coupling, упрощает тестирование и хорошо работает со Spring DI.

#### Полиморфизм

Полиморфизм позволяет работать с объектами через общий тип, а конкретное поведение выбирать во время выполнения.

```java
interface PaymentProcessor {
    void pay(Order order);
}

class CardPaymentProcessor implements PaymentProcessor {
    public void pay(Order order) {
        // card payment
    }
}
```

#### Overloading and overriding

`Overloading` - несколько methods с одним именем, но разными параметрами.

```java
class PaymentService {
    void pay(CardPayment payment) {
    }

    void pay(BankTransferPayment payment) {
    }

    void pay(CardPayment payment, boolean urgent) {
    }
}
```

Overloading выбирается на compile time по declared types и сигнатуре method.

Важно: один только return type не создает overload.

```java
// Так нельзя:
// String parse(String value) { }
// Integer parse(String value) { }
```

`Overriding` - subclass переопределяет method родителя с той же сигнатурой.

```java
class PaymentProcessor {
    void process(Payment payment) {
        // default processing
    }
}

class CardPaymentProcessor extends PaymentProcessor {
    @Override
    void process(Payment payment) {
        // card-specific processing
    }
}
```

Overriding выбирается на runtime по фактическому типу объекта.

```java
PaymentProcessor processor = new CardPaymentProcessor();
processor.process(payment); // вызовется CardPaymentProcessor.process
```

Основные правила overriding:

- method signature должна совпадать;
- visibility нельзя сузить, например `public` нельзя переопределить как `private`;
- return type может быть covariant, то есть более конкретным subtype;
- checked exception нельзя расширить по сравнению с parent method;
- `final` method нельзя override;
- `static` methods не override, а hide.

Коротко:

```text
Overloading - same name, different parameters, compile time.
Overriding - same signature in subclass, runtime.
```

#### Передача параметров в Java

Java всегда передает параметры `by value`.

Это означает, что method получает копию значения переменной.

Для primitive types копируется само значение:

```java
void change(int x) {
    x = 10;
}

int a = 5;
change(a);
System.out.println(a); // 5
```

Переменная `a` не изменилась, потому что method получил копию числа `5`.

Для objects копируется не сам объект, а значение reference. Поэтому method может изменить состояние объекта, на который указывает reference:

```java
void rename(User user) {
    user.setName("Aruzhan");
}

User user = new User("John");
rename(user);
System.out.println(user.getName()); // Aruzhan
```

Но если внутри method присвоить parameter новую ссылку, caller этого не увидит:

```java
void replace(User user) {
    user = new User("Aruzhan");
}

User user = new User("John");
replace(user);
System.out.println(user.getName()); // John
```

Упрощенно:

```text
primitive parameter: copy of value
object parameter:    copy of reference value
```

Поэтому корректная формулировка: Java is pass-by-value. Для объектов передается копия reference, а не сам объект и не reference by reference.

#### Абстракция

Абстракция выделяет важное поведение и скрывает детали реализации. В Java она выражается через интерфейсы, абстрактные классы и публичные контракты.

#### Как ООП связано с SOLID

`SOLID` - это не то же самое, что четыре базовых принципа ООП.

Четыре базовых принципа ООП:

- encapsulation;
- inheritance;
- polymorphism;
- abstraction.

Они описывают основные механизмы объектно-ориентированного программирования: как скрывать состояние, строить типы, расширять поведение и работать через общие contracts.

`SOLID` - это набор design principles, которые помогают применять ООП аккуратно в реальном коде: проектировать классы, interfaces и dependencies так, чтобы код было проще менять, тестировать и поддерживать.

Связь можно понимать так:

| ООП-принцип | Как помогает | Связь с SOLID |
| --- | --- | --- |
| Encapsulation | Скрывает состояние и защищает invariants | SRP помогает держать одну ответственность; DIP помогает не раскрывать детали реализации наружу |
| Abstraction | Позволяет работать через contract | DIP прямо опирается на abstractions; ISP говорит делать interfaces узкими |
| Polymorphism | Позволяет заменять implementation без изменения caller-а | OCP и LSP используют polymorphism для расширения поведения |
| Inheritance | Позволяет строить иерархии типов | LSP ограничивает наследование: subtype не должен ломать ожидания base type |

Пример связи OCP, DIP и polymorphism:

```java
interface FeeCalculator {
    BigDecimal calculate(Payment payment);
}

class PaymentService {
    private final FeeCalculator feeCalculator;

    PaymentService(FeeCalculator feeCalculator) {
        this.feeCalculator = feeCalculator;
    }

    BigDecimal calculateFee(Payment payment) {
        return feeCalculator.calculate(payment);
    }
}
```

`PaymentService` зависит от abstraction, а не от concrete class. Новую реализацию `FeeCalculator` можно добавить без переписывания `PaymentService`.

Коротко:

```text
ООП дает language tools.
SOLID дает правила дизайна, как этими tools пользоваться без сильной связанности и хрупкой архитектуры.
```

### 5. SOLID

#### S - Single Responsibility Principle

Класс должен иметь одну основную причину для изменения.

Плохой пример: сервис одновременно рассчитывает цену, сохраняет заказ и отправляет email.

Лучше разделить:

- `OrderService` - бизнес-операция;
- `PriceCalculator` - расчет цены;
- `OrderRepository` - сохранение;
- `NotificationService` - уведомление.

#### O - Open/Closed Principle

Код должен быть открыт для расширения, но закрыт для изменения.

Типичный способ: использовать интерфейс и добавлять новые реализации без переписывания существующей логики.

#### L - Liskov Substitution Principle

Наследник должен корректно заменять базовый тип и не ломать ожидания клиента.

Если метод базового класса обещает работать, наследник не должен неожиданно бросать `UnsupportedOperationException` для нормального сценария.

#### I - Interface Segregation Principle

Лучше несколько узких интерфейсов, чем один большой интерфейс, который заставляет реализации поддерживать ненужные методы.

#### D - Dependency Inversion Principle

Высокоуровневая логика должна зависеть от абстракций, а не от конкретных классов.

```java
class OrderService {
    private final PaymentGateway paymentGateway;

    OrderService(PaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }
}
```

### 6. Интерфейсы и абстрактные классы

#### Интерфейс

Интерфейс описывает контракт поведения. Класс может реализовать несколько интерфейсов.

В современных версиях Java интерфейс может содержать:

- abstract methods;
- `default` methods;
- `static` methods;
- `private` helper methods;
- константы `public static final`.

Пример interface со всеми основными видами members:

```java
public interface NotificationSender {

    // public static final by default
    int MAX_MESSAGE_LENGTH = 500;

    // public abstract by default
    void send(String recipient, String message);

    // default method: has implementation, class can override it
    default void sendWelcomeMessage(String recipient) {
        send(recipient, "Welcome!");
    }

    // static method: called through interface name
    static boolean isValidRecipient(String recipient) {
        return recipient != null && recipient.contains("@");
    }

    // private helper method: used only inside interface
    private String trimMessage(String message) {
        return message.length() > MAX_MESSAGE_LENGTH
                ? message.substring(0, MAX_MESSAGE_LENGTH)
                : message;
    }

    // default method can use private helper
    default void sendSafe(String recipient, String message) {
        send(recipient, trimMessage(message));
    }
}
```

Класс реализует interface:

```java
public class EmailNotificationSender implements NotificationSender {

    @Override
    public void send(String recipient, String message) {
        System.out.println("Email to " + recipient + ": " + message);
    }
}
```

Использование:

```java
NotificationSender sender = new EmailNotificationSender();

sender.send("user@example.com", "Hello");
sender.sendWelcomeMessage("user@example.com");
sender.sendSafe("user@example.com", "Long text");

boolean valid = NotificationSender.isValidRecipient("user@example.com");
int maxLength = NotificationSender.MAX_MESSAGE_LENGTH;
```

Коротко:

```text
abstract method - contract, implementation must provide body.
default method  - method with body inside interface, inherited by implementing class.
static method   - utility method on interface itself.
private method  - helper only for code inside interface.
constant        - public static final field.
```

#### Default methods

`default method` - method в interface с готовой реализацией.

```java
public interface PaymentProviderClient {
    PaymentResult charge(ChargeCommand command);

    default boolean supportsRefund() {
        return false;
    }
}
```

Классы, которые реализуют interface, получают default behavior автоматически:

```java
public class SimplePaymentProviderClient implements PaymentProviderClient {
    @Override
    public PaymentResult charge(ChargeCommand command) {
        // charge payment
    }
}
```

Здесь `SimplePaymentProviderClient` не обязан реализовывать `supportsRefund()`: будет использована default реализация из interface.

Если конкретная реализация поддерживает refund, она может override method:

```java
public class RefundablePaymentProviderClient implements PaymentProviderClient {
    @Override
    public PaymentResult charge(ChargeCommand command) {
        // charge payment
    }

    @Override
    public boolean supportsRefund() {
        return true;
    }
}
```

Default methods полезны, когда нужно добавить новый method в interface и не сломать все существующие implementations.

Но не стоит превращать interface в место для сложной business logic. Если появляется много общего состояния или сложный алгоритм, возможно, лучше использовать abstract class или отдельный service/helper.

#### Абстрактный класс

Абстрактный класс может хранить состояние, иметь конструктор и частично реализованное поведение. Класс может наследоваться только от одного класса.

Абстрактный класс нельзя создать напрямую через `new`, но от него можно наследоваться.

Он полезен, когда у группы классов есть:

- общий тип;
- общее состояние;
- общий код;
- часть поведения, которую должны реализовать subclasses.

Пример:

```java
public abstract class PaymentProcessor {

    protected final AuditService auditService;

    protected PaymentProcessor(AuditService auditService) {
        this.auditService = auditService;
    }

    // ordinary method with common implementation
    public void process(Payment payment) {
        validate(payment);
        doProcess(payment);
        auditService.write(payment);
    }

    // common helper
    protected void validate(Payment payment) {
        if (payment.amount().signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    // abstract method: subclass must implement it
    protected abstract void doProcess(Payment payment);
}
```

Реализация:

```java
public class CardPaymentProcessor extends PaymentProcessor {

    public CardPaymentProcessor(AuditService auditService) {
        super(auditService);
    }

    @Override
    protected void doProcess(Payment payment) {
        // call card provider
    }
}
```

Другой subclass:

```java
public class BankTransferPaymentProcessor extends PaymentProcessor {

    public BankTransferPaymentProcessor(AuditService auditService) {
        super(auditService);
    }

    @Override
    protected void doProcess(Payment payment) {
        // create bank transfer
    }
}
```

Использование:

```java
PaymentProcessor processor = new CardPaymentProcessor(auditService);
processor.process(payment);
```

Но нельзя:

```java
PaymentProcessor processor = new PaymentProcessor(); // compile error
```

Что может быть в abstract class:

```text
fields;
constructor;
ordinary methods;
abstract methods;
protected/private helpers;
static methods;
constants.
```

Главное отличие от interface:

```text
interface describes contract;
abstract class can store state and common implementation.
```

Еще важный момент:

```text
class can extend only one class;
class can implement many interfaces.
```

Interview wording:

```text
Abstract class is used when related classes share common state or common behavior,
but some steps must be implemented by subclasses.
It cannot be instantiated directly and may contain both implemented and abstract methods.
```

#### Когда использовать интерфейс

- Нужно описать способность или контракт.
- Нужны разные независимые реализации.
- Нужна слабая связанность.
- Нужно удобно мокать зависимость в тестах.

Пример: приложение умеет списывать платеж через разных providers. Business service не должен знать детали конкретного provider.

```java
public interface PaymentProviderClient {
    PaymentResult charge(ChargeCommand command);
}

@Service
public class FreedomPayClient implements PaymentProviderClient {
    @Override
    public PaymentResult charge(ChargeCommand command) {
        // call FreedomPay API
    }
}

@Service
public class StripeClient implements PaymentProviderClient {
    @Override
    public PaymentResult charge(ChargeCommand command) {
        // call Stripe API
    }
}
```

`PaymentService` зависит от контракта, а не от конкретного HTTP client:

```java
@Service
public class PaymentService {
    private final PaymentProviderClient paymentProviderClient;

    public PaymentService(PaymentProviderClient paymentProviderClient) {
        this.paymentProviderClient = paymentProviderClient;
    }

    public PaymentResult pay(ChargeCommand command) {
        return paymentProviderClient.charge(command);
    }
}
```

#### Когда использовать абстрактный класс

- Есть общий базовый код и состояние.
- Есть настоящая иерархия типов.
- Нужно зафиксировать часть алгоритма для наследников.

Пример: несколько importers читают разные file formats, но общий алгоритм одинаковый: открыть файл, прочитать строки, распарсить, сохранить результат.

```java
public abstract class AbstractFileImporter {
    private final ImportRepository importRepository;

    protected AbstractFileImporter(ImportRepository importRepository) {
        this.importRepository = importRepository;
    }

    public final void importFile(Path path) {
        List<String> lines = readLines(path);
        List<ImportRecord> records = parse(lines);
        importRepository.saveAll(records);
    }

    protected abstract List<ImportRecord> parse(List<String> lines);

    private List<String> readLines(Path path) {
        // common file reading logic
    }
}
```

Наследник меняет только parsing:

```java
public class CsvFileImporter extends AbstractFileImporter {
    public CsvFileImporter(ImportRepository importRepository) {
        super(importRepository);
    }

    @Override
    protected List<ImportRecord> parse(List<String> lines) {
        // parse CSV lines
    }
}
```

Практическое правило: если нужна абстракция для разных реализаций - чаще выбирают interface. Если нужно переиспользовать общий код, состояние или template method - abstract class может быть уместнее.

### 7. equals, hashCode, toString

#### equals

`equals` определяет логическое равенство объектов.

`==` для objects сравнивает references: указывают ли две переменные на один и тот же object.

```java
User u1 = new User(1L, "Aruzhan");
User u2 = new User(1L, "Aruzhan");

System.out.println(u1 == u2);      // false
System.out.println(u1.equals(u2)); // depends on equals implementation
```

`u1` и `u2` могут содержать одинаковые данные, но это два разных objects:

```text
u1 -> User object #1
u2 -> User object #2
```

Если `User.equals()` сравнивает, например, `id`, тогда `u1.equals(u2)` может вернуть `true`.

Для primitives `==` сравнивает values:

```java
int a = 10;
int b = 10;

System.out.println(a == b); // true
```

Для `String` есть нюанс со String Pool:

```java
String s1 = "java";
String s2 = "java";

System.out.println(s1 == s2);      // true, same literal from String Pool
System.out.println(s1.equals(s2)); // true

String s3 = new String("java");

System.out.println(s1 == s3);      // false, different object
System.out.println(s1.equals(s3)); // true, same text
```

Коротко:

```text
== for primitives: compares values.
== for objects: compares references.
equals(): compares logical equality, if implemented correctly.
```

Контракт `equals`:

- reflexive: объект равен самому себе;
- symmetric: если `a.equals(b)`, то `b.equals(a)`;
- transitive: если `a.equals(b)` и `b.equals(c)`, то `a.equals(c)`;
- consistent: результат стабилен, пока не меняются участвующие поля;
- `x.equals(null)` всегда `false`.

#### hashCode

`hashCode` возвращает числовой хеш объекта.

Главное правило: если два объекта равны по `equals`, у них должен быть одинаковый `hashCode`.

Обратное не обязательно: одинаковый `hashCode` не означает, что объекты равны.

Пример:

```java
public class UserKey {
    private final String countryCode;
    private final String phoneNumber;

    public UserKey(String countryCode, String phoneNumber) {
        this.countryCode = countryCode;
        this.phoneNumber = phoneNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserKey userKey)) {
            return false;
        }
        return Objects.equals(countryCode, userKey.countryCode)
                && Objects.equals(phoneNumber, userKey.phoneNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(countryCode, phoneNumber);
    }
}
```

Здесь `equals` и `hashCode` используют одни и те же поля: `countryCode` и `phoneNumber`. Если добавить поле в `equals`, обычно его нужно учесть и в `hashCode`.

#### Почему это важно

`HashMap`, `HashSet` и `Hashtable` используют `hashCode` для выбора bucket, а `equals` - для проверки равенства ключей внутри bucket.

Если переопределить `equals`, но не переопределить `hashCode`, объект может некорректно работать как ключ в `HashMap` или элемент в `HashSet`.

#### toString

`toString` нужен для читаемого представления объекта в логах и отладке. Важно не выводить чувствительные данные: пароли, токены, секреты.

### 8. Immutable objects

#### Что это

Immutable object - объект, состояние которого нельзя изменить после создания.

#### Как создать immutable class

- сделать класс `final`;
- сделать поля `private final`;
- не давать setters;
- инициализировать состояние через constructor;
- для mutable полей делать defensive copy;
- не возвращать наружу изменяемые внутренние объекты напрямую.

Пример:

```java
public final class UserProfile {
    private final String name;
    private final List<String> roles;

    public UserProfile(String name, List<String> roles) {
        this.name = name;
        this.roles = List.copyOf(roles);
    }

    public String getName() {
        return name;
    }

    public List<String> getRoles() {
        return roles;
    }
}
```

#### Зачем нужна immutability

- проще reasoning о коде;
- безопаснее в многопоточности;
- удобно использовать как ключ в `HashMap`;
- меньше неожиданных side effects.

#### Records

`record` - удобный способ объявить простой immutable data carrier.

```java
public record UserDto(Long id, String name) {
}
```

Records хорошо подходят для DTO и value objects, но не заменяют полноценные entity-классы JPA.

### 9. String, StringBuilder, StringBuffer

#### String

`String` immutable. Любая операция изменения строки создает новый объект.

```java
String s = "hello";
s = s + " world";
```

Исходная строка не меняется, создается новая.

#### String Pool

Строковые литералы хранятся в string pool.

```java
String a = "java";
String b = "java";
System.out.println(a == b); // true
```

Но:

```java
String a = new String("java");
String b = "java";
System.out.println(a == b); // false
System.out.println(a.equals(b)); // true
```

Причина:

- `"java"` - string literal, он попадает в string pool;
- `new String("java")` принудительно создает новый объект `String` в heap;
- `==` сравнивает references, то есть указывают ли переменные на один и тот же объект;
- `equals` сравнивает содержимое строки.

Упрощенно:

```text
b -> "java" in string pool
a -> new String object in heap with same text "java"
```

Поэтому `a == b` возвращает `false`: это разные объекты. Но `a.equals(b)` возвращает `true`, потому что текст внутри строк одинаковый.

Для сравнения содержимого строк почти всегда используют `equals`, а не `==`.

#### StringBuilder

`StringBuilder` mutable и не synchronized. Используется для эффективной сборки строк в одном потоке.

#### StringBuffer

`StringBuffer` mutable и synchronized. Исторически использовался для многопоточной сборки строк, но на практике чаще выбирают `StringBuilder`, если нет реальной необходимости в синхронизации.

### 10. Collections Framework

#### Общая структура

Верхнеуровнево важно помнить две большие части:

```text
Iterable
└── Collection
    ├── List
    ├── Set
    └── Queue
        └── Deque

Map
```

Основные interfaces, которые чаще всего обсуждают:

- `List` - упорядоченная collection с доступом по индексу.
- `Set` - collection уникальных элементов.
- `Queue` - очередь для обработки элементов.
- `Map` - хранит пары key-value и не наследуется от `Collection`.

`Deque` - важный subtype `Queue`: двусторонняя очередь. Его часто обсуждают отдельно, но это не отдельная верхнеуровневая ветка рядом с `List`, `Set`, `Queue` и `Map`.

#### List

`ArrayList`:

- основан на массиве;
- быстрый доступ по индексу: `O(1)`;
- добавление в конец обычно `O(1)` amortized;
- вставка/удаление в середине `O(n)`;
- не synchronized.

Почему так:

- `ArrayList` хранит элементы во внутреннем массиве `Object[]`.
- Доступ по индексу быстрый, потому что JVM может сразу обратиться к нужной позиции массива: условно `elementData[index]`.
- При добавлении в конец, если во внутреннем массиве есть свободное место, элемент просто записывается в следующую позицию. Это `O(1)`.
- Если массив уже заполнен, `ArrayList` создает новый массив большего размера, копирует туда старые элементы и только потом добавляет новый элемент. Такая конкретная операция стоит `O(n)`.
- Но resize происходит не на каждом добавлении, а периодически. Поэтому средняя стоимость добавления в конец на длинной серии операций считается `O(1)` amortized.
- Вставка в середину медленнее, потому что элементы справа от позиции вставки нужно сдвинуть. Удаление из середины тоже требует сдвига элементов влево.

Пример:

```text
[A, B, C, _, _]  add D -> [A, B, C, D, _]  быстро
[A, B, C, D, E]  add F -> создать массив больше, скопировать A-E, добавить F
```

`LinkedList`:

- двусвязный список;
- реализует `List` и `Deque`;
- доступ по индексу `O(n)`;
- вставка/удаление через известный node/iterator может быть `O(1)`;
- на практике часто проигрывает `ArrayList` из-за плохой cache locality и большего расхода памяти.

Устройство `LinkedList`:

```text
first -> [prev=null, item=A, next] <-> [prev, item=B, next] <-> [prev, item=C, next=null] <- last
```

Каждый element хранится не в одном общем array, а в отдельном node object. Node обычно содержит:

- `item` - само значение;
- `prev` - reference на предыдущий node;
- `next` - reference на следующий node.

Из-за этого `LinkedList` не может быстро обратиться к `list.get(100)` как `ArrayList`. Нужно идти по цепочке nodes от начала или конца списка, поэтому доступ по index - `O(n)`.

Зато если нужный node уже найден, например через `ListIterator`, вставка или удаление рядом с ним не требует сдвигать большой массив: достаточно поменять несколько references `prev/next`.

Минус такого устройства: каждый element требует дополнительный node object и references. Nodes могут лежать в heap не рядом друг с другом, поэтому CPU cache используется хуже, чем у `ArrayList`, где элементы лежат во внутреннем array.

Основные операции `LinkedList`:

| Операция | Сложность | Почему |
| --- | --- | --- |
| `get(index)` | `O(n)` | Нужно пройти nodes от начала или конца списка |
| `addFirst(value)` | `O(1)` | Добавляется новый first node |
| `addLast(value)` / `add(value)` | `O(1)` | Добавляется новый last node |
| `removeFirst()` | `O(1)` | Удаляется first node |
| `removeLast()` | `O(1)` | Удаляется last node |
| `add(index, value)` | `O(n)` | Сначала нужно дойти до нужного index |
| `remove(index)` | `O(n)` | Сначала нужно дойти до нужного index |
| `remove(object)` | `O(n)` | Сначала нужно найти object |
| `contains(object)` | `O(n)` | Нужно пройти список |
| вставка/удаление через уже стоящий `ListIterator` | `O(1)` | Node уже найден |

Главная interview-ловушка: `LinkedList` не делает любую вставку/удаление `O(1)`. Если нужно сначала найти позицию по index или object, поиск будет `O(n)`.

Пример:

```java
List<String> values = new LinkedList<>();
values.add("A");
values.add("B");
values.add("C");

values.add(1, "X"); // O(n): нужно дойти до index 1
```

А вот через iterator удаление текущего элемента после поиска может быть `O(1)`:

```java
ListIterator<String> iterator = values.listIterator();
while (iterator.hasNext()) {
    if (iterator.next().equals("B")) {
        iterator.remove(); // node уже найден
        break;
    }
}
```

Практический вывод:

```text
ArrayList - обычно default choice для List.
ArrayDeque - обычно лучше для queue/deque.
LinkedList - нужен редко, только под конкретный access pattern.
```

#### Set

`HashSet`:

- основан на `HashMap`;
- не гарантирует порядок;
- операции `add`, `remove`, `contains` обычно `O(1)`;
- требует корректных `equals` и `hashCode`.

`LinkedHashSet`:

- сохраняет порядок вставки.

`TreeSet`:

- хранит элементы отсортированными;
- основан на tree structure;
- операции обычно `O(log n)`;
- требует `Comparable` или `Comparator`.

#### Queue и Deque

`Queue` используется для обработки элементов по очереди.

У `Queue` есть две группы методов для одних и тех же операций:

| Операция | С exception | Без exception |
| --- | --- | --- |
| Добавить элемент | `add(e)` | `offer(e)` |
| Получить и удалить первый элемент | `remove()` | `poll()` |
| Посмотреть первый элемент без удаления | `element()` | `peek()` |

Методы `add`, `remove`, `element` кидают exception при неуспехе:

- `add(e)` - добавляет элемент, но может кинуть exception, если очередь ограничена и места нет;
- `remove()` - получает и удаляет первый элемент, но кидает exception, если очередь пустая;
- `element()` - смотрит первый элемент без удаления, но кидает exception, если очередь пустая.

Методы `offer`, `poll`, `peek` не кидают exception для обычной ситуации неуспеха:

- `offer(e)` - пытается добавить элемент и возвращает `false`, если добавить не удалось;
- `poll()` - получает и удаляет первый элемент, возвращает `null`, если очередь пустая;
- `peek()` - смотрит первый элемент без удаления, возвращает `null`, если очередь пустая.

В backend-коде часто удобнее использовать `offer`, `poll`, `peek`, потому что пустая или заполненная очередь может быть нормальной ситуацией, а не ошибкой приложения.

`ArrayDeque` часто используют как стек или очередь. Он обычно быстрее `Stack` и `LinkedList` для таких сценариев.

`PriorityQueue` хранит элементы по приоритету, а не по порядку добавления.

#### Map

`HashMap`:

- хранит key-value;
- допускает один `null` ключ и несколько `null` values;
- не гарантирует порядок;
- не synchronized;
- операции обычно `O(1)`, но зависят от качества хеширования и количества коллизий.

`LinkedHashMap`:

- сохраняет порядок вставки или access-order;
- может использоваться для простого LRU-cache через `removeEldestEntry`.

`TreeMap`:

- хранит ключи отсортированными;
- операции обычно `O(log n)`.

`ConcurrentHashMap`:

- потокобезопасная map для concurrent access;
- не допускает `null` keys и `null` values;
- подходит для частых конкурентных чтений/записей.

#### HashMap internals

Упрощенный алгоритм `put`:

1. Вычисляется `hashCode` ключа.
2. Hash преобразуется в индекс bucket.
3. Если bucket пустой, создается новый node.
4. Если bucket занят, ключ сравнивается через `equals`.
5. При совпадении ключа value обновляется.
6. При коллизии добавляется новый node.
7. Если bucket становится слишком большим, список может преобразоваться в tree bin.

В Java 8+ при большом количестве коллизий bucket может перейти от linked list к tree structure, что улучшает поиск внутри bucket с `O(n)` до `O(log n)`.

Коллизия - это ситуация, когда разные keys попадают в один bucket.

Важно: для коллизии не обязательно, чтобы у keys был одинаковый `hashCode`. Достаточно, чтобы после расчета bucket index получился один и тот же bucket.

Упрощенно:

```text
bucketIndex = hash % bucketArraySize
```

Например, размер массива buckets = `16`:

```text
key A hash = 5
5 % 16 = 5

key B hash = 21
21 % 16 = 5
```

Hashes разные, но bucket один:

```text
bucket[5] -> A -> B
```

Пример на Java с искусственной коллизией:

```java
public class BadKey {
    private final String value;

    public BadKey(String value) {
        this.value = value;
    }

    @Override
    public int hashCode() {
        return 1; // all keys go to same bucket
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BadKey other)) {
            return false;
        }
        return value.equals(other.value);
    }
}
```

Использование:

```java
Map<BadKey, String> map = new HashMap<>();

BadKey k1 = new BadKey("A");
BadKey k2 = new BadKey("B");

map.put(k1, "first");
map.put(k2, "second");
```

Что происходит:

```text
k1.hashCode() -> 1 -> bucket X
bucket X empty -> put node(k1, first)

k2.hashCode() -> 1 -> same bucket X
bucket X occupied
k2.equals(k1) -> false
add new node in same bucket
```

Упрощенно внутри:

```text
bucket[X] -> Node(k1, "first") -> Node(k2, "second")
```

Если потом сделать:

```java
map.get(new BadKey("B"));
```

HashMap:

```text
1. hashCode -> same bucket X
2. compare with k1 using equals -> false
3. compare with k2 using equals -> true
4. return "second"
```

Если ключ логически тот же:

```java
map.put(new BadKey("A"), "updated");
```

То value обновится, а новый node не добавится:

```text
hashCode -> bucket X
equals with k1 -> true
value changes from "first" to "updated"
```

#### Comparable и Comparator

`Comparable` задает естественный порядок объекта:

```java
class User implements Comparable<User> {
    private final int age;

    public int compareTo(User other) {
        return Integer.compare(this.age, other.age);
    }
}
```

`Comparator` задает внешний порядок сортировки:

```java
users.sort(Comparator.comparing(User::name));
```

### 11. Exceptions

#### Что такое exception

`Exception` - объект, который описывает ошибочную или исключительную ситуацию во время выполнения программы.

Если exception не обработать, обычный поток выполнения прерывается, exception поднимается выше по call stack, и в итоге может завершить request, thread или всё приложение.

Пример:

```java
public Account findAccount(Long id) {
    return accountRepository.findById(id)
            .orElseThrow(() -> new AccountNotFoundException(id));
}
```

Здесь `AccountNotFoundException` сообщает, что приложение не может продолжить обычный сценарий, потому что account не найден.

#### Иерархия

Основная иерархия:

- `Throwable`
  - `Error`
  - `Exception`
    - checked exceptions
    - `RuntimeException`

`Error` обычно означает серьезные проблемы JVM или окружения: `OutOfMemoryError`, `StackOverflowError`. Обычно их не обрабатывают как бизнес-ошибки.

`Checked exceptions` нужно либо обработать, либо объявить в `throws`.

`Unchecked exceptions` наследуются от `RuntimeException` и не требуют обязательной обработки.

#### Когда использовать checked и unchecked

На практике в Spring Boot приложениях для бизнес-ошибок часто используют unchecked exceptions и централизованную обработку через `@ControllerAdvice`.

Checked exceptions уместны, когда вызывающий код реально может и должен восстановиться после ошибки.

#### try-with-resources

Используется для автоматического закрытия ресурсов, которые реализуют `AutoCloseable`.

```java
try (InputStream input = Files.newInputStream(path)) {
    return input.readAllBytes();
}
```

#### finally

`finally` выполняется после `try/catch`, но есть исключения: например, аварийное завершение JVM.

Не стоит делать `return` из `finally`, потому что это может скрыть исходное исключение.

### 12. Generics

#### Что это

Generics позволяют писать типобезопасный код с параметрами типов.

```java
List<String> names = new ArrayList<>();
```

Компилятор не позволит добавить в `List<String>` объект другого типа.

#### Type erasure

Generics в Java реализованы через type erasure. Это значит, что информация о параметрах типов в основном стирается на этапе компиляции.

Например, в runtime `List<String>` и `List<Integer>` имеют один и тот же raw type `List`.

#### Invariance

`List<Integer>` не является наследником `List<Number>`, хотя `Integer` является наследником `Number`.

```java
List<Integer> integers = List.of(1, 2, 3);
// List<Number> numbers = integers; // нельзя
```

#### Wildcards и PECS

PECS: Producer Extends, Consumer Super.

Если коллекция производит значения, используем `extends`:

```java
double sum(List<? extends Number> numbers) {
    return numbers.stream()
            .mapToDouble(Number::doubleValue)
            .sum();
}
```

Если коллекция принимает значения, используем `super`:

```java
void addIntegers(List<? super Integer> target) {
    target.add(1);
    target.add(2);
}
```

#### Ограничения generics

- нельзя создать `new T()`;
- нельзя создать массив `new T[]`;
- нельзя использовать primitive types как type parameter: нужен `Integer`, а не `int`;
- из-за type erasure нельзя надежно проверить `obj instanceof List<String>`.

### 13. Java 8+ features

#### Lambda

Lambda - компактная запись реализации functional interface.

```java
users.removeIf(user -> !user.active());
```

Lambda часто используется со Stream API, callbacks, sorting и functional interfaces.

Та же логика без lambda через anonymous class:

```java
users.removeIf(new Predicate<User>() {
    @Override
    public boolean test(User user) {
        return !user.active();
    }
});
```

То есть lambda `user -> !user.active()` заменяет реализацию метода `test` у `Predicate<User>`.

Еще более старый вариант без lambda и без `removeIf`:

```java
Iterator<User> iterator = users.iterator();

while (iterator.hasNext()) {
    User user = iterator.next();

    if (!user.active()) {
        iterator.remove();
    }
}
```

Пример с sorting.

С lambda:

```java
users.sort((u1, u2) -> u1.name().compareTo(u2.name()));
```

Без lambda:

```java
users.sort(new Comparator<User>() {
    @Override
    public int compare(User u1, User u2) {
        return u1.name().compareTo(u2.name());
    }
});
```

Коротко для интервью: lambda - это компактная запись anonymous implementation functional interface. Она не создает "магический новый тип логики", а короче записывает реализацию единственного abstract method.

#### Functional Interface

Functional interface имеет один abstract method.

Примеры из JDK:

- `Predicate<T>` - проверка условия;
- `Function<T, R>` - преобразование;
- `Consumer<T>` - действие без результата;
- `Supplier<T>` - поставщик значения;
- `UnaryOperator<T>` - преобразование типа в тот же тип.

Аннотация `@FunctionalInterface` не обязательна, но помогает компилятору проверить контракт.

#### Method reference

Method reference - короткая форма lambda.

```java
users.stream()
        .map(User::name)
        .toList();
```

#### Stream API

Stream API используется для декларативной обработки данных.

Операции бывают:

- intermediate: `map`, `filter`, `sorted`, `distinct`;
- terminal: `collect`, `toList`, `count`, `findFirst`, `forEach`.

Intermediate operations ленивые: они не выполняются, пока не вызвана terminal operation.

Пример:

```java
List<String> names = users.stream()
        .filter(User::active)
        .map(User::name)
        .sorted()
        .toList();
```

#### Частые Stream operations

`filter` оставляет элементы, которые подходят под условие.

```java
List<User> activeUsers = users.stream()
        .filter(User::active)
        .toList();
```

`map` преобразует один элемент в один другой элемент.

```java
List<String> names = users.stream()
        .map(User::name)
        .toList();
```

Здесь каждый `User` превращается в `String`.

`flatMap` преобразует один элемент в stream элементов и объединяет вложенные streams в один stream.

```java
List<String> roles = users.stream()
        .flatMap(user -> user.roles().stream())
        .distinct()
        .toList();
```

Без `flatMap` можно получить вложенную структуру:

```java
Stream<Stream<String>> nested = users.stream()
        .map(user -> user.roles().stream());
```

С `flatMap` получается один общий stream:

```text
Stream<User> -> Stream<String>
```

`sorted` сортирует элементы.

```java
List<User> sorted = users.stream()
        .sorted(Comparator.comparing(User::name))
        .toList();
```

`distinct` убирает дубликаты через `equals`/`hashCode`.

```java
List<String> uniqueNames = names.stream()
        .distinct()
        .toList();
```

`limit` и `skip` полезны для ограничения stream.

```java
List<User> page = users.stream()
        .skip(20)
        .limit(10)
        .toList();
```

Для real database pagination лучше использовать SQL/JPA pagination, а не загружать все данные в память и потом делать `skip/limit`.

`peek` выполняет side effect и обычно используется только для debugging.

```java
users.stream()
        .peek(user -> log.debug("User: {}", user.id()))
        .filter(User::active)
        .toList();
```

Не стоит использовать `peek` для business logic.

#### Terminal operations

`toList` собирает stream в list.

```java
List<String> names = users.stream()
        .map(User::name)
        .toList();
```

В современных Java `Stream.toList()` возвращает unmodifiable list. Если нужен mutable list, можно использовать `collect(Collectors.toCollection(ArrayList::new))`.

`collect` используется для более гибкого сбора результата.

```java
Map<Long, User> usersById = users.stream()
        .collect(Collectors.toMap(User::id, Function.identity()));
```

`count` считает элементы.

```java
long activeCount = users.stream()
        .filter(User::active)
        .count();
```

`findFirst` возвращает первый элемент с учетом порядка stream.

```java
Optional<User> firstActive = users.stream()
        .filter(User::active)
        .findFirst();
```

`findAny` может вернуть любой подходящий элемент. Он полезнее для unordered/parallel streams.

`anyMatch`, `allMatch`, `noneMatch` проверяют условия.

```java
boolean hasBlocked = users.stream()
        .anyMatch(User::blocked);

boolean allActive = users.stream()
        .allMatch(User::active);
```

`forEach` выполняет действие для каждого элемента.

```java
users.stream()
        .forEach(user -> log.info("User {}", user.id()));
```

Для преобразования данных обычно лучше использовать `map/filter/toList`, а не изменять внешнее состояние внутри `forEach`.

`reduce` сворачивает stream в одно значение.

```java
BigDecimal total = payments.stream()
        .map(Payment::amount)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
```

#### Grouping and partitioning

`groupingBy` группирует элементы по key.

```java
Map<PaymentStatus, List<Payment>> paymentsByStatus = payments.stream()
        .collect(Collectors.groupingBy(Payment::status));
```

`partitioningBy` делит элементы на две группы: `true` и `false`.

```java
Map<Boolean, List<User>> usersByActive = users.stream()
        .collect(Collectors.partitioningBy(User::active));
```

#### Stream API pitfalls

- Stream не хранит данные, а обрабатывает источник данных.
- Stream нельзя переиспользовать после terminal operation.
- `parallelStream` не всегда быстрее и может навредить, если задача маленькая, блокирующая или использует общий mutable state.
- Side effects внутри `map/filter` ухудшают читаемость и могут ломать parallel execution.
- `map` не должен использоваться для side effects. Его цель - преобразование значения.
- `forEach` с изменением внешней mutable collection может привести к ошибкам, особенно при parallel stream.
- Stream API не заменяет SQL. Фильтрацию, сортировку и pagination больших наборов данных лучше делать на уровне database.

#### Optional

`Optional` показывает, что значение может отсутствовать.

Хорошее использование:

```java
return userRepository.findById(id)
        .map(UserDto::from)
        .orElseThrow(() -> new UserNotFoundException(id));
```

Не стоит использовать `Optional` как поле entity или DTO. Обычно он полезен как return type метода.

#### Date/Time API

Java 8 добавила `java.time`.

Основные классы:

- `LocalDate` - дата без времени;
- `LocalTime` - время без даты;
- `LocalDateTime` - дата и время без timezone;
- `Instant` - момент времени в UTC;
- `ZonedDateTime` - дата и время с timezone;
- `Duration` - длительность во времени;
- `Period` - период в датах.

Для хранения момента события часто используют `Instant`.

#### Records

Records удобны для immutable data carriers:

```java
public record CreateUserRequest(String name, String email) {
}
```

Record автоматически создает constructor, accessors, `equals`, `hashCode`, `toString`.

#### Pattern matching basics

Pattern matching упрощает работу с `instanceof`:

```java
if (value instanceof String text) {
    System.out.println(text.toUpperCase());
}
```

### 14. Multithreading and Concurrency Basics

#### Зачем это нужно на бэкенде

Запущенное Spring Boot приложение - это один OS process. Внутри него работает JVM, а внутри JVM - много threads одновременно: main thread, потоки веб-сервера (по одному на HTTP-запрос), потоки scheduler'а, потоки `@KafkaListener`/`@RabbitListener`, потоки GC.

```text
OS
+-- process: java -jar banking-lab.jar
    +-- JVM
    +-- Heap: общие объекты приложения
    +-- main thread
    +-- web server threads
    +-- scheduler threads
    +-- Kafka/Rabbit listener threads
    +-- GC threads
```

Все threads одного process разделяют общий heap, но у каждого свой stack:

```text
Process
+-- Heap: общая память для объектов
+-- Thread 1
|   +-- Stack 1
+-- Thread 2
|   +-- Stack 2
+-- Thread 3
    +-- Stack 3
```

Объекты обычно лежат в heap. Локальные переменные метода и references лежат в stack конкретного thread. Но reference из stack может указывать на общий object в heap.

Если запустить два экземпляра одного Spring Boot application, например на разных ports или в двух Docker containers, это будут два отдельных processes: у каждого своя JVM, свой heap и свои threads.

#### 1. Базовые понятия: process, thread, concurrency, parallelism

`Process` - отдельный запущенный экземпляр программы со своей памятью.

`Thread` - поток выполнения внутри process.

`Concurrency` - общий подход: программа умеет работать с несколькими задачами за один период времени. Это не всегда означает, что задачи физически выполняются одновременно.

`Multithreading` - один из способов реализовать concurrency через несколько threads внутри одного process.

`Parallelism` - когда задачи реально выполняются одновременно, например на разных CPU cores.

```text
Concurrency
+-- multithreading
+-- async / event loop
+-- non-blocking IO
+-- multiprocessing
```

Например, Spring MVC backend обычно обрабатывает много HTTP requests разными threads. Это и multithreading, и concurrency. Но concurrency может быть и без нескольких threads: event loop может обслуживать много IO operations на одном thread за счет non-blocking IO.

Thread - это не CPU core. Thread - это единица выполнения, которую операционная система планирует на CPU core.

```text
Thread       = что выполнять.
CPU core     = где реально выполнять instructions.
OS scheduler = решает, какой thread сейчас дать какому core.
```

Если у процессора один core и десять threads, реально в один момент выполняется только один thread - остальные ждут, а OS scheduler быстро переключает threads между собой. Это concurrency без настоящего parallelism.

```text
1 CPU core
+-- thread A выполняется
+-- thread B ждет
+-- thread C ждет
+-- scheduler быстро переключает A/B/C
```

Если у процессора четыре cores и десять threads, одновременно реально могут выполняться до четырех threads, остальные ждут своей очереди.

Backend examples: web server обрабатывает много HTTP requests разными threads; scheduler запускает periodic jobs; `@Async` выполняет background tasks; `@KafkaListener`/`@RabbitListener` обрабатывают сообщения; `ExecutorService` выполняет задачи в thread pool.

#### 2. Task как объект: Runnable, Callable, Future

Обычный вызов метода выполняется сразу в текущем thread и блокирует его до завершения:

```java
notificationService.sendNotification();
BigDecimal rate = exchangeRateClient.getRate("USD");
```

```text
current thread
  -> sendNotification()
  -> getRate("USD")
  -> продолжает работу
```

`Runnable` и `Callable` не вызывают метод сразу - они описывают task как объект, который можно передать другому механизму выполнения: thread, executor или framework mechanism.

`Runnable` - task без результата:

```java
Runnable task = () -> notificationService.sendNotification();
```

`Callable<T>` - task с результатом и checked exception:

```java
Callable<BigDecimal> task = () -> exchangeRateClient.getRate("USD");
```

Через `ExecutorService` задача реально запускается:

```java
executorService.submit(() -> notificationService.sendNotification()); // как Runnable

Future<BigDecimal> future = executorService.submit(
        () -> exchangeRateClient.getRate("USD")
); // как Callable
BigDecimal rate = future.get();
```

`Future` - ссылка на результат, который будет готов позже; `future.get()` ждет этот результат.

В Spring эти идеи часто спрятаны внутри более высокоуровневых механизмов: `@Async`, `@Scheduled`, `@KafkaListener`, `@RabbitListener`, executors внутри библиотек. Но базовая модель та же: есть task, которую выполняет thread или thread pool.

#### 3. Главная проблема: shared mutable state и race condition

Если каждый thread работает только со своими локальными данными, проблем меньше:

```java
public BigDecimal calculateFee(Payment payment) {
    BigDecimal rate = new BigDecimal("0.01"); // локальная переменная конкретного вызова
    return payment.amount().multiply(rate);
}
```

Проблемы начинаются, когда несколько threads читают и изменяют один общий object, например поле singleton Spring bean:

```java
public class Counter {
    private int value;

    public void increment() {
        value++;
    }
}
```

`value++` выглядит как одна операция, но фактически это несколько шагов: прочитать текущее значение -> увеличить -> записать новое значение. Если два потока сделают это одновременно, одно обновление может потеряться - это и есть `race condition` (конкретно этот случай называют lost update): результат зависит от непредсказуемого порядка выполнения потоков.

Из этого вытекают два разных требования, которые важно не путать:

```text
Atomicity  = операция должна выполниться целиком, без вмешательства другого thread.
Visibility = один thread должен увидеть изменения, сделанные другим thread.
```

Для `counter++` нужна atomicity. Для stop flag часто достаточно visibility:

```java
private boolean running = true;
```

Если один thread изменит `running`, другой thread не обязан сразу увидеть это изменение без специальных гарантий.

#### 4. synchronized и monitor

`Monitor` - механизм синхронизации, связанный с объектом в Java. У каждого объекта есть monitor lock. Когда thread входит в `synchronized` block или `synchronized` method, он пытается захватить monitor соответствующего объекта: если monitor свободен, thread входит внутрь, если занят другим thread - ждет.

```java
synchronized (lock) {
    // critical section
}
```

Для instance method:

```java
public synchronized void increment() {
    value++;
}
```

это примерно то же самое, что:

```java
public void increment() {
    synchronized (this) {
        value++;
    }
}
```

Для `static synchronized` method monitor берется у объекта класса, например `MyService.class`.

`synchronized` решает две задачи сразу:

- mutual exclusion - только один thread одновременно выполняет critical section на одном monitor;
- visibility - изменения внутри synchronized block становятся видимыми другому thread, который потом зайдет в synchronized block на том же monitor.

Пример безопасного счетчика:

```java
public class Counter {
    private int value;

    public synchronized void increment() {
        value++;
    }

    public synchronized int getValue() {
        return value;
    }
}
```

Пример с отдельным lock object:

```java
public class Account {
    private final Object lock = new Object();
    private BigDecimal balance = BigDecimal.ZERO;

    public void deposit(BigDecimal amount) {
        synchronized (lock) {
            balance = balance.add(amount);
        }
    }

    public BigDecimal getBalance() {
        synchronized (lock) {
            return balance;
        }
    }
}
```

Важное правило: для чтения и записи одного shared state нужно использовать один и тот же lock. Если write защищен одним lock, а read идет без lock или с другим lock, guarantees можно потерять.

Типичные ошибки: синхронизировать write, но читать без synchronized; использовать разные lock objects для одного shared state; держать lock во время долгого HTTP/database call; синхронизироваться на publicly accessible object, например `String` literal; делать слишком большой synchronized block и снижать concurrency.

#### 5. volatile

`volatile` гарантирует только visibility изменений между потоками, без mutual exclusion. Если один thread записал значение в volatile field, другой thread при чтении увидит актуальное значение.

Типичный use case - stop flag:

```java
public class Worker {
    private volatile boolean running = true;

    public void stop() {
        running = false;
    }

    public void run() {
        while (running) {
            doWork();
        }
    }
}
```

Без `volatile` thread внутри `run` не обязан быстро увидеть, что другой thread вызвал `stop`.

Важно: `volatile` не делает compound operations atomic. `counter++` с `volatile` все равно небезопасен:

```java
private volatile int counter;

public void increment() {
    counter++; // volatile не спасает: read-modify-write все еще из трех шагов
}
```

Для счетчиков нужен `AtomicInteger`, `LongAdder` или `synchronized`.

Когда `volatile` подходит: simple flags (`running`, `initialized`, `shutdownRequested`), один thread пишет - другие читают, нет compound read-modify-write операции, нет invariant из нескольких полей.

Когда не подходит: `counter++`, check-then-act logic, изменение нескольких связанных полей сразу.

#### 6. synchronized vs volatile

| | `volatile` | `synchronized` |
| --- | --- | --- |
| Visibility | да | да |
| Mutual exclusion (блокирует другие threads) | нет | да |
| Делает compound operation atomic | нет | да |
| Типичный сценарий | флаг/статус | shared mutable state, составные операции |

Простая аналогия: `volatile` - табличка, которую все видят в актуальном состоянии. `synchronized` - дверь в комнату, куда одновременно может зайти только один thread и безопасно изменить общее состояние.

#### 7. wait/notify и Lock

`wait`, `notify`, `notifyAll` - методы класса `Object`, которые координируют потоки через monitor объекта: один thread ждет условия, другой thread сообщает, что условие могло измениться. У каждого object есть не только lock (monitor), но и связанный с ним `wait set` - набор threads, которые сейчас ждут на этом объекте.

`wait()` освобождает monitor текущего object и переводит thread в его `wait set`; thread засыпает, пока его не разбудят через `notify`/`notifyAll` или не истечет timeout, или он не будет прерван. Перед тем как метод `wait()` вернет управление, thread должен заново захватить monitor.

`notify()` будит один произвольный thread из `wait set` - какой именно, не специфицировано. `notifyAll()` будит все threads из `wait set`; каждый разбуженный thread все равно должен заново захватить monitor, поэтому просыпаются по очереди.

Пример: простая bounded queue, producer ждет свободное место, consumer ждет элемент.

```java
public class BoundedQueue<T> {
    private final Queue<T> items = new ArrayDeque<>();
    private final int capacity;

    public BoundedQueue(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void put(T item) throws InterruptedException {
        while (items.size() == capacity) {
            wait();
        }
        items.add(item);
        notifyAll();
    }

    public synchronized T take() throws InterruptedException {
        while (items.isEmpty()) {
            wait();
        }
        T item = items.poll();
        notifyAll();
        return item;
    }
}
```

Что здесь происходит: `put` проверяет условие `items.size() == capacity`; если очередь полная, thread вызывает `wait()` - monitor освобождается, thread засыпает и позволяет другим threads зайти в synchronized methods этого object. Когда `take()` заберет элемент, он вызывает `notifyAll()` и будит спящие threads, включая тех, кто ждал в `put`. Разбуженный thread заново захватывает monitor и повторно проверяет условие в цикле `while` - если места по-прежнему нет, снова вызывает `wait()`.

Правила: вызывать `wait`/`notify`/`notifyAll` только внутри synchronized block на том же object, иначе будет `IllegalMonitorStateException`; условие проверять в цикле `while`, а не `if`, потому что может быть spurious wakeup (thread иногда просыпается без реального `notify`), а также потому что несколько threads могут проснуться на `notifyAll`, но условие успеет снова стать неверным, пока thread ждал monitor. На практике чаще предпочитают готовые инструменты из `java.util.concurrent`, например `BlockingQueue`, вместо ручного `wait/notify`.

`ReentrantLock` дает больше возможностей, чем `synchronized`: `tryLock`, interruptible lock, fairness policy, несколько `Condition`. Но lock нужно освобождать вручную:

```java
lock.lock();
try {
    // critical section
} finally {
    lock.unlock();
}
```

`synchronized` проще и часто достаточен; `ReentrantLock` нужен, когда требуются дополнительные возможности вроде `tryLock` или нескольких conditions.

#### 8. ExecutorService и thread pools

`ExecutorService` управляет pool of threads и отделяет постановку задач от создания threads: это объект, которому можно отдать `Runnable` или `Callable`, а он решит, какой worker thread выполнит эту task.

```text
application code
  -> submit task
  -> ExecutorService
  -> worker thread from pool
  -> task executes
  -> Future stores result/status
```

```java
ExecutorService executor = Executors.newFixedThreadPool(4);

Future<Integer> future = executor.submit(() -> 42);
Integer result = future.get();

executor.shutdown();
```

Что здесь происходит: `newFixedThreadPool(4)` создает pool максимум из 4 worker threads; `submit(...)` кладет task на выполнение; один из worker threads выполняет lambda; `submit` возвращает `Future<Integer>`; `future.get()` ждет результат; `shutdown()` говорит executor больше не принимать новые tasks и завершиться после выполнения уже принятых.

Зачем thread pool: не создавать новый thread на каждую задачу, ограничить количество одновременно выполняемых tasks, переиспользовать threads, управлять shutdown.

Backend nuance: если task делает blocking IO, например HTTP/database call, thread будет ждать - поэтому для blocking tasks часто используют отдельный executor, чтобы не забить общий pool.

Типичные ошибки: создать executor и не закрыть его; использовать слишком большой pool и перегрузить database/external service; использовать слишком маленький pool и получить очередь задач; запускать blocking IO в common pool без понимания последствий; сразу делать `future.get()` после `submit` и терять смысл async execution.

#### 9. CompletableFuture

`CompletableFuture` используется для асинхронных вычислений и композиции задач, без немедленной блокировки потока.

```java
CompletableFuture<User> userFuture =
        CompletableFuture.supplyAsync(() -> userClient.getUser(id));

CompletableFuture<List<Order>> ordersFuture =
        CompletableFuture.supplyAsync(() -> orderClient.getOrders(id));

UserProfile profile = userFuture
        .thenCombine(ordersFuture, UserProfile::new)
        .join();
```

Основные операции:

- `supplyAsync` - запустить task с результатом (`runAsync` - без результата);
- `thenApply` - преобразовать результат;
- `thenCompose` - выполнить следующий async step, когда он сам возвращает `CompletableFuture` (без этого получился бы nested future `CompletableFuture<CompletableFuture<...>>`);
- `thenCombine` - объединить два независимых async результата;
- `exceptionally` - обработать ошибку и вернуть fallback;
- `join`/`get` - дождаться результата. `get()` бросает checked exceptions (`InterruptedException`, `ExecutionException`), `join()` бросает unchecked `CompletionException`.

```java
CompletableFuture<UserProfile> profileFuture = userFuture
        .thenCombine(ordersFuture, UserProfile::new)
        .exceptionally(ex -> UserProfile.empty(id));
```

Fallback нельзя добавлять механически: для критичных операций вроде платежей лучше явно вернуть ошибку или unknown state, чем скрыть failure пустым объектом.

Важно: `join`/`get` блокируют текущий thread. Плохой пример, который убивает смысл асинхронности:

```java
User user = CompletableFuture
        .supplyAsync(() -> userClient.getUser(id))
        .join();
```

Польза появляется, когда несколько независимых задач запускаются параллельно, а результат ожидается позже. Если executor не передать явно, используется common pool; для blocking IO в production-коде часто лучше передавать отдельный executor.

#### 10. Compare-And-Swap (CAS)

`Compare-And-Swap` - atomic операция на уровне процессора с тремя аргументами: адрес памяти, ожидаемое значение и новое значение.

```text
compareAndSwap(memoryLocation, expectedValue, newValue):
    if memoryLocation == expectedValue:
        memoryLocation = newValue
        return true
    else:
        return false
```

Чтение, сравнение и запись выполняются как одна неделимая операция - другой thread не может вклиниться между "прочитать" и "записать". CAS дает lock-free способ безопасно менять shared state, без `synchronized`, без блокировки потока.

`AtomicInteger.incrementAndGet()` внутри устроен через retry loop поверх CAS:

```java
public class Counter {
    private final AtomicInteger value = new AtomicInteger(0);

    public void increment() {
        int current;
        int next;
        do {
            current = value.get();
            next = current + 1;
        } while (!value.compareAndSet(current, next));
    }
}
```

Если другой thread успел изменить value между `get()` и `compareAndSet()`, попытка проваливается и цикл повторяется, пока CAS не пройдет успешно.

CAS проверяет только "значение осталось тем же", а не то, менялось ли оно между чтением и записью - это ABA problem:

```text
Thread 1 читает value = A
Thread 2 меняет A -> B -> A
Thread 1 делает CAS(A, C) -> успех, хотя состояние по факту менялось дважды
```

Для примитивов (`int`/`long`) это обычно не проблема. Для ссылок, где важен сам факт изменения объекта, есть `AtomicStampedReference` (добавляет version stamp) и `AtomicMarkableReference`.

Сравнение с `synchronized`:

| | `synchronized` | CAS / Atomic |
| --- | --- | --- |
| Механизм | lock, blocking | lock-free, retry loop |
| При contention | thread паркуется и не тратит CPU | busy-spin: поток тратит CPU на повторные попытки |
| Когда уместнее | сложная критическая секция, несколько переменных сразу | простая операция над одной переменной |

#### 11. Atomic classes и concurrent collections

Atomic classes помогают делать простые atomic operations без `synchronized`, используя CAS внутри:

```java
private final AtomicInteger counter = new AtomicInteger();

public void increment() {
    counter.incrementAndGet();
}
```

Самые частые atomic classes:

- `AtomicInteger`/`AtomicLong` - atomic счетчики;
- `AtomicBoolean` - atomic boolean flag;
- `AtomicReference<T>` - atomic ссылка на object;
- `LongAdder` - counter для высокой конкуренции, когда много threads часто делают increment; часто выбирают для metrics counters под высокой нагрузкой.

Редкие atomic classes вроде `AtomicStampedReference`, `AtomicMarkableReference` и field updaters существуют, но для обычного backend interview обычно достаточно понимать основные classes выше.

Concurrent collections:

- `ConcurrentHashMap` - потокобезопасная map, хорошо подходит для concurrent reads/writes, не допускает `null`; операции вроде `computeIfAbsent` помогают делать атомарные обновления;
- `CopyOnWriteArrayList` - хорош для частых чтений и редких записей, при изменении копирует массив, не подходит для частых записей;
- `BlockingQueue` - очередь для producer-consumer сценариев, `put` может ждать свободное место, `take` может ждать элемент.

Важно: concurrent collection защищает свою внутреннюю структуру, но не всегда защищает вашу business logic целиком. Даже с concurrent map это все еще check-then-act logic:

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

Лучше использовать atomic operation:

```java
map.computeIfAbsent(key, ignored -> loadValue());
```

#### 12. Deadlock и типичные ошибки на бэкенде

`Deadlock` возникает, когда threads навсегда ждут ресурсы друг друга:

```text
Thread A держит lock 1 и ждет lock 2.
Thread B держит lock 2 и ждет lock 1.
```

Как снижать риск: брать locks в одном порядке; использовать timeouts через `tryLock`; минимизировать размер critical sections; избегать вложенных locks без необходимости; не держать lock во время HTTP/database calls.

Common backend pitfalls: shared mutable state в singleton Spring beans без синхронизации; mutable static fields; `counter++` без atomic/synchronized; `volatile` для сложной business operation; blocking calls внутри common pool; слишком большой thread pool, который перегружает database; забытый `executor.shutdown()`; `CompletableFuture.join()` сразу после запуска async task; fallback в async code, который скрывает важную ошибку.

Interview wording:

```text
В Java backend multithreading чаще всего проявляется через web request threads,
schedulers, async methods, message listeners и executors. Главный риск - shared
mutable state. Для простых flags подходит volatile, для compound operations нужен
synchronized/Lock/atomic classes, а для коллекций - java.util.concurrent. При этом
нужно помнить про visibility, atomicity, deadlocks и размер thread pools.
```
