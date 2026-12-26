# Keep JavascriptInterface attributes and annotated bridge methods so WebView JS calls survive R8 obfuscation.
-keepattributes JavascriptInterface,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

-keepclassmembers class com.joshuaglenlee.trailtalk.ui.components.TrailTalkJsBridge {
    @android.webkit.JavascriptInterface <methods>;
}
