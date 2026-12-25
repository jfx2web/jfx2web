package javafx.scene.input;

public enum TransferMode {
    COPY, MOVE, LINK;

    public static final TransferMode[] ANY = {COPY, MOVE, LINK};
    public static final TransferMode[] COPY_OR_MOVE = {COPY, MOVE};

    String web_css() { return name().toLowerCase(); }

    static TransferMode web_of(String effect) {
        for (var mode : values()) if (mode.web_css().equals(effect)) return mode;
        return null;
    }
}
