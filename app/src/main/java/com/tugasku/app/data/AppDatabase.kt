package com.tugasku.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CourseEntity::class,
        TaskEntity::class,
        SubtaskEntity::class,
        ReminderEntity::class,
        ClassScheduleEntity::class,
        ClassStatusEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun taskDao(): TaskDao
    abstract fun subtaskDao(): SubtaskDao
    abstract fun reminderDao(): ReminderDao
    abstract fun scheduleDao(): ScheduleDao

    companion object {
        // Migrasi dari versi 1: tambah kode/dosen mata kuliah, sub-tugas,
        // jadwal kuliah, dan status harian. Data lama tetap aman.
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE courses ADD COLUMN code TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE courses ADD COLUMN lecturer TEXT")

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `subtasks` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`taskId` INTEGER NOT NULL, " +
                        "`title` TEXT NOT NULL, " +
                        "`isDone` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`taskId`) REFERENCES `tasks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_subtasks_taskId` ON `subtasks` (`taskId`)")

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `class_schedules` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`courseId` INTEGER NOT NULL, " +
                        "`weekday` INTEGER NOT NULL, " +
                        "`startMinutes` INTEGER NOT NULL, " +
                        "`endMinutes` INTEGER NOT NULL, " +
                        "`room` TEXT NOT NULL, " +
                        "`lecturer` TEXT, " +
                        "`remindMinutes` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`courseId`) REFERENCES `courses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_class_schedules_courseId` " +
                        "ON `class_schedules` (`courseId`)",
                )

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `class_statuses` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`scheduleId` INTEGER NOT NULL, " +
                        "`date` TEXT NOT NULL, " +
                        "`status` TEXT NOT NULL, " +
                        "FOREIGN KEY(`scheduleId`) REFERENCES `class_schedules`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)",
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_class_statuses_scheduleId_date` " +
                        "ON `class_statuses` (`scheduleId`, `date`)",
                )
            }
        }

        // Migrasi dari versi 2: simpan SKS dan kelas dari impor KRS.
        // Kolom baru punya nilai default, jadi mata kuliah lama tetap aman.
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE courses ADD COLUMN sks INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE courses ADD COLUMN section TEXT NOT NULL DEFAULT ''")
            }
        }

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "tugasku.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
    }
}
