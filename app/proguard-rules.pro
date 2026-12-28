# opentxt — ProGuard/R8 rules.
# Keep line numbers so crash reports stay readable.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ---------------------------------------------------------------------------
# androidx.room — generated database classes
#
# The app has no Room code of its own, but play-services-ads pulls in
# androidx.work, and WorkManager opens its Room database from
# `androidx.startup.InitializationProvider`, i.e. before Application.onCreate.
#
# Room instantiates the generated `<Database>_Impl` class *reflectively*, with
# `Class.newInstance()`, so the class needs a public no-argument constructor
# that nothing calls directly. The rule room-runtime 2.2.5 ships —
#
#     -keep class * extends androidx.room.RoomDatabase
#
# — has no member part: it preserves the class and its name but lets R8 shrink
# the members. R8 then removes the constructor, `Class.newInstance()` throws
# InstantiationException, and the process dies at startup with
#
#     Failed to create an instance of androidx.work.impl.WorkDatabase
#
# before the first Activity exists — the app never opens. Keeping the members
# is what makes the reflective construction possible.
-keep class * extends androidx.room.RoomDatabase { *; }

# ---------------------------------------------------------------------------
# androidx.work — InputMerger implementations
#
# Same trap, one call site over. WorkRequest stores the merger as a class name
# and WorkManager brings it back with `Class.forName(name).newInstance()`
# (InputMerger.fromClassName), and work-runtime's own rule
#
#     -keep class * extends androidx.work.InputMerger
#
# again pins the name without the members. play-services-ads names
# ArrayCreatingInputMerger when it enqueues its offline ad work, so without
# this the throw is "Trouble instantiating InputMerger" instead of a startup
# crash — rarer, but the same defect.
-keep class * extends androidx.work.InputMerger { *; }
