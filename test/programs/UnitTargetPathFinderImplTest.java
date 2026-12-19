package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UnitTargetPathFinderImplTest {

    private UnitTargetPathFinderImpl pathFinder;

    @BeforeEach
    void setUp() {
        pathFinder = new UnitTargetPathFinderImpl();
    }

    @Test
    void getTargetPath_directPath_noObstacles() {
        Unit attacker = unit("a", 0, 0);
        Unit target   = unit("t", 0, 2);

        List<Edge> path = pathFinder.getTargetPath(attacker, target, Arrays.asList(attacker, target));

        assertFalse(path.isEmpty());
        assertEquals(new Edge(0, 0).getX(), path.get(0).getX());
        assertEquals(new Edge(0, 0).getY(), path.get(0).getY());
        // Последний элемент пути — позиция цели
        Edge last = path.get(path.size() - 1);
        assertEquals(0, last.getX());
        assertEquals(2, last.getY());
    }

    @Test
    void getTargetPath_pathLengthIsOptimal() {
        // Manhattan distance от (0,0) до (3,0) = 3, путь должен содержать 4 узла
        Unit attacker = unit("a", 0, 0);
        Unit target   = unit("t", 3, 0);

        List<Edge> path = pathFinder.getTargetPath(attacker, target, Arrays.asList(attacker, target));

        int manhattanDist = Math.abs(3 - 0) + Math.abs(0 - 0);
        assertEquals(manhattanDist + 1, path.size(), "Path should contain start + manhattan-distance nodes");
    }

    @Test
    void getTargetPath_samePosition_returnsSingletonPath() {
        Unit attacker = unit("a", 5, 5);
        Unit target   = unit("t", 5, 5);

        List<Edge> path = pathFinder.getTargetPath(attacker, target, Arrays.asList(attacker, target));

        assertEquals(1, path.size());
        assertEquals(5, path.get(0).getX());
        assertEquals(5, path.get(0).getY());
    }

    @Test
    void getTargetPath_obstacleForced_pathGoesAround() {
        // Атакующий (0,0) → цель (2,0). Препятствие на (1,0) → путь должен обойти.
        Unit attacker  = unit("a", 0, 0);
        Unit target    = unit("t", 2, 0);
        Unit obstacle  = aliveUnit("obs", 1, 0);

        List<Edge> path = pathFinder.getTargetPath(attacker, target,
                Arrays.asList(attacker, target, obstacle));

        assertFalse(path.isEmpty(), "Path must exist (can go around)");
        // Убеждаемся, что путь не проходит через препятствие
        boolean passesObstacle = path.stream()
                .anyMatch(e -> e.getX() == 1 && e.getY() == 0);
        assertFalse(passesObstacle, "Path must not pass through obstacle");
        // Первый и последний узлы корректны
        assertEquals(0, path.get(0).getX());
        assertEquals(0, path.get(0).getY());
        Edge last = path.get(path.size() - 1);
        assertEquals(2, last.getX());
        assertEquals(0, last.getY());
    }

    @Test
    void getTargetPath_fullyBlocked_returnsEmptyList() {
        // Цель окружена препятствиями
        Unit attacker = unit("a", 0, 0);
        Unit target   = unit("t", 0, 2);
        List<Unit> obstacles = Arrays.asList(
                attacker, target,
                aliveUnit("b1", 0, 1),  // между атакующим и целью
                aliveUnit("b2", 1, 2),
                // Сужаем поле — создаём непроходимый барьер по y=1
                aliveUnit("b3", 1, 1),
                aliveUnit("b4", 2, 1),
                aliveUnit("b5", 3, 1),
                aliveUnit("b6", 4, 1),
                aliveUnit("b7", 5, 1),
                aliveUnit("b8", 6, 1),
                aliveUnit("b9", 7, 1),
                aliveUnit("b10", 8, 1),
                aliveUnit("b11", 9, 1),
                aliveUnit("b12", 10, 1),
                aliveUnit("b13", 11, 1),
                aliveUnit("b14", 12, 1),
                aliveUnit("b15", 13, 1),
                aliveUnit("b16", 14, 1),
                aliveUnit("b17", 15, 1),
                aliveUnit("b18", 16, 1),
                aliveUnit("b19", 17, 1),
                aliveUnit("b20", 18, 1),
                aliveUnit("b21", 19, 1),
                aliveUnit("b22", 20, 1),
                aliveUnit("b23", 21, 1),
                aliveUnit("b24", 22, 1),
                aliveUnit("b25", 23, 1),
                aliveUnit("b26", 24, 1),
                aliveUnit("b27", 25, 1),
                aliveUnit("b28", 26, 1)
        );

        List<Edge> path = pathFinder.getTargetPath(attacker, target, obstacles);

        assertTrue(path.isEmpty(), "Path must be empty when target is fully blocked");
    }

    @Test
    void getTargetPath_deadUnitsAreNotObstacles() {
        // Мёртвый юнит не должен блокировать путь
        Unit attacker = unit("a", 0, 0);
        Unit target   = unit("t", 2, 0);
        Unit dead     = deadUnit("dead", 1, 0); // на прямом маршруте, но мёртвый

        List<Edge> path = pathFinder.getTargetPath(attacker, target,
                Arrays.asList(attacker, target, dead));

        assertFalse(path.isEmpty());
        assertEquals(3, path.size(), "Should take direct path of length 3 through dead unit cell");
    }

    @Test
    void getTargetPath_pathStartsAtAttackerPosition() {
        Unit attacker = unit("a", 5, 3);
        Unit target   = unit("t", 5, 8);

        List<Edge> path = pathFinder.getTargetPath(attacker, target, Arrays.asList(attacker, target));

        assertFalse(path.isEmpty());
        assertEquals(5, path.get(0).getX());
        assertEquals(3, path.get(0).getY());
    }

    @Test
    void getTargetPath_pathEndsAtTargetPosition() {
        Unit attacker = unit("a", 10, 5);
        Unit target   = unit("t", 15, 5);

        List<Edge> path = pathFinder.getTargetPath(attacker, target, Arrays.asList(attacker, target));

        assertFalse(path.isEmpty());
        Edge last = path.get(path.size() - 1);
        assertEquals(15, last.getX());
        assertEquals(5, last.getY());
    }

    // ─── Вспомогательные методы ───

    private Unit unit(String name, int x, int y) {
        Unit u = new Unit(name, "type", 100, 20, 100, "ближняя",
                new HashMap<>(), new HashMap<>(), x, y);
        u.setAlive(true);
        return u;
    }

    private Unit aliveUnit(String name, int x, int y) {
        return unit(name, x, y);
    }

    private Unit deadUnit(String name, int x, int y) {
        Unit u = new Unit(name, "type", 0, 20, 100, "ближняя",
                new HashMap<>(), new HashMap<>(), x, y);
        u.setAlive(false);
        return u;
    }
}
