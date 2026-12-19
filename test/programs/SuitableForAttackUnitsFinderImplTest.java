package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SuitableForAttackUnitsFinderImplTest {

    private SuitableForAttackUnitsFinderImpl finder;

    @BeforeEach
    void setUp() {
        finder = new SuitableForAttackUnitsFinderImpl();
    }

    // ─── isLeftArmyTarget = false (цель: правая армия игрока, x=24,25,26) ───

    @Test
    void getSuitableUnits_targetRight_frontColumnUnitIsAttackable() {
        // Только один юнит в переднем ряду (x=24, y=0)
        Unit frontUnit = aliveUnit("front", 24, 0);
        List<List<Unit>> rows = Arrays.asList(
                Collections.singletonList(frontUnit), // x=24
                Collections.emptyList(),              // x=25
                Collections.emptyList()               // x=26
        );

        List<Unit> result = finder.getSuitableUnits(rows, false);

        assertEquals(1, result.size());
        assertTrue(result.contains(frontUnit));
    }

    @Test
    void getSuitableUnits_targetRight_backUnitBlockedByFront() {
        // Передний юнит (x=24, y=0) блокирует заднего (x=25, y=0)
        Unit frontUnit = aliveUnit("front", 24, 0);
        Unit backUnit  = aliveUnit("back",  25, 0);
        List<List<Unit>> rows = Arrays.asList(
                Collections.singletonList(frontUnit),
                Collections.singletonList(backUnit),
                Collections.emptyList()
        );

        List<Unit> result = finder.getSuitableUnits(rows, false);

        assertEquals(1, result.size());
        assertTrue(result.contains(frontUnit));
        assertFalse(result.contains(backUnit));
    }

    @Test
    void getSuitableUnits_targetRight_differentRowsAreIndependent() {
        // y=0: front (x=24). y=1: back (x=25) — нет юнита в x=24 → back доступен
        Unit frontY0 = aliveUnit("frontY0", 24, 0);
        Unit backY1  = aliveUnit("backY1",  25, 1);
        List<List<Unit>> rows = Arrays.asList(
                Collections.singletonList(frontY0),
                Collections.singletonList(backY1),
                Collections.emptyList()
        );

        List<Unit> result = finder.getSuitableUnits(rows, false);

        assertEquals(2, result.size());
        assertTrue(result.contains(frontY0));
        assertTrue(result.contains(backY1));
    }

    @Test
    void getSuitableUnits_targetRight_deadFrontUnitDoesNotBlock() {
        Unit deadFront = deadUnit("deadFront", 24, 0);
        Unit aliveBack = aliveUnit("aliveBack", 25, 0);
        List<List<Unit>> rows = Arrays.asList(
                Collections.singletonList(deadFront),
                Collections.singletonList(aliveBack),
                Collections.emptyList()
        );

        List<Unit> result = finder.getSuitableUnits(rows, false);

        assertTrue(result.contains(aliveBack), "Alive back unit should be accessible when front is dead");
        assertFalse(result.contains(deadFront));
    }

    // ─── isLeftArmyTarget = true (цель: левая армия компьютера, x=0,1,2) ───

    @Test
    void getSuitableUnits_targetLeft_frontColumnIsLast() {
        // Компьютер: x=0 (тыл) → x=2 (фронт). Юниты в x=2 доступны.
        Unit frontUnit = aliveUnit("front", 2, 0);
        Unit backUnit  = aliveUnit("back",  0, 0);
        List<List<Unit>> rows = Arrays.asList(
                Collections.singletonList(backUnit),  // x=0 → тыл
                Collections.emptyList(),              // x=1
                Collections.singletonList(frontUnit)  // x=2 → фронт
        );

        List<Unit> result = finder.getSuitableUnits(rows, true);

        assertTrue(result.contains(frontUnit));
        assertFalse(result.contains(backUnit), "Back unit should be blocked by front unit");
    }

    @Test
    void getSuitableUnits_targetLeft_deadFrontDoesNotBlock() {
        Unit deadFront = deadUnit("deadFront", 2, 0);
        Unit aliveBack = aliveUnit("aliveBack", 1, 0);
        List<List<Unit>> rows = Arrays.asList(
                Collections.emptyList(),
                Collections.singletonList(aliveBack),
                Collections.singletonList(deadFront)
        );

        List<Unit> result = finder.getSuitableUnits(rows, true);

        assertTrue(result.contains(aliveBack));
    }

    @Test
    void getSuitableUnits_emptyInput_returnsEmptyList() {
        List<List<Unit>> rows = Arrays.asList(
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        );
        List<Unit> result = finder.getSuitableUnits(rows, false);
        assertTrue(result.isEmpty());
    }

    @Test
    void getSuitableUnits_allDead_returnsEmptyList() {
        List<List<Unit>> rows = Arrays.asList(
                Collections.singletonList(deadUnit("d1", 24, 0)),
                Collections.singletonList(deadUnit("d2", 25, 1)),
                Collections.emptyList()
        );
        List<Unit> result = finder.getSuitableUnits(rows, false);
        assertTrue(result.isEmpty());
    }

    // ─── Вспомогательные методы ───

    private Unit aliveUnit(String name, int x, int y) {
        Unit u = new Unit(name, "type", 100, 20, 100, "ближняя",
                new HashMap<>(), new HashMap<>(), x, y);
        u.setAlive(true);
        return u;
    }

    private Unit deadUnit(String name, int x, int y) {
        Unit u = new Unit(name, "type", 0, 20, 100, "ближняя",
                new HashMap<>(), new HashMap<>(), x, y);
        u.setAlive(false);
        return u;
    }
}
