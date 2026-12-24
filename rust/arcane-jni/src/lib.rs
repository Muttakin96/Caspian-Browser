use jni::JNIEnv;
use jni::objects::JClass;
use jni::sys::{jint, jstring};

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_revivelabs_arcanebrowser_nativecore_NativeCoreBridge_nativeApiVersion(
    _env: JNIEnv<'_>,
    _class: JClass<'_>,
) -> jint {
    arcane_core::NATIVE_API_VERSION as jint
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_revivelabs_arcanebrowser_nativecore_NativeCoreBridge_nativeCoreName(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    match env.new_string(arcane_core::CORE_NAME) {
        Ok(value) => value.into_raw(),
        Err(_) => std::ptr::null_mut(),
    }
}
