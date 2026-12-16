package org.inandon.voice;

import java.io.IOException;

interface Transcriber {
    String transcribe(short[] pcm, int language) throws IOException;
    void cancel();
}
