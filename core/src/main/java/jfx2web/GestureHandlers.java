package jfx2web;

import javafx.scene.input.RotateEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.input.SwipeEvent;
import javafx.scene.input.TouchEvent;
import javafx.scene.input.ZoomEvent;

import javafx.beans.property.ObjectProperty;
import javafx.event.EventHandler;
import javafx.event.EventTarget;

/** The gesture and touch handlers of a node or a scene. */
public interface GestureHandlers extends EventTarget {
    Handlers web_handlers();

    default ObjectProperty<EventHandler<? super ZoomEvent>> onZoomProperty() { return web_handlers().property(ZoomEvent.ZOOM); }
    default void setOnZoom(EventHandler<? super ZoomEvent> h) { onZoomProperty().set(h); }
    default void setOnZoomStarted(EventHandler<? super ZoomEvent> h) { web_handlers().property(ZoomEvent.ZOOM_STARTED).set(h); }
    default void setOnZoomFinished(EventHandler<? super ZoomEvent> h) { web_handlers().property(ZoomEvent.ZOOM_FINISHED).set(h); }
    default ObjectProperty<EventHandler<? super RotateEvent>> onRotateProperty() { return web_handlers().property(RotateEvent.ROTATE); }
    default void setOnRotate(EventHandler<? super RotateEvent> h) { onRotateProperty().set(h); }
    default void setOnRotationStarted(EventHandler<? super RotateEvent> h) { web_handlers().property(RotateEvent.ROTATION_STARTED).set(h); }
    default void setOnRotationFinished(EventHandler<? super RotateEvent> h) { web_handlers().property(RotateEvent.ROTATION_FINISHED).set(h); }
    default void setOnSwipeUp(EventHandler<? super SwipeEvent> h) { web_handlers().property(SwipeEvent.SWIPE_UP).set(h); }
    default void setOnSwipeDown(EventHandler<? super SwipeEvent> h) { web_handlers().property(SwipeEvent.SWIPE_DOWN).set(h); }
    default void setOnSwipeLeft(EventHandler<? super SwipeEvent> h) { web_handlers().property(SwipeEvent.SWIPE_LEFT).set(h); }
    default void setOnSwipeRight(EventHandler<? super SwipeEvent> h) { web_handlers().property(SwipeEvent.SWIPE_RIGHT).set(h); }
    default void setOnScrollStarted(EventHandler<? super ScrollEvent> h) { web_handlers().property(ScrollEvent.SCROLL_STARTED).set(h); }
    default void setOnScrollFinished(EventHandler<? super ScrollEvent> h) { web_handlers().property(ScrollEvent.SCROLL_FINISHED).set(h); }
    default void setOnTouchPressed(EventHandler<? super TouchEvent> h) { web_handlers().property(TouchEvent.TOUCH_PRESSED).set(h); }
    default void setOnTouchMoved(EventHandler<? super TouchEvent> h) { web_handlers().property(TouchEvent.TOUCH_MOVED).set(h); }
    default void setOnTouchReleased(EventHandler<? super TouchEvent> h) { web_handlers().property(TouchEvent.TOUCH_RELEASED).set(h); }
    default void setOnTouchStationary(EventHandler<? super TouchEvent> h) { web_handlers().property(TouchEvent.TOUCH_STATIONARY).set(h); }
}
