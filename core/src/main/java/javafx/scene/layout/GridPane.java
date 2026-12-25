package javafx.scene.layout;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Cells;
import jfx2web.Dom;
import jfx2web.GridLines;

import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/**
 * Children in cells, by column and row: a CSS grid. A column or row with an ALWAYS or SOMETIMES grow child takes the
 * spare room; column and row constraints size their track.
 */
public class GridPane extends Pane {
    final DoubleProperty hgap = new SimpleDoubleProperty(this, "hgap", 0);
    final DoubleProperty vgap = new SimpleDoubleProperty(this, "vgap", 0);
    final ObjectProperty<Pos> alignment = new SimpleObjectProperty<>(this, "alignment", Pos.TOP_LEFT);

    private ObservableList<ColumnConstraints> columns;
    private ObservableList<RowConstraints> rows;
    private BooleanProperty gridLinesVisible;

    public GridPane() { getStyleClass().add("grid-pane"); }

    public final ObservableList<ColumnConstraints> getColumnConstraints() {
        if (columns == null) {
            columns = FXCollections.observableArrayList();
            columns.addListener((ListChangeListener<ColumnConstraints>) c -> {
                for (var each : columns) each.changed = this::web_relayoutAll;
                web_relayoutAll();
            });
        }
        return columns;
    }

    public final ObservableList<RowConstraints> getRowConstraints() {
        if (rows == null) {
            rows = FXCollections.observableArrayList();
            rows.addListener((ListChangeListener<RowConstraints>) c -> {
                for (var each : rows) each.changed = this::web_relayoutAll;
                web_relayoutAll();
            });
        }
        return rows;
    }

    /** Lines between the cells, to see the grid while building it. */
    public final BooleanProperty gridLinesVisibleProperty() {
        if (gridLinesVisible == null) {
            gridLinesVisible = new SimpleBooleanProperty(this, "gridLinesVisible");
            gridLinesVisible.addListener((o, was, now) -> web_relayoutAll());
        }
        return gridLinesVisible;
    }
    public final boolean isGridLinesVisible() { return gridLinesVisible != null && gridLinesVisible.get(); }
    public final void setGridLinesVisible(boolean value) { gridLinesVisibleProperty().set(value); }

    public void addRow(int row, Node... children) {
        var at = 0;
        for (var c : getChildren()) if (c.web_at.row == row) at = Math.max(at, c.web_at.column + c.web_at.columnSpan);
        for (var child : children) add(child, at++, row);
    }

    public void addColumn(int column, Node... children) {
        var at = 0;
        for (var c : getChildren()) if (c.web_at.column == column) at = Math.max(at, c.web_at.row + c.web_at.rowSpan);
        for (var child : children) add(child, column, at++);
    }

    public static void setConstraints(Node child, int column, int row, int columnSpan, int rowSpan, HPos halignment, VPos valignment) {
        setConstraints(child, column, row, columnSpan, rowSpan, halignment, valignment, null, null, null);
    }

    public static void setConstraints(Node child, int column, int row, int columnSpan, int rowSpan, HPos halignment, VPos valignment,
        Priority hgrow, Priority vgrow) {
        setConstraints(child, column, row, columnSpan, rowSpan, halignment, valignment, hgrow, vgrow, null);
    }

    public static void setConstraints(Node child, int column, int row, int columnSpan, int rowSpan, HPos halignment, VPos valignment,
        Priority hgrow, Priority vgrow, Insets margin) {
        child.web_at.halignment = halignment;
        child.web_at.valignment = valignment;
        child.web_at.hgrow = hgrow;
        child.web_at.vgrow = vgrow;
        child.web_at.margin = margin;
        setConstraints(child, column, row, columnSpan, rowSpan);
    }

    public void add(Node child, int column, int row) { add(child, column, row, 1, 1); }

    public void add(Node child, int column, int row, int columnSpan, int rowSpan) {
        setConstraints(child, column, row, columnSpan, rowSpan);
        getChildren().add(child);
    }

    public static void setConstraints(Node child, int column, int row) { setConstraints(child, column, row, 1, 1); }

    public static void setConstraints(Node child, int column, int row, int columnSpan, int rowSpan) {
        child.web_at.column = column;
        child.web_at.row = row;
        child.web_at.columnSpan = columnSpan;
        child.web_at.rowSpan = rowSpan;
        child.web_constrained();
    }

