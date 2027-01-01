package org.inandon.voice;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import com.ktv.phone.vod.util.LogUtil;
import com.ktv.phone.vod.websocket.WebSend;
import java.io.*;
import java.net.SocketTimeoutException;
import java.nio.*;
import java.util.Arrays;
import java.util.concurrent.*;
import javax.net.ssl.SSLException;

public final class Voice {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORK = Executors.newSingleThreadExecutor();
    private static Voice current;
    // Authorization is session-only. Never save the token in the app's preferences.
    private static String authHost = "", authToken = "";
    private final View mic;
    private final Activity host;
    private final SharedPreferences settings;
    private final boolean english;
    private final long epoch = PlayerState.generation();
    private final Capture capture = new Capture();
    private final Runnable begin = this::start;
    private final ViewTreeObserver.OnWindowFocusChangeListener focus = focused -> {
        if (!focused) cancel();
    };
    private boolean started, discarded;
    private Transcriber recognizer;
    private AlertDialog progress;
    private final int mode, language;
    private final String url, model;

    private Voice(View v, Activity activity) {
        mic = v;
        host = activity;
        english = LogUtil.usesEnglish(host);
        settings = host.getSharedPreferences("voice.preview", Context.MODE_PRIVATE);
        mode = settings.getInt("mode", 0);
        language = settings.getInt("language", 0);
        url = settings.getString("endpoint", "");
        model = settings.getString("model", "whisper-1");
    }

    private static java.lang.ref.WeakReference<View> lastMic = new java.lang.ref.WeakReference<>(null);
    private static long lastUp;
    private boolean secondTap;

    static void endSession() {
        // Android may keep the process cached after the task is removed.
        if (current != null) current.cancel();
        lastMic.clear();
        authHost = "";
        authToken = "";
    }

    private static void settings(Activity activity, View mic) {
        lastMic.clear();
        if (current != null) current.cancel();
        new Voice(mic, activity).panel();
    }

    public static void install(Activity activity) {
        View mic = activity.findViewById(0x7f070241);
        if (mic == null) return;
        mic.setContentDescription(LogUtil.usesEnglish(activity)
                ? "Double tap for voice settings. Hold to speak." : "双击打开语音设置，按住说话");
        // Touch gestures are handled separately. Keep accessibility activation available.
        mic.setOnClickListener(v -> settings(activity, mic));
    }

    static void settings(Activity activity) {
        View mic = activity.findViewById(0x7f070241);
        settings(activity, mic == null ? activity.getWindow().getDecorView() : mic);
    }

