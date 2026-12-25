package jfx2web;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.layout.Priority;

/** What a child asks of the pane it is in: JavaFX's static setters (GridPane.setColumnIndex and the like) write here. */
public final class Constraints {
    public Insets margin;
    public Pos alignment;
    public int column, row, columnSpan = 1, rowSpan = 1;
    public Priority hgrow, vgrow;
    public HPos halignment;
    public VPos valignment;
    public Double top, right, bottom, left;
}
