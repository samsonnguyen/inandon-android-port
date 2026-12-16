package org.inandon.voice;

/** Read only the feedback frames relevant to toggle controls. */
public final class PlayerState {
    private static volatile long generation;
    private static String playing, sound, original;
    public static synchronized void reset() {
        playing = sound = original = null;
        generation++;
    }
    public static long generation() { return generation; }
    public static synchronized void observe(String[] frame) {
        if (frame == null || frame.length < 3 || !"server".equals(frame[0])) return;
        if ("setting_info".equals(frame[1]) && frame.length >= 5) {
            playing = frame[2];
            sound = frame[3];
            // The vendor WebRecv handler reverses this flag in setting_info.
            original = "0".equals(frame[4]) ? "1" : "1".equals(frame[4]) ? "0" : null;
        } else if ("pause".equals(frame[1])) playing = frame[2];
        else if ("mute".equals(frame[1])) sound = frame[2];
        else if ("yc_bc".equals(frame[1])) original = frame[2];
    }
    enum Decision { SEND, ALREADY, UNKNOWN }
    static synchronized Decision decide(Command.Action action, boolean consume) {
        String state;
        switch (action) {
            case PAUSE: case RESUME: state = playing; if (consume) playing = null; break;
            case MUTE: case UNMUTE: state = sound; if (consume) sound = null; break;
            case ORIGINAL: case BACKING: state = original; if (consume) original = null; break;
            default: return Decision.SEND;
        }
        if (!"1".equals(state) && !"0".equals(state)) return Decision.UNKNOWN;
        boolean on = action == Command.Action.RESUME || action == Command.Action.UNMUTE
            || action == Command.Action.ORIGINAL;
        return on == "1".equals(state) ? Decision.ALREADY : Decision.SEND;
    }
}
