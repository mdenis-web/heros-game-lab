package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GeneratePresetImplTest {

    private GeneratePresetImpl generatePreset;
    private List<Unit> unitTypes;

    @BeforeEach
    void setUp() {
        generatePreset = new GeneratePresetImpl();
        unitTypes = new ArrayList<>();
        unitTypes.add(createUnit("archer",   "archer",    80, 30, 150, "дистанционная"));  // attack/cost = 0.20
        unitTypes.add(createUnit("knight",   "knight",   120, 50, 350, "ближняя"));        // attack/cost = 0.143
        unitTypes.add(createUnit("pikeman",  "pikeman",  100, 40, 200, "ближняя"));        // attack/cost = 0.20
        unitTypes.add(createUnit("swordsman","swordsman",110, 45, 250, "ближняя"));        // attack/cost = 0.18
    }

    @Test
    void generate_returnsNonNullArmy() {
        Army army = generatePreset.generate(unitTypes, 1500);
        assertNotNull(army);
        assertNotNull(army.getUnits());
    }

    @Test
    void generate_totalCostDoesNotExceedMaxPoints() {
        int maxPoints = 1500;
        Army army = generatePreset.generate(unitTypes, maxPoints);
        int totalCost = army.getUnits().stream()
                .mapToInt(Unit::getCost)
                .sum();
        assertTrue(totalCost <= maxPoints,
                "Total cost " + totalCost + " exceeds maxPoints " + maxPoints);
    }

    @Test
    void generate_noTypeExceedsElevenUnits() {
        Army army = generatePreset.generate(unitTypes, 1500);
        Map<String, Long> countByType = new HashMap<>();
        for (Unit unit : army.getUnits()) {
            countByType.merge(unit.getUnitType(), 1L, Long::sum);
        }
        for (Map.Entry<String, Long> entry : countByType.entrySet()) {
            assertTrue(entry.getValue() <= 11,
                    "Type " + entry.getKey() + " has " + entry.getValue() + " units (max 11)");
        }
    }

    @Test
    void generate_allUnitsAreAlive() {
        Army army = generatePreset.generate(unitTypes, 1500);
        for (Unit unit : army.getUnits()) {
            assertTrue(unit.isAlive(), "Unit " + unit.getName() + " must be alive");
        }
    }

    @Test
    void generate_unitsHaveUniqueNames() {
        Army army = generatePreset.generate(unitTypes, 1500);
        long uniqueNames = army.getUnits().stream()
                .map(Unit::getName)
                .distinct()
                .count();
        assertEquals(army.getUnits().size(), uniqueNames, "All unit names must be unique");
    }

    @Test
    void generate_unitsPlacedInComputerColumns() {
        Army army = generatePreset.generate(unitTypes, 1500);
        for (Unit unit : army.getUnits()) {
            int x = unit.getxCoordinate();
            assertTrue(x >= 0 && x <= 2,
                    "Unit x=" + x + " must be in computer columns 0..2");
        }
    }

    @Test
    void generate_emptyUnitListReturnsEmptyArmy() {
        Army army = generatePreset.generate(Collections.emptyList(), 1500);
        assertNotNull(army);
        assertTrue(army.getUnits().isEmpty());
    }

    @Test
    void generate_zeroPointsReturnsEmptyArmy() {
        Army army = generatePreset.generate(unitTypes, 0);
        assertNotNull(army);
        assertTrue(army.getUnits().isEmpty());
    }

    @Test
    void generate_prefersHigherAttackCostRatio() {
        // Лучник (attack/cost=0.20) и всадник (attack/cost=0.143). Лучников должно быть больше.
        Army army = generatePreset.generate(unitTypes, 500);
        long archerCount = army.getUnits().stream()
                .filter(u -> "archer".equals(u.getUnitType()))
                .count();
        long knightCount = army.getUnits().stream()
                .filter(u -> "knight".equals(u.getUnitType()))
                .count();
        assertTrue(archerCount >= knightCount,
                "Archers (better ratio) should be preferred over knights");
    }

    private Unit createUnit(String name, String type, int health, int attack, int cost, String attackType) {
        return new Unit(name, type, health, attack, cost, attackType,
                new HashMap<>(), new HashMap<>(), 0, 0);
    }
}
