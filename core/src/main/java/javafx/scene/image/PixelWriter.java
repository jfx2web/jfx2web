package javafx.scene.image;

import javafx.scene.paint.Color;

/** Writes a WritableImage's pixels; they are shown after the current event. */
public interface PixelWriter {
    void setArgb(int x, int y, int argb);

    void setColor(int x, int y, Color color);

    void setPixels(int x, int y, int width, int height, PixelReader reader, int sourceX, int sourceY);
}
