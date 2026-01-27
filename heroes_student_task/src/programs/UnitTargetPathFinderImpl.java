package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int[] dx = {0, -1, 1, 0, 0, -1, -1, 1, 1};
    private static final int[] dy = {0, 0, 0, -1, 1, -1, 1, -1, 1};

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null || !targetUnit.isAlive()) {
            return new ArrayList<>();
        }

        // Используем правильные методы для получения координат
        int attackX = attackUnit.getxCoordinate();  // getxCoordinate(), а не getX()
        int attackY = attackUnit.getyCoordinate();  // getyCoordinate(), а не getY()
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        if (attackX == targetX && attackY == targetY) {
            List<Edge> path = new ArrayList<>();
            path.add(new Edge(attackX, attackY));
            return path;
        }

        Set<Point> occupiedCells = new HashSet<>();
        for (Unit unit : existingUnitList) {
            if (unit.isAlive() && unit != attackUnit) {
                occupiedCells.add(new Point(unit.getxCoordinate(), unit.getyCoordinate()));
            }
        }

        Point targetPoint = new Point(targetX, targetY);
        occupiedCells.remove(targetPoint);

        Queue<Node> queue = new LinkedList<>();
        Map<String, Node> visited = new HashMap<>();

        Point startPoint = new Point(attackX, attackY);
        Node startNode = new Node(startPoint, null);
        queue.add(startNode);
        visited.put(startPoint.toString(), startNode);

        while (!queue.isEmpty()) {
            Node current = queue.poll();

            if (current.point.equals(targetPoint)) {
                return reconstructPath(current);
            }

            for (int i = 0; i < dx.length; i++) {
                int newX = current.point.x + dx[i];
                int newY = current.point.y + dy[i];

                if (!isValidPosition(newX, newY)) {
                    continue;
                }

                Point newPoint = new Point(newX, newY);

                if (occupiedCells.contains(newPoint)) {
                    continue;
                }

                String key = newPoint.toString();
                if (!visited.containsKey(key)) {
                    Node next = new Node(newPoint, current);
                    queue.add(next);
                    visited.put(key, next);
                }
            }
        }
        System.out.println("DEBUG: Cannot find path from (" + attackX + "," + attackY +
                ") to (" + targetX + "," + targetY + ")");
        return new ArrayList<>();
    }

    private boolean isValidPosition(int x, int y) {
        return x >= 0 && x < 27 && y >= 0 && y < 21;
    }

    private List<Edge> reconstructPath(Node endNode) {
        List<Edge> path = new LinkedList<>();
        Node current = endNode;

        while (current != null) {
            path.add(0, new Edge(current.point.x, current.point.y));
            current = current.parent;
        }

        if (path.size() > 1) {
            path.removeFirst();
        }

        return path;
    }

    private static class Point {
        int x, y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Point point = (Point) o;
            return x == point.x && y == point.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }

        @Override
        public String toString() {
            return x + "," + y;
        }
    }

    private static class Node {
        Point point;
        Node parent;

        Node(Point point, Node parent) {
            this.point = point;
            this.parent = parent;
        }
    }
}