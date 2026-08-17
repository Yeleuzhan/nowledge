# Database Interview Prep

[← Назад к общему файлу](java-backend-interview-prep.md)

Цель файла: подготовка по databases и persistence для Java Backend Developer interview.

Фокус: relational databases, SQL, JOINs, views, indexes, transactions/ACID, isolation levels, locks, EXPLAIN, normalization, NoSQL, миграции. Файл вынесен отдельно от Spring, чтобы database topics можно было читать без прокрутки материала по Spring/JPA.

## Структура файла

1. [Relational databases basics](#1-relational-databases-basics)
2. [SQL basics](#2-sql-basics)
3. [JOINs](#3-joins)
4. [Views](#4-views)
5. [Indexes](#5-indexes)
6. [Transactions and ACID](#6-transactions-and-acid)
7. [Isolation levels and anomalies](#7-isolation-levels-and-anomalies)
8. [Locks](#8-locks)
9. [Optimistic and pessimistic locking](#9-optimistic-and-pessimistic-locking)
10. [EXPLAIN and query optimization basics](#10-explain-and-query-optimization-basics)
11. [Normalization and denormalization](#11-normalization-and-denormalization)
12. [PostgreSQL basics](#12-postgresql-basics)
13. [NoSQL databases basics](#13-nosql-databases-basics)
14. [Database migrations](#14-database-migrations)
15. [Common database pitfalls](#15-common-database-pitfalls)

## III. Databases & Persistence

### 1. Relational databases basics

#### Таблица, строка, колонка

Реляционная база данных хранит данные в таблицах.

Основные понятия:

- table - набор строк с фиксированной структурой колонок;
- row - одна запись;
- column - поле записи;
- primary key - уникальный идентификатор строки;
- foreign key - ссылка на строку в другой таблице;
- constraint - ограничение целостности данных.

Пример:

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL
);
```

#### Primary key

Primary key должен уникально идентифицировать строку.

Часто используют surrogate key: `BIGSERIAL`, `IDENTITY`, `UUID`.

Natural key тоже возможен, например `iin`, `email`, `account_number`, но нужно учитывать, может ли значение измениться и действительно ли оно уникально во всех бизнес-сценариях.

#### Foreign key

Foreign key обеспечивает ссылочную целостность.

```sql
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    amount NUMERIC(19, 2) NOT NULL
);
```

Если `orders.user_id` ссылается на `users.id`, база не позволит создать заказ для несуществующего пользователя, если constraint включен.

#### Constraints

Полезные constraints:

- `NOT NULL` - значение обязательно;
- `UNIQUE` - значение уникально;
- `CHECK` - условие на значение;
- `PRIMARY KEY` - уникальный идентификатор;
- `FOREIGN KEY` - связь с другой таблицей.

Constraints лучше держать не только в Java validation, но и на уровне базы. Application validation улучшает UX, а database constraints защищают данные от ошибок приложения, миграций и ручных операций.

### 2. SQL basics

#### SELECT

```sql
SELECT id, email, name
FROM users
WHERE active = true
ORDER BY created_at DESC
LIMIT 20 OFFSET 0;
```

Базовый порядок написания SQL:

1. `SELECT`
2. `FROM`
3. `JOIN`
4. `WHERE`
5. `GROUP BY`
6. `HAVING`
7. `ORDER BY`
8. `LIMIT/OFFSET`

Логический порядок выполнения отличается:

1. `FROM/JOIN`
2. `WHERE`
3. `GROUP BY`
4. `HAVING`
5. `SELECT`
6. `ORDER BY`
7. `LIMIT/OFFSET`

#### WHERE

`WHERE` фильтрует строки до группировки.

```sql
SELECT *
FROM orders
WHERE status = 'PAID'
  AND created_at >= '2026-01-01';
```

#### GROUP BY и HAVING

`GROUP BY` группирует строки, а `HAVING` фильтрует уже сгруппированный результат.

```sql
SELECT user_id, COUNT(*) AS order_count
FROM orders
WHERE status = 'PAID'
GROUP BY user_id
HAVING COUNT(*) > 3;
```

`WHERE` нельзя использовать для условий на aggregate result, для этого нужен `HAVING`.

#### INSERT, UPDATE, DELETE

```sql
INSERT INTO users (email, name, created_at)
VALUES ('john@example.com', 'John', now());
```

```sql
UPDATE users
SET name = 'John Smith'
WHERE id = 1;
```

```sql
DELETE FROM users
WHERE id = 1;
```

Для `UPDATE` и `DELETE` всегда нужно внимательно проверять `WHERE`, иначе можно изменить или удалить слишком много строк.

### 3. JOINs

#### INNER JOIN

`INNER JOIN` возвращает только строки, где есть совпадение в обеих таблицах.

```sql
SELECT o.id, u.email, o.amount
FROM orders o
INNER JOIN users u ON u.id = o.user_id;
```

Если у заказа нет пользователя, такой заказ не попадет в результат.

#### LEFT JOIN

`LEFT JOIN` возвращает все строки из левой таблицы и подходящие строки из правой. Если совпадения справа нет, правые колонки будут `NULL`.

```sql
SELECT u.id, u.email, o.id AS order_id
FROM users u
LEFT JOIN orders o ON o.user_id = u.id;
```

Так можно найти пользователей без заказов:

```sql
SELECT u.id, u.email
FROM users u
LEFT JOIN orders o ON o.user_id = u.id
WHERE o.id IS NULL;
```

#### RIGHT JOIN и FULL JOIN

`RIGHT JOIN` похож на `LEFT JOIN`, но сохраняет все строки из правой таблицы. На практике чаще переписывают запрос через `LEFT JOIN`, чтобы он был проще читать.

`FULL JOIN` возвращает строки из обеих таблиц, даже если совпадения нет.

#### CROSS JOIN

`CROSS JOIN` возвращает декартово произведение: каждая строка одной таблицы комбинируется с каждой строкой другой.

Его используют редко и осознанно, потому что результат может стать очень большим.

#### Типичная ошибка с LEFT JOIN

Если условие на правую таблицу написать в `WHERE`, можно случайно превратить `LEFT JOIN` в `INNER JOIN`.

```sql
SELECT u.id, o.id
FROM users u
LEFT JOIN orders o ON o.user_id = u.id
WHERE o.status = 'PAID';
```

Пользователи без заказов исчезнут, потому что `o.status` будет `NULL`.

Если нужно сохранить пользователей без заказов, условие часто переносят в `ON`:

```sql
SELECT u.id, o.id
FROM users u
LEFT JOIN orders o
    ON o.user_id = u.id
   AND o.status = 'PAID';
```

### 4. Views

#### Что такое view

`View` (представление) - сохраненный SQL-запрос, который выглядит как обычная таблица, но не хранит данные физически (кроме materialized view). При каждом обращении к view база выполняет исходный запрос заново.

```sql
CREATE VIEW active_accounts AS
SELECT id, owner_name, iban, balance
FROM accounts
WHERE status = 'ACTIVE';
```

Использование:

```sql
SELECT * FROM active_accounts WHERE balance > 1000;
```

#### Зачем нужны views

- скрыть сложность запроса за простым именем, например JOIN нескольких таблиц;
- ограничить доступ: показать только нужные колонки/строки, не давая прямой доступ к исходной таблице;
- дать стабильный контракт поверх меняющейся схемы: таблицы можно менять, а view оставить с прежней структурой для клиентов.

Пример view поверх нескольких таблиц:

```sql
CREATE VIEW account_payment_summary AS
SELECT a.id AS account_id,
       a.owner_name,
       COUNT(p.id) AS payment_count,
       SUM(p.amount) AS total_amount
FROM accounts a
LEFT JOIN payments p ON p.account_id = a.id
GROUP BY a.id, a.owner_name;
```

#### View как security layer

Можно дать приложению или пользователю доступ только к view, не выдавая права на исходные таблицы:

```sql
GRANT SELECT ON active_accounts TO readonly_app;
```

Это позволяет скрыть чувствительные колонки, например полный номер IBAN или паспортные данные, не открывая их в базовой таблице.

#### Updatable views

Простые views поверх одной таблицы без агрегаций обычно updatable: `INSERT`/`UPDATE`/`DELETE` через view меняют данные в базовой таблице.

```sql
UPDATE active_accounts SET balance = balance + 100 WHERE id = 1;
```

Views с `JOIN`, `GROUP BY`, `DISTINCT` или агрегатными функциями обычно не updatable напрямую.

#### Materialized view

`Materialized view` физически хранит результат запроса на диске. В отличие от обычного view, данные не пересчитываются при каждом обращении, а обновляются только явным `REFRESH`.

```sql
CREATE MATERIALIZED VIEW account_payment_summary_mv AS
SELECT a.id AS account_id, COUNT(p.id) AS payment_count, SUM(p.amount) AS total_amount
FROM accounts a
LEFT JOIN payments p ON p.account_id = a.id
GROUP BY a.id;

REFRESH MATERIALIZED VIEW account_payment_summary_mv;
```

Materialized view полезен для тяжелых агрегаций и отчетов, где не нужны данные в реальном времени.

#### Обычный view vs materialized view

| | View | Materialized view |
| --- | --- | --- |
| Хранение данных | нет, только текст запроса | да, физически на диске |
| Актуальность | всегда актуальные данные | данные устаревают до `REFRESH` |
| Производительность | зависит от исходного запроса, выполняется каждый раз | быстрое чтение, но нужен refresh |
| Типичное применение | абстракция, security, упрощение запроса | тяжелые отчеты, аналитика, dashboards |

#### Частые ошибки

- считать, что view сам по себе ускоряет запрос: обычный view - это просто сохраненный текст запроса, он не кеширует результат;
- забывать про `REFRESH` для materialized view и получать устаревшие данные;
- строить view поверх view в несколько уровней - усложняет понимание query plan и отладку производительности.

### 5. Indexes

#### Что такое индекс

Index - структура данных, которая ускоряет поиск строк по определенным колонкам.

Без индекса база часто вынуждена делать full table scan. С индексом она может быстрее найти нужные строки, но индекс занимает место и замедляет запись, потому что его тоже нужно обновлять.

#### B-tree index

B-tree - самый распространенный тип индекса в PostgreSQL и многих relational databases.

Он хорошо подходит для:

- equality lookup: `WHERE email = ?`;
- range queries: `WHERE created_at >= ?`;
- sorting: `ORDER BY created_at`;
- prefix composite index usage.

#### Composite index

Composite index строится по нескольким колонкам.

```sql
CREATE INDEX idx_orders_user_status_created
ON orders (user_id, status, created_at);
```

Порядок колонок важен.

Индекс `(user_id, status, created_at)` хорошо подходит для:

```sql
WHERE user_id = ?
```

```sql
WHERE user_id = ? AND status = ?
```

```sql
WHERE user_id = ? AND status = ? AND created_at >= ?
```

Но хуже подходит для запроса только по `status`, потому что `status` не первая колонка индекса.

#### Unique index

Unique index обеспечивает уникальность и одновременно ускоряет поиск.

```sql
CREATE UNIQUE INDEX ux_users_email ON users(email);
```

В PostgreSQL `UNIQUE` constraint обычно реализуется через unique index.

#### Когда индекс может не использоваться

База может не использовать индекс, если:

- таблица маленькая и full scan дешевле;
- условие возвращает слишком большую часть таблицы;
- используется функция над колонкой без functional index;
- типы в условии не совпадают;
- статистика устарела;
- запрос написан так, что индекс плохо применим.

Пример проблемы:

```sql
WHERE lower(email) = lower(?)
```

Обычный индекс по `email` может не помочь. Нужен functional index:

```sql
CREATE INDEX idx_users_lower_email ON users (lower(email));
```

#### Цена индексов

Индексы не бесплатны:

- занимают место;
- замедляют `INSERT`, `UPDATE`, `DELETE`;
- требуют обслуживания;
- слишком много индексов усложняет выбор query planner.

Индекс нужно добавлять под реальные запросы, а не "на всякий случай".

### 6. Transactions and ACID

#### Transaction

Transaction - группа операций, которая выполняется как единая логическая операция.

Пример банковского перевода:

1. Списать деньги с одного счета.
2. Зачислить деньги на другой счет.
3. Зафиксировать обе операции вместе.

Если одна операция не удалась, transaction должна откатиться.

```sql
BEGIN;

UPDATE accounts
SET balance = balance - 100
WHERE id = 1;

UPDATE accounts
SET balance = balance + 100
WHERE id = 2;

COMMIT;
```

Если произошла ошибка:

```sql
ROLLBACK;
```

#### ACID

`ACID` - это свойства transaction или гарантии transaction system, а не design principles вроде `SOLID`.

Расшифровка:

```text
A - Atomicity
C - Consistency
I - Isolation
D - Durability
```

`Atomicity` - transaction выполняется полностью или не выполняется вообще.

`Consistency` - transaction переводит базу из одного корректного состояния в другое, не нарушая constraints.

`Isolation` - параллельные transactions не должны некорректно влиять друг на друга.

`Durability` - после commit данные должны сохраниться даже при сбое.

Interview wording:

```text
ACID - это четыре свойства/гарантии database transactions:
atomicity, consistency, isolation, durability.
Они описывают, как transaction ведет себя при ошибках,
параллельном выполнении и после commit.
```

#### Autocommit

Многие клиенты БД работают в режиме autocommit: каждый отдельный SQL statement автоматически выполняется в своей transaction.

В backend-приложениях transaction boundary часто задается на уровне service method через `@Transactional`, а не через ручной `BEGIN/COMMIT`.

### 7. Isolation levels and anomalies

Дальше описаны два разных понятия, которые легко перепутать. Сначала - `anomalies`: проблемы, которые могут возникнуть при конкурентном доступе к данным. Потом - `isolation levels`: настройки transaction, которые определяют, какие из этих anomalies допускаются, а какие исключаются.

#### Dirty read

Dirty read - transaction читает данные, которые другая transaction еще не закоммитила.

Если другая transaction откатится, первая transaction уже прочитала значение, которого фактически никогда не было.

#### Non-repeatable read

Non-repeatable read - transaction повторно читает ту же строку и получает другое значение, потому что другая transaction изменила и закоммитила эту строку.

#### Phantom read

Phantom read - transaction повторно выполняет запрос по условию и получает другой набор строк, потому что другая transaction вставила или удалила подходящие строки.

#### Isolation levels

`READ UNCOMMITTED` - самый слабый уровень. Допускает dirty reads. В PostgreSQL фактически работает как `READ COMMITTED`.

`READ COMMITTED` - transaction видит только committed данные. Это default в PostgreSQL.

`REPEATABLE READ` - повторные чтения в рамках transaction видят consistent snapshot.

`SERIALIZABLE` - самый строгий уровень, результат должен быть эквивалентен некоторому последовательному выполнению transactions.

Чем выше isolation, тем меньше anomalies, но выше вероятность contention, блокировок, retries или снижения throughput.

#### Какой isolation level допускает какие anomalies

| Isolation level | Dirty read | Non-repeatable read | Phantom read |
| --- | --- | --- | --- |
| `READ UNCOMMITTED` | возможен | возможен | возможен |
| `READ COMMITTED` | нет | возможен | возможен |
| `REPEATABLE READ` | нет | нет | возможен по стандарту SQL |
| `SERIALIZABLE` | нет | нет | нет |

По стандарту SQL `REPEATABLE READ` формально допускает phantom read. Но в PostgreSQL `REPEATABLE READ` реализован через snapshot isolation и на практике исключает phantom read тоже - это одна из деталей, которую стоит проговорить на интервью, если разговор заходит именно про PostgreSQL.

### 8. Locks

#### Зачем нужны locks

Locks нужны, чтобы база могла безопасно обрабатывать параллельные операции.

Примеры:

- одна transaction обновляет строку, другая пытается обновить ту же строку;
- одна transaction меняет структуру таблицы, другая читает или пишет данные;
- несколько transactions конкурируют за один бизнес-ресурс.

#### Row-level locks

При `UPDATE` строки база обычно берет lock на изменяемую строку до commit/rollback.

Явно заблокировать строки можно через:

```sql
SELECT *
FROM accounts
WHERE id = 1
FOR UPDATE;
```

Другие transactions, которые захотят изменить эту строку, будут ждать или получат ошибку, в зависимости от режима и настроек.

#### Table-level locks

Table locks блокируют операции на уровне таблицы. Они могут возникать при DDL-операциях или явном `LOCK TABLE`.

Для обычного application-кода важно понимать, что тяжелые миграции и DDL в production могут блокировать приложение.

#### Deadlock в базе

Database deadlock возникает, когда transactions ждут locks друг друга.

Пример:

1. Transaction A заблокировала account 1.
2. Transaction B заблокировала account 2.
3. Transaction A пытается заблокировать account 2.
4. Transaction B пытается заблокировать account 1.

База обнаружит deadlock и отменит одну из transactions.

Как снижать риск:

- брать locks в одинаковом порядке;
- держать transactions короткими;
- не делать долгие внешние вызовы внутри transaction;
- обновлять строки по стабильному порядку, например по `id`.

### 9. Optimistic and pessimistic locking

#### Optimistic locking

Optimistic locking предполагает, что конфликты редкие.

В JPA обычно используют `@Version`:

```java
@Entity
public class Account {
    @Id
    private Long id;

    @Version
    private Long version;

    private BigDecimal balance;
}
```

При update Hibernate добавляет version в условие. Если кто-то уже изменил строку, update затронет 0 строк, и приложение получит optimistic lock exception.

Optimistic locking хорошо подходит, когда:

- конфликтов мало;
- не хочется держать database locks долго;
- можно повторить операцию или показать пользователю ошибку.

#### Pessimistic locking

Pessimistic locking заранее блокирует данные.

В SQL:

```sql
SELECT *
FROM accounts
WHERE id = 1
FOR UPDATE;
```

В JPA:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select a from Account a where a.id = :id")
Optional<Account> findByIdForUpdate(Long id);
```

Pessimistic locking подходит, когда:

- конфликт вероятен;
- нельзя позволить параллельное изменение;
- операция короткая и хорошо ограничена.

Минусы: ожидание locks, deadlocks, снижение concurrency.

### 10. EXPLAIN and query optimization basics

#### EXPLAIN

`EXPLAIN` показывает план выполнения запроса.

```sql
EXPLAIN
SELECT *
FROM orders
WHERE user_id = 10
ORDER BY created_at DESC;
```

`EXPLAIN ANALYZE` реально выполняет запрос и показывает фактическое время и количество строк.

В production с `EXPLAIN ANALYZE` нужно быть аккуратным, особенно для `INSERT/UPDATE/DELETE` и тяжелых запросов.

#### Что смотреть в плане

Базовые элементы:

- `Seq Scan` - последовательное чтение таблицы;
- `Index Scan` - чтение через индекс;
- `Bitmap Index Scan` / `Bitmap Heap Scan` - комбинированное чтение через индекс и таблицу;
- `Nested Loop`, `Hash Join`, `Merge Join` - способы join;
- estimated rows vs actual rows;
- cost;
- sort;
- filter.

Плохой план не всегда означает наличие `Seq Scan`. Для маленькой таблицы sequential scan может быть дешевле индекса.

#### Типичные причины медленных запросов

- нет нужного индекса;
- индекс есть, но не подходит под query pattern;
- возвращается слишком много строк;
- лишние joins;
- N+1 на уровне ORM;
- сортировка большого объема данных;
- устаревшая статистика;
- плохая кардинальность условия;
- неограниченная pagination через большой `OFFSET`.

#### Pagination

Классическая pagination:

```sql
SELECT *
FROM orders
ORDER BY created_at DESC
LIMIT 20 OFFSET 1000;
```

`LIMIT` говорит, сколько строк вернуть.

`OFFSET` говорит, сколько строк пропустить перед выдачей результата.

Например:

```sql
LIMIT 20 OFFSET 0   -- первая страница: строки 1-20
LIMIT 20 OFFSET 20  -- вторая страница: строки 21-40
LIMIT 20 OFFSET 40  -- третья страница: строки 41-60
```

`LIMIT 20 OFFSET 1000` означает: отсортировать данные, пропустить первые 1000 строк и вернуть следующие 20.

При больших offset база все равно должна пройти много строк, поэтому запрос может замедляться.

Для больших списков часто используют keyset pagination:

```sql
SELECT *
FROM orders
WHERE created_at < :lastCreatedAt
ORDER BY created_at DESC
LIMIT 20;
```

### 11. Normalization and denormalization

#### Normalization

Normalization уменьшает дублирование данных и защищает от anomalies при изменениях.

Пример: данные пользователя лучше хранить в `users`, а заказы в `orders`, не копируя email и имя пользователя в каждую строку заказа без необходимости.

Базовые нормальные формы:

- `1NF` - в ячейках хранятся атомарные значения, без списков внутри одного поля;
- `2NF` - неключевые поля зависят от всего составного ключа, а не только от его части;
- `3NF` - неключевые поля зависят от ключа, а не от других неключевых полей.

Обычно достаточно понимать смысл первых трех форм и уметь объяснить их на простом примере. Глубокая теория вроде `BCNF`, `4NF` и формальных зависимостей нужна реже и ближе к углубленному database design.

Плюсы:

- меньше дублирования;
- проще поддерживать consistency;
- меньше риск conflicting data.

Минусы:

- больше joins;
- иногда сложнее read queries.

#### Denormalization

Denormalization осознанно добавляет дублирование ради скорости чтения или упрощения запросов.

Пример: хранить `order_count` в таблице `users`, чтобы не считать каждый раз `COUNT(*)` по большой таблице orders.

Минусы:

- нужно поддерживать consistency;
- появляются риски рассинхронизации;
- сложнее write logic.

Важно понимать: normalization обычно хороша как базовый дизайн, denormalization делают под конкретные performance/read requirements.

### 12. PostgreSQL basics

#### MVCC

PostgreSQL использует `MVCC` (Multiversion Concurrency Control): `UPDATE`/`DELETE` не меняют строку на месте, а создают новую версию строки. Старая версия помечается как `dead tuple` - невидимая для новых транзакций, но физически все еще лежащая в файле таблицы.

```sql
UPDATE accounts SET balance = balance - 100 WHERE id = 1;
```

Смысл MVCC: читающие транзакции видят consistent snapshot данных и не блокируют пишущих, а пишущие не ждут читающих. Но накопление dead tuples со временем вызывает `table bloat`: таблица физически растет, а `seq scan`/`index scan` замедляются, потому что приходится пропускать мертвые tuples.

#### VACUUM

`VACUUM` - механизм очистки dead tuples в PostgreSQL. Он:

- находит dead tuples, которые не видны ни одной активной транзакции;
- помечает занимаемое ими место как `reusable` для будущих `INSERT`/`UPDATE` в этой же таблице;
- обновляет статистику для планировщика запросов;
- выполняет `freeze` старых transaction ID, предотвращая wraparound.

Важно: обычный `VACUUM` не возвращает место операционной системе - файл таблицы не уменьшается, место просто становится переиспользуемым внутри самого файла.

```sql
VACUUM accounts;
VACUUM ANALYZE accounts;
```

#### VACUUM vs VACUUM FULL

| | `VACUUM` | `VACUUM FULL` |
| --- | --- | --- |
| Блокировка | не блокирует reads/writes | `ACCESS EXCLUSIVE` lock, таблица недоступна |
| Место на диске | не уменьшается, помечается reusable | физически пересобирает таблицу, файл уменьшается |
| Когда использовать | регулярно, обычно через autovacuum | редко, для сильно раздутых таблиц, в maintenance window |

#### Autovacuum

В production `VACUUM` вручную почти не запускают. Есть background process `autovacuum`, который срабатывает автоматически, когда количество измененных/удаленных строк в таблице превышает threshold.

```sql
ALTER TABLE payments SET (autovacuum_vacuum_scale_factor = 0.1);
```

#### Transaction ID wraparound

PostgreSQL использует 32-битный transaction ID (`XID`). Если старые `XID` не заморозить вовремя через vacuum, строки рискуют стать невидимыми для всех транзакций - это критичный production incident. Поэтому `autovacuum` не только чистит dead tuples, но и делает `freeze` старых строк.

#### Частые ошибки

- считать, что `DELETE` сразу освобождает место на диске - нет, для этого нужен `VACUUM`;
- отключать `autovacuum` "для производительности" - ведет к table bloat и, в худшем случае, к transaction ID wraparound;
- путать `VACUUM` и `VACUUM FULL` - `VACUUM FULL` блокирует таблицу и требует осторожности в production.

### 13. NoSQL databases basics

#### Что такое NoSQL

NoSQL - общее название для баз данных, которые не используют классическую relational table model как основной способ хранения и запросов.

Это не означает "лучше SQL" или "без схемы вообще". NoSQL обычно выбирают под конкретный access pattern, масштабирование, гибкость структуры или специальный тип данных.

Главная идея: выбирать database нужно не по моде, а по тому, как данные читаются, пишутся, изменяются и какие consistency guarantees нужны.

#### SQL database vs NoSQL по целям

`Oracle`, `PostgreSQL`, `MySQL` - это relational SQL databases. Они хорошо подходят, когда данные имеют четкую структуру, связаны между собой и для них важны transactions, constraints и consistency.

Типичные SQL use cases:

```text
accounts
payments
customers
orders
contracts
transactions
```

Почему SQL:

- нужны `JOIN`;
- нужны foreign keys, unique constraints и checks;
- важны ACID transactions;
- нужна строгая consistency;
- данные хорошо ложатся в tables;
- нужны ad-hoc SQL queries.

Например, банковский payment, account balance, customer contract или ledger entry обычно лучше хранить в PostgreSQL/Oracle как source of truth. Там важны точность, audit, transaction boundaries и database constraints.

NoSQL обычно выбирают не "вместо SQL вообще", а под конкретную задачу:

| Storage type | Для каких целей |
| --- | --- |
| Redis / key-value | cache, sessions, rate limits, OTP codes, idempotency keys, temporary locks |
| MongoDB / document database | profiles/settings, forms, questionnaires, documents with nested fields, variable payloads |
| Elasticsearch / OpenSearch | full-text search, autocomplete, фильтрация по многим полям, log search |
| Cassandra / wide-column | high write throughput, huge distributed datasets, time-series-like events, access by designed keys |

Пример Redis:

```text
key: payment:idempotency:abc-123
value: processed
ttl: 24h
```

Пример MongoDB-like document:

```json
{
  "customerId": "123",
  "settings": {
    "language": "ru",
    "notifications": true
  },
  "documents": [
    {
      "type": "PASSPORT",
      "status": "VERIFIED"
    }
  ]
}
```

Пример search use case:

```text
Искать клиента по ФИО, телефону, email, части текста или нескольким фильтрам.
Source of truth остается в PostgreSQL/Oracle, а Elasticsearch хранит search projection.
```

Коротко для interview:

```text
SQL databases like PostgreSQL/Oracle are usually source of truth for structured business data,
relations and ACID transactions. NoSQL databases are chosen for specific access patterns:
Redis for cache/temporary key-value data, MongoDB for flexible documents, Elasticsearch for search,
Cassandra-like stores for high-scale key-based access.
```

#### Частые виды NoSQL

`Key-value` stores хранят данные по ключу.

Примеры:

- Redis;
- DynamoDB в key-value/document сценариях;
- Memcached.

Типичные use cases:

- cache;
- sessions;
- rate limits;
- temporary tokens;
- counters;
- fast lookup by key.

`Document` databases хранят документы, обычно JSON-like.

Примеры:

- MongoDB;
- Couchbase;
- Elasticsearch частично тоже работает с JSON documents, но основная роль у него search/indexing.

Типичные use cases:

- flexible metadata;
- catalog-like data;
- profile/settings documents;
- данные, которые чаще читаются целым документом;
- payloads от внешних систем, где schema может меняться.

`Wide-column` databases оптимизированы под большие объемы данных и распределенное хранение по partition key.

Примеры:

- Cassandra;
- HBase;
- ScyllaDB.

Типичные use cases:

- time-series-like events;
- high write throughput;
- большие distributed datasets;
- access строго по заранее спроектированным keys.

`Search engines` часто не называют database в строгом смысле, но в backend их используют как отдельное хранилище для поиска.

Примеры:

- Elasticsearch;
- OpenSearch;
- Solr.

Типичные use cases:

- full-text search;
- фильтрация и поиск по многим полям;
- autocomplete;
- log/search analytics.

#### Redis

Redis - in-memory key-value store.

`Key-value store` означает, что данные хранятся как пара `key -> value`.

Пример:

```text
key:   user:42
value: {"id":42,"name":"Aruzhan","status":"ACTIVE"}
```

В Redis key на практике обычно воспринимают как строку:

```text
user:42
session:abc123
rate-limit:user:42
payment:idempotency:550e8400-e29b-41d4-a716-446655440000
```

Технически Redis keys binary-safe, то есть могут содержать произвольные bytes. Но в Java/Spring backend почти всегда используют readable string keys с понятным naming pattern.

Важно: key - это идентификатор записи, а value может быть разной Redis-структурой: string, hash, list, set, sorted set или stream.

В relational database, например PostgreSQL или MySQL, данные обычно организованы в tables, rows и columns, а основное долговременное хранение находится на disk/SSD. RAM используется для buffers/cache, чтобы ускорять чтение и запись.

В Redis основное рабочее хранение находится в RAM, поэтому доступ по key очень быстрый. Redis может сохранять данные на disk через persistence mechanisms, но active data обычно обслуживается из memory.

`In-memory` означает, что Redis держит active dataset в оперативной памяти процесса Redis на сервере.

Упрощенно:

```text
Server RAM
└─ redis-server process
   └─ keys and values in memory
```

Disk в Redis может использоваться для durability/recovery через RDB snapshots или AOF log, но обычные read/write operations работают с данными в RAM. Поэтому важно задавать memory limits, eviction policy и TTL для временных данных.

Упрощенно:

```text
PostgreSQL: table + row + column + SQL query
Redis:      key -> value
```

Частые структуры:

- string;
- hash;
- list;
- set;
- sorted set;
- stream.

#### TTL в Redis

`TTL` (`time to live`) - время жизни key. После истечения TTL Redis может удалить key автоматически.

Универсального TTL нет. Его выбирают по тому, насколько быстро данные устаревают и насколько опасна stale data.

Примеры ориентиров:

```text
rate limit counters:     seconds/minutes
OTP/temporary tokens:    minutes
idempotency keys:        hours/days, зависит от business flow
reference cache:         minutes/hours
user profile cache:      short TTL, если данные часто меняются
feature flags/settings:  depends on update process
```

Если данные обновляются часто или stale data опасна, TTL делают коротким или используют explicit cache invalidation. Если данные почти не меняются, TTL может быть длиннее.

Для банковских данных вроде balance или payment status нельзя просто выбрать длинный TTL без понимания consistency requirements. Часто PostgreSQL остается source of truth, а Redis хранит только cache/temporary state.

Redis часто используют для:

- distributed cache;
- short-lived values with TTL;
- rate limiting;
- idempotency keys;
- lightweight locks с осторожностью;
- pub/sub или streams в простых сценариях.

Важно: Redis обычно не должен быть единственным source of truth для критичных банковских данных, если специально не спроектированы persistence, backup, replication и recovery.

#### MongoDB

MongoDB хранит documents, похожие на JSON.

Пример document:

```json
{
  "id": "customer-123",
  "name": "ACME",
  "contacts": [
    {
      "type": "email",
      "value": "info@example.com"
    }
  ],
  "settings": {
    "language": "ru",
    "notificationsEnabled": true
  }
}
```

MongoDB удобна, когда данные естественно читаются как один aggregate/document и структура может отличаться между объектами.

Но если нужны сложные joins, строгие relational constraints и много cross-entity transactions, relational database часто проще и безопаснее.

#### Elasticsearch / OpenSearch

Elasticsearch и OpenSearch часто используют рядом с основной database.

Типичный pattern:

1. Основные данные хранятся в PostgreSQL.
2. Read/search projection отправляется в Elasticsearch.
3. Пользовательский поиск идет в Elasticsearch.
4. Критичные изменения все равно подтверждаются через source of truth.

Это полезно для full-text search и сложной фильтрации, но search index может отставать от основной базы.

#### SQL vs NoSQL

Relational database обычно лучше, если:

- нужны ACID transactions;
- есть сложные relations;
- важны foreign keys и constraints;
- нужны ad-hoc SQL queries;
- данные хорошо ложатся в tables;
- consistency важнее гибкости schema.

NoSQL может быть лучше, если:

- access pattern простой и заранее известен;
- нужна высокая write/read scalability;
- структура данных гибкая;
- данные читаются целым document по key;
- нужен cache или temporary storage;
- нужен full-text search.

#### Важные вопросы перед выбором NoSQL

- Какой основной access pattern?
- По какому key будем читать?
- Нужны ли transactions между несколькими объектами?
- Что будет при stale data?
- Как будет работать backup и restore?
- Как делать migration/schema evolution?
- Как мониторить размер, latency, errors и replication lag?
- Что является source of truth?

#### Common NoSQL pitfalls

- выбрать NoSQL "потому что быстрее";
- хранить критичные данные без понятной consistency model;
- не продумать keys и потом делать дорогие scans;
- использовать Redis как permanent database без recovery strategy;
- ожидать SQL-like joins от document/key-value database;
- не иметь TTL/eviction policy для временных данных;
- забыть, что search index может быть eventually consistent;
- не продумать schema evolution для documents.

SQL и NoSQL решают разные задачи. В банковском backend PostgreSQL часто остается source of truth, а Redis, Elasticsearch или MongoDB добавляются под конкретные read/cache/search/use-case requirements.

### 14. Database migrations

#### Зачем нужны миграции

Database migration - управляемое изменение схемы базы данных: создание таблиц, добавление колонок, индексов, constraints, справочников.

В Java/Spring проектах часто используют:

- Flyway;
- Liquibase.

Миграции должны храниться в репозитории вместе с кодом, чтобы схема базы была версионирована.

#### Базовые правила

- миграции должны быть воспроизводимыми;
- уже примененные миграции нельзя менять в shared environments;
- опасные изменения нужно делать поэтапно;
- большие индексы и DDL в production требуют осторожности;
- rollback strategy нужно продумывать заранее.

#### Безопасное изменение колонки

Опасно сразу удалить или переименовать колонку, если старый код еще может ее использовать.

Более безопасный подход:

1. Добавить новую колонку nullable.
2. Выпустить код, который пишет и в старую, и в новую колонку.
3. Перенести старые данные.
4. Переключить чтение на новую колонку.
5. После проверки удалить старую колонку отдельной миграцией.

Миграции - часть delivery процесса, а не ручные SQL-правки на production.