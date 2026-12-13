package sc.common.lib;

import java.util.Locale;

/** Runs identical pen events through either build of the original JNI interface. */
public final class ScHw {
    static native void hwInit(int traditional);
    static native void hwTouchMove(int x, int y);
    static native void hwTouchUp();
    static native void hwResetTouch();
    static native String hwRecognize(int count);

    private static void run(String name, int[][] strokes, int mode, int count) {
        hwInit(mode);
        hwResetTouch();
        for (int[] stroke : strokes) {
            for (int i = 0; i < stroke.length; i += 2) {
                hwTouchMove(stroke[i], stroke[i + 1]);
            }
            hwTouchUp();
        }
        String result = hwRecognize(count);
        StringBuilder units = new StringBuilder();
        if (result == null) {
            units.append("null");
        } else if (result.isEmpty()) {
            units.append("empty");
        } else {
            for (int i = 0; i < result.length(); i++) {
                units.append(String.format(Locale.ROOT, "%04x", (int) result.charAt(i)));
            }
        }
        System.out.println(name + "\t" + mode + "\t" + count + "\t" + units);
    }

    public static void main(String[] args) {
        System.load(args[0]);
        int[] horizontal = {20, 60, 40, 60, 60, 60, 80, 60, 100, 60};
        int[] vertical = {60, 20, 60, 40, 60, 60, 60, 80, 60, 100};
        int[] left = {62, 21, 59, 40, 54, 57, 44, 76, 30, 94};
        int[] right = {59, 48, 68, 59, 78, 74, 89, 88, 99, 95};
        System.out.println("strokes\tmode\trequested\tcandidates_utf16");
        for (int mode : new int[]{0, 1}) {
            for (int count : new int[]{1, 5, 10}) {
                run("empty", new int[0][], mode, count);
                run("horizontal", new int[][]{horizontal}, mode, count);
                run("cross", new int[][]{horizontal, vertical}, mode, count);
                run("person", new int[][]{left, right}, mode, count);
            }
        }
    }
}
