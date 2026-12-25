package jfx2web.css;

import static org.junit.jupiter.api.Assertions.*;

import javafx.scene.shape.SVGPath;
import org.junit.jupiter.api.Test;

/** Our reading of a path against JavaFX's own. */
class PathBoundsTest {
    static void same(String path) {
        var shape = new SVGPath();
        shape.setContent(path);
        var want = shape.getBoundsInLocal();
        var got = PathBounds.of(path);
        assertArrayEquals(new double[] {want.getMinX(), want.getMinY(), want.getMaxX(), want.getMaxY()}, got, 0.05, path);
    }

    @Test void readsWhatThemesWrite() {
        for (var path : new String[] {
            "M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z", "M 17,13 H 7 v -2 h 10 z", "M7 10l5 5 5-5z", "M15.41 7.41L14 6l-6 6 6 6 1.41-1.41L10.83 12z",
            "M12 8c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zm0 2c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z",
            "M41.98 14.74 a3.5,3.5 0 1,1 0,1 Z", "M0 0a5 5 0 01 5 5z", "M0 0 Q 10 20 20 0 T 40 0", "M1e1 0 L.5.5-3 4z" }) same(path);
    }

    /** Not against JavaFX, whose box reaches 0.16 beyond the end of this arc: the ellipse worked out from its two points. */
    @Test void turnedEllipse() { assertArrayEquals(new double[] {0, -0.2221, 40, 25}, PathBounds.of("M0 0 A 30 20 30 0 1 40 25"), 0.02); }
}
