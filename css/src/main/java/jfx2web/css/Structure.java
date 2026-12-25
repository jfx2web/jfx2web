package jfx2web.css;

import java.util.ArrayList;
import java.util.Set;

/** What puts the web's elements where JavaFX's skin has its regions, without the theme's paint: only_web, but not on_web, which is look. A class of its own, so that only a page with another theme carries it. */
final class Structure {
    private static final Set<String> LOOK = Set.of("box-shadow", "filter", "clip-path", "background", "background-color", "background-image", "mask-size", "mask-position");

    private Structure() {}

    static Rule of(Rule rule) {
        var kept = new ArrayList<Decl>();
        for (var d : rule.decls()) if (d instanceof Plain p && p.fx() == null && !LOOK.contains(p.web())) kept.add(d);
        return new Rule(rule.selector(), rule.webForm(), kept.toArray(Decl[]::new));
    }
}
