package org.inandon.voice;

import android.app.AlertDialog;
import android.os.Handler;
import android.os.Looper;
import com.ktv.phone.vod.MyApplication;
import com.ktv.phone.vod.entity.Ksinger;
import com.ktv.phone.vod.entity.Ksong;
import com.ktv.phone.vod.websocket.WebSend;
import sc.ktv.external.db.SingerQuery;
import sc.ktv.external.db.SongQuery;
import java.util.*;

final class Catalog {
    private final Voice ui;
    private final long epoch;
    private final WebSend player;
    private final Handler main = new Handler(Looper.getMainLooper());

    Catalog(Voice ui, long epoch) {
        this.ui = ui;
        this.epoch = epoch;
        player = WebSend.getInstance();
    }

    private boolean connected() {
        if (!ui.visible()) return false;
        if (player != null && player == WebSend.getInstance() && player.checkConnection()
                && epoch == PlayerState.generation()) return true;
        ui.message("Connect to the player and try again.", "请连接点歌机后重试。");
        return false;
    }

    void preview(String text) {
        Command c = Command.parse(text);
        if (c == null) {
            ui.message("Enter a name or a command without : or |", "请键入名称或指令，不含 : 和 |");
            return;
        }
        if (!connected()) return;
        switch (c.action) {
            case SONG: case SINGER: query(c, 0); return;
            case CHOOSE:
                ui.dialog().setTitle(c.title)
                    .setItems(new String[]{ui.t("Songs","歌曲"),ui.t("Singers","歌星")}, (d,i) ->
                        query(i == 0 ? Command.search(false,c.title,"") : Command.search(true,"",c.title),0))
                    .setNeutralButton(ui.t("Edit","编辑"), (d,i) -> ui.edit(text)).show();
                return;
            default:
                String label = label(c.action);
                ui.dialog().setTitle(label).setMessage(text)
                    .setPositiveButton(ui.t("Confirm","确认"), (d,i) -> perform(c.action))
                    .setNeutralButton(ui.t("Edit","编辑"), (d,i) -> ui.edit(text)).show();
        }
    }

    private String label(Command.Action a) {
        switch (a) {
            case NEXT: return ui.t("Skip current song?","切歌？");
            case REPLAY: return ui.t("Replay song?","重唱？");
            case UP: return ui.t("Raise volume one step?","增大一级音量？");
            case DOWN: return ui.t("Lower volume one step?","降低一级音量？");
            case PAUSE: return ui.t("Pause?","暂停？");
            case RESUME: return ui.t("Resume?","继续播放？");
            case MUTE: return ui.t("Mute?","静音？");
            case UNMUTE: return ui.t("Unmute?","取消静音？");
            case ORIGINAL: return ui.t("Use original vocals?","切换到原唱？");
            case BACKING: return ui.t("Use backing track?","切换到伴唱？");
            default: throw new IllegalArgumentException();
        }
    }

    private void perform(Command.Action a) {
        if (!connected()) return;
        switch (PlayerState.decide(a, true)) {
            case UNKNOWN: ui.message("Player state unknown. Use the manual controls.", "状态未知，请使用手动控制。"); return;
            case ALREADY: ui.message("Already set.", "已设置。"); return;
            default: break;
        }
        switch (a) {
            case NEXT: player.sendNext(); break;
            case REPLAY: player.sendReplay(); break;
            case UP: player.sendVolUp(); break;
            case DOWN: player.sendVolDn(); break;
            case PAUSE: case RESUME: player.sendPause(); break;
            case MUTE: case UNMUTE: player.sendMute(); break;
            case ORIGINAL: case BACKING: player.sendYcBc(); break;
            default: throw new IllegalArgumentException();
        }
    }

    private static final int PAGE = 12;
    private void query(Command c, int offset) {
        if (c == null || !connected()) return;
        if (MyApplication.KARAOKETYPEQM) {
            ui.message("Use manual search on this player model.", "此机型请使用手动搜索。");
            return;
        }
        AlertDialog wait = ui.dialog().setMessage(ui.t("Searching…","正在搜索…")).show();
        Runnable timeout = () -> {
            if (!wait.isShowing()) return;
            wait.dismiss();
            if (ui.visible()) ui.message("Search timed out.", "搜索超时。");
        };
        main.postDelayed(timeout, 10000);
        WebSend.MsgCb callback = result -> main.post(() -> {
            main.removeCallbacks(timeout);
            if (!wait.isShowing()) return;
            wait.dismiss();
            if (!connected()) return;
            if (result == null || result.length < 2 || !(result[0] instanceof Integer)
                    || !(result[1] instanceof List)) {
                ui.message("Player could not complete the search.", "搜索失败。");
                return;
            }
            results(c, offset, (Integer)result[0], (List<?>)result[1]);
        });
        if (c.action == Command.Action.SINGER) {
            SingerQuery q = new SingerQuery();
            q.startIndex = offset;
            q.num = PAGE;
            q.name = c.singer;
            player.querySinger(q, callback);
        } else {
            SongQuery q = new SongQuery();
            q.startIndex = offset;
            q.number = PAGE;
            q.sortType = 4;
            q.songName = c.title;
            q.singer = c.singer;
            player.querySong(q, callback);
        }
    }

    private void results(Command c, int offset, int total, List<?> rows) {
        List<String> names = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        String term = (c.title + " " + c.singer).trim();
        for (Object row : rows) {
            if (c.action == Command.Action.SINGER && row instanceof Ksinger) {
                String name = ((Ksinger)row).getName();
                if (!Command.safe(name)) continue;
                names.add(name);
                actions.add(() -> query(Command.search(false, "", name), 0));
            } else if (c.action == Command.Action.SONG && row instanceof Ksong) {
                Ksong song = (Ksong)row;
                String id = song.getSONGBM();
                if (!Command.safe(id)) continue;
                String title = song.getSONGNAME() + "  ·  " + song.getSINGER();
                names.add(title);
                actions.add(() -> ui.dialog().setTitle(ui.t("Add to queue?","加入已点？"))
                    .setMessage(title).setPositiveButton(ui.t("Add","点歌"), (d,i) -> {
                        if (connected()) player.selectAdd(id, 0);
                    }).show());
            }
        }
        if (!names.isEmpty() && offset + rows.size() < total) {
            names.add(ui.t("More results…","更多结果…"));
            actions.add(() -> query(c, offset + rows.size()));
        }
        AlertDialog.Builder box = ui.dialog().setTitle(term + "  ·  " + total)
            .setNeutralButton(ui.t("Edit","编辑"), (d,i) -> ui.edit(term));
        if (names.isEmpty()) box.setMessage(ui.t("No matches.", "没有匹配的结果。"));
        else box.setItems(names.toArray(new String[0]), (d,i) -> {
            if (connected()) actions.get(i).run();
        });
        box.show();
    }
}
