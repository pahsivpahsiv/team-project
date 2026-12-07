package ui.animation;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/**
 * Seeing as we are forbidden from using DOTween, a Unity package, shockingly, I must make my own.
 */
public class Tween {
    /**
     * A fallback constant 60 FPS in case the refresh rate polling fails
     */
    private static final int FALLBACK_FRAME_DELAY_MS = 1000 / 60;

    /**
     * A Swing timer; potentially problematic with the network's own timer but most operations are based on
     * nano time like the netcode is so it should be okay?
     */
    private final Timer timer;
    private final Consumer<Float> onUpdate;
    private final Runnable callback;
    private final TweenEase ease;
    private final long length;
    private long startTime;
    private boolean stopped;
    
    /**
     * Creates a tween that runs for {@code duration}, triggers {@code onUpdate} as often as possible
     * with a value in [0, 1], then triggers {@code callback}.
     * @param duration The duration of the tween (logged in the thread as start/end times relative to nanotime)
     * @param onUpdate The update tick (takes a float value in [0, 1])
     * @param callback The callback afterward
     * @param ease The ease profile for this tween
     */
    public Tween(float duration, Consumer<Float> onUpdate, Runnable callback, TweenEase ease){
        this.onUpdate = onUpdate;
        this.callback = callback;
        this.ease = ease;
        this.startTime = System.nanoTime();
        this.length = TheForce.reduceMotion ? 0L // jumps to end if reduced motion
                : Math.max(0L, (long) (duration * 1_000_000_000.0)); // seconds -> nanoseconds

        timer = new Timer(FALLBACK_FRAME_DELAY_MS, e -> tick());
        timer.setRepeats(false); // tick() arms the next frame; there is no loop to stop
        timer.setInitialDelay(0);
    }

    /**
     * Creates a tween that runs for {@code duration}, triggers {@code onUpdate} as often as possible
     * with a value in [0, 1]. Does not trigger a callback.
     * @param duration The duration of the tween (logged in the thread as start/end times relative to nanotime)
     * @param onUpdate The update tick (takes a float value in [0, 1])
     * @param ease The ease profile for this tween
     */
    public Tween(float duration, Consumer<Float> onUpdate, TweenEase ease){
        this(duration, onUpdate, null, ease);
    }

    /**
     * Creates a tween that runs for {@code duration}, triggers {@code onUpdate} as often as possible
     * with a value in [0, 1], then triggers {@code callback}. Eases linearly by default unless specified.
     * @param duration The duration of the tween (logged in the thread as start/end times relative to nanotime)
     * @param onUpdate The update tick (takes a float value in [0, 1])
     * @param callback The callback afterward
     */
    public Tween(float duration, Consumer<Float> onUpdate, Runnable callback){
        this(duration, onUpdate, callback, TweenEase.easeLinear);
    }

    /**
     * Creates a tween that runs for {@code duration}, triggers {@code onUpdate} as often as possible
     * with a value in [0, 1]. Does not trigger a callback. Eases linearly by default unless specified.
     * @param duration The duration of the tween (logged in the thread as start/end times relative to nanotime)
     * @param onUpdate The update tick (takes a float value in [0, 1])
     */
    public Tween(float duration, Consumer<Float> onUpdate){
        this(duration, onUpdate, null, TweenEase.easeLinear);
    }

    private void tick() {
        if(stopped) return;

        long elapsed = System.nanoTime() - startTime;
        boolean done = elapsed >= length;

        float t = done ? 1f : (float) (elapsed / (double) length);
        onUpdate.accept(ease.getFunction().apply(t).floatValue());

        if (done) {
            if (callback != null) {
                callback.run();
            }
        } else if (!stopped) {
            long remainingMs = Math.max(1, (length - elapsed + 999_999) / 1_000_000);
            timer.setInitialDelay((int) Math.min(FALLBACK_FRAME_DELAY_MS, remainingMs));
            timer.start();
        }
    }

    /**
     * Starts the tween
     */
    public void start() {
        startTime = System.nanoTime();
        stopped = false;
        timer.setInitialDelay(0);
        timer.start();
    }

    /**
     * Stops the tween without running a callback
     */
    public void stop() {
        stopped = true;
        timer.stop();
    }

    /**
     * Stops the tween and runs the callback
     */
    public void complete() {
        if (stopped) return;
        stop();
        onUpdate.accept(ease.getFunction().apply(1f).floatValue());
        if (callback != null) {
            callback.run();
        }
    }

    private static int detectFrameDelayMs() {
        if (GraphicsEnvironment.isHeadless()) {
            return FALLBACK_FRAME_DELAY_MS;
        }
        int refreshRate = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice()
                .getDisplayMode()
                .getRefreshRate();
        return refreshRate > 0 ? Math.max(1, 1000 / refreshRate) : FALLBACK_FRAME_DELAY_MS;
    }

    // package-private
    static float lerp(float a, float b, float t){
        return a * (1 - t) + b * t;
    }

    static float inverseLerp(float a, float b, float t){
        return (t - a) / (b - a);
    }

}
