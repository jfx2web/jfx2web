package jfx2web;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

@JSFunctor
public interface JsListener extends JSObject {
    void handle(JsEvent e);
}
