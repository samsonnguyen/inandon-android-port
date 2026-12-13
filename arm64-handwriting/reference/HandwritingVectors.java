package sc.common.lib;

import java.util.Random;

/** Deterministic differential corpus for the original and rebuilt JNI libraries. */
public final class HandwritingVectors {
    private static void record(StringBuilder log, String label, int count) {
        String result = ScHw.hwRecognize(count);
        log.append(label).append('\t').append(count).append('\t');
        if (result == null || result.isEmpty()) {
            log.append(result == null ? "null" : "empty");
        } else {
            for (char c : result.toCharArray())
                log.append(Integer.toHexString(0x10000 | c).substring(1));
        }
        log.append('\n');
    }

    public static String run() {
        StringBuilder log = new StringBuilder("case\trequested\tcandidates_utf16\n");
        Random random = new Random(236);
        int[] counts = {1, 2, 5, 10, 20, 24, 32};
        for (int trial = 0; trial < 80; trial++) {
            ScHw.hwInit(trial % 2);
            ScHw.hwResetTouch();
            int strokes = 1 + trial % 12;
            for (int stroke = 0; stroke < strokes; stroke++) {
                int x = random.nextInt(220), y = random.nextInt(220);
                int samples = 1 + random.nextInt(24);
                for (int i = 0; i < samples; i++) {
                    x = Math.min(255, Math.max(0, x + random.nextInt(21) - 10));
                    y = Math.min(255, Math.max(0, y + random.nextInt(21) - 10));
                    ScHw.hwTouchMove(x, y);
                }
                ScHw.hwTouchUp();
            }
            record(log, "pen-" + trial, counts[trial % counts.length]);
            record(log, "repeat-" + trial, 10);
        }
        for (int mode = 0; mode <= 1; mode++) {
            ScHw.hwInit(mode);
            for (int samples : new int[]{0, 1, 99, 100, 101, 511, 1023, 1024, 2046, 2050}) {
                ScHw.hwResetTouch();
                for (int i = 0; i < samples; i++) ScHw.hwTouchMove(i % 200, (i / 3) % 200);
                record(log, "down-" + mode + "-" + samples, 10);
                ScHw.hwTouchUp();
                record(log, "up-" + mode + "-" + samples, 10);
            }
        }
        return log.toString();
    }

    public static void main(String[] args) {
        System.load(args[0]);
        System.out.print(run());
    }
}
