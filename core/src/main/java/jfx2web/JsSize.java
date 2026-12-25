package jfx2web;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

@JSFunctor
public interface JsSize extends JSObject {
    void size(double width, double height);
}
