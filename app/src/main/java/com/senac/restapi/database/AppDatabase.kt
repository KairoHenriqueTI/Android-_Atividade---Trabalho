package com.senac.restapi.database

import android.content.Context
import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [UserEntity::class, TripEntity::class, DestinationEntity::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun tripDao(): TripDao
    abstract fun destinationDao(): DestinationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val tripColumns = mutableSetOf<String>()
                db.query("PRAGMA table_info(trips)").use { cursor ->
                    val nameIndex = cursor.getColumnIndex("name")
                    while (cursor.moveToNext()) {
                        tripColumns.add(cursor.getString(nameIndex))
                    }
                }

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS trips_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        destino TEXT NOT NULL,
                        tipo TEXT NOT NULL,
                        dataInicio INTEGER NOT NULL,
                        dataFim INTEGER NOT NULL,
                        orcamento REAL NOT NULL
                    )
                    """.trimIndent()
                )

                if (tripColumns.containsAll(
                        listOf("id", "userId", "productTitle", "tripType", "startDate", "endDate", "productPrice")
                    )
                ) {
                    db.execSQL(
                        """
                        INSERT INTO trips_new (id, userId, destino, tipo, dataInicio, dataFim, orcamento)
                        SELECT id, userId, productTitle, tripType, startDate, endDate, productPrice
                        FROM trips
                        """.trimIndent()
                    )
                } else if (tripColumns.containsAll(
                        listOf("id", "userId", "destino", "tipo", "dataInicio", "dataFim", "orcamento")
                    )
                ) {
                    db.execSQL(
                        """
                        INSERT INTO trips_new (id, userId, destino, tipo, dataInicio, dataFim, orcamento)
                        SELECT id, userId, destino, tipo, dataInicio, dataFim, orcamento
                        FROM trips
                        """.trimIndent()
                    )
                }

                db.execSQL("DROP TABLE IF EXISTS trips")
                db.execSQL("ALTER TABLE trips_new RENAME TO trips")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "travelapp.db"
                )
                .addMigrations(MIGRATION_3_4)
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
