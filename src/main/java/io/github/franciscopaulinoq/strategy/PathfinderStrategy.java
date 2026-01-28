package io.github.franciscopaulinoq.strategy;

import io.github.franciscopaulinoq.model.GridNode;

import java.util.List;

public interface PathfinderStrategy {
    List<GridNode> findPath(GridNode[][] grid, GridNode start, GridNode goal);
    String getName();
}
