# Лабораторна робота №5: інтероп Java 25 та Kotlin

Оптимізатор динамічного каталогу: Java-репозиторій цін і Kotlin-сервіс паралельної обробки.

## Варіант

V = N mod 3 = 4604 mod 3 = **2** (оптимізатор каталогу та цінових стратегій).

## Структура

| Частина | Вміст |
|---|---|
| `polyglot.java` | records, `JavaProductRepository`, `@NullMarked` / `@Nullable` (JSpecify) |
| `polyglot.kotlin` | extension `storeHeader()`, `ProductCatalogOptimizer` |
| `ua.kpi.comsys.java` | клієнт `HybridApp` |

## Рішення

- Ціни читаються паралельно: `coroutineScope` + `async` на диспатчері віртуальних потоків.
- `null` від репозиторію замінюється на ціну за замовчуванням оператором `?:`.
- З Java: фабрика `ProductCatalogOptimizer.of()` (`@JvmStatic`, `@JvmOverloads`, `@JvmName`),
  фасад `calculateBatchValueAsync` повертає `CompletableFuture`.
- Фасад не приймає категорію, тому в підсумку вона `ALL`.

## Запуск (Windows)

- Тести: `.\gradlew.bat test`
- Застосунок: `.\gradlew.bat run`
- Збірка: `.\gradlew.bat build`
- Версія байткоду (очікується `major version: 69`):

```powershell
javap -v (Get-ChildItem build\classes\kotlin\main\ua\kpi\comsys\polyglot\kotlin\*.class).FullName | Select-String "major version"
```

## Результат запуску

![Результат запуску](docs/run.png)
