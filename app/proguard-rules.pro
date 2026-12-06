# Retrofit / OkHttp / Gson 默认规则，本项目未开启混淆，仅保留占位
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.rongchengyishu.his.data.model.** { *; }
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}