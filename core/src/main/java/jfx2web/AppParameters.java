package jfx2web;

import java.util.*;
import javafx.application.Application;

/** The arguments of launch: as they are, those written --name=value, and the others. */
public final class AppParameters extends Application.Parameters {
    private final List<String> raw, unnamed = new ArrayList<>();
    private final Map<String, String> named = new LinkedHashMap<>();

    public AppParameters(String... args) {
        raw = List.of(args);
        for (var arg : args) {
            var is = arg.indexOf('=');
            if (arg.startsWith("--") && is > 2) named.put(arg.substring(2, is), arg.substring(is + 1)); else unnamed.add(arg);
        }
    }

    @Override public List<String> getRaw() { return raw; }
    @Override public List<String> getUnnamed() { return Collections.unmodifiableList(unnamed); }
    @Override public Map<String, String> getNamed() { return Collections.unmodifiableMap(named); }
}
