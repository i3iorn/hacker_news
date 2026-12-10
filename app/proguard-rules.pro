# Keep line length and style consistent
-keepattributes *Annotation*

# Keep the entry point activities referenced from the manifest.
-keep class dev.schrammel.hackernews.MainActivity { *; }

# Keep Story model fields accessed reflectively via JSON keys.
-keep class dev.schrammel.hackernews.api.Story { *; }

# Keep R8 from removing unused but referenced Android view constructors.
-keepclassmembers class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}
