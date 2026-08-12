#include <jni.h>
#include <string>
#include <android/log.h>

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "native-lib", __VA_ARGS__)

extern "C" JNIEXPORT jboolean JNICALL
Java_com_example_offlineassistant_NativeInterface_initModel(JNIEnv* env, jobject /* this */, jstring modelDir) {
    const char* dir = env->GetStringUTFChars(modelDir, 0);
    LOGI("initModel called with dir=%s", dir);
    // Placeholder: initialize llama.cpp or other runtime here using dir
    env->ReleaseStringUTFChars(modelDir, dir);
    return JNI_TRUE;
}
