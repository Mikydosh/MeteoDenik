package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkManager
import cz.utb.meteodenik.R
import cz.utb.meteodenik.prace.Planovac

private const val DEMO_MESTO = "Zlín"

@Composable
fun HistorieSekce(
    modifier: Modifier = Modifier,
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val tokUloh = remember(context) {
        WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkFlow(Planovac.JMENO_HISTORIE)
    }
    val ulohy by tokUloh.collectAsStateWithLifecycle(initialValue = emptyList())
    val stavUlohy = ulohy.firstOrNull()?.state?.name ?: "—"

    Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Button(
            onClick = { viewModel.nactiHistorii(DEMO_MESTO) },
            enabled = !stav.nacitaSe
        ) {
            Text(stringResource(R.string.historie_nacti))
        }
        Button(onClick = { Planovac.naplanujHistorii(context, DEMO_MESTO) }) {
            Text(stringResource(R.string.historie_naplanovat))
        }
        Text(stringResource(R.string.historie_stav_ulohy, stavUlohy))
        if (stav.nacitaSe) CircularProgressIndicator()
        if (stav.hodnoty.isNotEmpty()) {
            Text(stav.hodnoty.joinToString { "%.1f".format(it) })
        }
        stav.chyba?.let { Text(stringResource(R.string.historie_chyba, it)) }
    }
}