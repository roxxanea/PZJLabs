# Лабораторна робота №1 — Data-Oriented Programming

## Тема
Сучасні можливості Java та підхід Data-Oriented Programming (DOP).

## Варіант
Номер залікової книжки: **4604**.
Розрахунок: `4604 mod 3 = 2`, отже, **варіант V=2** — система повідомлень (Notification).

## Реалізація
- `Notification` — sealed interface, який дозволяє лише `TextMsg`, `ImageMsg` та `AudioMsg`.
- `TextMsg`, `ImageMsg`, `AudioMsg` — незмінні records із перевіркою вхідних даних.
- `NotificationProcessor` — окремий клас бізнес-логіки зі switch expression, pattern matching і Text Blocks.
- `NotificationProcessorTest` — тести JUnit 5 для всіх трьох типів, null та некоректних даних.

## Запуск
Потрібні JDK 21+ та Maven 3.8+.
У корені проєкту виконайте:

```bash
mvn test
```

В IntelliJ IDEA можна відкрити `NotificationProcessorTest.java` і натиснути зелену кнопку запуску біля класу.
