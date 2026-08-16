# =====================================================================
#  APLIKASI    : Task Reminder UNSIA
#  Name        : Adi Tri Mukti
#  NIM         : 230401010146
#  Kelas       : IF701
# =====================================================================
-keep class id.ac.unsia.taskreminder.data.** { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase { <init>(...); }
