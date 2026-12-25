# Write a component of your own

A component is a Java class with JavaFX properties outside and HTML inside. It lives in your own package and project, and needs nothing internal of jfx2web: jfx2web's own controls are written with the same few parts. The whole example of this page is in [`own-component`](https://github.com/jfx2web/demos/tree/main/own-component): a star rating.

**First ask whether you need one.** Controls put together in a `VBox` or `HBox` are a component already: extend the pane and fill it in the constructor, as in JavaFX. Read on when you need HTML of your own.

**Names:** what is JavaFX's has JavaFX's name. What only jfx2web has in JavaFX's classes begins with `web_`, so that a method of yours, such as `draw()` or `render()`, never meets one of ours.

## The pattern

```java
public class Rating extends Control {
    final IntegerProperty rating = new SimpleIntegerProperty(this, "rating");

    public Rating() {
        getStyleClass().add("rating");
        Theme.needs("rating", RatingCss::rules);
    }

    @Override
    protected MutableElement_I<?> web_render() {
        var stars = frags();
        for (var i = 1; i <= 5; i++) {
            var star = i;
            stars.____(span(class_("star"), Bind.pseudoClass("full", rating.greaterThanOrEqualTo(star)), onclick(() -> setRating(star))));
        }
        return div(attr("role", "slider"), Bind.attr("aria-valuenow", rating), stars);
    }

    public final IntegerProperty ratingProperty() { return rating; }
    public final int getRating() { return rating.get(); }
    public final void setRating(int value) { rating.set(value); }
}
```

- **`web_render()` runs once**, when the node is first shown. It writes the HTML with [luvml](https://github.com/luvml/luvml). It is never called again: whatever changes later is a binding. A handler changes a property and never the page.
- **Extend `Control`** for something the user works with, `Region` for something that only has a size, `Graphic` for something drawn (below), `Labeled` for a text with a graphic: its `web_content()` is both.
- id, style classes, sizes, padding, `disable`, `visible`, `managed`, effects, events, tooltip and context menu come with the base class. Do not bind them again.

## The page follows a property: `Bind`

- `Bind.text(value)`: the element's text
- `Bind.attr("aria-valuenow", value)`: an attribute; null takes it off
- `Bind.style("width", value)`: one CSS property
- `Bind.flag("checked", value)`: a true-or-false property of the element itself
- `Bind.value(value)`, `Bind.disabled(value)`, `Bind.visible(value)`
- `Bind.pseudoClass("full", value)`: a state for the styles, `.star:full`
- `Bind.to("name", value, (el, v) -> ...)`: anything else

## Nodes inside your component: `Slot`

A graphic, a caption, a content: nodes the user of your component hands over go into a `Slot`, a div that holds nodes.

```java
private final Slot after = new Slot("caption");

// in the constructor
caption.addListener((o, was, now) -> after.show(now));
web_hold(after);

@Override protected List<? extends Node> web_inside() { return List.of(after); }

// in web_render()
div(stars, after.fragment())
```

`web_hold` and `web_inside` make the slot's nodes part of the scene: `getParent`, `getScene`, `lookup` and events then work for them. If your component is nothing but nodes, use `getChildren()` and `web_childrenFragment()` instead, without `web_hold` and `web_inside`. Give `web_childrenFragment()` an element of its own, with nothing beside it.

`Slot.filled("content")` gives its one node all the room. `slot.placing((s, child) -> s.lay(child, "align-self", "center"))` places each child with CSS.

## The look

Two ways, and both leave the last word to the page's own CSS.

- **`Theme.needs("rating", RatingCss::rules)`**: the look that belongs to the theme. Written with jfx2web-css it uses JavaFX's names for the colours, so it follows `Theme.modena("#3a3f44")` like every other control. A page without a theme does not carry it.
- **`Theme.always("rating-pop", css)`**: what the component cannot do without, such as an animation or the position of its parts. As CSS text; [luvs](https://github.com/luvml/luvs) writes it for you.

```java
rule(".rating > .star:full", background_color(ACCENT)),
rule(".rating:disabled", opacity(0.4))
```

In a jfx2web-css rule, `:hover`, `:focused` and `:armed` are the browser's; every other pseudo-class is one of yours, bound with `Bind.pseudoClass`. In plain CSS it is `[data-fx~="full"]`. Make the names of your style classes and theme parts your own: they are shared by the whole page.

**Size and stretching:** `web_naturalDisplay()` is the CSS display of your element. `web_fillsWidth()` and `web_fillsHeight()` say whether a `VBox` or `HBox` stretches it, as JavaFX does with a list but not with a button.

## The live element

Most components never need it. When yours does, for a JavaScript library or a measurement:

- `web_whenShown(el -> ...)`: now, or as soon as the node is on the page
- `web_element()`: the element, null before that
- `Bind.element("box", el -> box = el)` among the attributes of an inner element hands over that one
- `web_whenResized(() -> ...)`: after each change of size
- `Dom` changes an element, `Gfx` makes elements and measures. `Dom.first(el, "name")` is true once per element.

These take TeaVM's `JSObject`, so your project needs `teavm-jso` (scope `provided`).

## Something drawn: `Graphic`

```java
public class Bar extends Graphic {
    final DoubleProperty length = web_number("length", 100);

    @Override protected double[] web_box() { return new double[] { 0, 0, length.get(), 8 }; }

    @Override
    protected void web_draw() {
        Dom.clear(web_host);
        web_spanX = length.get();
        web_spanY = 8;
        var svg = Gfx.svg(web_host, "svg");
        // Gfx.set(svg, "width", web_spanX), and so on: Bar.java
    }
}
```

`web_number`, `web_value`, `web_flag` and `web_list` make properties that redraw it. `web_box` is x, y, width and height, shown or not. `web_draw` fills `web_host` and records the drawn bounds in `web_originX`, `web_originY`, `web_spanX` and `web_spanY`.

An effect of your own extends `Effect`: `web_follow(...)` in the constructor names its properties, and `web_own()` returns `web_filter("blur(2px)")`.

## Check it

- With the mouse **and** with the keyboard: a component the user works with has `tabindex`, a `role` and arrow keys or Enter.
- Disabled: it neither answers nor takes the focus. The base class only draws and marks it.
- With a dark base, `Theme.modena("#3a3f44")`, and without a theme.
- In the built page, not only in Java. `own-component/rating.mjs` clicks and types in the example.
- Bindings that must live as long as the node: keep them in a field. JavaFX's bindings listen weakly, and the browser collects what nothing holds.
