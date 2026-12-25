package jfx2web;

import javafx.scene.Node;
import javafx.scene.transform.Transform;

import java.util.ArrayList;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

/** A node's list of transforms, and what keeps its element's CSS in step with them. */
final class Transforms {
    final ObservableList<Transform> list = FXCollections.observableList(new ArrayList<Transform>());
    private final Node node;
    private final Runnable changed = this::apply;

    Transforms(Node node) {
        this.node = node;
        list.addListener((ListChangeListener<Transform>) c -> {
            while (c.next()) {
                for (var gone : c.getRemoved()) gone.web_unfollow(changed);
                for (var added : c.getAddedSubList()) added.web_follow(changed);
            }
            apply();
        });
        node.web_whenShown(el -> apply());
    }

    /** Also after a shape was drawn again: its coordinates may begin elsewhere. */
    final void apply() {
        if (node.web_element == null) return;
        var css = "";
        for (var transform : list) css += transform.web_css() + " ";
        Looks.transforms(node.web_element, css, node.web_originX(), node.web_originY());
    }
}
