package jfx2web;

import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;

public interface JsRect extends JSObject {
    @JSProperty double getX();
    @JSProperty double getY();
    @JSProperty double getWidth();
    @JSProperty double getHeight();
}
