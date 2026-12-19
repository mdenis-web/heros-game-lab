package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Осуществляет симуляцию пошагового боя между армией игрока и армией компьютера.
 *
 * Алгоритм симуляции:
 * - Собираются все живые юниты обеих армий. Юниты игрока добавляются
 *       первыми, что гарантирует их приоритет при равной атаке (стабильная
 *       сортировка).
 * - Список сортируется по убыванию {@code baseAttack}.
 * - Каждый живой юнит атакует, вызывая {@code unit.getProgram().attack()}.
 *       Если юнит погиб в текущем раунде до своего хода — он пропускается.
 * - После каждой успешной атаки вызывается {@code printBattleLog}.
 * - Бой завершается, когда в одной из армий не остаётся живых юнитов.
 *
 * Алгоритмическая сложность: O(n² log n), где n — суммарное число юнитов.
 * В худшем случае проводится n раундов (каждый раунд гибнет один юнит),
 * каждый раунд требует O(n log n) для сортировки и O(n) для итерации.
 */
public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        while (hasAlive(playerArmy) && hasAlive(computerArmy)) {
            List<Unit> roundOrder = buildRoundOrder(playerArmy, computerArmy);

            for (Unit unit : roundOrder) {
                if (!unit.isAlive()) {
                    continue; // Юнит погиб ранее в этом раунде
                }

                Unit target = unit.getProgram().attack();

                if (target != null && printBattleLog != null) {
                    printBattleLog.printBattleLog(unit, target);
                }
            }
        }
    }

    /**
     * Формирует отсортированный список живых юнитов для текущего раунда.
     * Юниты игрока добавляются первыми → при равном baseAttack они ходят раньше
     * (стабильная сортировка сохраняет порядок добавления при равных ключах).
     */
    private List<Unit> buildRoundOrder(Army playerArmy, Army computerArmy) {
        List<Unit> allAlive = new ArrayList<>();
        for (Unit u : playerArmy.getUnits()) {
            if (u.isAlive()) allAlive.add(u);
        }
        for (Unit u : computerArmy.getUnits()) {
            if (u.isAlive()) allAlive.add(u);
        }
        allAlive.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
        return allAlive;
    }

    private boolean hasAlive(Army army) {
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) return true;
        }
        return false;
    }
}
