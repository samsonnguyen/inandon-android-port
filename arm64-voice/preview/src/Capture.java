package org.inandon.voice;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import java.io.IOException;
import java.util.Arrays;

final class Capture {
    static final int MAX = 8 * 16000;
    volatile boolean done;

    short[] read() throws IOException {
        int mono = AudioFormat.CHANNEL_IN_MONO;
        int pcm = AudioFormat.ENCODING_PCM_16BIT;
        int min = AudioRecord.getMinBufferSize(16000, mono, pcm);
        if (min <= 0) throw new IOException("mic");
        if (done) return new short[0];
        AudioRecord mic = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,
            16000, mono, pcm, Math.max(min, 4096));
        try {
            if (done) return new short[0];
            mic.startRecording();
            if (mic.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING) throw new IOException("mic");
            short[] data = new short[MAX];
            int n = 0;
            while (!done && n < MAX) {
                int count = mic.read(data, n, Math.min(320, MAX-n));
                if (count <= 0) throw new IOException("mic");
                n += count;
            }
            return Arrays.copyOf(data, n);
        } finally {
            mic.release();
        }
    }

    static boolean audible(short[] data) {
        int voiced = 0;
        for (short sample : data) if (Math.abs((int)sample) >= 350) voiced++;
        return data.length >= 4800 && voiced >= 240;
    }
}
