package javafx.scene.input;

public final class KeyCodeCombination extends KeyCombination {
    private final KeyCode code;

    public KeyCodeCombination(KeyCode code, Modifier... modifiers) {
        super(modifiers);
        this.code = code;
    }

    public KeyCode getCode() { return code; }

    @Override public boolean match(KeyEvent event) { return event.getCode() == code && super.match(event); }
    @Override String web_keyName() { return code.getName(); }
}
