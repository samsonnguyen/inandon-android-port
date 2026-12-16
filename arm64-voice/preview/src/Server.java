package org.inandon.voice;

import java.io.*;
import java.net.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.HttpsURLConnection;
import java.util.UUID;
import org.json.*;

/** Multipart subset of POST /v1/audio/transcriptions. No redirects or fallback. */
final class Server implements Transcriber {
    final URL url;
    private final String model, token;
    private volatile boolean canceled;
    private volatile HttpsURLConnection pending;

    Server(String address, String model, String token) throws IOException {
        try {
            URI uri = new URI(address);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                || uri.getUserInfo() != null || uri.getFragment() != null || uri.getQuery() != null
                || uri.getPort() > 65535 || uri.getPort() == 0 || uri.getPath().isEmpty())
                throw new IOException("endpoint");
            url = uri.toURL();
        } catch (URISyntaxException e) { throw new IOException("endpoint"); }
        if (!model.matches("[A-Za-z0-9_./:@+-]{1,160}") || !token.matches("[!-~]{0,1024}"))
            throw new IOException("settings");
        this.model = model;
        this.token = token;
    }

    @Override public void cancel() {
        canceled = true;
        HttpsURLConnection c = pending;
        if (c != null) c.disconnect();
    }

    static byte[] wave(short[] pcm) {
        int size = pcm.length * 2;
        ByteBuffer b = ByteBuffer.allocate(44 + size).order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(0x46464952).putInt(36 + size).putInt(0x45564157).putInt(0x20746d66);
        b.putInt(16).putShort((short)1).putShort((short)1).putInt(16000).putInt(32000);
        b.putShort((short)2).putShort((short)16).putInt(0x61746164).putInt(size);
        b.asShortBuffer().put(pcm);
        return b.array();
    }

    private static String field(String name, String value) {
        return "Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n" + value + "\r\n";
    }

    @Override public String transcribe(short[] pcm, int language) throws IOException {
        if (canceled) throw new InterruptedIOException();
        String boundary = UUID.randomUUID().toString();
        String part = "--" + boundary + "\r\n";
        String head = part + field("model", model) + part + field("response_format", "json")
            + (language == 0 ? "" : part + field("language", language == 1 ? "zh" : "en"))
            + part + "Content-Disposition: form-data; name=\"file\"; filename=\"voice.wav\"\r\n"
            + "Content-Type: audio/wav\r\n\r\n";
        byte[] header = head.getBytes(StandardCharsets.US_ASCII);
        byte[] footer = ("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.US_ASCII);
        byte[] audio = wave(pcm);
        HttpsURLConnection c = (HttpsURLConnection)url.openConnection();
        pending = c;
        try {
            c.setConnectTimeout(5000);
            c.setReadTimeout(20000);
            c.setInstanceFollowRedirects(false);
            c.setUseCaches(false);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setFixedLengthStreamingMode(header.length + audio.length + footer.length);
            c.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
            if (!token.isEmpty()) c.setRequestProperty("Authorization", "Bearer " + token);
            if (canceled) throw new InterruptedIOException();
            try (OutputStream out = c.getOutputStream()) {
                if (canceled) throw new InterruptedIOException();
                out.write(header);
                out.write(audio);
                out.write(footer);
            }
            int status = c.getResponseCode();
            if (status != 200) throw new IOException("HTTP " + status);
            try (InputStream in = c.getInputStream()) {
                ByteArrayOutputStream result = new ByteArrayOutputStream();
                byte[] buf = new byte[2048];
                for (int n; (n = in.read(buf)) != -1;) {
                    if (result.size() + n > 32768 || canceled) throw new IOException("response");
                    result.write(buf, 0, n);
                }
                Object text = new JSONObject(result.toString("UTF-8")).opt("text");
                if (!(text instanceof String) || !Command.safe((String)text)) throw new IOException("response");
                return ((String)text).trim();
            } catch (JSONException e) { throw new IOException("response"); }
        } finally {
            pending = null;
            c.disconnect();
        }
    }
}
