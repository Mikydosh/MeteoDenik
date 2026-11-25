package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import kotlin.random.Random

class HistorieZdroj @Inject constructor(
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {
    /** Main-safe: přepnutí vlákna dělá ta funkce, která blokuje, ne volající. */
    suspend fun tydenniHistorie(nazevMesta: String): List<Double> = withContext(ioDispatcher) {
        Log.d("Vlakna", "HistorieZdroj začátek: ${Thread.currentThread().name}")
        Thread.sleep(2000)   // simulace blokující knihovny třetí strany
        if (Random.nextInt(4) == 0) error("Historie není k dispozici")
        val hodnoty = List(7) { Random.nextDouble(-5.0, 28.0) }
        Log.d("Vlakna", "HistorieZdroj konec: ${Thread.currentThread().name}")
        hodnoty
    }
}