#include <jni.h>
#include <whisper.h>
#include <memory>
#include <string>
#include <vector>

namespace {
void quiet(ggml_log_level, const char *, void *) {}
using Model = std::unique_ptr<whisper_context, decltype(&whisper_free)>;
// Java serializes inference and unloads the model after the idle timeout.
Model model(nullptr, whisper_free);
}

extern "C" JNIEXPORT void JNICALL
Java_org_inandon_voice_Offline_unload(JNIEnv *, jclass) { model.reset(); }

extern "C" JNIEXPORT jbyteArray JNICALL
Java_org_inandon_voice_Offline_decode(JNIEnv *env, jclass, jstring file, jshortArray input, jint lang) {
    try {
        if (!model) {
            whisper_log_set(quiet, nullptr);
            auto cfg = whisper_context_default_params();
            cfg.use_gpu = false;
            const char *path = env->GetStringUTFChars(file, nullptr);
            if (!path) return nullptr;
            model.reset(whisper_init_from_file_with_params(path, cfg));
            env->ReleaseStringUTFChars(file, path);
            if (!model) return nullptr;
        }
        int n = env->GetArrayLength(input);
        if (n <= 0 || n > 128000) return nullptr;
        std::vector<jshort> samples(n);
        env->GetShortArrayRegion(input, 0, n, samples.data());
        std::vector<float> pcm(n);
        for (int i = 0; i < n; ++i) pcm[i] = samples[i] / 32768.0f;
        auto p = whisper_full_default_params(WHISPER_SAMPLING_GREEDY);
        p.language = lang == 1 ? "zh" : lang == 2 ? "en" : "auto";
        p.n_threads = 3;
        p.no_context = true;
        p.no_timestamps = true;
        p.single_segment = true;
        p.translate = false;
        p.temperature_inc = 0;
        p.greedy.best_of = 1;
        p.max_tokens = 64;
        p.print_progress = p.print_realtime = p.print_timestamps = false;
        if (whisper_full(model.get(), p, pcm.data(), n) != 0) return nullptr;
        std::string text;
        for (int i = 0; i < whisper_full_n_segments(model.get()); ++i) {
            if (whisper_full_get_segment_no_speech_prob(model.get(), i) < 0.65f)
                text += whisper_full_get_segment_text(model.get(), i);
        }
        jbyteArray bytes = env->NewByteArray(text.size());
        if (bytes) env->SetByteArrayRegion(bytes, 0, text.size(), reinterpret_cast<const jbyte *>(text.data()));
        return bytes;
    } catch (...) {
        return nullptr;
    }
}
