package org.inandon.voice;

import java.io.IOException;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import static org.inandon.voice.Command.Action.*;
import static org.inandon.voice.PlayerState.Decision.*;

public class VoiceTest {
    private static int checks;

    static void check(boolean value) {
        if (!value) throw new AssertionError("check " + (checks+1));
        ++checks;
    }

    static void parse(String text, Command.Action action, String title, String singer) {
        Command c = Command.parse(text);
        check(c != null && c.action == action && c.title.equals(title) && c.singer.equals(singer));
    }

    public static void main(String[] args) throws Exception {
        for (String text : new String[]{null, "", "  ", "。", "next:0", "artist|song", "mute\n", "a\u0000b", "a\u202eb"})
            check(Command.parse(text) == null);
        parse("Next song!",NEXT,"","");
        parse(" 下一首。",NEXT,"","");
        parse("大聲",UP,"","");
        parse("取消静音",UNMUTE,"","");
        parse("Find Next Song", SONG, "Next Song", "");
        parse("play Next Song by The Band", SONG, "Next Song", "The Band");
        parse("Find singer Jay Chou",SINGER,"","Jay Chou");
        parse("Songs by 周杰伦", SONG, "", "周杰伦");
        parse("找歌星周杰伦",SINGER,"","周杰伦");
        parse("找歌晴天",SONG,"晴天","");
        parse("点周杰伦的晴天。",SONG,"晴天","周杰伦");
        parse("周杰伦的歌",SONG,"","周杰伦");
        parse("晴天",CHOOSE,"晴天","");
        parse("天哥。",CHOOSE,"天哥","");
        parse("Never skip me",CHOOSE,"Never skip me","");
        parse("pause and mute",CHOOSE,"pause and mute","");
        PlayerState.reset();
        long epoch = PlayerState.generation();
        check(PlayerState.decide(PAUSE, false) == UNKNOWN);
        PlayerState.observe("server:setting_info:1:1:0:unused:0:0:0".split(":"));
        check(PlayerState.decide(PAUSE, false) == SEND);
        check(PlayerState.decide(RESUME, false) == ALREADY);
        check(PlayerState.decide(ORIGINAL, false) == ALREADY);
        check(PlayerState.decide(MUTE, true) == SEND);
        check(PlayerState.decide(MUTE, false) == UNKNOWN);
        PlayerState.observe("server:mute:0:0".split(":"));
        check(PlayerState.decide(UNMUTE, true) == SEND);
        PlayerState.observe("server:yc_bc:0".split(":"));
        check(PlayerState.decide(ORIGINAL, true) == SEND);
        PlayerState.reset();
        check(epoch != PlayerState.generation() && PlayerState.decide(RESUME, false) == UNKNOWN);
        for (String url : new String[]{"http://test/voice","https://u:p@test/voice","https://test/voice?key=a",
                "https://test/voice#fragment", "https://test", "file:///tmp/server"}) {
            try { new Server(url,"model",""); throw new AssertionError(url); }
            catch (IOException expected) { checks++; }
        }
        byte[] wav = Server.wave(new short[]{-1, 0, 0x1234});
        ByteBuffer b = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN);
        check(wav.length == 50 && b.getInt(24) == 16000 && b.getShort(22)==1);
        check(b.getInt(40)==6 && b.getShort(48)==0x1234 && b.getShort(44)==-1);
        if (args.length > 0) {
            String base = args[0];
            for (String route : new String[]{"ok","redirect","unauthorized","broken","huge","object","empty","injection"}) {
                Server s = new Server(base + route, "local/model", "test-only");
                try {
                    String result = s.transcribe(new short[]{-1,0,0x1234}, 1);
                    check("ok".equals(route) && "下一首。".equals(result));
                } catch (IOException e) { if ("ok".equals(route)) throw e; checks++; }
            }
            Server canceled = new Server(base+"cancel","model","");
            canceled.cancel();
            try { canceled.transcribe(new short[1], 0); throw new AssertionError(); }
            catch (IOException expected) { checks++; }
            if (args.length > 1) {
                byte[] bytes = Files.readAllBytes(Paths.get(args[1]));
                short[] samples = new short[bytes.length / 2];
                ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(samples);
                Server live = new Server(base+"v1/audio/transcriptions", "tiny", "");
                String text = live.transcribe(samples, 2);
                check(Command.parse(text).action == NEXT);
                System.out.println("Local HTTPS + Whisper result: " + text);
            }
        }
        System.out.println(checks + " voice checks passed");
    }
}
