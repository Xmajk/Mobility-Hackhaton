package cz.cvut.fel.zan.trive

import android.content.Context
import cz.cvut.fel.zan.trive.data.db.CountryDb

object AppContainer {
    lateinit var countryDb: CountryDb
        private set

    fun init(context: Context){
        countryDb = CountryDb.getDb(context)
    }
}