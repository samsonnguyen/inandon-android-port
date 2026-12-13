#include <jni.h>
#include <assert.h>
#include <stdio.h>
#include <string.h>

extern void Java_sc_common_lib_ScHw_hwInit(JNIEnv *, jobject, jint);
extern void Java_sc_common_lib_ScHw_hwTouchMove(JNIEnv *, jobject, jint, jint);
extern void Java_sc_common_lib_ScHw_hwTouchUp(JNIEnv *, jobject);
extern void Java_sc_common_lib_ScHw_hwResetTouch(JNIEnv *, jobject);
extern jstring Java_sc_common_lib_ScHw_hwRecognize(JNIEnv *, jobject, jint);

static char token;
static const jchar *expected;
static jsize expected_length;

static jstring check_string(JNIEnv *env, const jchar *chars, jsize length) {
    assert(chars != NULL && length == expected_length);
    if (length) assert(memcmp(chars, expected, length * sizeof(*chars)) == 0);
    return (jstring)&token;
}

static void recognize(JNIEnv *env, jint count, const jchar *units, jsize length) {
    expected = units;
    expected_length = length;
    assert(Java_sc_common_lib_ScHw_hwRecognize(env, NULL, count) == (jstring)&token);
}

int main(void) {
    static const struct JNINativeInterface table = {.NewString = check_string};
    static const jchar person[] = {0x4eba, 0x4e2a, 0x4f1a, 0x5168, 0x4eca};
    static const int strokes[2][5][2] = {
        {{62,21}, {59,40}, {54,57}, {44,76}, {30,94}},
        {{59,48}, {68,59}, {78,74}, {89,88}, {99,95}}
    };
    JNIEnv env = &table;
    assert(JNI_OnLoad(NULL, NULL) == JNI_VERSION_1_6);
    for (jint mode = 0; mode <= 1; mode++) {
        Java_sc_common_lib_ScHw_hwInit(&env, NULL, mode);
        Java_sc_common_lib_ScHw_hwResetTouch(&env, NULL);
        for (int s = 0; s < 2; ++s) {
            for (int p = 0; p < 5; ++p)
                Java_sc_common_lib_ScHw_hwTouchMove(&env, NULL, strokes[s][p][0], strokes[s][p][1]);
            Java_sc_common_lib_ScHw_hwTouchUp(&env, NULL);
        }
        recognize(&env, 5, person, 5);
        recognize(&env, 1, NULL, 0);
        Java_sc_common_lib_ScHw_hwResetTouch(&env, NULL);
        recognize(&env, 0, NULL, 0);
    }
    JNI_OnUnload(NULL, NULL);
    puts("All seven JNI exports passed under ARM64 emulation.");
}
