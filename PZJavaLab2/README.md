# Лабораторна робота №2: Gradle та Java Collections Framework

## Опис проєкту

Частотний аналізатор тексту. Клас `WordCounter` (пакет `ua.kpi.comsys.collections`) містить два методи:

- `countWords(List<String> textLines)` повертає `Map<String, Integer>`: ключ це слово, значення це кількість його входжень;
- `getUniqueWords(List<String> textLines)` повертає `Set<String>` з унікальними словами.

Правила обробки тексту:

- слово це послідовність латинських літер і цифр (`[A-Za-z0-9]+`);
- усі інші символи є роздільниками;
- слова переводяться в нижній регістр;
- порожні слова та `null`-рядки у списку пропускаються;
- якщо замість списку передано `null`, кидається `IllegalArgumentException`.

Використовуються лише колекції `java.util`: `HashMap` та `HashSet`.
Залежності керуються через Version Catalog (`gradle/libs.versions.toml`).

## Розрахунок варіанта

Номер залікової книжки: **4604**.

`V = N mod 3 = 4604 mod 3 = 2`

Отже, виконується варіант **V=2: Частотний аналізатор тексту**.

## Вимоги

- JDK 21–24
- Gradle 8.14.3 (через Gradle Wrapper)
- JUnit 5

## Запуск тестів

Linux / macOS:

```bash
./gradlew test
./gradlew build
```

Windows:

```bat
.\gradlew.bat test
.\gradlew.bat build
```

В IntelliJ IDEA: відкрити `WordCounterTest.java` та натиснути зелений трикутник біля назви класу.