    public static void setColumnIndex(Node child, int value) { child.web_at.column = value; child.web_constrained(); }
    public static void setRowIndex(Node child, int value) { child.web_at.row = value; child.web_constrained(); }
    public static void setColumnSpan(Node child, int value) { child.web_at.columnSpan = value; child.web_constrained(); }
    public static void setRowSpan(Node child, int value) { child.web_at.rowSpan = value; child.web_constrained(); }
    public static void setHgrow(Node child, Priority value) { child.web_at.hgrow = value; child.web_constrained(); }
    public static void setVgrow(Node child, Priority value) { child.web_at.vgrow = value; child.web_constrained(); }
    public static void setHalignment(Node child, HPos value) { child.web_at.halignment = value; child.web_constrained(); }
    public static void setValignment(Node child, VPos value) { child.web_at.valignment = value; child.web_constrained(); }
    public static void setMargin(Node child, Insets value) { child.web_at.margin = value; child.web_constrained(); }

    @Override protected String web_naturalDisplay() { return "grid"; }

    @Override
    protected void web_place(Node child) {
        var at = child.web_at;
        web_set(child, "grid-column", (at.column + 1) + " / span " + at.columnSpan);
        web_set(child, "grid-row", (at.row + 1) + " / span " + at.rowSpan);
        var column = columns != null && at.column < columns.size() ? columns.get(at.column) : null;
        var row = rows != null && at.row < rows.size() ? rows.get(at.row) : null;
        var h = at.halignment != null ? at.halignment : column == null ? null : column.getHalignment();
        var v = at.valignment != null ? at.valignment : row == null ? null : row.getValignment();
        Cells.align(this, child, h == null ? "flex-start" : h.web_css, v == null ? "center" : v.web_css);
        if (column != null && !column.isFillWidth()) web_set(child, "justify-self", h == null ? "flex-start" : h.web_css);
        if (row != null && !row.isFillHeight()) web_set(child, "align-self", v == null ? "center" : v.web_css);
    }

    @Override
    protected void web_arranged(JSObject box) {
        Dom.style(box, "grid-template-columns", tracks(true));
        Dom.style(box, "grid-template-rows", tracks(false));
        if (gridLinesVisible != null) GridLines.draw(box, gridLinesVisible.get() ? count(true) : 0, count(false));
    }

    private int count(boolean across) {
        var count = across ? columns == null ? 0 : columns.size() : rows == null ? 0 : rows.size();
        for (var c : web_children) count = Math.max(count, across ? c.web_at.column + c.web_at.columnSpan : c.web_at.row + c.web_at.rowSpan);
        return count;
    }

    /** Whether a child ends in this track: JavaFX gives the room of a spanning child to the last track it spans. */
    private boolean ends(boolean across, int track) {
        for (var c : web_children) if (across ? c.web_at.column + c.web_at.columnSpan - 1 == track : c.web_at.row + c.web_at.rowSpan - 1 == track) return true;
        return false;
    }

    private double percents(boolean across) {
        var sum = 0.0;
        if (across && columns != null) for (var c : columns) sum += Math.max(0, c.getPercentWidth());
        if (!across && rows != null) for (var r : rows) sum += Math.max(0, r.getPercentHeight());
        return sum;
    }

    private String tracks(boolean columns) {
        var count = count(columns);
        var tracks = new StringBuilder();
        var whole = percents(columns) == 100;
        for (var i = 0; i < count; i++) {
            var grows = false;
            for (var c : web_children) {
                var priority = columns ? c.web_at.hgrow : c.web_at.vgrow;
                if ((columns ? c.web_at.column : c.web_at.row) == i && priority != null && priority != Priority.NEVER) grows = true;
            }
            var constrained = columns ? this.columns != null && i < this.columns.size() : rows != null && i < rows.size();
            tracks.append(constrained ? columns ? this.columns.get(i).web_track(whole) : rows.get(i).web_track(whole)
                : grows ? "minmax(auto,1fr)" : ends(columns, i) ? "auto" : "0px").append(' ');
        }
        return count == 0 ? null : tracks.toString().trim();
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(Bind.style("column-gap", Bind.px(hgap)), Bind.style("row-gap", Bind.px(vgap)),
            Bind.style("justify-content", alignment.map(p -> p.web_horizontal)), Bind.style("align-content", alignment.map(p -> p.web_vertical)),
            web_childrenFragment());
    }

    public final DoubleProperty hgapProperty() { return hgap; }
    public final double getHgap() { return hgap.get(); }
    public final void setHgap(double value) { hgap.set(value); }
    public final DoubleProperty vgapProperty() { return vgap; }
    public final double getVgap() { return vgap.get(); }
    public final void setVgap(double value) { vgap.set(value); }
    public final ObjectProperty<Pos> alignmentProperty() { return alignment; }
    public final Pos getAlignment() { return alignment.get(); }
    public final void setAlignment(Pos value) { alignment.set(value); }
}
