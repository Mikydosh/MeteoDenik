package cz.utb.meteodenik.prace

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object Planovac {
    const val JMENO_DENNI_AKTUALIZACE = "denni-aktualizace"

    fun naplanujDenniAktualizaci(context: Context) {
        val podminky = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()
        val pozadavek = PeriodicWorkRequestBuilder<AktualizaceWorker>(15, TimeUnit.MINUTES)
            .setConstraints(podminky)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag("meteo")
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            JMENO_DENNI_AKTUALIZACE,
            ExistingPeriodicWorkPolicy.UPDATE,
            pozadavek
        )
    }

    fun aktualizujHned(context: Context) {
        val pozadavek = OneTimeWorkRequestBuilder<AktualizaceWorker>()
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .addTag("meteo")
            .build()
        WorkManager.getInstance(context).enqueue(pozadavek)
    }
}