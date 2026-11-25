package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R

private const val DEMO_MESTO = "Zlín"

@Composable
fun HistorieSekce(
    modifier: Modifier = Modifier,
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()
    Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Button(
            onClick = { viewModel.nactiHistorii(DEMO_MESTO) },
            enabled = !stav.nacitaSe
        ) {
            Text(stringResource(R.string.historie_nacti))
        }
        if (stav.nacitaSe) CircularProgressIndicator()
        if (stav.hodnoty.isNotEmpty()) {
            Text(stav.hodnoty.joinToString { "%.1f".format(it) })
        }
        stav.chyba?.let { Text(stringResource(R.string.historie_chyba, it)) }
    }
}