package com.insofts.autotoolswitch.client;

/**
 * Mutable runtime state for the currently active tool swap, if any.
 * Client-only, single-player-instance singleton (static fields).
 */
final class SwitchState {
    enum Source {
        MINING,
        COMBAT,
        USE_ACTION
    }

    static boolean modEnabled = true;

    static boolean swapped = false;
    static int previousSlot = -1;
    static int swappedToSlot = -1;
    static Source source = null;

    /** Ticks remaining before the pending switch-back actually happens; -1 = none pending. */
    static int switchbackCountdown = -1;

    /** Client tick counter, used to gate "prevent block switch after attack". */
    static int tickCounter = 0;
    static int lastEntityAttackTick = Integer.MIN_VALUE / 2;

    private SwitchState() {
    }

    static void beginSwap(int previous, int swappedTo, Source src) {
        swapped = true;
        previousSlot = previous;
        swappedToSlot = swappedTo;
        source = src;
        switchbackCountdown = -1;
    }

    static void clear() {
        swapped = false;
        previousSlot = -1;
        swappedToSlot = -1;
        source = null;
        switchbackCountdown = -1;
    }
}
