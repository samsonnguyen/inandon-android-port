package org.inandon.voice;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Plain text in, typed intent out. Only the UI may dispatch an intent. */
final class Command {
    enum Action {
        SONG, SINGER, CHOOSE, NEXT, REPLAY, PAUSE, RESUME, MUTE, UNMUTE,
        UP, DOWN, ORIGINAL, BACKING
    }
    final Action action;
    final String title, singer;
    private Command(Action action, String title, String singer) {
        this.action = action;
        this.title = title;
        this.singer = singer;
    }

    static boolean safe(String s) {
        return s != null && s.length() <= 160 && !s.trim().isEmpty()
            && !Pattern.compile("[|:\\p{Cc}\\p{Cf}]").matcher(s).find();
    }

    static Command search(boolean artist, String title, String singer) {
        if ((!title.isEmpty() && !safe(title)) || (!singer.isEmpty() && !safe(singer))
            || (title.isEmpty() && singer.isEmpty())) return null;
        return new Command(artist ? Action.SINGER : Action.SONG, title, singer);
    }

    static Command parse(String raw) {
        if (!safe(raw)) return null;
        String s = raw.trim().replaceAll("[。.!！?？,，]+$", "").trim().replaceAll(" +", " ");
        if (s.isEmpty()) return null;
        Action command;
        switch (s.toLowerCase(Locale.ROOT)) {
            case "next": case "next song": case "skip": case "skip song":
            case "下一首": case "下一曲": case "切歌": command = Action.NEXT; break;
            case "replay": case "restart song": case "重唱": case "重播": command = Action.REPLAY; break;
            case "volume up": case "louder": case "大声": case "大聲": case "音量加": command = Action.UP; break;
            case "volume down": case "quieter": case "小声": case "小聲": case "音量减": command = Action.DOWN; break;
            case "mute": case "静音": case "靜音": command = Action.MUTE; break;
            case "unmute": case "取消静音": case "取消靜音": command = Action.UNMUTE; break;
            case "pause": case "暂停": case "暫停": command = Action.PAUSE; break;
            case "resume": case "continue": case "继续播放": case "播放": command = Action.RESUME; break;
            case "original vocals": case "原唱": command = Action.ORIGINAL; break;
            case "accompaniment": case "backing track": case "伴唱": case "伴奏": command = Action.BACKING; break;
            default: return catalog(s);
        }
        return new Command(command, "", "");
    }

    private static Command catalog(String s) {
        Matcher m = Pattern.compile("^(?:(?:find |search for )?(?:singer|artist) |(?:找|搜索)?(?:歌星|歌手) *)(.+)$",
                                    Pattern.CASE_INSENSITIVE).matcher(s);
        if (m.matches()) return search(true, "", m.group(1).trim());
        m = Pattern.compile("^(?:(?:find |play )?songs by (.+)|(?:找|播放)?(.+?)的歌曲?)$",
                            Pattern.CASE_INSENSITIVE).matcher(s);
        if (m.matches()) return search(false, "", (m.group(1) == null ? m.group(2) : m.group(1)).trim());
        String body = s.replaceFirst("(?i)^(?:find |search for |play |(?:帮我|幫我)?(?:点歌|點歌|点|點|我要唱|播放|找歌|搜索) *)", "").trim();
        m = Pattern.compile("(?i)^(.+) by (.+)$").matcher(body);
        if (m.matches()) return search(false, m.group(1).trim(), m.group(2).trim());
        if (!s.equals(body)) {
            if (s.matches("^(帮我|幫我)?[点點].*")) {
                int split = body.indexOf('的');
                if (split > 0 && split < body.length()-1)
                    return search(false, body.substring(split+1).trim(), body.substring(0, split).trim());
            }
            return search(false, body, "");
        }
        return new Command(Action.CHOOSE, s, "");
    }
}
