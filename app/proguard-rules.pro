# AstroIntel production rules
-keep class swisseph.** { *; }
-dontwarn swisseph.**

# Hilt / Dagger
-dontwarn dagger.**
-keep class dagger.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
