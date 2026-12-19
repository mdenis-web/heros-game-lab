# Heroes Battle — Лабораторная работа

Проект в рамках курса «Алгоритмы и структуры данных». Реализация четырёх ключевых алгоритмов пошаговой стратегии на основе интерфейсов библиотеки `heroes_task_lib`.

---

## Содержание

1. [Структура проекта](#структура-проекта)
2. [Реализованные алгоритмы](#реализованные-алгоритмы)
   - [GeneratePreset — генерация армии компьютера](#generatepreset--генерация-армии-компьютера)
   - [SuitableForAttackUnitsFinder — отбор целей для атаки](#suitableforattackunitsfinder--отбор-целей-для-атаки)
   - [UnitTargetPathFinder — поиск кратчайшего пути](#unittargetpathfinder--поиск-кратчайшего-пути)
   - [SimulateBattle — симуляция боя](#simulatebattle--симуляция-боя)
3. [Анализ алгоритмической сложности](#анализ-алгоритмической-сложности)
4. [Сборка и запуск](#сборка-и-запуск)
5. [Запуск тестов](#запуск-тестов)

---

## Структура проекта

```
heros-game-lab/
├── src/
│   └── programs/
│       ├── GeneratePresetImpl.java          # Генерация армии компьютера
│       ├── SimulateBattleImpl.java          # Симуляция боя
│       ├── SuitableForAttackUnitsFinderImpl.java  # Отбор целей
│       └── UnitTargetPathFinderImpl.java    # Поиск пути (A*)
├── test/
│   └── programs/
│       ├── GeneratePresetImplTest.java
│       ├── SimulateBattleImplTest.java
│       ├── SuitableForAttackUnitsFinderImplTest.java
│       └── UnitTargetPathFinderImplTest.java
└── libs/
    ├── heroes_task_lib-1.0-SNAPSHOT.jar     # Библиотека игры
    └── junit-jupiter-*.jar                  # JUnit 5 для тестов
```

---

## Реализованные алгоритмы

### GeneratePreset — генерация армии компьютера

**Класс:** `GeneratePresetImpl` → метод `generate(List<Unit> unitList, int maxPoints)`

**Задача:** сформировать состав армии компьютера — максимально эффективный по соотношению атаки к стоимости (вторичный критерий — соотношение здоровья к стоимости). Суммарная стоимость не превышает `maxPoints`. Каждого типа юнитов не более 11.

**Алгоритм (жадный):**

1. Сортируем типы юнитов по убыванию `baseAttack / cost`; при равенстве — по убыванию `health / cost`.
2. Для каждого типа (в порядке убывания эффективности) добавляем столько юнитов, сколько позволяет оставшийся бюджет и ограничение в 11 единиц.
3. Все доступные позиции поля компьютера (x ∈ {0,1,2}, y ∈ {0..20}) перемешиваются случайно и назначаются отобранным юнитам — армия равномерно распределяется по трём левым колонкам поля.

**Пример:** при `maxPoints = 1500` и юнитах (лучник: атака 30, стоимость 150; всадник: атака 50, стоимость 350) сначала берутся лучники (соотношение 0.20 > 0.143), затем всадники.

---

### SuitableForAttackUnitsFinder — отбор целей для атаки

**Класс:** `SuitableForAttackUnitsFinderImpl` → метод `getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget)`

**Задача:** определить, какие юниты противника доступны для атаки, — то есть не прикрыты другим живым союзным юнитом, стоящим в том же вертикальном ряду ближе к атакующей армии.

**Параметр `unitsByRow`:** список списков юнитов, сгруппированных по x-координате (глубина расположения в армии). Первый элемент — колонка, ближайшая к атакующей стороне (или дальняя — зависит от флага `isLeftArmyTarget`).

**Алгоритм:**

| `isLeftArmyTarget` | Целевая армия | Фронтовая колонка | Направление итерации |
|---|---|---|---|
| `false` | Правая (игрок, x=24,25,26) | `unitsByRow[0]` (x=24) | от 0 к последнему |
| `true` | Левая (компьютер, x=0,1,2) | `unitsByRow[last]` (x=2) | от последнего к 0 |

Для каждого вертикального ряда (y-координата) первый живой юнит, встреченный при итерации от фронта, добавляется в результат. Последующие юниты того же ряда оказываются «закрытыми».

---

### UnitTargetPathFinder — поиск кратчайшего пути

**Класс:** `UnitTargetPathFinderImpl` → метод `getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList)`

**Задача:** найти кратчайший путь на игровом поле (27 × 21) от атакующего юнита до атакуемого, учитывая позиции живых юнитов как препятствия.

**Алгоритм: A\* (A-star)**

Выбор A\* обусловлен требованием к сложности O(W·H·log(W·H)) и возможностью использовать эвристику для ускорения поиска по сравнению с BFS.

Шаги:
1. **Препятствия:** позиции всех живых юнитов из `existingUnitList`, кроме самого атакующего и цели.
2. **Инициализация:** `g[start] = 0`; очередь с приоритетом по `f = g + h`.
3. **Эвристика:** Манхэттенское расстояние `h(x,y) = |x − xₑ| + |y − yₑ|` — допустима для 4-направленного движения (гарантирует оптимальность).
4. **Движение:** 4 направления (вверх, вниз, влево, вправо), каждый шаг имеет стоимость 1.
5. **Результат:** список `Edge` от стартовой до конечной позиции (включительно). Если путь недостижим — пустой список.

**Восстановление пути:** массивы `parentX`/`parentY` хранят предыдущую клетку для каждой посещённой позиции; проход от цели к старту с добавлением в начало списка.

---

### SimulateBattle — симуляция боя

**Класс:** `SimulateBattleImpl` → метод `simulate(Army playerArmy, Army computerArmy)`

**Задача:** провести пошаговую симуляцию боя согласно правилам: в каждом раунде юниты ходят в порядке убывания атаки; юниты, погибшие в раунде, пропускают оставшиеся ходы; бой заканчивается, когда в одной из армий не остаётся живых юнитов.

**Алгоритм:**

```
while (обе армии имеют живых юнитов):
    alive = [живые игрока] + [живые компьютера]   // игрок первым → приоритет при равной атаке
    alive.sort(по baseAttack DESC, стабильная сортировка)
    for unit in alive:
        if unit.isAlive():
            target = unit.getProgram().attack()
            if target ≠ null:
                printBattleLog(unit, target)
```

Юниты игрока добавляются в список первыми; благодаря стабильности сортировки они имеют приоритет при равном значении атаки.

Обработка атаки (включая начисление урона и установку `isAlive = false`) выполняется внутри `Program.attack()`. После каждой атаки, если цель найдена, вызывается `printBattleLog`.

---

## Анализ алгоритмической сложности

| Алгоритм | Сложность | Доказательство |
|---|---|---|
| `generate` | **O(n·log n)** | Сортировка n типов — O(n·log n). Выбор юнитов: внешний цикл — n итераций, внутренний — не более k=11 (константа `MAX_UNITS_PER_TYPE`), итого O(n·k) = O(n). Генерация и shuffle позиций — O(C·R) = O(63) = O(1). Создание юнитов — O(total) ≤ O(n·k) = O(n). Суммарно: **O(n·log n)** — лучше требуемого O(n·m), т.к. log n ≪ m. |
| `getSuitableUnits` | **O(n)** | Однократный проход по всем юнитам целевой армии (суммарно n штук). `putIfAbsent` на LinkedHashMap — O(1) амортизировано. Итого: O(n). |
| `getTargetPath` | **O(W·H·log(W·H))** | A\* с очередью с приоритетом. Каждая из W·H клеток обрабатывается не более одного раза (множество `closed`). Каждая операция с очередью — O(log(W·H)). Итого: O(W·H·log(W·H)) = O(27·21·log(567)) ≈ O(567·9.1). **Практически быстрее**: Манхэттенская эвристика допустима → A\* оптимален и раскрывает существенно меньше узлов, чем BFS/Dijkstra без эвристики. |
| `simulate` | **O(n²·log n)** | В худшем случае n раундов (гибель одного юнита в раунд). Каждый раунд: сортировка O(n·log n) + итерация O(n). Суммарно: O(n · (n·log n + n)) = **O(n²·log n)**. |

**Соответствие требованиям:**

| Метод | Требование | Достигнуто | Статус |
|---|---|---|---|
| `generate` | O(n·m) или лучше | O(n·log n) | ✅ лучше базового |
| `getSuitableUnits` | O(n) — линейная | O(n) | ✅ |
| `getTargetPath` | O(W·H·log(W·H)) или лучше | O(W·H·log(W·H)), на практике быстрее | ✅ |
| `simulate` | O(n²·log n) или лучше | O(n²·log n) | ✅ |

---

## Сборка и запуск

Реализации компилируются против библиотеки интерфейсов, упакованной в основной
JAR игры (`heroes/Heroes Battle-1.0.0.jar`). Результирующий JAR помещается в
`heroes/jars/obf.jar` — именно оттуда игра загружает реализации через `URLClassLoader`.

### Компиляция и сборка (командная строка, Windows)

Выполнять из директории `heros-game-lab/`:

### Компиляция и сборка (cmd)

```cmd
:: 1. Создать директорию для классов
mkdir out\production

:: 2. Скомпилировать все четыре реализации
javac -cp "libs\heroes_task_lib-1.0-SNAPSHOT.jar" ^
  -d out\production ^
  src\programs\GeneratePresetImpl.java ^
  src\programs\SimulateBattleImpl.java ^
  src\programs\SuitableForAttackUnitsFinderImpl.java ^
  src\programs\UnitTargetPathFinderImpl.java

:: 3. Упаковать в JAR (в корне проекта)
cd out\production
jar cf ..\..\obf.jar programs
cd ..\..

:: 4. Удалить временную директорию
rmdir /s /q out\production
```

### Компиляция и сборка (PowerShell)

```powershell
$gameCp = "libs\heroes_task_lib-1.0-SNAPSHOT.jar"
$outDir = "out\production"
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

# Компиляция
& "$env:JAVA_HOME\bin\javac.exe" -cp $gameCp -d $outDir `
  src\programs\GeneratePresetImpl.java `
  src\programs\SimulateBattleImpl.java `
  src\programs\SuitableForAttackUnitsFinderImpl.java `
  src\programs\UnitTargetPathFinderImpl.java

# Сборка JAR в корне проекта
Push-Location $outDir
& "$env:JAVA_HOME\bin\jar.exe" cf ..\..\obf.jar programs
Pop-Location

# Удаление временной директории
Remove-Item -Recurse -Force $outDir

Write-Output "Готово: $((Get-Item .\obf.jar).Length) байт"
```

> **Требования:** Java 21+. Убедитесь, что `JAVA_HOME` указывает на JDK 21 (проверить: `$env:JAVA_HOME` или `echo %JAVA_HOME%`).

### В IntelliJ IDEA

1. Откройте проект (`File → Open → heroes-game-lab`).
2. Убедитесь, что SDK — **Java 21** (`File → Project Structure → SDK`).
3. Убедитесь, что зависимость `libs/heroes_task_lib-1.0-SNAPSHOT.jar` подключена как модуль
   (`File → Project Structure → Modules → Dependencies → + → JARs`).
4. Соберите: `Build → Build Project` (`Ctrl+F9`).
5. Соберите артефакт: `Build → Build Artifacts → heroes-game-lab:jar → Build`.
6. Переименуйте/скопируйте полученный `heroes-game-lab.jar` в корень проекта как `obf.jar`.

---

## Запуск тестов

Тесты написаны с использованием **JUnit 5** (JARs расположены в папке `libs/`).

### В IntelliJ IDEA

Правая кнопка мыши на папке `test/` → **Run 'All Tests'**.

Директория тестов уже зарегистрирована в `heros-game-lab.iml` как `isTestSource="true"`.

### Проверка работы в игре

1. Соберите JAR (см. раздел выше).
2. Скопируйте его в `heroes/jars/`, заменив `obf.jar`.
3. Запустите игру — она автоматически подхватит вашу реализацию:
   - создайте армию игрока, нажав «Создать армию»;
   - запустите бой кнопкой «Старт»;
   - проверьте корректность логов атак и движения юнитов.

---

> **Автор:** Denis Mironenko  
> **Курс:** Алгоритмы и структуры данных, МИФИ  
> **Дата:** декабрь 2026