    public static boolean touch(View v, MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
            if (current != null) current.cancel();
            Context context = v.getContext();
            while (!(context instanceof Activity) && context instanceof ContextWrapper)
                context = ((ContextWrapper)context).getBaseContext();
            if (!(context instanceof Activity)) return false;
            current = new Voice(v, (Activity)context);
            current.secondTap = lastMic.get() == v && e.getEventTime() - lastUp <= ViewConfiguration.getDoubleTapTimeout();
            lastMic.clear();
            v.getViewTreeObserver().addOnWindowFocusChangeListener(current.focus);
            if (current.mode != 0) MAIN.postDelayed(current.begin, 260);
            return true;
        }
        Voice session = current;
        if (session == null || v != session.mic) return true;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_UP:
                session.release(e.getEventTime());
                break;
            case MotionEvent.ACTION_MOVE:
                if (e.getX() < 0 || e.getY() < 0 || e.getX() >= v.getWidth() || e.getY() >= v.getHeight())
                    session.cancel();
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_CANCEL: session.cancel(); break;
        }
        return true;
    }

    String t(String en, String zh) { return english ? en : zh; }
    boolean visible() { return !host.isFinishing() && !host.isDestroyed() && mic.isAttachedToWindow(); }
    void message(String en, String zh) { Toast.makeText(host, t(en, zh), Toast.LENGTH_SHORT).show(); }
    AlertDialog.Builder dialog() {
        return new AlertDialog.Builder(host).setNegativeButton(android.R.string.cancel, null);
    }

    private void finishTouch() {
        MAIN.removeCallbacks(begin);
        if (mic.getViewTreeObserver().isAlive())
            mic.getViewTreeObserver().removeOnWindowFocusChangeListener(focus);
        mic.setAlpha(1);
        mic.setScaleX(1);
        mic.setScaleY(1);
    }

    private void cancel() {
        if (discarded) return;
        discarded = true;
        capture.done = true;
        finishTouch();
        if (current == this) current = null;
        if (recognizer != null) recognizer.cancel();
        if (progress != null) progress.dismiss();
    }

    private void start() {
        if (!visible() || !mic.hasWindowFocus()) { cancel(); return; }
        WebSend player = WebSend.getInstance();
        if (player == null || !player.checkConnection()) {
            cancel();
            message("Connect to the player before speaking.", "请先连接点歌机。");
            return;
        }
        if (host.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            cancel();
            host.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 2941);
            return;
        }
        started = true;
        mic.setScaleX(1.22f);
        mic.setScaleY(1.22f);
        mic.setAlpha(.75f);
        message(mode == 1 ? "Listening on device • Slide off to cancel" : "Listening for " + hostname(url) + " • Slide off to cancel",
                mode == 1 ? "本机听写中，滑出取消" : "录音中，将发送至 " + hostname(url) + "，滑出取消");
        WORK.execute(() -> {
            try {
                short[] samples = capture.read();
                MAIN.post(() -> captured(samples));
            } catch (IOException | RuntimeException e) {
                MAIN.post(() -> {
                    if (discarded) return;
                    cancel();
                    message("Microphone unavailable. Check permissions.", "无法录音，请检查麦克风权限。");
                });
            }
        });
    }

    private void release(long time) {
        finishTouch();
        if (started) capture.done = true;
        else {
            current = null;
            if (secondTap) {
                settings(host, mic);
            } else {
                lastUp = time;
                lastMic = new java.lang.ref.WeakReference<>(mic);
                if (mode == 0) message("Double tap the mic for voice settings.", "双击麦克风打开语音设置。");
            }
        }
    }

    private void captured(short[] samples) {
        if (discarded || !visible() || !mic.hasWindowFocus() || epoch != PlayerState.generation()) {
            cancel();
            return;
        }
        finishTouch();
        if (!Capture.audible(samples)) {
            cancel();
            message("Hold longer and speak clearly.", "请按住麦克风说话。");
        } else if (samples.length == Capture.MAX) {
            capture.done = true;
            dialog().setTitle(t("Eight-second limit", "已录满八秒"))
                .setMessage(mode == 1 ? t("Transcribe on device?", "在本机听写？")
                        : t("Send clip to ", "发送录音至 ") + hostname(url) + "?")
                .setPositiveButton(t("Use clip","使用录音"), (d,i) -> transcribe(samples,false))
                .setNegativeButton(t("Discard","丢弃"), (d,i) -> cancel())
                .setOnCancelListener(d -> cancel()).show();
        } else transcribe(samples, false);
    }

    private void transcribe(short[] samples, boolean test) {
        if (discarded || !visible() || (!test && epoch != PlayerState.generation())) { cancel(); return; }
        try {
            recognizer = mode == 1 ? new Offline(host) : new Server(url, model, url.equals(authHost) ? authToken : "");
        } catch (IOException e) { cancel(); message("Check server settings.", "请检查服务器设置。"); return; }
        String destination = mode == 1 ? t("On device","本机") : hostname(url);
        progress = dialog().setTitle(destination).setMessage(t("Transcribing…", "正在识别…"))
                .setNegativeButton(android.R.string.cancel, (d,i) -> cancel())
                .setOnCancelListener(d -> cancel()).show();
        long startTime = SystemClock.elapsedRealtime();
        WORK.execute(() -> {
            try {
                String text = recognizer.transcribe(test ? sample() : samples, language);
                long elapsed = SystemClock.elapsedRealtime() - startTime;
                MAIN.post(() -> {
                    if (discarded) return;
                    progress.dismiss();
                    if (current == this) current = null;
                    if (!visible()) return;
                    if (!Command.safe(text)) {
                        message("No clear speech. Please try again.", "未识别出清晰语音，请重试。");
                    } else if (test) {
                        dialog().setTitle(t("Test result","测试结果")).setMessage(text + "\n" + elapsed + " ms")
                            .setPositiveButton(android.R.string.ok,null).show();
                    } else new Catalog(this,epoch).preview(text);
                });
            } catch (IOException | RuntimeException | LinkageError e) {
                MAIN.post(() -> {
                    if (discarded) return;
                    cancel();
                    if (!visible()) return;
                    String detail = e.getMessage();
                    if (mode == 1) message("Local model unavailable. Check free space.", "无法加载本机模型，请检查空间。");
                    else if (e instanceof SSLException) message("Server certificate or TLS error.", "服务器证书或 TLS 错误。");
                    else if (e instanceof SocketTimeoutException) message("Voice server timed out.", "语音服务器超时。");
                    else if ("response".equals(detail)) message("No usable transcript.", "未收到有效文本。");
                    else if (detail != null && detail.matches("HTTP [0-9]{3}"))
                        message(detail + " • Check model and credentials.", detail + " • 请检查模型和密钥。");
                    else message("Cannot reach voice server.", "无法连接语音服务器。");
                });
            } finally {
                if (samples != null) Arrays.fill(samples, (short)0);
            }
        });
    }

    private short[] sample() throws IOException {
        try (DataInputStream input = new DataInputStream(host.getAssets().open("voice/test.pcm"))) {
            byte[] data = new byte[(int)input.available()];
            input.readFully(data);
            short[] pcm = new short[data.length/2];
            ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(pcm);
            return pcm;
        }
    }

    private static String hostname(String endpoint) {
        return android.net.Uri.parse(endpoint).getHost();
    }

    private LinearLayout column() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(20 * host.getResources().getDisplayMetrics().density);
        box.setPadding(pad, 8, pad, 4);
        return box;
    }

    private EditText input(LinearLayout box, String hint, String text) {
        EditText field = new EditText(host);
        field.setSingleLine();
        field.setHint(hint);
        field.setText(text);
        field.setSaveEnabled(false);
        box.addView(field);
        return field;
    }

    private TextView label(LinearLayout box, String text) {
        TextView label = new TextView(host);
        label.setText(text);
        label.setTypeface(null, android.graphics.Typeface.BOLD);
        label.setPadding(0, (int)(8 * host.getResources().getDisplayMetrics().density), 0, 0);
        box.addView(label);
        return label;
    }

    private Spinner options(LinearLayout box, String[] rows, int index) {
        Spinner spinner = new Spinner(host);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(host,android.R.layout.simple_spinner_item,rows);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(index);
        box.addView(spinner);
        return spinner;
    }

    private void panel() {
        LinearLayout box = column();
        ScrollView scroll = new ScrollView(host);
        scroll.addView(box);
        TextView tip = new TextView(host);
        tip.setText(t("Double tap the mic for settings. Hold to speak and slide away to cancel.",
            "双击麦克风打开设置，按住说话，滑出取消。"));
        box.addView(tip);
        RadioGroup provider = new RadioGroup(host);
        String[] names = {t("Voice off","关闭语音"), t("On device · Whisper Tiny","本机 · Whisper Tiny"),
                t("My HTTPS server","我的 HTTPS 服务器")};
        for (String name : names) {
            RadioButton option = new RadioButton(host);
            option.setId(View.generateViewId());
            option.setText(name);
            provider.addView(option);
        }
        box.addView(provider);
        TextView langLabel = label(box, t("Speech language", "识别语言"));
        Spinner lang = options(box,new String[]{t("Auto language","自动语言"),"中文 · Mandarin","English"},language);
        LinearLayout remote = new LinearLayout(host);
        remote.setOrientation(LinearLayout.VERTICAL);
        box.addView(remote);
        TextView info = new TextView(host);
        info.setText(t("Each finished recording goes to this server. The operator controls retention.",
                "每次录音完成后将发给此服务器。录音保存由服务器管理。"));
        remote.addView(info);
        label(remote,t("Transcription URL","语音识别地址"));
        EditText endpoint = input(remote,"https://…/v1/audio/transcriptions",url);
        endpoint.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        label(remote,t("Model ID","模型名称"));
        EditText modelId = input(remote,t("Model ID","模型名称"),model);
        label(remote,t("Bearer token · optional, session only","令牌 · 可选，仅本次会话"));
        EditText token = input(remote,t("Bearer token · session only","令牌 · 仅本次会话"),"");
        token.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        if (url.equals(authHost)) token.setText(authToken);
        endpoint.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void afterTextChanged(android.text.Editable s) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) { token.setText(""); }
        });
        Button test = new Button(host);
        test.setText(t("Save & test with sample audio","保存并用样本测试"));
        box.addView(test);
        provider.setOnCheckedChangeListener((group, id) -> {
            int pos = group.indexOfChild(group.findViewById(id));
            remote.setVisibility(pos == 2 ? View.VISIBLE : View.GONE);
            langLabel.setVisibility(pos == 0 ? View.GONE : View.VISIBLE);
            lang.setVisibility(pos == 0 ? View.GONE : View.VISIBLE);
            test.setVisibility(pos == 0 ? View.GONE : View.VISIBLE);
        });
        provider.check(provider.getChildAt(mode).getId());
        AlertDialog panel = dialog().setTitle(t("Voice settings","语音设置")).setView(scroll)
            .setPositiveButton(t("Save","保存"),null)
            .setNeutralButton(t("Type instead","键入指令"),(d,i) -> edit("")).show();
        View.OnClickListener save = clicked -> {
            int choice = provider.indexOfChild(provider.findViewById(provider.getCheckedRadioButtonId()));
            String address = endpoint.getText().toString().trim();
            String id = modelId.getText().toString().trim();
            String key = token.getText().toString().trim();
            if (choice == 2) {
                try { new Server(address,id,key); }
                catch (IOException e) {
                    message("Enter a full HTTPS endpoint, model and valid optional token.", "请填写 HTTPS 地址、模型和有效令牌。");
                    return;
                }
            }
            authHost = choice == 2 ? address : "";
            authToken = choice == 2 ? key : "";
            SharedPreferences.Editor prefs = settings.edit().putInt("mode",choice).putInt("language",lang.getSelectedItemPosition());
            if (choice == 2) prefs.putString("endpoint",address).putString("model",id);
            prefs.apply();
            panel.dismiss();
            if (clicked == test && choice != 0) {
                current = new Voice(mic,host);
                current.transcribe(null,true);
            } else if (choice != 0) message("Hold the mic to speak.", "按住麦克风说话。");
        };
        panel.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(save);
        test.setOnClickListener(save);
    }

    void edit(String text) {
        LinearLayout box = column();
        EditText field = input(box,t("Song, singer or command","歌名、歌星或指令"),text);
        dialog().setTitle(t("Search or control","搜索或控制"))
            .setView(box).setPositiveButton(t("Preview","预览"),(d,i) ->
                new Catalog(this,epoch).preview(field.getText().toString())).show();
    }
}
