/* Speech codec experiment. JNI input uses modified UTF-8. This translation
 * targets the two Enc methods used by the lab's SpeechCfg test fixture. */
#include <jni.h>
#include <stddef.h>

extern void *malloc(size_t);
extern void free(void *);

static uint8_t next_byte(uint8_t *seed) {
    // The ARM implementation uses double arithmetic, with exact integer
    // intermediates, to reduce modulo 256 and truncate the scaled value.
    *seed = (uint8_t)(17 * *seed + 139);
    return *seed >> 1;
}

static void swap(uint8_t *left, uint8_t *right) {
    uint8_t value = *left;
    *left = *right;
    *right = value;
}

static void transform(uint8_t *data, size_t length) {
    uint8_t seed = (uint8_t)(15152 % 256);
    uint8_t state[256], mix[256];
    for (unsigned n = 0; n < 256; ++n) {
        mix[n] = next_byte(&seed);
        state[n] = next_byte(&seed);
    }

    uint8_t j = 0;
    // The reference stops before processing entry 255.
    for (unsigned n = 0; n < 255; ++n) {
        j += state[n] + mix[n];
        swap(&state[n], &state[j]);
    }
    uint8_t i = 0;
    j = 0;
    for (size_t n = 0; n < length; ++n) {
        ++i;
        j += state[i];
        swap(&state[i], &state[j]);
        data[n] ^= state[(uint8_t)(state[i] + state[j])];
    }
}

static int nibble(char c) {
    if (c >= '0' && c <= '9') return c - '0';
    if (c >= 'A' && c <= 'F') return c - 'A' + 10;
    return -1;
}

JNIEXPORT jstring JNICALL Java_sc_common_lib_Enc_enc(JNIEnv *env, jclass cls, jstring input) {
    (void)cls;
    if (!input) return NULL;
    jsize length = (*env)->GetStringUTFLength(env, input);
    if (length < 0 || length > 32767) return NULL;
    const char *text = (*env)->GetStringUTFChars(env, input, NULL);
    if (!text) return NULL;
    uint8_t *data = malloc(2 * (size_t)length + 1);
    if (data) {
        for (jsize i = 0; i < length; ++i) data[i] = (uint8_t)text[i];
    }
    (*env)->ReleaseStringUTFChars(env, input, text);
    if (!data) return NULL;

    transform(data, length);
    static const char hex[] = "0123456789ABCDEF";
    for (jsize i = length; i > 0; --i) {
        uint8_t value = data[i - 1];
        data[2 * i - 1] = hex[value & 15];
        data[2 * i - 2] = hex[value >> 4];
    }
    data[2 * length] = 0;
    jstring result = (*env)->NewStringUTF(env, (const char *)data);
    free(data);
    return result;
}

JNIEXPORT jstring JNICALL Java_sc_common_lib_Enc_dec(JNIEnv *env, jclass cls, jstring input) {
    (void)cls;
    if (!input) return NULL;
    jsize length = (*env)->GetStringUTFLength(env, input);
    if (length < 0 || length > 65534 || length % 2) return NULL;
    const char *text = (*env)->GetStringUTFChars(env, input, NULL);
    if (!text) return NULL;
    uint8_t *data = malloc((size_t)length / 2 + 1);
    if (data) {
        for (jsize i = 0; i < length; i += 2) {
            int high = nibble(text[i]);
            int low = nibble(text[i + 1]);
            if (high < 0 || low < 0) {
                free(data);
                data = NULL;
                break;
            }
            data[i / 2] = (uint8_t)((high << 4) | low);
        }
    }
    (*env)->ReleaseStringUTFChars(env, input, text);
    if (!data) return NULL;
    transform(data, length / 2);
    data[length / 2] = 0;
    jstring result = (*env)->NewStringUTF(env, (const char *)data);
    free(data);
    return result;
}
