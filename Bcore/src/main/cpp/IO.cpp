//
// Created by Milk on 4/10/21.
//

#include "IO.h"
#include "Log.h"
#include <cstring>
#include <cstdlib>
#include <mutex>

jmethodID getAbsolutePathMethodId;

list<IO::RelocateInfo> relocate_rule;
static std::mutex relocate_mutex;

char *replace(const char *str, const char *src, const char *dst) {
    if (!str || !src || !dst || !*src) return nullptr;
    std::string result(str);
    const size_t src_len = strlen(src);
    const size_t dst_len = strlen(dst);
    size_t pos = 0;
    while ((pos = result.find(src, pos)) != std::string::npos) {
        result.replace(pos, src_len, dst);
        pos += dst_len;
    }
    char *buffer = static_cast<char *>(malloc(result.size() + 1));
    if (buffer) memcpy(buffer, result.c_str(), result.size() + 1);
    return buffer;
}

const char *IO::redirectPath(const char *__path) {
    if (!__path) return nullptr;
    std::lock_guard<std::mutex> guard(relocate_mutex);
    list<IO::RelocateInfo>::iterator iterator;
    for (iterator = relocate_rule.begin(); iterator != relocate_rule.end(); ++iterator) {
        const IO::RelocateInfo &info = *iterator;
        if (strstr(__path, info.targetPath.c_str()) && !strstr(__path, "/blackbox/")) {
            char *ret = replace(__path, info.targetPath.c_str(), info.relocatePath.c_str());
            // ALOGD("redirectPath %s  => %s", __path, ret);
            return ret ? ret : __path;
        }
    }
    return __path;
}

jstring IO::redirectPath(JNIEnv *env, jstring path) {
//    const char * pathC = env->GetStringUTFChars(path, JNI_FALSE);
//    const char *redirect = redirectPath(pathC);
//    env->ReleaseStringUTFChars(path, pathC);
//    return env->NewStringUTF(redirect);
    return BoxCore::redirectPathString(env, path);
}

jobject IO::redirectPath(JNIEnv *env, jobject path) {
//    auto pathStr =
//            reinterpret_cast<jstring>(env->CallObjectMethod(path, getAbsolutePathMethodId));
//    jstring redirect = redirectPath(env, pathStr);
//    jobject file = env->NewObject(fileClazz, fileNew, redirect);
//    env->DeleteLocalRef(pathStr);
//    env->DeleteLocalRef(redirect);
    return BoxCore::redirectPathFile(env, path);
}

void IO::addRule(const char *targetPath, const char *relocatePath) {
    if (!targetPath || !*targetPath || !relocatePath) return;
    std::lock_guard<std::mutex> guard(relocate_mutex);
    IO::RelocateInfo info{};
    info.targetPath = targetPath;
    info.relocatePath = relocatePath;
    relocate_rule.push_back(info);
}

void IO::init(JNIEnv *env) {
    jclass tmpFile = env->FindClass("java/io/File");
    getAbsolutePathMethodId = env->GetMethodID(tmpFile, "getAbsolutePath", "()Ljava/lang/String;");
}
