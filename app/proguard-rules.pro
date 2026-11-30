# opentxt — ProGuard/R8 rules.
# The app has no reflection-based code, so the defaults are enough.
# Keep line numbers so crash reports stay readable.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
