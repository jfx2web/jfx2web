package jfx2web;

import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;

public interface JsFile extends JSObject {
    @JSProperty String getName();
    @JSProperty double getSize();
    @JSProperty String getType();
}
