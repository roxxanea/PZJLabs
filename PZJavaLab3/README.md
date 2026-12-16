# Лабораторна робота №3: Stream API, Optional, Stream Gatherers

Сервіс аналізу безпекових подій, що працює з нескінченними потоками `Stream<SecurityLog>`.

## Варіант

Номер залікової книжки N = 4604. V = N mod 3 = 4604 mod 3 = **2** (обробка безпекових подій).

## Методи `SecurityLogAnalyzer`

| Метод | Опис | Зупинка |
|---|---|---|
| `findFirstCriticalEvent` | перша подія з рівнем `CRITICAL` | `findFirst` |
| `getLogsBeforeDeadline` | події до дедлайну (не включно) | `takeWhile` |
| `detectIpBursts` | IP із серією не менше N подій поспіль | власний `Gatherer` |

## Припущення

- Події для `getLogsBeforeDeadline` надходять у хронологічному порядку.
- Кожна IP-адреса потрапляє у звіт `detectIpBursts` лише один раз.
- На нескінченному потоці метод завершується, лише якщо умова зупинки колись настане.

## Запуск тестів

Потрібен JDK 17+ для запуску Gradle; JDK 25 для компіляції Gradle знайде або завантажить сам.

- Linux / macOS: `./gradlew test`
- Windows: `.\gradlew.bat test`

## Результат тестів

![Результат тестів](docs/tests.png)
