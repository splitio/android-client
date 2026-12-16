# Please include these rules in your project
# in order to make Split code work properly when
# using proguard
-dontwarn android.test.**
-dontwarn org.junit.**
-dontwarn com.google.common.**
-keep class io.split.android.client.utils.deserializer.EventDeserializer { *; }
-keep class io.split.android.client.dtos.** { *; }
-keep class io.split.android.client.storage.db.** { *; }
# AGP 9 strict full mode requires explicit constructor retention for Room databases.
-keep class io.split.android.client.storage.db.** extends androidx.room.RoomDatabase {
    <init>();
}
# WorkManager 2.7.1 also creates its generated Room database reflectively.
-keep class androidx.work.impl.WorkDatabase_Impl {
    <init>();
}
-keep class io.split.android.client.service.sseclient.EventStreamParser { *; }
-keep class io.split.android.client.service.sseclient.SseAuthToken { *; }
-keep class io.split.android.client.service.sseclient.SseJwtToken { *; }
-keep class io.split.android.client.service.sseclient.SseAuthenticationResponse { *; }
-keep class io.split.android.client.service.sseclient.notifications.** { *; }
-keepattributes Signature
-keepattributes MethodParameters
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-dontwarn java.beans.BeanInfo
-dontwarn java.beans.FeatureDescriptor
-dontwarn java.beans.IntrospectionException
-dontwarn java.beans.Introspector
-dontwarn java.beans.PropertyDescriptor

##---------------Begin: proguard configuration for Gson  ----------
# Gson uses generic type information stored in a class file when working with fields. Proguard
# removes such information by default, so configure it to keep all of it.
-keepattributes Signature

# Preserve method parameter names so consumers see actual parameter names instead of s0, s1, s2, etc.
-keepattributes MethodParameters

# For using GSON @Expose annotation
-keepattributes *Annotation*

# Gson specific classes
-dontwarn sun.misc.**
#-keep class com.google.gson.stream.** { *; }

# Application classes that will be serialized/deserialized over Gson
-keep class com.google.gson.examples.android.model.** { <fields>; }

# Prevent proguard from stripping interface information from TypeAdapter, TypeAdapterFactory,
# JsonSerializer, JsonDeserializer instances (so they can be used in @JsonAdapter)
-keep class * extends com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Prevent R8 from leaving Data object members always null
-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName <fields>;
}

# Retain generic signatures of TypeToken and its subclasses with R8 version 3.0 and higher.
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken
##---------------End: proguard configuration for Gson  ----------
