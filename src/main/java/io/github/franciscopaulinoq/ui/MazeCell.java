package io.github.franciscopaulinoq.ui;

import io.github.franciscopaulinoq.model.GridNode;
import io.github.franciscopaulinoq.model.NodeType;
import javafx.scene.control.Label;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;

public class MazeCell extends StackPane {
    private final GridNode node;
    private final MazeApp controller;
    private final Rectangle bg;
    private final Label icon;

    public MazeCell(GridNode node, MazeApp controller) {
        this.node = node;
        this.controller = controller;

        bg = new Rectangle(50, 50);
        bg.setArcWidth(10);
        bg.setArcHeight(10);

        icon = new Label();
        icon.setFont(Font.font(24));

        getChildren().addAll(bg, icon);
        updateVisuals();
        setupEvents();
    }

    private void setupEvents() {
        this.setOnMouseClicked(e -> controller.handleCellClick(node, e.getButton()));

        this.setOnDragDetected(e -> {
            if (node.getType().equals(NodeType.START) || node.getType().equals(NodeType.GOAL)) {
                Dragboard db = startDragAndDrop(TransferMode.MOVE);
                ClipboardContent content = new ClipboardContent();
                content.putString(node.getType().name());
                db.setContent(content);
                e.consume();
            }
        });

        this.setOnDragOver(e -> {
            if (e.getDragboard().hasString() && node.getType().equals(NodeType.EMPTY)) {
                e.acceptTransferModes(TransferMode.MOVE);
            }
            e.consume();
        });

        this.setOnDragDropped(e -> {
            Dragboard db = e.getDragboard();
            boolean success = false;
            if (db.hasString()) {
                NodeType type = NodeType.valueOf(db.getString());
                controller.moveSpecialNode(type, node.getX(), node.getY());
                success = true;
            }
            e.setDropCompleted(success);
            e.consume();
        });
    }

    public void updateVisuals() {
        switch (node.getType()) {
            case WALL -> {
                bg.setFill(Color.web("#D08770"));
                icon.setText("");
            }
            case START -> {
                bg.setFill(Color.web("#A3BE8C"));
                icon.setText("🐭");
            }
            case GOAL -> {
                bg.setFill(Color.web("#81A1C1"));
                icon.setText("🧀");
            }
            case EMPTY -> {
                bg.setFill(Color.web("#4C566A"));
                icon.setText("");
            }
        }
    }

    public void setAsPath() {
        if (node.getType().equals(NodeType.EMPTY)) {
            bg.setFill(Color.web("#EBCB8B"));
            icon.setText("👣");
            icon.setTextFill(Color.BLACK);
        }
    }

    public void resetPathVisual() {
        if (node.getType().equals(NodeType.EMPTY)) {
            updateVisuals();
        }
    }
}
