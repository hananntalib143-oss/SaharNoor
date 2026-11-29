package com.example.viewmodel

import android.content.Context
import com.example.data.local.PrefsDataStore
import com.example.data.local.SaharNoorDatabase
import com.example.data.remote.AiRepository
import com.example.data.remote.AladhanApi
import com.example.data.remote.HadithApi
import com.example.data.remote.PlacesApi
import com.example.data.remote.QuranApi

class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext
    val prefs = PrefsDataStore(appContext)
    val db = SaharNoorDatabase.getInstance(appContext)
    val aladhanApi = AladhanApi(db.contentDao())
    val quranApi = QuranApi(db.contentDao())
    val hadithApi = HadithApi()
    val placesApi = PlacesApi()
    val aiRepository = AiRepository()
}
