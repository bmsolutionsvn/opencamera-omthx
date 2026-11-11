package net.sourceforge.opencamera;

/** Lets a forced keyframe through at most once per MIN_GAP_MS. A request inside the gap is kept, not lost. */
final class KeyframeGate {
    static final long MIN_GAP_MS = 200;

    private boolean requested;
    private boolean granted;
    private long lastGrantMs;

    /** A receiver asked for a keyframe. */
    synchronized void request() {
        requested = true;
    }

    /** True when the encoder should be asked now; clears the waiting request when it says yes. */
    synchronized boolean take(long nowMs) {
        if (!requested) return false;
        if (granted && nowMs - lastGrantMs < MIN_GAP_MS) return false;
        requested = false;
        granted = true;
        lastGrantMs = nowMs;
        return true;
    }
}