package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Определяет список юнитов противника, доступных для атаки.
 *
 * Юнит считается доступным для атаки, если его не прикрывает другой
 * союзный юнит, стоящий ближе к атакующей армии в том же вертикальном ряду
 * (по y-координате).
 *
 * Параметр {@code unitsByRow} содержит юнитов целевой армии, сгруппированных
 * по x-координате (глубина расположения):
 *
 * - При {@code isLeftArmyTarget = false} (цель — правая армия игрока,
 *       x = 24, 25, 26): frontовая колонка — {@code unitsByRow.get(0)} (x=24,
 *       ближе всего к компьютеру). Итерируем с первого элемента.
 * - При {@code isLeftArmyTarget = true} (цель — левая армия компьютера,
 *       x = 0, 1, 2): frontовая колонка — {@code unitsByRow.get(last)} (x=2,
 *       ближе всего к игроку). Итерируем с последнего элемента.
 *
 * Алгоритмическая сложность: O(n), где n — суммарное число юнитов во всех рядах.
 */
public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        // Ключ: y-координата (вертикальный ряд), значение: фронтовой живой юнит
        Map<Integer, Unit> frontByVerticalRow = new LinkedHashMap<>();

        if (isLeftArmyTarget) {
            // Цель — левая армия (компьютер, x=0,1,2).
            // Фронтовая колонка — с наибольшим индексом (x=2 → unitsByRow.last).
            for (int i = unitsByRow.size() - 1; i >= 0; i--) {
                for (Unit unit : unitsByRow.get(i)) {
                    if (unit.isAlive()) {
                        frontByVerticalRow.putIfAbsent(unit.getyCoordinate(), unit);
                    }
                }
            }
        } else {
            // Цель — правая армия (игрок, x=24,25,26).
            // Фронтовая колонка — с наименьшим индексом (x=24 → unitsByRow[0]).
            for (int i = 0; i < unitsByRow.size(); i++) {
                for (Unit unit : unitsByRow.get(i)) {
                    if (unit.isAlive()) {
                        frontByVerticalRow.putIfAbsent(unit.getyCoordinate(), unit);
                    }
                }
            }
        }

        return new ArrayList<>(frontByVerticalRow.values());
    }
}
