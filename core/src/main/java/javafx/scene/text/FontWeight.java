package javafx.scene.text;

public enum FontWeight {
    THIN(100), EXTRA_LIGHT(200), LIGHT(300), NORMAL(400), MEDIUM(500), SEMI_BOLD(600), BOLD(700), EXTRA_BOLD(800), BLACK(900);

    public final int web_weight;

    FontWeight(int weight) { this.web_weight = weight; }

    public int getWeight() { return web_weight; }
}
