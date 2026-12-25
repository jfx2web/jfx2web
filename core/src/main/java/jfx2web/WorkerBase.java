package jfx2web;

import javafx.concurrent.Worker;
import javafx.concurrent.WorkerStateEvent;

import javafx.beans.property.*;
import javafx.event.EventHandler;
import javafx.event.EventType;

/** The observable state shared by Task and Service. */
public abstract class WorkerBase<V> implements Worker<V> {
    public final ReadOnlyObjectWrapper<State> web_state = new ReadOnlyObjectWrapper<>(this, "state", State.READY);
    public final ReadOnlyObjectWrapper<V> web_value = new ReadOnlyObjectWrapper<>(this, "value");
    public final ReadOnlyObjectWrapper<Throwable> web_exception = new ReadOnlyObjectWrapper<>(this, "exception");
    public final ReadOnlyDoubleWrapper web_workDone = new ReadOnlyDoubleWrapper(this, "workDone", -1);
    public final ReadOnlyDoubleWrapper web_totalWork = new ReadOnlyDoubleWrapper(this, "totalWork", -1);
    public final ReadOnlyDoubleWrapper web_progress = new ReadOnlyDoubleWrapper(this, "progress", -1);
    public final ReadOnlyBooleanWrapper web_running = new ReadOnlyBooleanWrapper(this, "running");
    public final ReadOnlyStringWrapper web_message = new ReadOnlyStringWrapper(this, "message", "");
    public final ReadOnlyStringWrapper web_title = new ReadOnlyStringWrapper(this, "title", "");
    private EventHandler<WorkerStateEvent> onScheduled, onRunning, onSucceeded, onCancelled, onFailed;

    public WorkerBase() { }

    /** Calls the handler and the hook of a state just entered. */
    public void web_entered(State now) {
        var handler = switch (now) {
            case SCHEDULED -> onScheduled;
            case RUNNING -> onRunning;
            case SUCCEEDED -> onSucceeded;
            case CANCELLED -> onCancelled;
            case FAILED -> onFailed;
            case READY -> null;
        };
        if (handler != null) handler.handle(new WorkerStateEvent(this, type(now)));
        switch (now) {
            case SCHEDULED -> scheduled();
            case RUNNING -> running();
            case SUCCEEDED -> succeeded();
            case CANCELLED -> cancelled();
            case FAILED -> failed();
            case READY -> { }
        }
    }

    private static EventType<WorkerStateEvent> type(State now) {
        return switch (now) {
            case SCHEDULED -> WorkerStateEvent.WORKER_STATE_SCHEDULED;
            case RUNNING -> WorkerStateEvent.WORKER_STATE_RUNNING;
            case SUCCEEDED -> WorkerStateEvent.WORKER_STATE_SUCCEEDED;
            case CANCELLED -> WorkerStateEvent.WORKER_STATE_CANCELLED;
            default -> WorkerStateEvent.WORKER_STATE_FAILED;
        };
    }

    protected void scheduled() { }
    protected void running() { }
    protected void succeeded() { }
    protected void cancelled() { }
    protected void failed() { }

    public final void setOnScheduled(EventHandler<WorkerStateEvent> h) { onScheduled = h; }
    public final void setOnRunning(EventHandler<WorkerStateEvent> h) { onRunning = h; }
    public final void setOnSucceeded(EventHandler<WorkerStateEvent> h) { onSucceeded = h; }
    public final void setOnCancelled(EventHandler<WorkerStateEvent> h) { onCancelled = h; }
    public final void setOnFailed(EventHandler<WorkerStateEvent> h) { onFailed = h; }

    @Override public final State getState() { return web_state.get(); }
    @Override public final ReadOnlyObjectProperty<State> stateProperty() { return web_state.getReadOnlyProperty(); }
    @Override public final V getValue() { return web_value.get(); }
    @Override public final ReadOnlyObjectProperty<V> valueProperty() { return web_value.getReadOnlyProperty(); }
    @Override public final Throwable getException() { return web_exception.get(); }
    @Override public final ReadOnlyObjectProperty<Throwable> exceptionProperty() { return web_exception.getReadOnlyProperty(); }
    @Override public final double getWorkDone() { return web_workDone.get(); }
    @Override public final ReadOnlyDoubleProperty workDoneProperty() { return web_workDone.getReadOnlyProperty(); }
    @Override public final double getTotalWork() { return web_totalWork.get(); }
    @Override public final ReadOnlyDoubleProperty totalWorkProperty() { return web_totalWork.getReadOnlyProperty(); }
    @Override public final double getProgress() { return web_progress.get(); }
    @Override public final ReadOnlyDoubleProperty progressProperty() { return web_progress.getReadOnlyProperty(); }
    @Override public final boolean isRunning() { return web_running.get(); }
    @Override public final ReadOnlyBooleanProperty runningProperty() { return web_running.getReadOnlyProperty(); }
    @Override public final String getMessage() { return web_message.get(); }
    @Override public final ReadOnlyStringProperty messageProperty() { return web_message.getReadOnlyProperty(); }
    @Override public final String getTitle() { return web_title.get(); }
    @Override public final ReadOnlyStringProperty titleProperty() { return web_title.getReadOnlyProperty(); }
}
