package cz.cvut.fel.zan.trive.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CountryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCountries(countries: List<CountryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserGrade(userGradeEntity: UserGradeEntity)

    @Query("SELECT * FROM userGrade WHERE id = :id")
    fun getUserGrade(id: Int): Flow<UserGradeEntity>

    @Query("SELECT * FROM country ORDER BY score DESC")
    fun getAllCountries(): Flow<List<CountryEntity>>

    @Query("SELECT * FROM country WHERE continent = :continent ORDER BY score DESC")
    fun getCountriesByContinent(continent: Continent): Flow<List<CountryEntity>>

    @Query("SELECT * FROM country WHERE visited = 1")
    fun getVisited(): Flow<List<CountryEntity>>

    @Query("SELECT * FROM country WHERE toVisit = 1")
    fun getToVisit(): Flow<List<CountryEntity>>

    @Query("SELECT country.score FROM country WHERE id = :id")
    fun getScore(id: Int): Double

    @Query("UPDATE country SET visited = 1 WHERE id = :id")
    suspend fun addVisited(id: Int)

    @Query("UPDATE country SET visited = 1 WHERE toVisit = 1")
    suspend fun visitedAllToVisit()

    @Query("UPDATE country SET toVisit = 1 WHERE id = :id")
    suspend fun addToVisit(id: Int)

    @Query("UPDATE country SET toVisit = 1 WHERE visited = 1")
    suspend fun toVisitAllVisited()

    @Query("UPDATE country SET visited = 0 WHERE id = :id")
    suspend fun removeVisited(id: Int)

    @Query("UPDATE country SET toVisit = 0 WHERE id = :id")
    suspend fun removeToVisit(id: Int)

    @Query("UPDATE country SET toVisit = 0")
    suspend fun removeAllToVisit()

    @Query("UPDATE country SET score = :score WHERE id = :id")
    suspend fun setScore(id: Int, score: Double)

    @Query("UPDATE country SET score = 0.0")
    suspend fun setScoreToZero()

    // City
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCities(countries: List<CityEntity>)

    @Query("SELECT * FROM city")
    fun getAllCities(): Flow<List<CityEntity>>

    @Query("UPDATE city SET temperature = :temperature WHERE id = :id")
    suspend fun setTemperature(id: Int, temperature: Double)
}