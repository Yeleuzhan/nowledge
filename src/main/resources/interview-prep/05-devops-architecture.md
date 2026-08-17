# DevOps, Observability and Architecture Interview Prep

[← Назад к общему файлу](java-backend-interview-prep.md)

Цель файла: подготовка по tools, DevOps, observability и architecture basics для Java Backend Developer interview.

Фокус: Git, Maven/Gradle, Docker, CI/CD, environments/configuration, logging, metrics, health checks, design patterns и monolith vs microservices.

## Структура файла

1. [Tools, DevOps & Observability Basics](#vi-tools-devops--observability-basics)
   - [Git basics](#1-git-basics)
   - [Maven and Gradle basics](#2-maven-and-gradle-basics)
   - [Docker basics](#3-docker-basics)
   - [CI/CD basics](#4-cicd-basics)
   - [Logging](#6-logging)
   - [Metrics](#7-metrics)
   - [Health checks](#8-health-checks)
2. [Software Engineering & Architecture Basics](#vii-software-engineering--architecture-basics)
   - [Design patterns basics](#1-design-patterns-basics)
   - [Monolith vs microservices basics](#2-monolith-vs-microservices-basics)

## VI. Tools, DevOps & Observability Basics

### 1. Git basics

#### Зачем нужен Git

Git - distributed version control system. Он позволяет хранить историю изменений, работать в branches, делать code review и безопасно возвращаться к предыдущим версиям кода.

Важно уверенно понимать обычный daily workflow:

1. Создать branch от актуальной main/develop ветки.
2. Сделать изменения.
3. Закоммитить логически связанные изменения.
4. Отправить branch в remote repository.
5. Открыть pull request / merge request.
6. Пройти review и CI checks.
7. Слить изменения.

#### Clone и локальная копия проекта

`git clone` скачивает remote repository на локальный компьютер.

Пример:

```bash
git clone https://github.com/company/payment-service.git
```

После clone локально появляется папка проекта:

- обычные project files: source code, `pom.xml`, `README.md`, configs;
- скрытая папка `.git`, где Git хранит историю commits, branches, tags и информацию о remote repository;
- локальная working tree - файлы, которые разработчик видит и редактирует в IDE;
- ссылка на remote repository, обычно с именем `origin`.

Важно: Git не просто скачивает текущие файлы как zip archive. Он также скачивает историю repository, поэтому локально можно смотреть commits, создавать branches, сравнивать изменения и возвращаться к предыдущим версиям.

Упрощенно:

```text
Remote repository: GitHub / GitLab / Bitbucket
        |
        | git clone
        v
Local repository on developer computer
```

#### Push

`git push` отправляет локальные commits в remote repository.

Обычный flow:

```bash
git checkout -b feature/payment-validation
# change files
git add .
git commit -m "Add payment validation"
git push origin feature/payment-validation
```

Что происходит при push:

1. Git берет commits, которые есть локально, но еще отсутствуют в remote branch.
2. Отправляет эти commits в remote repository.
3. Remote repository обновляет branch, например `feature/payment-validation`.
4. После этого другие разработчики и CI/CD могут увидеть эти изменения.
5. Обычно после push открывают pull request / merge request.

`git push` не отправляет "все файлы компьютера". Он отправляет только committed changes из Git repository. Незакоммиченные изменения в working tree не попадут в remote repository.

#### Commit

Commit - snapshot изменений с сообщением.

Хороший commit:

- содержит одну логическую порцию изменений;
- имеет понятное сообщение;
- не смешивает unrelated refactoring, formatting и feature changes;
- не содержит secrets, generated мусор и локальные настройки IDE.

#### Branch

Branch позволяет изолированно работать над задачей.

Типичные branches:

- `main` / `master` - production-ready или основная ветка;
- `develop` - интеграционная ветка, если используется Git Flow;
- feature branch - ветка под конкретную задачу;
- hotfix branch - срочное исправление production issue.

#### Merge и rebase

`merge` сохраняет историю ветвления и создает merge commit, если нужен.

`rebase` переносит commits текущей branch поверх другой branch и делает историю линейнее.

Важно понимать: не стоит делать rebase уже опубликованной shared branch без договоренности с командой, потому что rebase переписывает историю commits.

Пример ситуации:

```text
main:    A---B---C
feature:     \---D---E
```

Developer создал `feature` от commit `B` и сделал commits `D` и `E`. Пока он работал, в `main` появился новый commit `C`.

Merge:

```bash
git switch feature
git merge main
```

Результат:

```text
main:    A---B---C
feature:     \---D---E---M
              \       /
               ---C---
```

`M` - merge commit. История показывает, что ветки расходились и потом были объединены. Commits `D` и `E` не переписываются.

Rebase:

```bash
git switch feature
git rebase main
```

Результат:

```text
main:    A---B---C
feature:         \---D'---E'
```

`D'` и `E'` - новые commits с новыми hashes. По смыслу изменения те же, но история переписана так, будто feature началась от актуального `main`.

Practical rule:

```text
merge  - безопаснее для shared branch, сохраняет историю ветвления;
rebase - удобно для своей локальной feature branch, делает историю линейной.
```

#### Pull request / merge request

Pull request - место для review изменений перед merge.

Что обычно смотрят на review:

- корректность бизнес-логики;
- edge cases;
- readability;
- тесты;
- backward compatibility;
- security risks;
- влияние на performance и operational behavior.

### 2. Maven and Gradle basics

#### Build tool

Build tool автоматизирует сборку проекта:

- скачивает dependencies;
- компилирует код;
- запускает tests;
- собирает artifact;
- управляет plugins;
- помогает запускать static checks.

В Java backend чаще всего встречаются Maven и Gradle.

#### Maven

Maven использует `pom.xml`.

Основные concepts:

- `groupId`, `artifactId`, `version` - координаты artifact;
- `dependencies` - внешние библиотеки;
- `plugins` - расширения lifecycle;
- `profiles` - варианты сборки под разные сценарии;
- multi-module project - проект из нескольких Maven modules.

Типичные команды:

```bash
mvn clean test
mvn clean package
mvn clean verify
```

#### Maven lifecycle

У Maven есть lifecycle phases.

В IDE, например IntelliJ IDEA, в Maven tool window обычно виден блок `Lifecycle`:

- `clean`;
- `validate`;
- `compile`;
- `test`;
- `package`;
- `verify`;
- `install`;
- `site`;
- `deploy`.

Это не просто отдельные случайные команды. Это phases Maven lifecycle.

Что делает каждая phase:

- `clean` - удаляет результаты предыдущей сборки, обычно папку `target`;
- `validate` - проверяет, что project structure и configuration корректны для сборки;
- `compile` - компилирует main source code из `src/main/java`;
- `test` - компилирует и запускает unit tests из `src/test/java`;
- `package` - собирает artifact, например `.jar` или `.war`;
- `verify` - запускает дополнительные проверки, например integration tests или quality checks, если они настроены;
- `install` - кладет собранный artifact в local Maven repository на компьютере разработчика, обычно в `~/.m2/repository`;
- `site` - генерирует project documentation/site, на практике в backend-разработке используется редко;
- `deploy` - публикует artifact в remote Maven repository, например Nexus или Artifactory.

Если выполнить позднюю phase, Maven выполнит и предыдущие phases.

Например:

```bash
mvn package
```

Обычно выполнит цепочку:

```text
validate -> compile -> test -> package
```

А команда:

```bash
mvn clean package
```

сначала удалит старую папку `target`, затем заново соберет проект.

#### Что такое `.m2`

`.m2` - домашняя папка Maven на компьютере разработчика.

Обычно путь такой:

```text
Windows: C:\Users\<user>\.m2
Linux/macOS: ~/.m2
```

Главное внутри:

```text
.m2/repository
```

Это local Maven repository.

Зачем он нужен:

- Maven кэширует там downloaded dependencies из remote repositories, например Maven Central или Nexus;
- `mvn install` кладет туда artifacts, собранные локально;
- другой локальный проект может взять dependency из `.m2/repository`, даже если artifact еще не опубликован в Nexus;
- рядом часто лежит `.m2/settings.xml` с настройками repositories, mirrors, profiles и credentials.

Пример:

```text
~/.m2/repository/kz/banking/common/1.0.0/common-1.0.0.jar
```

Если есть `common-library` и `payment-service` зависит от нее, можно локально собрать library:

```bash
cd common-library
mvn clean install
```

После этого `payment-service` сможет найти `common-library` в local Maven repository.

Коротко:

```text
.m2 - домашняя папка Maven.
.m2/repository - локальный Maven repository/cache.
Maven хранит там скачанные dependencies и artifacts, установленные через mvn install.
settings.xml внутри .m2 может хранить настройки Maven, repositories и credentials.
```

#### Maven Plugins в боковой панели IDE

В Maven tool window также есть блок `Plugins`.

Plugin - это расширение Maven, которое выполняет конкретную работу во время сборки.

Примеры:

- `maven-compiler-plugin` - компилирует Java code;
- `maven-surefire-plugin` - запускает unit tests;
- `maven-failsafe-plugin` - запускает integration tests;
- `maven-jar-plugin` - собирает `.jar`;
- `spring-boot-maven-plugin` - собирает и запускает Spring Boot application, умеет делать executable jar;
- `maven-checkstyle-plugin` / `spotbugs-maven-plugin` - запускают static analysis.

Lifecycle phase отвечает на вопрос "на каком этапе сборки мы находимся", а plugin отвечает на вопрос "какая конкретная работа выполняется на этом этапе".

Например, когда запускается:

```bash
mvn test
```

Maven доходит до phase `test`, а запуск тестов фактически выполняет testing plugin, чаще всего `maven-surefire-plugin`.

#### Maven Dependencies в боковой панели IDE

Блок `Dependencies` показывает libraries, которые подключены к проекту через `pom.xml`.

Пример:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

Dependency - это внешняя library, которую проект использует в compile time или runtime.

Примеры dependencies:

- Spring Boot starters;
- JDBC driver;
- Hibernate;
- Jackson;
- Lombok;
- JUnit;
- Mockito.

Dependencies могут быть:

- direct - явно указаны в `pom.xml`;
- transitive - подтянуты другой dependency автоматически.

Например, `spring-boot-starter-web` подтягивает не одну library, а набор dependencies для web application: Spring MVC, embedded server, JSON serialization и другие связанные libraries.

Если в IDE открыть `Dependencies`, можно увидеть дерево библиотек и понять, откуда пришла конкретная dependency.

#### Разбор примерного multi-module pom.xml

Пример `pom.xml` с `packaging` = `pom` обычно означает, что это не обычный application module, который собирается в `.jar`, а parent/aggregator module для нескольких modules.

Упрощенно такой POM отвечает на вопросы:

- кто родитель этого module;
- какие child modules входят в сборку;
- какие общие properties доступны modules;
- какие dependencies и plugins подключены;
- как Maven должен собирать проект.

Карта компонентов из примера:

| Компонент | Что означает |
| --- | --- |
| `<?xml version="1.0" encoding="UTF-8"?>` | XML declaration: формат файла и encoding. |
| `<project ...>` | Корневой tag Maven POM. Внутри него описывается весь Maven project/module. |
| `xmlns`, `xsi:schemaLocation` | XML namespace и schema, чтобы Maven/IDE понимали структуру POM. |
| `<modelVersion>4.0.0</modelVersion>` | Версия модели POM, почти всегда `4.0.0`. Это не версия приложения. |
| `<parent>` | Родительский POM, откуда наследуются общие настройки, versions, plugins, dependency management. |
| `parent/groupId` | Группа/организация родительского artifact. |
| `parent/artifactId` | Имя родительского artifact. |
| `parent/version` | Версия родительского artifact. |
| `parent/relativePath` | Локальный путь до parent POM, например `../pom.xml`. |
| `<artifactId>services</artifactId>` | Имя текущего Maven module/artifact. |
| `<packaging>pom</packaging>` | Module не собирается в `.jar`; он описывает aggregator/parent structure. |
| `<name>` | Человекочитаемое имя module. |
| `<description>` | Краткое описание назначения module. |
| `<modules>` | Список child modules, которые Maven собирает вместе в multi-module build. |
| `<properties>` | Общие переменные Maven project, например Java version и encoding. |
| `<dependencies>` | Libraries, которые подключены к проекту или наследуются child modules. |
| `<dependency>` | Одна конкретная library. |
| `dependency/groupId` | Группа library. |
| `dependency/artifactId` | Имя library. |
| `dependency/version` | Версия library. Может отсутствовать, если управляется parent/BOM. |
| `dependency/scope` | Когда dependency нужна: compile, runtime, test. |
| `<build>` | Настройки процесса сборки. |
| `<plugins>` | Maven plugins, которые выполняют build tasks. |
| `<plugin>` | Один конкретный build plugin. |
| `<configuration>` | Настройки plugin. |
| `<excludes>` | Исключения из plugin behavior, например не включать Lombok в final artifact. |

##### XML header и корневой `project`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
```

`<?xml ... ?>` говорит, что файл написан в XML и использует UTF-8 encoding.

`<project>` - корневой элемент Maven POM.

`xmlns` и `xsi:schemaLocation` нужны, чтобы IDE и Maven понимали XML schema POM-файла: какие tags допустимы, в каком порядке и с какой структурой.

##### `modelVersion`

```xml
<modelVersion>4.0.0</modelVersion>
```

`modelVersion` - версия модели POM. Для современных Maven проектов почти всегда используется `4.0.0`.

Это не version приложения. Это version формата Maven POM.

##### `parent`

```xml
<parent>
    <groupId>com.example.banking</groupId>
    <artifactId>banking-platform</artifactId>
    <version>1.0</version>
    <relativePath>../pom.xml</relativePath>
</parent>
```

`parent` означает, что текущий module наследует настройки из родительского POM.

Обычно из parent приходят:

- версии dependencies через `dependencyManagement`;
- versions plugins через `pluginManagement`;
- общие properties;
- repositories;
- common build settings.

`groupId`, `artifactId`, `version` - Maven coordinates родительского artifact.

`relativePath` говорит Maven, где искать parent POM локально. В примере `../pom.xml` означает: parent находится на уровень выше текущей папки.

##### Coordinates текущего module

```xml
<artifactId>services</artifactId>
<packaging>pom</packaging>
<name>services</name>
<description>Microservices Module</description>
```

`artifactId` - имя текущего Maven artifact/module. Здесь это `services`.

`groupId` и `version` не указаны явно, потому что они наследуются из `parent`.

`packaging` = `pom` означает, что этот module сам не собирается в `.jar` или `.war`. Он описывает структуру и общие настройки для других modules.

`name` - человекочитаемое имя module.

`description` - описание module.

##### `modules`

```xml
<modules>
    <module>file-service</module>
    <module>payment-service</module>
    <module>scheduler-service</module>
</modules>
```

`modules` перечисляет child modules, которые Maven должен включить в multi-module build.

Если выполнить команду из папки `services`:

```bash
mvn clean package
```

Maven пройдет по modules и соберет их как часть одного reactor build.

В примере `services` объединяет несколько microservices:

- `payment-service`;
- `notification-service`;
- `reporting-service`;
- `scheduler-service`.

Важно различать:

- `parent` - откуда текущий module наследует настройки;
- `modules` - какие child modules участвуют в общей сборке.

Один POM может быть одновременно parent и aggregator, если child modules используют его как parent и он же перечисляет их в `modules`.

##### `properties`

```xml
<properties>
    <java.version>21</java.version>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
</properties>
```

`properties` - переменные Maven project.

В примере:

- `java.version` = `21` - проект ориентирован на Java 21;
- `project.build.sourceEncoding` = `UTF-8` - encoding source files;
- `project.reporting.outputEncoding` = `UTF-8` - encoding generated reports.

Properties можно использовать в POM через `${...}`.

Пример:

```xml
<version>${flyway.version}</version>
```

Комментарий:

```xml
<!-- <flyway.version>5.2.4</flyway.version> -->
```

означает, что property сейчас отключена и Maven ее не видит.

##### `dependencies`

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-config</artifactId>
    </dependency>
</dependencies>
```

`dependencies` - libraries, которые нужны проекту.

Каждая dependency обычно задается через:

- `groupId` - группа/организация library;
- `artifactId` - имя library;
- `version` - версия library;
- `scope` - когда dependency нужна: compile, runtime, test и т.д.

Если `version` не указана, Maven берет ее из parent POM, BOM или `dependencyManagement`.

В примере:

- `spring-cloud-starter-config` - клиент для Spring Cloud Config, чтобы приложение могло читать configuration из config server;
- `tracing-starter` - внутренний starter проекта для tracing/log correlation;
- `spring-boot-starter-data-jpa` - Spring Data JPA, Hibernate и инфраструктура для работы с relational database через ORM;
- `springdoc-openapi-starter-webmvc-ui` - OpenAPI/Swagger UI для REST API documentation;
- `postgresql` со scope `runtime` - PostgreSQL JDBC driver нужен при запуске приложения, но обычно не нужен для компиляции business code;
- `spring-boot-starter-actuator` - production endpoints: health, metrics, info и другие operational endpoints;
- `flyway-spring-test` со scope `test` - helper для тестов, связанных с Flyway migrations;
- `flyway-database-postgresql` со scope `runtime` - поддержка PostgreSQL-specific поведения для Flyway;
- `guava` - utility library от Google: collections, cache, helpers;
- `flyway-core` - core library для database migrations;
- `zxing core` и `zxing javase` - libraries для работы с QR/barcodes.

`scope` важен:

- без `scope` обычно используется `compile` - dependency доступна при compile и runtime;
- `runtime` - нужна при запуске, но не нужна для компиляции кода;
- `test` - нужна только для tests.

Если этот POM является parent для child modules, dependencies могут наследоваться child modules. Если это только aggregator POM, он просто собирает modules, но не обязательно передает им dependencies.

##### `build` и `plugins`

```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
        </plugin>
    </plugins>
</build>
```

`build` описывает, как Maven должен собирать проект.

`plugins` - Maven plugins, которые выполняют конкретные build tasks.

В примере есть два plugin:

- `spring-boot-maven-plugin`;
- `flyway-maven-plugin`.

##### `spring-boot-maven-plugin`

```xml
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
    <configuration>
        <excludes>
            <exclude>
                <groupId>org.projectlombok</groupId>
                <artifactId>lombok</artifactId>
            </exclude>
        </excludes>
        <includeSystemScope>true</includeSystemScope>
    </configuration>
</plugin>
```

`spring-boot-maven-plugin` нужен для Spring Boot projects.

Он умеет:

- собирать executable jar;
- запускать приложение через Maven;
- repackaging обычного jar в Spring Boot jar со встроенными dependencies.

`excludes` с `lombok` означает: не включать Lombok внутрь final artifact. Lombok нужен на compile time для генерации кода, но не нужен приложению в runtime.

`includeSystemScope` = `true` означает, что dependencies со scope `system` тоже будут включены в repackaged artifact. На практике `system` scope лучше избегать, потому что он привязывает сборку к локальным файлам.

##### `flyway-maven-plugin`

```xml
<plugin>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-maven-plugin</artifactId>
    <version>5.2.4</version>
</plugin>
```

`flyway-maven-plugin` позволяет запускать Flyway commands через Maven.

Например:

```bash
mvn flyway:migrate
mvn flyway:info
mvn flyway:clean
```

Flyway используется для database migrations: versioned SQL scripts применяются к database в правильном порядке.

##### Как это связано с боковой панелью Maven в IDE

Когда IDE открывает такой `pom.xml`, она показывает:

- `Lifecycle` - стандартные Maven phases: `clean`, `compile`, `test`, `package`, `install`, `deploy`;
- `Plugins` - goals из подключенных plugins, например `spring-boot:run`, `flyway:migrate`;
- `Dependencies` - дерево libraries из `dependencies`, включая transitive dependencies;
- `Modules` - child modules, если IDE отображает multi-module structure.

Если нажать `package` в `Lifecycle`, IDE фактически запустит Maven phase `package`.

Если нажать goal внутри `Plugins`, IDE запустит конкретный plugin goal, например:

```bash
mvn spring-boot:run
```

или:

```bash
mvn flyway:migrate
```

#### Gradle

Gradle использует `build.gradle` или `build.gradle.kts`.

Типичные команды:

```bash
./gradlew test
./gradlew build
./gradlew bootJar
```

Достаточно понимать, как запустить tests/build, где посмотреть dependencies и как отличить build configuration от application code.

#### Dependency conflicts

Dependency conflict возникает, когда разные библиотеки тянут разные версии одной dependency.

Симптомы:

- `ClassNotFoundException`;
- `NoSuchMethodError`;
- runtime behavior отличается от ожиданий;
- приложение собирается, но падает при старте.

В Maven помогают `mvn dependency:tree`, dependency management и BOM. В Gradle - `dependencies`, `dependencyInsight` и version catalogs/platforms.

### 3. Docker basics

#### Что такое Docker

Docker позволяет упаковать приложение и его runtime dependencies в image, а затем запускать его как container.

Для backend-разработчика Docker полезен, чтобы:

- одинаково запускать приложение на разных машинах;
- поднимать local dependencies: PostgreSQL, Redis, Kafka, RabbitMQ;
- собирать deployable image;
- запускать integration tests с реальными сервисами.

#### Image и container

`Image` - read-only шаблон с приложением и окружением.

`Container` - запущенный instance image.

Один image можно запускать много раз как разные containers.

#### Dockerfile

`Dockerfile` описывает, как собрать image.

Простой пример:

```dockerfile
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/app.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Для production image важно не класть внутрь secrets, лишние build files и локальные настройки.

#### docker-compose

`docker-compose` удобен для локального запуска нескольких сервисов.

Например:

- application;
- PostgreSQL;
- Redis;
- Kafka;
- RabbitMQ.

Разработчик должен уметь прочитать `docker-compose.yml`, понять ports, environment variables, volumes и dependencies между services.

По сути `docker-compose` - это удобная альтернатива ручному запуску нескольких Docker containers по отдельности.

Без `docker-compose` пришлось бы запускать каждый container отдельной командой:

```bash
docker run postgres
docker run redis
docker run rabbitmq
docker run my-application
```

И отдельно руками настраивать:

- network между containers;
- ports;
- environment variables;
- volumes;
- startup order;
- имена containers.

С `docker-compose` все это описывается в одном `docker-compose.yml`, а запускается одной командой:

```bash
docker compose up
```

Остановить все services можно одной командой:

```bash
docker compose down
```

То есть `docker run` удобен для одного container, а `docker-compose` удобен, когда локально нужно поднять несколько связанных services.

#### Volumes и ports

`ports` пробрасывает порт container на host machine.

```yaml
ports:
  - "5432:5432"
```

`volumes` позволяют хранить данные вне lifecycle container или монтировать локальные файлы внутрь container.

Важно понимать: если удалить container без volume, данные внутри container могут быть потеряны.

### 4. CI/CD basics

#### CI

Continuous Integration - практика, при которой изменения регулярно интегрируются в общую codebase и автоматически проверяются.

Типичный CI pipeline:

1. Checkout code.
2. Install/restore dependencies.
3. Compile.
4. Run tests.
5. Run static checks.
6. Build artifact.
7. Publish reports/artifacts.

CI помогает быстро ловить regressions до merge.

#### CD

Continuous Delivery / Deployment - автоматизация доставки приложения в environment.

Delivery означает, что artifact готов к релизу, но production deploy может запускаться вручную.

Deployment означает, что успешное изменение может автоматически попасть в target environment.

#### Pipeline failure

Если pipeline упал, разработчик должен уметь:

- открыть failed job;
- найти первый meaningful error;
- отличить compile error от test failure и infrastructure issue;
- воспроизвести проблему локально, если возможно;
- не перезапускать blindly flaky pipeline без анализа причины.

#### Artifacts

Artifact - результат сборки, который можно развернуть:

- `.jar`;
- Docker image;
- test report;
- coverage report;
- generated documentation.

Важно, чтобы production deploy использовал artifact, прошедший CI checks, а не пересобирал случайный код отдельно.

#### Пример типичного CI/CD flow (GitLab CI + Docker + Kubernetes)

Ниже - обобщенный, но реалистичный паттерн CI/CD для Java backend с несколькими microservices в одном monorepo. Сам паттерн распространен в индустрии (GitLab CI + Nexus + Kubernetes), а не привязан к одной конкретной компании.

Основные файлы:

- `.gitlab-ci.yml` - главный GitLab CI файл, который подключает остальные pipeline files через `include`;
- `.template.yml` - общие job templates для Maven build, Docker build и deploy, чтобы не дублировать pipeline-код в каждом service;
- `services/<service-name>/ci.yml` - pipeline конкретного service, например `services/payment-service/ci.yml`;
- `Dockerfile` - общий Dockerfile для сборки image из Spring Boot jar;
- `k8s-test.yml`, `k8s.yml` - Kubernetes manifests для разных environments.

Упрощенный flow для service, например `payment-service`:

```text
push в branch test/master
        |
        v
GitLab CI читает .gitlab-ci.yml
        |
        v
подключает .template.yml и services/payment-service/ci.yml
        |
        v
build_maven -> build_docker -> deploy
```

##### Path-based triggers: пересобирается только то, что изменилось

В `ci.yml` у service есть `rules`. Например для `payment-service` job запускается, если:

- branch = `test` или `master`;
- изменились файлы внутри `services/payment-service/**/*`.

Это значит, что изменение в одном service не обязано пересобирать все microservices monorepo - экономит время pipeline и снижает риск случайно задеплоить сервис, который не менялся.

##### Что происходит после merge

Обычно разработчик не пушит напрямую в `test` или `master`.

Типичный flow:

```text
feature branch
        |
        | merge request / code review
        v
test или master branch
        |
        | GitLab видит новый commit в branch
        v
запускается pipeline
        |
        v
обновляется environment
```

Когда merge request вливается в `test`, GitLab получает событие push/merge в эту branch, проверяет `.gitlab-ci.yml` и смотрит `rules` в jobs. Если условия подходят (branch совпал и нужные файлы изменились), запускаются jobs для конкретного service:

```text
build_maven_payment-service_test
        |
        v
build_docker_payment-service_test
        |
        v
deploy_payment-service_test
```

В результате:

1. Maven собирает новый `.jar`.
2. Docker собирает новый image с tag вида `${CI_COMMIT_REF_NAME}-${CI_COMMIT_SHORT_SHA}`, например `test-a1b2c3d4`.
3. Image отправляется в container registry.
4. Deploy job подставляет новый `TAG` в Kubernetes manifest.
5. `kubectl apply` обновляет Deployment в нужном namespace.
6. Kubernetes делает rolling update: постепенно заменяет old pods на new pods с новым image.

##### Stage `build_maven`

```bash
mvn clean package -DskipTests -f ${PROJECTPATH}/pom.xml
```

Maven читает `pom.xml` service, скачивает dependencies (включая внутренние shared libraries из Nexus), компилирует код и собирает Spring Boot `.jar` в `${PROJECTPATH}/target`. GitLab сохраняет jar как job artifact на короткое время, чтобы передать его следующему stage:

```yaml
artifacts:
  paths:
    - ${PROJECTPATH}/target/*.jar
  expire_in: 60 mins
```

##### Stage `build_docker`

```bash
docker build -t ${CI_REGISTRY}/${PROJECTID}/${PROJECTNAME}:${TAG} -f - ${PROJECTPATH} < ./Dockerfile
docker push ${CI_REGISTRY}/${PROJECTID}/${PROJECTNAME}:${TAG}
```

Docker берет jar из `target/*.jar`, распаковывает его через общий `Dockerfile`, собирает image с тегом `branch-shortSha` и отправляет его в container registry.

##### Stage `deploy` и manual-gated production

```bash
cat ${PROJECTPATH}/k8s-test.yml | envsubst | kubectl apply -f -
kubedog rollout track deployment ${PROJECTID}-${PROJECTNAME} -n ${NS} --timeout 120
```

`envsubst` подставляет variables (`PROJECTID`, `PROJECTNAME`, `TAG`, `NS`, ...) в Kubernetes manifest, `kubectl apply` обновляет Deployment, а `kubedog rollout track` ждет, пока rollout завершится успешно.

Для production такой deploy обычно дополнительно защищен - собрать artifact/image можно автоматически, но сам prod deploy запускается только вручную и только разрешенным пользователем:

```yaml
deploy_prod:
  when: manual
  rules:
    - if: '$GITLAB_USER_LOGIN == $DEPLOY_USER_1 || $GITLAB_USER_LOGIN == $DEPLOY_USER_2'
```

##### Nexus в двух ролях

Nexus в таком pipeline часто выполняет две роли одновременно.

Первая роль - Maven repository для jars:

```xml
<repositories>
    <repository>
        <id>nexus</id>
        <url>https://nexus.example.com/repository/maven-public/</url>
    </repository>
</repositories>

<distributionManagement>
    <repository>
        <id>nexus-releases</id>
        <url>https://nexus.example.com/repository/maven-releases/</url>
    </repository>
</distributionManagement>
```

`repositories` говорит Maven, откуда скачивать dependencies, `distributionManagement` - куда публиковать artifact при `mvn deploy`. Shared libraries (`commons`, внутренние starters) обычно публикуются в Nexus отдельным CI job (`mvn deploy`) и используются другими services как обычная Maven dependency, а не копипастятся между репозиториями.

Вторая роль - registry для Docker images, если `${CI_REGISTRY}` указывает на Nexus Docker registry, а не на GitLab Container Registry.

##### Production-hardened Dockerfile

```dockerfile
FROM eclipse-temurin:21-jdk-alpine AS builder
COPY target/*.jar application.jar
RUN jar -xf application.jar

FROM eclipse-temurin:21-jdk-alpine
RUN addgroup -S spring && adduser -S spring -G spring
RUN apk add --no-cache fontconfig ttf-dejavu tzdata
ENV TZ=UTC
USER spring
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
```

- multi-stage build распаковывает Spring Boot fat jar на этапе `builder`, а не гоняет весь build внутри финального образа;
- контейнер работает не под `root`, а под отдельным непривилегированным пользователем `spring`;
- шрифты и timezone установлены явно - типичная необходимость для сервисов, генерирующих PDF/Excel отчеты, например через Apache POI;
- запуск через `JarLauncher` - actual entrypoint layered jar в Spring Boot 3.2+, а не просто `java -jar app.jar`.

##### Config Server с зашифрованным конфигом

Конфигурация часто вынесена в отдельный git-репозиторий, а branch конфигурации привязан к branch пайплайна:

```yaml
uri: https://gitlab.example.com/legal/banking-config.git
default-label: ${CI_COMMIT_REF_NAME}
```

Значения конфигурации могут дополнительно быть зашифрованы через JKS keystore:

```yaml
encrypt:
  key-store:
    location: classpath:/config.jks
```

Это значит, что в git-репозитории config можно безопасно хранить `{cipher}...` значения вместо plain-text секретов - Config Server расшифровывает их на лету при раздаче конфигурации сервисам.

##### Когда CI/CD не виден в самом репозитории

Иногда в repository не находится явный pipeline config (`.gitlab-ci.yml`, `ci.yml`, `Jenkinsfile`, Kubernetes manifests, Helm chart), но по другим признакам видно, что CI/CD все равно есть:

- multi-module Maven project с локальными build-скриптами вида `mvn clean package -f <service>/pom.xml`;
- Nexus, настроенный в `pom.xml` как `repositories`/`distributionManagement`;
- `Dockerfile`, который ожидает уже собранный `target/*.jar`, то есть Docker build явно идет после Maven build;
- config-service/Config Server, который читает конфигурацию по `${CI_COMMIT_REF_NAME}` - значит, deployment точно связан с конкретной branch/tag пайплайна.

Это обычно означает, что сам pipeline definition (build/push/deploy) настроен вне этого репозитория: в отдельном deployment repository, в Jenkins, в GitLab UI через custom CI config path или в другой внешней CI/CD системе. На интервью полезно уметь по таким косвенным признакам восстановить вероятный flow, даже если pipeline YAML не виден напрямую.

##### Коротко для собеседования

1. GitLab CI запускается по push в branch и по changes конкретного service (path-based rules).
2. Maven собирает service jar.
3. Jar сохраняется как временный GitLab artifact.
4. Docker собирает image из jar через общий multi-stage, non-root Dockerfile.
5. Image пушится в registry (часто Nexus или GitLab Container Registry).
6. Deploy job подставляет variables в Kubernetes manifest и делает `kubectl apply`.
7. Production deploy обычно manual и ограничен конкретными пользователями.
8. Shared libraries отдельно публикуются в Nexus через `mvn deploy`.
9. Если pipeline config не виден в самом репозитории, это не значит, что CI/CD отсутствует - признаки в `pom.xml`/`Dockerfile`/config-service часто показывают, что он просто настроен снаружи.

### 6. Logging

#### Зачем нужны logs

Logs помогают понять, что происходило в приложении:

- request received;
- business operation started/completed;
- validation failed;
- external call failed;
- exception happened;
- message consumed/published.

Хорошие logs помогают расследовать production issues без подключения debugger.

#### Log levels

Типичные levels:

- `TRACE` - очень детальная диагностика;
- `DEBUG` - отладочная информация;
- `INFO` - важные нормальные события;
- `WARN` - подозрительная ситуация, но приложение может продолжать работу;
- `ERROR` - ошибка, требующая внимания.

Не стоит логировать нормальный happy path на `ERROR`.

#### Что логировать

Полезно логировать:

- operation name;
- entity id;
- status/result;
- duration;
- correlation/trace id;
- external dependency name;
- error code и exception.

Не стоит логировать:

- passwords;
- tokens;
- full card numbers;
- personal data без необходимости;
- огромные request/response bodies;
- stack trace для ожидаемой business validation.

#### Structured logging

Structured logs хранят данные как поля, а не только как свободный текст.

Пример смысловых полей:

```text
operation=payment.create paymentId=123 status=FAILED traceId=abc durationMs=240
```

Такой формат проще искать и агрегировать в log systems.

### 7. Metrics

#### Зачем нужны metrics

Metrics показывают состояние системы численно и во времени.

Примеры:

- request count;
- error rate;
- response time;
- database connection pool usage;
- queue size;
- consumer lag;
- JVM memory usage;
- GC pauses.

Logs отвечают "что произошло", metrics отвечают "как система ведет себя в целом".

#### RED metrics

Для HTTP services часто используют RED:

- Rate - сколько requests в секунду;
- Errors - сколько ошибок;
- Duration - сколько времени занимают requests.

Эти metrics помогают быстро понять, деградирует ли service.

#### JVM metrics

Для Java backend полезны:

- heap used/max;
- GC count и pause duration;
- thread count;
- CPU usage;
- loaded classes;
- connection pool metrics.

Достаточно понимать, что memory leak, thread pool exhaustion и slow database могут быть видны через metrics до полного падения приложения.

### 8. Health checks

#### Liveness и readiness

Health checks нужны platform/load balancer, чтобы понимать, можно ли отправлять traffic на instance.

`Liveness` отвечает: приложение живо или его нужно перезапустить.

`Readiness` отвечает: приложение готово принимать traffic.

Приложение может быть live, но not ready, например во время startup migrations или при недоступной критичной dependency.

#### Spring Boot Actuator

Spring Boot Actuator дает operational endpoints.

Частые endpoints:

- `/actuator/health`;
- `/actuator/metrics`;
- `/actuator/info`;
- `/actuator/prometheus`, если подключен Prometheus registry.

Важно не открывать чувствительные actuator endpoints публично без security.

#### Dependency health

Health check может проверять:

- database connection;
- broker connection;
- disk space;
- external service availability.

Но слишком тяжелые health checks могут сами создавать нагрузку. Нужно отличать легкую проверку готовности от полноценной бизнес-диагностики.

## VII. Software Engineering & Architecture Basics

### 1. Design patterns basics

#### Зачем нужны design patterns

Design patterns - повторяемые решения типичных design problems.

Важно не "использовать паттерны ради паттернов", а узнавать ситуации, где они действительно упрощают код.

#### Частые design patterns

Паттерны часто группируют по типу задачи:

`Creational patterns` - помогают создавать объекты:

- Factory;
- Abstract Factory;
- Builder;
- Singleton;
- Prototype.

`Structural patterns` - помогают организовать связи между classes/objects:

- Adapter;
- Facade;
- Decorator;
- Proxy;
- Composite;
- Bridge.

`Behavioral patterns` - помогают организовать поведение и взаимодействие объектов:

- Strategy;
- Template Method;
- Observer;
- Command;
- Chain of Responsibility;
- State;
- Iterator.

Для обычного Java backend interview чаще всего полезно уверенно объяснять `Strategy`, `Factory`, `Adapter`, `Builder`, `Template Method`, `Proxy`, `Facade`, `Observer` и `Command`. Ниже подробно разобраны самые частые practical examples.

#### Strategy

Strategy позволяет выбрать алгоритм через общий interface.

Пример: разные способы расчета комиссии.

```java
interface FeeCalculator {
    BigDecimal calculate(Payment payment);
}

class CardFeeCalculator implements FeeCalculator {
    private static final BigDecimal CARD_FEE_RATE = new BigDecimal("0.015");

    public BigDecimal calculate(Payment payment) {
        return payment.amount().multiply(CARD_FEE_RATE);
    }
}

class BankTransferFeeCalculator implements FeeCalculator {
    public BigDecimal calculate(Payment payment) {
        return BigDecimal.ZERO;
    }
}
```

Strategy полезен, когда появляются разные варианты поведения и не хочется раздувать `if/else`.

#### Factory

Factory инкапсулирует создание объектов.

```java
class PaymentFactory {
    Payment create(CreatePaymentRequest request) {
        return new Payment(request.accountId(), request.amount(), PaymentStatus.NEW);
    }
}
```

Factory полезна, если создание объекта включает business defaults, validation или выбор конкретного subtype.

#### Adapter

Adapter преобразует один interface в другой.

Пример: внешний payment provider имеет свой DTO и error model, а приложение хочет работать с единым `PaymentProviderClient`.

```java
interface PaymentProviderClient {
    ProviderPaymentResult charge(ProviderPaymentCommand command);
}
```

Adapter скрывает детали конкретного provider от business logic.

#### Builder

Builder помогает создавать объекты с большим количеством optional fields.

В Java часто используется через libraries или manual implementation.

Важно не использовать Builder там, где обычный constructor или static factory method проще.

#### Template Method

Template Method задает общий алгоритм в базовом классе, а отдельные шаги оставляет subclasses.

В современном Spring-коде часто вместо inheritance выбирают composition и Strategy, но знать идею полезно.

### 2. Monolith vs microservices basics

#### Monolith

Monolith - приложение, где основные модули развертываются как один deployable unit.

Плюсы:

- проще разработка и debugging;
- проще transactions;
- меньше network complexity;
- проще local запуск;
- меньше operational overhead.

Минусы:

- со временем может стать большим и связанным;
- сложнее независимо масштабировать разные части;
- изменения разных команд могут конфликтовать;
- deploy затрагивает весь artifact.

Хороший modular monolith часто лучше преждевременных microservices.

#### Microservices

Microservices - подход, где система состоит из нескольких independently deployable services.

Плюсы:

- независимый deploy;
- независимое масштабирование;
- ownership по командам/доменам;
- технологическая гибкость в разумных пределах.

Минусы:

- network failures;
- distributed transactions сложнее;
- observability сложнее;
- больше DevOps overhead;
- сложнее local development;
- нужны backward-compatible contracts.

Важно понимать: microservices не являются автоматическим улучшением. Они решают одни проблемы и добавляют другие.

#### Microservices, Feign и Spring Cloud

`Microservices` - это архитектура.

`Feign` - это только один из способов, как один service вызывает другой service по HTTP.

`Spring Cloud` - это набор libraries для distributed systems и microservices.

Коротко:

```text
Microservices = архитектурный подход: много отдельных deployable services.
Feign         = HTTP client между services.
Spring Cloud  = набор инструментов: Feign, Config, Gateway, LoadBalancer, Discovery и т.д.
```

Например, в microservice architecture могут быть отдельные services:

```text
payment-service
notification-service
reporting-service
config-service
```

Каждый service может:

- запускаться как отдельное Spring Boot application;
- иметь свой `pom.xml`;
- собираться в свой `.jar`;
- деплоиться отдельно;
- иметь свои REST endpoints;
- иметь свою database/schema или свои таблицы;
- общаться с другими services через HTTP, messaging/events или другие integration mechanisms.

##### Feign Client

Feign Client - declarative HTTP client.

Без Feign пришлось бы руками писать HTTP вызов через `RestTemplate`, `WebClient` или другой HTTP client.

С Feign описывается Java interface:

```java
@FeignClient(
        name = ServiceNames.PAYMENT_SERVICE,
        url = ServiceUrls.PAYMENT_SERVICE,
        path = "/api"
)
public interface PaymentServiceFeignClient {

    @GetMapping("/documents/{id}")
    DocumentDto getDocument(@PathVariable Long id);
}
```

Потом этот interface используется как обычный Spring bean:

```java
DocumentDto document = paymentServiceFeignClient.getDocument(id);
```

Но это не обычный local method call. Под капотом Feign создает proxy, который делает HTTP request:

```text
bpm-service Java method call
        |
        v
Feign proxy
        |
        v
HTTP request
        |
        v
payment-service REST controller
```

То есть Feign удобен тем, что скрывает boilerplate HTTP client code, но network problems остаются:

- service может быть недоступен;
- response может прийти с ошибкой;
- request может зависнуть без timeout;
- contract между services может измениться;
- вызов может стать bottleneck при большом количестве synchronous calls.

##### Что обычно используется на практике

В реальных Spring Cloud микросервисных backend'ах чаще всего встречаются:

- `spring-cloud-starter-openfeign`;
- `@EnableFeignClients`;
- `@FeignClient`;
- `spring-cloud-starter-config`;
- `spring-cloud-config-server`;
- Spring Cloud BOM `spring-cloud-dependencies`;
- местами `spring-cloud-starter-loadbalancer`.

Типичный пример:

```java
@FeignClient(
        name = ServiceNames.PAYMENT_SERVICE,
        url = ServiceUrls.PAYMENT_SERVICE,
        path = "/api",
        configuration = FeignAuthConfiguration.class
)
public interface PaymentServiceFeignClient {
    // methods mapped to payment-service REST endpoints
}
```

Другой частый вариант:

```java
@FeignClient(
        name = ServiceNames.FILE_SERVICE,
        url = "${feign-urls.file-service}",
        path = "/api/file"
)
```

Здесь URL берется из configuration:

```text
${feign-urls.file-service}
```

Это значит, что адрес другого service не захардкожен в Java code. Он приходит из `application.yml`, Spring Cloud Config или environment variables.

##### Что такое Spring Cloud

Spring Cloud - это umbrella project: набор libraries, которые помогают строить distributed systems на Spring Boot.

Он не заменяет Spring Boot. Spring Boot отвечает за быстрое создание и запуск application. Spring Cloud добавляет инструменты для системы из нескольких applications.

Частые части Spring Cloud:

- `Spring Cloud OpenFeign` - declarative HTTP clients между services;
- `Spring Cloud Config` - централизованная configuration для services;
- `Spring Cloud Gateway` - API Gateway;
- `Spring Cloud LoadBalancer` - client-side load balancing;
- service discovery integration - поиск service instances через Eureka, Consul, Kubernetes и т.д.;
- Spring Cloud Stream - integration с messaging/event systems;
- integration с circuit breaker libraries, например Resilience4j.

На практике Spring Cloud часто используется не как "весь стек целиком", а отдельными частями.

Основная схема обычно такая:

```text
service A
  |
  | Feign client
  v
service B REST API

URLs/configs берутся из configuration.
```

Если Feign client написан так:

```java
@FeignClient(name = "payment-service", url = "${feign-urls.payment-service}")
```

то адрес service явно задается через config.

Если бы использовался service discovery, часто можно было бы увидеть вариант без `url`:

```java
@FeignClient(name = "payment-service")
```

Тогда Spring Cloud через discovery/load balancer сам находил бы running instance service по имени.

#### Когда monolith может быть лучше

Monolith часто разумен, если:

- команда маленькая;
- domain еще меняется;
- нет clear service boundaries;
- нагрузка умеренная;
- важна скорость разработки;
- нет зрелой CI/CD и observability.

#### Когда microservices могут быть оправданы

Microservices могут быть оправданы, если:

- есть ясные domain boundaries;
- разные части требуют независимого scaling;
- несколько команд работают независимо;
- есть зрелая operational culture;
- система уже уперлась в ограничения monolith.
