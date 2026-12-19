package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Генерирует пресет армии компьютера.
 *
 * Алгоритм: жадный подбор юнитов по убыванию соотношения атаки к стоимости
 * (вторичный критерий — соотношение здоровья к стоимости). Для каждого типа
 * добавляется максимально возможное количество юнитов (не более 11) пока
 * позволяет бюджет. Позиции юнитов на поле перемешиваются случайно.
 *
 * Алгоритмическая сложность: O(n·log n):
 * - Сортировка n типов: O(n·log n)
 * - Жадный выбор: внешний цикл — n итераций, внутренний — не более k = 11
 *       (константа MAX_UNITS_PER_TYPE), итого O(n·k) = O(n)
 * - Генерация и перемешивание позиций: O(C·R) = O(63) = O(1)
 *       (константные размеры поля)</li>
 * - Создание юнитов: O(total) ≤ O(n·k) = O(n)
 *
 * Суммарно: O(n·log n + n + 1) = O(n·log n)
 * Поскольку log n ≪ m (максимальное число юнитов в армии), решение быстрее
 * базового O(n·m).
 */
public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int COMPUTER_ARMY_COLUMNS = 3;
    private static final int ROWS_PER_COLUMN = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        // Фаза 1: жадный выбор шаблонов по убыванию attack/cost, затем health/cost
        List<Unit> sortedTypes = new ArrayList<>(unitList);
        sortedTypes.sort(Comparator
                .comparingDouble((Unit u) -> (double) u.getBaseAttack() / u.getCost()).reversed()
                .thenComparingDouble((Unit u) -> (double) u.getHealth() / u.getCost()).reversed());

        int maxSlots = COMPUTER_ARMY_COLUMNS * ROWS_PER_COLUMN;
        List<Unit> templates = new ArrayList<>();
        int remainingPoints = maxPoints;

        outer:
        for (Unit template : sortedTypes) {
            int afford = remainingPoints / template.getCost();
            int count = Math.min(MAX_UNITS_PER_TYPE, afford);
            for (int i = 0; i < count; i++) {
                if (templates.size() >= maxSlots) break outer;
                templates.add(template);
                remainingPoints -= template.getCost();
            }
        }

        // Фаза 2: перемешиваем все позиции поля компьютера (x=0..2, y=0..20)
        List<int[]> positions = new ArrayList<>(maxSlots);
        for (int x = 0; x < COMPUTER_ARMY_COLUMNS; x++) {
            for (int y = 0; y < ROWS_PER_COLUMN; y++) {
                positions.add(new int[]{x, y});
            }
        }
        Collections.shuffle(positions);

        // Фаза 3: назначаем случайные позиции отобранным юнитам
        List<Unit> selectedUnits = new ArrayList<>();
        for (int i = 0; i < templates.size(); i++) {
            Unit template = templates.get(i);
            int[] pos = positions.get(i);
            Unit unit = new Unit(
                    template.getUnitType() + " " + (i + 1),
                    template.getUnitType(),
                    template.getHealth(),
                    template.getBaseAttack(),
                    template.getCost(),
                    template.getAttackType(),
                    template.getAttackBonuses(),
                    template.getDefenceBonuses(),
                    pos[0],
                    pos[1]
            );
            unit.setAlive(true);
            selectedUnits.add(unit);
        }

        Army army = new Army(selectedUnits);
        army.setPoints(maxPoints - remainingPoints);
        return army;
    }
}
