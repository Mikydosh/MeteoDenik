package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.prace.Planovac
import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.rememberCoroutineScope
import cz.utb.meteodenik.data.CsvExport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Stavová obálka: jediná funkce, která zná ViewModel.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    viewModel: MestaViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.mesta_titulek)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            val uri = withContext(Dispatchers.IO) { CsvExport.vytvorCsv(context, stav.mesta) }
                            context.startActivity(Intent.createChooser(CsvExport.sdilejIntent(uri), null))
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(R.string.export_csv)
                        )
                    }
                    TextButton(onClick = { viewModel.obnov() }) {
                        Text(stringResource(R.string.akce_obnovit))
                    }
                }
            )
        }
    ) { insety ->
        Column(modifier = Modifier.padding(insety)) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { Planovac.naplanujDenniAktualizaci(context) }) {
                    Text(stringResource(R.string.akce_naplanovat))
                }
                Button(onClick = { Planovac.aktualizujHned(context) }) {
                    Text(stringResource(R.string.akce_aktualizovat_hned))
                }
            }
            HistorieSekce()
            SeznamMestObsah(
                stav = stav,
                onZkusitZnovu = { viewModel.obnov() },
                onMestoKliknuto = onMestoKliknuto,
                modifier = Modifier.weight(1f)
            )
        }
    }
}