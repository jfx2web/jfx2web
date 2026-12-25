package javafx.concurrent;

import jfx2web.WorkerBase;

/**
 * JavaFX's Task in a browser. {@code new Thread(task).start()} runs {@link #call} on TeaVM's own thread, which is not a
 * second processor: it takes turns with the page, and only while it sleeps or waits ({@code Thread.sleep}, a lock). A
 * computation that never sleeps blocks the page until it returns. A page whose task sleeps needs
 * {@code <asyncEnabled>true</asyncEnabled>} in its TeaVM configuration.
 */
public abstract class Task<V> extends WorkerBase<V> implements Runnable {
    private Thread thread;

    protected Task() { }

    protected abstract V call() throws Exception;

    @Override
    public final void run() {
        if (getState() == State.READY) move(State.SCHEDULED);
        if (getState() != State.SCHEDULED) return;
        thread = Thread.currentThread();
        move(State.RUNNING);
        try {
            var result = call();
            if (isCancelled()) return;
            web_value.set(result);
            move(State.SUCCEEDED);
        } catch (Throwable failure) {
            if (isCancelled()) return;
            web_exception.set(failure);
            move(State.FAILED);
        } finally {
            thread = null;
        }
    }

    private void move(State next) {
        web_running.set(next == State.SCHEDULED || next == State.RUNNING);
        web_state.set(next);
        web_entered(next);
    }

    public final boolean isCancelled() { return getState() == State.CANCELLED; }
    public final boolean isDone() { return getState() == State.SUCCEEDED || getState() == State.FAILED || isCancelled(); }

    @Override public boolean cancel() { return cancel(true); }

    public boolean cancel(boolean mayInterruptIfRunning) {
        if (isDone()) return false;
        var worker = thread;
        move(State.CANCELLED);
        if (mayInterruptIfRunning && worker != null) worker.interrupt();
        return true;
    }

    protected void updateProgress(long done, long max) { updateProgress((double) done, (double) max); }

    protected void updateProgress(double done, double max) {
        if (isCancelled()) return;
        var total = Double.isNaN(max) || Double.isInfinite(max) || max < 0 ? -1 : max;
        var part = Double.isNaN(done) || done < 0 ? -1 : total >= 0 ? Math.min(done, total) : done;
        web_workDone.set(part);
        web_totalWork.set(total);
        web_progress.set(part < 0 || total < 0 ? -1 : total == 0 ? 1 : part / total);
    }

    protected void updateMessage(String text) { web_message.set(text); }
    protected void updateTitle(String text) { web_title.set(text); }
    protected void updateValue(V result) { web_value.set(result); }
}
