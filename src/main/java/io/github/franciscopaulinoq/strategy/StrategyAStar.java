package io.github.franciscopaulinoq.strategy;

import io.github.franciscopaulinoq.model.GridNode;
import io.github.franciscopaulinoq.model.NodeType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

public class StrategyAStar implements PathfinderStrategy {
    @Override
    public String getName() {
        return "A* (A-Star)";
    }

    @Override
    public List<GridNode> findPath(GridNode[][] grid, GridNode start, GridNode goal) {
        for (GridNode[] row : grid) {
            for (GridNode node : row) {
                node.setGCost(Double.MAX_VALUE);
                node.setParent(null);
            }
        }

        PriorityQueue<GridNode> openSet = new PriorityQueue<>(Comparator.comparingDouble(n -> (n.getGCost() + n.getHCost())));
        Set<GridNode> closedSet = new HashSet<>();

        start.setGCost(0);
        start.setHCost(calculateHeuristic(start, goal));
        openSet.add(start);

        while (!openSet.isEmpty()) {
            GridNode current = openSet.poll();

            if (current.equals(goal)) {
                return reconstructPath(current);
            }

            closedSet.add(current);

            for (GridNode neighbor : getNeighbors(grid, current)) {
                if (closedSet.contains(neighbor) || neighbor.getType().equals(NodeType.WALL)) {
                    continue;
                }

                double tentativeGCost = current.getGCost() + 1;

                if (tentativeGCost < neighbor.getGCost()) {
                    neighbor.setParent(current);
                    neighbor.setGCost(tentativeGCost);
                    neighbor.setHCost(calculateHeuristic(neighbor, goal));

                    if (!openSet.contains(neighbor)) {
                        openSet.add(neighbor);
                    } else {
                        openSet.remove(neighbor);
                        openSet.add(neighbor);
                    }
                }
            }
        }
        return new ArrayList<>();
    }

    private static double calculateHeuristic(GridNode a, GridNode b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }

    private static List<GridNode> reconstructPath(GridNode current) {
        List<GridNode> path = new ArrayList<>();
        while (current != null) {
            path.add(current);
            current = current.getParent();
        }
        Collections.reverse(path);
        return path;
    }

    private static List<GridNode> getNeighbors(GridNode[][] grid, GridNode node) {
        List<GridNode> neighbors = new ArrayList<>();
        if (grid == null || grid.length == 0) return neighbors;

        int rows = grid.length;
        int cols = grid[0].length;

        // Up, Down, Right, Left
        int[] dx = {0, 0, 1, -1};
        int[] dy = {1, -1, 0, 0};

        for (int i = 0; i < 4; i++) {
            int newX = node.getX() + dx[i];
            int newY = node.getY() + dy[i];

            if (newX >= 0 && newX < cols && newY >= 0 && newY < rows) {
                neighbors.add(grid[newY][newX]);
            }
        }
        return neighbors;
    }
}
