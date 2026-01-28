package io.github.franciscopaulinoq.ui;

import io.github.franciscopaulinoq.model.GridNode;
import io.github.franciscopaulinoq.model.NodeType;
import io.github.franciscopaulinoq.strategy.PathfinderStrategy;
import io.github.franciscopaulinoq.strategy.StrategyAStar;
import io.github.franciscopaulinoq.strategy.StrategyGreedy;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;

public class MazeApp extends Application {

    private static final int ROWS = 10;
    private static final int COLS = 15;
    private static final int CELL_SIZE = 50;

    private final MazeCell[][] gridUI = new MazeCell[ROWS][COLS];
    private final GridNode[][] gridLogic = new GridNode[ROWS][COLS];

    private GridPane gridPane;
    private Label statusLabel;
    private ComboBox<PathfinderStrategy> algorithmSelector;

    private boolean isPathfindingRunning = false;
    private GridNode startNode;
    private GridNode goalNode;

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #2E3440;");

        initializeLogic();
        gridPane = createGridPane();
        HBox bottomBar = createBottomBar();

        root.setCenter(gridPane);
        root.setBottom(bottomBar);

        Scene scene = new Scene(root, COLS * CELL_SIZE + 40, ROWS * CELL_SIZE + 100);
        primaryStage.setTitle("Maze Solver");
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    private void initializeLogic() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                gridLogic[row][col] = new GridNode(col, row);
            }
        }
        setSpecialNode(0, 0, NodeType.START);
        setSpecialNode(COLS - 1, ROWS - 1, NodeType.GOAL);
    }

    private GridPane createGridPane() {
        GridPane gp = new GridPane();
        gp.setAlignment(Pos.CENTER);
        gp.setHgap(2);
        gp.setVgap(2);
        gp.setPadding(new Insets(20));
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                MazeCell cell = new MazeCell(gridLogic[row][col], this);
                gridUI[row][col] = cell;
                gp.add(cell, col, row);
            }
        }
        return gp;
    }

    private HBox createBottomBar() {
        HBox hbox = new HBox(15);
        hbox.setAlignment(Pos.CENTER);
        hbox.setPadding(new Insets(15));
        hbox.setStyle("-fx-background-color: #3B4252;");

        algorithmSelector = new ComboBox<>();
        algorithmSelector.getItems().addAll(
                new StrategyAStar(),
                new StrategyGreedy()
        );
        algorithmSelector.getSelectionModel().selectFirst();

        algorithmSelector.setButtonCell(new SimpleListCell());
        algorithmSelector.setCellFactory(lv -> new SimpleListCell());
        algorithmSelector.setStyle("-fx-font-size: 14px;");

        Button btnStart = new Button("ENCONTRAR QUEIJO (A*)");
        btnStart.setStyle("-fx-background-color: #88C0D0; -fx-font-weight: bold; -fx-cursor: hand;");
        btnStart.setOnAction(e -> runPathfinding());

        Button btnReset = new Button("LIMPAR CAMINHO");
        btnReset.setStyle("-fx-background-color: #BF616A; -fx-text-fill: white; -fx-cursor: hand;");
        btnReset.setOnAction(e -> resetPathVisuals());

        statusLabel = new Label("Configure as paredes e inicie.");
        statusLabel.setTextFill(Color.WHITE);
        statusLabel.setFont(Font.font("Segoe UI", 14));

        hbox.getChildren().addAll(algorithmSelector, btnReset, statusLabel, btnStart);
        return hbox;
    }

    private static class SimpleListCell extends ListCell<PathfinderStrategy> {
        @Override
        protected void updateItem(PathfinderStrategy item, boolean empty) {
            super.updateItem(item, empty);
            if (item != null) {
                setText(item.getName());
            } else {
                setText(null);
            }
        }
    }

    public void handleCellClick(GridNode node, MouseButton button) {
        if (isPathfindingRunning) return;
        if (button == MouseButton.SECONDARY) {
            if (!node.getType().equals(NodeType.START) && !node.getType().equals(NodeType.GOAL)) {
                node.setType((node.getType().equals(NodeType.WALL)) ? NodeType.EMPTY : NodeType.WALL);
                refreshCell(node);
            }
        }
    }

    public void moveSpecialNode(NodeType type, int x, int y) {
        GridNode oldNode = (type == NodeType.START) ? startNode : goalNode;
        if (oldNode != null) {
            oldNode.setType(NodeType.EMPTY);
            refreshCell(oldNode);
        }
        setSpecialNode(x, y, type);
        refreshCell(gridLogic[y][x]);
    }

    private void setSpecialNode(int x, int y, NodeType type) {
        GridNode node = gridLogic[y][x];
        node.setType(type);
        if (type == NodeType.START) startNode = node;
        if (type == NodeType.GOAL) goalNode = node;
    }

    private void refreshCell(GridNode node) {
        gridUI[node.getY()][node.getX()].updateVisuals();
    }

    private void runPathfinding() {
        if (isPathfindingRunning) return;
        resetPathVisuals();

        PathfinderStrategy strategy = algorithmSelector.getValue();
        statusLabel.setText("Usando: " + strategy.getName());

        List<GridNode> path = strategy.findPath(gridLogic, startNode, goalNode);

        if (path.isEmpty()) {
            statusLabel.setText("Caminho bloqueado!");
            Alert alert = new Alert(Alert.AlertType.WARNING, "Não há caminho para o queijo!");
            alert.show();
        } else {
            statusLabel.setText("Caminho encontrado!");
            animatePath(path);
        }
    }

    private void animatePath(List<GridNode> path) {
        isPathfindingRunning = true;
        Timeline timeline = new Timeline();

        for (int i = 1; i < path.size() - 1; i++) {
            GridNode node = path.get(i);
            KeyFrame kf = new KeyFrame(Duration.millis(i * 100), e -> {
                gridUI[node.getY()][node.getX()].setAsPath();
            });
            timeline.getKeyFrames().add(kf);
        }

        timeline.setOnFinished(e -> {
            isPathfindingRunning = false;
            statusLabel.setText("O rato chegou ao queijo! Passos: " + path.size());
        });

        timeline.play();
    }

    private void resetPathVisuals() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                gridUI[row][col].resetPathVisual();
            }
        }
        statusLabel.setText("Pronto.");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
