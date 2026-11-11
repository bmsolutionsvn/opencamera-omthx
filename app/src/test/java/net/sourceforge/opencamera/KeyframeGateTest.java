package net.sourceforge.opencamera;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The gate between "a receiver asked for a keyframe" and "MediaCodec was told to make one".
 * Encode costs a frame's worth of bitrate, so a burst of requests must become one keyframe -
 * but a request that arrives while the gate is shut must not be thrown away, or the receiver
 * that asked keeps waiting for the next scheduled IDR.
 */
public class KeyframeGateTest {

    @Test
    public void noRequestGivesNoKeyframe() {
        KeyframeGate gate = new KeyframeGate();
        assertFalse(gate.take(0));
        assertFalse(gate.take(10_000));
    }

    @Test
    public void oneRequestGivesTrueOnce() {
        KeyframeGate gate = new KeyframeGate();
        gate.request();
        assertTrue(gate.take(1_000));
        assertFalse(gate.take(1_000));
        assertFalse(gate.take(1_001));
    }

    @Test
    public void requestInsideTheGapIsServedWhenTheGapEnds() {
        KeyframeGate gate = new KeyframeGate();
        gate.request();
        assertTrue(gate.take(1_000));
        gate.request();
        assertFalse(gate.take(1_100));
        assertTrue(gate.take(1_200));
    }

    @Test
    public void requestsInsideTheGapAreOneKeyframeNotSeveral() {
        KeyframeGate gate = new KeyframeGate();
        gate.request();
        assertTrue(gate.take(1_000));
        gate.request();
        gate.request();
        assertFalse(gate.take(1_100));
        assertFalse(gate.take(1_199));
        assertTrue(gate.take(1_200));
        assertFalse(gate.take(1_201));
    }

    @Test
    public void gapIsMeasuredFromTheLastGrant() {
        KeyframeGate gate = new KeyframeGate();
        gate.request();
        assertTrue(gate.take(1_000));
        gate.request();
        assertFalse(gate.take(1_150));
        assertTrue(gate.take(1_200));
        gate.request();
        assertFalse(gate.take(1_350));
        assertTrue(gate.take(1_400));
    }
}