package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;
import com.battle.heroes.util.GameSpeedUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class SimulateBattleImplTest {

    private SimulateBattleImpl simulateBattle;

    @BeforeEach
    void setUp() {
        simulateBattle = new SimulateBattleImpl();
    }

    @Test
    void simulate_singleVsSingle_weakerDies() throws InterruptedException {
        // Слабый юнит (атака=10) vs сильный (атака=100). Слабый должен погибнуть первым.
        Unit strong = unitWithAttack("strong", 100, 100);
        Unit weak   = unitWithAttack("weak",   100, 10);

        Army playerArmy   = armyOf(strong);
        Army computerArmy = armyOf(weak);

        // Настраиваем программы атаки
        strong.setProgram(attackFirstAlive(strong, computerArmy));
        weak.setProgram(attackFirstAlive(weak, playerArmy));

        simulateBattle.simulate(playerArmy, computerArmy);

        assertFalse(weak.isAlive(), "Weak unit should be dead");
        // Сильный юнит может быть живым или мёртвым — зависит от здоровья
    }

    @Test
    void simulate_emptyComputerArmy_completeImmediately() throws InterruptedException {
        Unit playerUnit = unitWithAttack("player", 100, 50);
        playerUnit.setProgram(noOpProgram(playerUnit));

        Army playerArmy   = armyOf(playerUnit);
        Army computerArmy = new Army(new ArrayList<>());

        // Не должно бросить исключение
        assertDoesNotThrow(() -> simulateBattle.simulate(playerArmy, computerArmy));
    }

    @Test
    void simulate_emptyPlayerArmy_completesImmediately() throws InterruptedException {
        Unit computerUnit = unitWithAttack("computer", 100, 50);
        computerUnit.setProgram(noOpProgram(computerUnit));

        Army playerArmy   = new Army(new ArrayList<>());
        Army computerArmy = armyOf(computerUnit);

        assertDoesNotThrow(() -> simulateBattle.simulate(playerArmy, computerArmy));
    }

    @Test
    void simulate_battleEnds_whenOneArmyIsEliminated() throws InterruptedException {
        // 1 юнит игрока (200 HP, атака=200) vs 1 юнит компьютера (100 HP, атака=50)
        Unit player   = unitWithAttack("player", 200, 200);
        Unit computer = unitWithAttack("computer", 100, 50);

        Army playerArmy   = armyOf(player);
        Army computerArmy = armyOf(computer);

        player.setProgram(attackFirstAlive(player, computerArmy));
        computer.setProgram(attackFirstAlive(computer, playerArmy));

        simulateBattle.simulate(playerArmy, computerArmy);

        // После боя хотя бы одна армия должна быть уничтожена
        boolean playerEliminated   = playerArmy.getUnits().stream().noneMatch(Unit::isAlive);
        boolean computerEliminated = computerArmy.getUnits().stream().noneMatch(Unit::isAlive);
        assertTrue(playerEliminated || computerEliminated,
                "At least one army must be eliminated after battle");
    }

    @Test
    void simulate_strongerUnitAttacksFirst() throws InterruptedException {
        // Компьютер: атака=100 (ходит первым), игрок: атака=10.
        // Игрок должен умереть до своего хода.
        Unit computerUnit = unitWithAttack("computer", 50, 100);
        Unit playerUnit   = unitWithAttack("player",   50, 10);

        Army playerArmy   = armyOf(playerUnit);
        Army computerArmy = armyOf(computerUnit);

        AtomicInteger attackOrder = new AtomicInteger(0);

        computerUnit.setProgram(new Program(computerUnit, computerArmy, playerArmy, noSpeed()) {
            @Override
            public Unit attack() {
                attackOrder.compareAndSet(0, 1); // Компьютер ходит первым → ставим 1
                playerUnit.setHealth(playerUnit.getHealth() - computerUnit.getBaseAttack());
                if (playerUnit.getHealth() <= 0) playerUnit.setAlive(false);
                return playerUnit;
            }
        });
        playerUnit.setProgram(new Program(playerUnit, playerArmy, computerArmy, noSpeed()) {
            @Override
            public Unit attack() {
                attackOrder.compareAndSet(0, 2); // Игрок ходит первым → ставим 2 (если компьютер ещё не ходил)
                return null; // Не может атаковать если уже мёртв
            }
        });

        simulateBattle.simulate(playerArmy, computerArmy);

        assertEquals(1, attackOrder.get(), "Computer (higher attack) should attack first");
    }

    // ─── Вспомогательные методы ───

    private Unit unitWithAttack(String name, int health, int attack) {
        Unit u = new Unit(name, "type", health, attack, 100, "ближняя",
                new HashMap<>(), new HashMap<>(), 0, 0);
        u.setAlive(true);
        return u;
    }

    private Army armyOf(Unit... units) {
        return new Army(new ArrayList<>(Arrays.asList(units)));
    }

    private Program attackFirstAlive(Unit self, Army enemy) {
        return new Program(self, null, enemy, noSpeed()) {
            @Override
            public Unit attack() {
                for (Unit target : enemy.getUnits()) {
                    if (target.isAlive()) {
                        target.setHealth(target.getHealth() - self.getBaseAttack());
                        if (target.getHealth() <= 0) target.setAlive(false);
                        return target;
                    }
                }
                return null;
            }
        };
    }

    private Program noOpProgram(Unit self) {
        return new Program(self, null, new Army(new ArrayList<>()), noSpeed()) {
            @Override
            public Unit attack() {
                return null;
            }
        };
    }

    private GameSpeedUtil noSpeed() {
        return new GameSpeedUtil(0);
    }
}
