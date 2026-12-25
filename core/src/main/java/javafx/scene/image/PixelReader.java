package javafx.scene.image;

import javafx.scene.paint.Color;

/** Reads an image's pixels. */
public interface PixelReader {
    /** 0xAARRGGBB, not premultiplied. */
    int getArgb(int x, int y);

    Color getColor(int x, int y);
}
