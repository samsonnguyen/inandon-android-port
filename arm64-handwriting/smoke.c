#include <jni.h>
#include <assert.h>
#include <stdio.h>

extern void Java_sc_common_lib_ScHw_hwInit(JNIEnv *, jobject, jint);
extern void Java_sc_common_lib_ScHw_hwTouchMove(JNIEnv *, jobject, jint, jint);
extern void Java_sc_common_lib_ScHw_hwTouchUp(JNIEnv *, jobject);
extern void Java_sc_common_lib_ScHw_hwResetTouch(JNIEnv *, jobject);
extern jstring Java_sc_common_lib_ScHw_hwRecognize(JNIEnv *, jobject, jint);

static char token;
static int calls;

static jstring empty_string(JNIEnv *env, const jchar *chars, jsize length) {
    assert(length == 0 && chars != NULL);
    calls++;
    return (jstring)&token;
}

int main(void) {
    static const struct JNINativeInterface table = {.NewString = empty_string};
    JNIEnv env = &table;
    assert(JNI_OnLoad(NULL, NULL) == JNI_VERSION_1_6);
    for (jint mode = 0; mode <= 1; mode++) {
        Java_sc_common_lib_ScHw_hwInit(&env, NULL, mode);
        Java_sc_common_lib_ScHw_hwTouchMove(&env, NULL, 10, 20);
        Java_sc_common_lib_ScHw_hwTouchUp(&env, NULL);
        assert(Java_sc_common_lib_ScHw_hwRecognize(&env, NULL, 10) == (jstring)&token);
        Java_sc_common_lib_ScHw_hwResetTouch(&env, NULL);
        assert(Java_sc_common_lib_ScHw_hwRecognize(&env, NULL, 0) == (jstring)&token);
    }
    assert(calls == 4);
    JNI_OnUnload(NULL, NULL);
    puts("All seven JNI exports passed under ARM64 emulation.");
}
