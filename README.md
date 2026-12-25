# jfx2web

**JavaFX in the browser, as plain HTML, CSS and JavaScript.** This repository is the core.

```java
public class HelloButton extends Application {
    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage stage) {
        var button = new Button("Say 'Hello World'");
        var label = new Label();
        button.setOnAction(e -> label.setText("Hello World!"));
        stage.setScene(new Scene(new VBox(10, button, label), 300, 100));
        stage.show();
    }
}
```

[See it run](https://jfx2web.github.io/demos/hello-button.html): 206 KB, or 78 KB compressed, with JavaFX's properties and its modena look inside. More: [JavaFX's demo app Ensemble](https://jfx2web.github.io/ensemble/), 128 of its 136 samples run.

- **JavaFX's names, properties and bindings.** Properties, bindings and observable lists are JavaFX's own module `javafx.base`, unchanged.
- **Real HTML.** Each control is HTML inside, written with [luvml](https://github.com/luvml/luvml). There is no JVM in the page, no WebAssembly, and nothing runs on a server. The browser does the layout.
- **Only what is used.** [TeaVM](https://teavm.org) compiles the page to JavaScript and leaves out what it does not use.
- **JavaFX's look.** Modena, from any base colour. Only the styles of the controls in use are in the page.

**What is different from JavaFX:** a browser cannot block. `showAndWait()` still waits, in an app started with `launch(args)`, from the action of a button or menu, a `runLater` or `start()`; TeaVM's option `asyncEnabled` has to be on for it. `Task` and `Service` take turns with the page. A further `Stage` is a window inside the page. There is no 3D and no FXML. What is missing is marked: the compiler names the line, and the call says so.

It is young: version 0.1, tested only in Chrome, with snapshots on Maven Central and no release yet. More about what it is and is not, with pictures: [the page of the organisation](https://github.com/jfx2web).

## Use it

An app takes jfx2web instead of OpenJFX. Its source stays as it is, with its `javafx.*` imports. In a Maven profile for the web:

```xml
<profile>
    <id>web</id>
    <repositories>
        <repository>
            <id>central-snapshots</id>
            <url>https://central.sonatype.com/repository/maven-snapshots/</url>
            <releases><enabled>false</enabled></releases>
            <snapshots><enabled>true</enabled></snapshots>
        </repository>
    </repositories>
    <dependencies>
        <dependency>
            <groupId>io.github.jfx2web</groupId>
            <artifactId>jfx2web</artifactId>
            <version>0.1-SNAPSHOT</version>
        </dependency>
    </dependencies>
    <!-- and TeaVM's Maven plugin, which makes the page -->
</profile>
```

The desktop's profile keeps OpenJFX; both together do not work, and the build says so. A complete project to copy, one source for both: [one-source](https://github.com/jfx2web/demos/tree/main/one-source). These are snapshots: they can change any day, and there is no release yet.

## What is here

- `core`: nodes, layout, events, scene and stage, animation, and what a component is written with
- `css`: JavaFX CSS written once in Java, printed as JavaFX CSS and as web CSS
- `docs`: [how to write a component of your own](docs/write-a-component.md)

The controls are in [components](https://github.com/jfx2web/components), pages to copy from in [demos](https://github.com/jfx2web/demos).

Build it with `mvn install`. The browser checks are in components.

## Licence

`core`: Apache License 2.0. `css`: OpenJFX's licence, the GPL 2 with the Classpath exception, which allows it to be linked into a program under any licence; its colour rules follow modena.css and JavaFX's colour arithmetic. The `javafx.base` library that every page contains has the same licence.

jfx2web is not affiliated with Oracle or OpenJFX. Java and JavaFX are trademarks of Oracle.
