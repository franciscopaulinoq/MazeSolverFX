package io.github.franciscopaulinoq;

import java.util.List;

public interface PathfinderStrategy {
    List<GridNode> findPath(GridNode[][] grid, GridNode start, GridNode goal);
    String getName();
}
