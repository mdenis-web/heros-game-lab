package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Находит кратчайший путь между атакующим и атакуемым юнитом на игровом поле.
 *
 * Алгоритм: A* с эвристикой Манхэттенского расстояния и 4-направленным
 * движением по сетке {@value FIELD_WIDTH} × {@value FIELD_HEIGHT}.
 * Препятствиями служат позиции живых юнитов из {@code existingUnitList}
 * (кроме самого атакующего и цели).
 *
 * Возвращаемый путь включает начальную и конечную позиции.
 * Если путь недостижим — возвращается пустой список.
 *
 * Алгоритмическая сложность: O(W·H·log(W·H))</b>, где W = {@value FIELD_WIDTH},
 * H = {@value FIELD_HEIGHT}:
 *
 * - Каждая клетка попадает в очередь и обрабатывается не более одного раза
 *       (гарантирует множество {@code closed}) → не более W·H итераций.
 * - Каждая операция с {@link java.util.PriorityQueue} — O(log(W·H)).
 * - Итого: O(W·H·log(W·H)) в худшем случае.
 *
 * Практическое превосходство над BFS/Dijkstra:
 * Манхэттенская эвристика h(x,y) = |x−xₑ| + |y−yₑ| допустима (никогда не
 * переоценивает реальное расстояние для 4-направленного движения), что гарантирует
 * оптимальность пути. Благодаря эвристике A* в типичных игровых сценариях
 * раскрывает существенно меньше узлов, чем BFS или Dijkstra без эвристики:
 * при прямом пути к цели A* исследует порядка O(d) узлов (d — длина пути)
 * против O(W·H) у BFS. Это особенно заметно на открытых участках поля.
 */
public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int FIELD_WIDTH = 27;
    private static final int FIELD_HEIGHT = 21;

    // 4 направления: вверх, вниз, влево, вправо
    private static final int[] DX = {-1, 1, 0, 0};
    private static final int[] DY = {0, 0, -1, 1};

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int endX = targetUnit.getxCoordinate();
        int endY = targetUnit.getyCoordinate();

        if (startX == endX && startY == endY) {
            return Collections.singletonList(new Edge(startX, startY));
        }

        Set<Integer> obstacles = buildObstacles(existingUnitList, attackUnit, targetUnit);

        int[][] gScore = new int[FIELD_WIDTH][FIELD_HEIGHT];
        for (int[] row : gScore) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        gScore[startX][startY] = 0;

        // parentX[x][y] = x-координата предка; -1 означает старт (нет предка)
        int[][] parentX = new int[FIELD_WIDTH][FIELD_HEIGHT];
        int[][] parentY = new int[FIELD_WIDTH][FIELD_HEIGHT];
        for (int x = 0; x < FIELD_WIDTH; x++) {
            Arrays.fill(parentX[x], -1);
            Arrays.fill(parentY[x], -1);
        }

        boolean[][] closed = new boolean[FIELD_WIDTH][FIELD_HEIGHT];

        // Элементы очереди: [fScore, x, y]
        PriorityQueue<int[]> openSet = new PriorityQueue<>(
                Comparator.comparingInt(node -> node[0])
        );
        openSet.offer(new int[]{heuristic(startX, startY, endX, endY), startX, startY});

        while (!openSet.isEmpty()) {
            int[] current = openSet.poll();
            int cx = current[1];
            int cy = current[2];

            if (closed[cx][cy]) {
                continue;
            }
            closed[cx][cy] = true;

            if (cx == endX && cy == endY) {
                return reconstructPath(parentX, parentY, endX, endY);
            }

            for (int d = 0; d < 4; d++) {
                int nx = cx + DX[d];
                int ny = cy + DY[d];

                if (!inBounds(nx, ny) || closed[nx][ny] || obstacles.contains(encode(nx, ny))) {
                    continue;
                }

                int newG = gScore[cx][cy] + 1;
                if (newG < gScore[nx][ny]) {
                    gScore[nx][ny] = newG;
                    parentX[nx][ny] = cx;
                    parentY[nx][ny] = cy;
                    int f = newG + heuristic(nx, ny, endX, endY);
                    openSet.offer(new int[]{f, nx, ny});
                }
            }
        }

        return Collections.emptyList();
    }

    private Set<Integer> buildObstacles(List<Unit> unitList, Unit attacker, Unit target) {
        Set<Integer> obstacles = new HashSet<>();
        for (Unit unit : unitList) {
            if (unit == attacker || unit == target) {
                continue;
            }
            if (unit.isAlive()) {
                obstacles.add(encode(unit.getxCoordinate(), unit.getyCoordinate()));
            }
        }
        return obstacles;
    }

    private List<Edge> reconstructPath(int[][] parentX, int[][] parentY, int endX, int endY) {
        List<Edge> path = new ArrayList<>();
        int x = endX;
        int y = endY;
        while (x != -1 && y != -1) {
            path.add(0, new Edge(x, y));
            int px = parentX[x][y];
            int py = parentY[x][y];
            x = px;
            y = py;
        }
        return path;
    }

    /** Манхэттенская эвристика (допустима для 4-направленного движения). */
    private int heuristic(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && x < FIELD_WIDTH && y >= 0 && y < FIELD_HEIGHT;
    }

    /** Уникальное кодирование координат (x ∈ [0,26], y ∈ [0,20]). */
    private int encode(int x, int y) {
        return x * FIELD_HEIGHT + y;
    }
}
