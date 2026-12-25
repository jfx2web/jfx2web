package jfx2web;

import java.util.function.Supplier;
import jfx2web.css.Rule;

/** What draws the theme. An interface on purpose: TeaVM leaves the whole theme out of a page in which nothing creates one, which it does not for a final class. */
interface Skin {
    void add(Supplier<Rule[]> rules);

    /** Another one takes over. */
    default void end() { }
}
