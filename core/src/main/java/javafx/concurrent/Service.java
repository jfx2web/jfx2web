package javafx.concurrent;

import jfx2web.WorkerBase;

/** JavaFX's Service: makes a new {@link Task} each time it is started and shows that task's state as its own. */
public abstract class Service<V> extends WorkerBase<V> {
    private Task<V> task;

    protected Service() { }

    protected abstract Task<V> createTask();

    public void start() {
        if (getState() != State.READY) throw new IllegalStateException("start() is for a service that is READY, not " + getState());
        task = createTask();
        web_state.bind(task.stateProperty());
        web_value.bind(task.valueProperty());
        web_exception.bind(task.exceptionProperty());
        web_workDone.bind(task.workDoneProperty());
        web_totalWork.bind(task.totalWorkProperty());
        web_progress.bind(task.progressProperty());
        web_running.bind(task.runningProperty());
        web_message.bind(task.messageProperty());
        web_title.bind(task.titleProperty());
        task.stateProperty().addListener((o, was, now) -> web_entered(now));
        new Thread(task).start();
    }

    public void restart() {
        cancel();
        reset();
        start();
    }

    /** Back to READY, once no task is running. */
    public void reset() {
        if (isRunning()) throw new IllegalStateException("cancel a running service before reset()");
        if (task == null) return;
        task = null;
        for (var bound : new javafx.beans.property.Property<?>[] {web_state, web_value, web_exception, web_workDone, web_totalWork, web_progress, web_running, web_message, web_title}) bound.unbind();
        web_state.set(State.READY);
        web_value.set(null);
        web_exception.set(null);
        web_workDone.set(-1);
        web_totalWork.set(-1);
        web_progress.set(-1);
        web_running.set(false);
        web_message.set("");
        web_title.set("");
    }

    @Override public boolean cancel() { return task != null && task.cancel(); }
}
