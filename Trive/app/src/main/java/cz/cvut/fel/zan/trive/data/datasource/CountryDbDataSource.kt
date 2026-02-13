package cz.cvut.fel.zan.trive.data.datasource

import cz.cvut.fel.zan.trive.data.db.CityEntity
import cz.cvut.fel.zan.trive.data.db.Continent
import cz.cvut.fel.zan.trive.data.db.CountryDao
import cz.cvut.fel.zan.trive.data.db.CountryEntity
import cz.cvut.fel.zan.trive.data.db.UserGradeEntity
import cz.cvut.fel.zan.trive.data.local.City
import cz.cvut.fel.zan.trive.data.local.Country
import cz.cvut.fel.zan.trive.data.local.UserGrade
import cz.cvut.fel.zan.trive.ui.viewmodels.gradeEditor.UserGradeUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CountryDbDataSource (
    private val countryDao: CountryDao,
) {
    suspend fun insertCountries(countries: List<Country>) {
        countryDao.insertCountries(
            countries
                .map { country -> country.toCountryEntity() }
        );
    }

    suspend fun insertUserGrade(userGrade: UserGrade){
        countryDao.insertUserGrade(userGrade.toUserGradeEntity());
    }

    fun getUserGrade(): Flow<UserGrade>{
        return countryDao.getUserGrade(1).map{ entity -> entity.toUserGrade()};
    }

    fun getAllCountries(): Flow<List<Country>> {
        return countryDao.getAllCountries()
            .map { entities -> entities
                    .map { entity -> entity
                            .toCountry()
                    }
            };
    }

    fun getCountriesByContinent(continent: Continent): Flow<List<Country>> {
        return countryDao.getCountriesByContinent(continent)
            .map { entities -> entities
                    .map { entity -> entity
                            .toCountry()
                    }
            };
    }

    fun getVisited(): Flow<List<Country>> {
        return countryDao.getVisited()
            .map { entities -> entities
                .map { entity -> entity
                    .toCountry() }};
    }

    fun getToVisit(): Flow<List<Country>> {
        return countryDao.getToVisit()
            .map { entities -> entities
                .map { entity -> entity
                    .toCountry() }};
    }

    suspend fun addVisited(id: Int) {
        countryDao.addVisited(id);
    }

    suspend fun visitedAllToVisit() {
        countryDao.visitedAllToVisit()
    }

    suspend fun addToVisit(id: Int) {
        countryDao.addToVisit(id);
    }

    suspend fun toVisitAllVisited() {
        countryDao.toVisitAllVisited()
    }

    suspend fun removeVisited(id: Int) {
        countryDao.removeVisited(id);
    }

    suspend fun removeToVisit(id: Int) {
        countryDao.removeToVisit(id);
    }

    suspend fun removeAllToVisit() {
        countryDao.removeAllToVisit();
    }

    suspend fun setScore(id: Int, score: Double) {
        countryDao.setScore(id, score);
    }

    suspend fun setScoreToZero() {
        countryDao.setScoreToZero();
    }

    // City
    suspend fun insertCities(cities: List<City>){
        countryDao.insertCities(
           cities.map { city -> city.toCityEntity() }
        );
    }

    fun getAllCities(): Flow<List<City>>{
        return countryDao.getAllCities().map {
            entities -> entities.map {
                centity -> centity.toCity()
            }
        };
    }

    suspend fun setTemperature(id: Int, temperature: Double) {
        countryDao.setTemperature(id, temperature);
    }
}

fun CountryEntity.toCountry(): Country {
    return Country(
        id = id,
        name = name,
        continent = continent,
        imageId = imageId,
        visited = visited,
        toVisit = toVisit,
        score = score,
        popDensity = popDensity,
        safety = safety,
        foodPrice = foodPrice,
        knowEnglish = knowEnglish,
        safeWater = safeWater,
    );
}

fun Country.toCountryEntity(): CountryEntity {
    return CountryEntity(
        id = id,
        name = name,
        continent = continent,
        imageId = imageId,
        visited = visited,
        toVisit = toVisit,
        score = score,
        popDensity = popDensity,
        safety = safety,
        foodPrice = foodPrice,
        knowEnglish = knowEnglish,
        safeWater = safeWater,
    );
}

fun UserGradeEntity.toUserGrade(): UserGrade {
    return UserGrade(
        popDensity = popDensity,
        popDensityImpor = popDensityImpor,
        safety = safety,
        safetyImpor = safetyImpor,
        foodPrice = foodPrice,
        foodPriceImpor = foodPriceImpor,
        knowEnglish = knowEnglish,
        knowEnglishImpor = knowEnglishImpor,
        safeWater = safeWater,
        safeWaterImpor = safeWaterImpor,
    );
}

fun UserGrade.toUserGradeEntity(): UserGradeEntity {
    return UserGradeEntity(
        id = 1,
        popDensity = popDensity,
        popDensityImpor = popDensityImpor,
        safety = safety,
        safetyImpor = safetyImpor,
        foodPrice = foodPrice,
        foodPriceImpor = foodPriceImpor,
        knowEnglish = knowEnglish,
        knowEnglishImpor = knowEnglishImpor,
        safeWater = safeWater,
        safeWaterImpor = safeWaterImpor,
    );
}

fun UserGrade.toUserGradeUiState(): UserGradeUiState{
    return UserGradeUiState(
        popDensity = popDensity.toString(),
        popDensityImpor = popDensityImpor.toString(),
        safety = safety.toString(),
        safetyImpor = safetyImpor.toString(),
        foodPrice = foodPrice.toString(),
        foodPriceImpor = foodPriceImpor.toString(),
        knowEnglish = knowEnglish.toString(),
        knowEnglishImpor = knowEnglishImpor.toString(),
        safeWater = safeWater.toString(),
        safeWaterImpor = safeWaterImpor.toString(),
    )
}

fun CityEntity.toCity(): City{
    return City(
        id = id,
        name = name,
        latitude = latitude,
        longitude = longitude,
        temperature = temperature,
        imageId = imageId,
    )
}

fun City.toCityEntity(): CityEntity{
    return CityEntity(
        id = id,
        name = name,
        latitude = latitude,
        longitude = longitude,
        temperature = temperature,
        imageId = imageId,
    )
}