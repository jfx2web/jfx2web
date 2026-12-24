# jfx2web

**JavaFX's components and look for the browser, in Java.** You port your screens; you do not run the desktop app unchanged.

```java
var name = new TextField();
var hello = new Button("Say hello");
hello.disableProperty().bind(name.textProperty().isEmpty());
hello.setOnAction(e -> greeting.setText("Hello, " + name.getText()));
Theme.modena();
Live.mount("app", new VBox(12, name, hello, greeting));
```

- The names, properties and bindings are JavaFX's. Properties, bindings and observable lists are JavaFX's own classes (`javafx.base`), so the state of an app is shared with the desktop, not ported.
- Each control is HTML inside, made with [luvml](https://github.com/luvml/luvml). The browser does the layout.
- `Theme.modena()` gives JavaFX's look, from any base colour. Only the styles of the controls you use are in the page.
- [TeaVM](https://teavm.org) compiles it to JavaScript and leaves out what a page does not use.

**What is different from JavaFX:** a browser cannot block, so there is no `showAndWait()`; use `show(result -> ...)`. `Task` and `Service` take turns with the page (a task that sleeps needs `asyncEnabled` in TeaVM). A further `Stage` is a window inside the page. An application starts with `launch(Main::new, args)`.

It is young: version 0.1, not released.

## Use it

Snapshots are on Maven Central's snapshot repository. They can change any day; there is no release yet. **The class names will change soon:** the components move from `jfx2web.*` to JavaFX's own names, so that an app keeps its `javafx.*` imports.

```xml
<repositories>
    <repository>
        <id>central-snapshots</id>
        <url>https://central.sonatype.com/repository/maven-snapshots/</url>
        <releases><enabled>false</enabled></releases>
        <snapshots><enabled>true</enabled></snapshots>
    </repository>
</repositories>

<dependency>
    <groupId>io.github.jfx2web</groupId>
    <artifactId>jfx2web</artifactId>
    <version>0.1-SNAPSHOT</version>
</dependency>
```

Your page is compiled by TeaVM 0.17's Maven plugin. A complete, small project to copy: [own-component/pom.xml](https://github.com/jfx2web/demos/blob/main/own-component/pom.xml), with the repository above added.

## The repositories

- **jfx2web**, this one: the core. Nodes, layout, events, scene and stage, animation, and what a component is written with (`core`); JavaFX CSS written once in Java and printed as JavaFX CSS and as web CSS (`css`).
- [components](https://github.com/jfx2web/components): controls, tables, graphics, charts, media, and the modena theme. An app depends on its `jfx2web`, which brings in everything.
- [demos](https://github.com/jfx2web/demos): small pages to copy from, and a component written outside the library.

To write a component of your own: [docs/write-a-component.md](docs/write-a-component.md).

Build it with `mvn install`. The browser checks are in components.

## Licence

`core`: Apache License 2.0. `css`: OpenJFX's licence, the GPL 2 with the Classpath exception, which lets you link it into a program under any licence; its colour rules follow modena.css and JavaFX's colour arithmetic. The `javafx.base` library that every page contains has the same licence.

jfx2web is not affiliated with Oracle or OpenJFX. Java is a trademark of Oracle.
