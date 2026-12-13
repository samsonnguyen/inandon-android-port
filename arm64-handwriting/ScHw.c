#include <jni.h>
#include "port/engine.h"

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM *vm, void *reserved) {
    hw_init(0);
    return JNI_VERSION_1_6;
}

JNIEXPORT void JNICALL JNI_OnUnload(JavaVM *vm, void *reserved) {
    hw_reset();
}

JNIEXPORT void JNICALL Java_sc_common_lib_ScHw_hwInit(JNIEnv *env, jobject receiver, jint mode) {
    hw_init(mode);
}

JNIEXPORT void JNICALL Java_sc_common_lib_ScHw_hwTouchMove(JNIEnv *env, jobject receiver, jint x, jint y) {
    hw_point(x, y);
}

JNIEXPORT void JNICALL Java_sc_common_lib_ScHw_hwTouchUp(JNIEnv *env, jobject receiver) {
    hw_point(-1, 0);
}

JNIEXPORT void JNICALL Java_sc_common_lib_ScHw_hwResetTouch(JNIEnv *env, jobject receiver) {
    hw_reset();
}

JNIEXPORT jstring JNICALL Java_sc_common_lib_ScHw_hwRecognize(JNIEnv *env, jobject receiver, jint count) {
    jchar candidates[24];
    unsigned length = hw_candidates(candidates, count);
    return (*env)->NewString(env, candidates, length);
}
