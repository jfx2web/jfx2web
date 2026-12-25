package jfx2web;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

@JSFunctor
public interface Tick extends JSObject {
    void run();
}
