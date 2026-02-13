package cz.cvut.fel.zan.trive.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [CountryEntity::class, UserGradeEntity::class, CityEntity::class], version = 3, exportSchema = false)
abstract class CountryDb: RoomDatabase() {

    abstract fun countryDao(): CountryDao

    companion object {
        @Volatile
        private var INSTANCE: CountryDb? = null

        fun getDb(
            context: Context,
        ): CountryDb{
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    CountryDb::class.java,
                    "country_database"
                )
                    .fallbackToDestructiveMigration()
                .build()
                .also{
                    INSTANCE = it
                }
            }
        }
    }
}