#include <jni.h>

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM *vm, void *reserved) {
    return JNI_VERSION_1_6;
}

JNIEXPORT void JNICALL JNI_OnUnload(JavaVM *vm, void *reserved) {}

JNIEXPORT void JNICALL Java_sc_common_lib_ScHw_hwInit(
        JNIEnv *env, jobject receiver, jint isTraditional) {}

JNIEXPORT void JNICALL Java_sc_common_lib_ScHw_hwTouchMove(
        JNIEnv *env, jobject receiver, jint xPos, jint yPos) {}

JNIEXPORT void JNICALL Java_sc_common_lib_ScHw_hwTouchUp(
        JNIEnv *env, jobject receiver) {}

JNIEXPORT void JNICALL Java_sc_common_lib_ScHw_hwResetTouch(
        JNIEnv *env, jobject receiver) {}

JNIEXPORT jstring JNICALL Java_sc_common_lib_ScHw_hwRecognize(
        JNIEnv *env, jobject receiver, jint count) {
    // The recognizer has no candidates. Return a valid Java string.
    static const jchar empty[] = {0};
    return (*env)->NewString(env, empty, 0);
}
