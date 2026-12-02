# Lekce 09 – doklady


## Průchod: StrictMode, Hilt Worker, WorkManager
- Přidal jsem závislosti `work-runtime-ktx` a `hilt-work`.
- `MeteoAplikace` zapíná StrictMode jen v debug buildu, síť na hlavním vlákně shodí aplikaci. Zároveň říká WorkManageru, že workery má vytvářet Hilt.
- V manifestu jsem odebral výchozí inicializátor WorkManageru, jinak by se Hilt nepoužil.
- `AktualizaceWorker` volá `obnovPocasi()` stejně jako tlačítko Obnovit. `Planovac` ho umí naplánovat periodicky i spustit hned.

## 9.1 Načtení historie mimo hlavní vlákno
- `HistorieZdroj.tydenniHistorie()` je `suspend` a její tělo je v `withContext(ioDispatcher)`. `Thread.sleep(2000)` simuluje blokující knihovnu, v 1 případě ze 4 skončí chybou.
- Dispatcher dostávám přes Hilt (`DispatcherModul`, `@Named("io")`), ne natvrdo.
- `HistorieViewModel` načítá ve `viewModelScope`. `CancellationException` se chytá jako první a posílá dál, `nacitaSe = false` se nastaví v obou cestách.

### Důkaz, že UI neztuhne (Logcat, filtr `Vlakna`)
```
19:10:10.509  HistorieViewModel před: main
19:10:10.515  HistorieZdroj začátek: DefaultDispatcher-worker-1
19:10:12.517  HistorieZdroj konec: DefaultDispatcher-worker-1
19:10:12.517  HistorieViewModel po: main
```
ViewModel běží před i po na `main`, blokující práce je na `DefaultDispatcher-worker-1` a trvá 2 s. Hlavní vlákno je celou dobu volné. U záměrné chyby (19:10:32) chybí `konec` i `po`, protože se vyhodila výjimka a ViewModel ji zachytil.

## 9.2 Periodická úloha
- `HistorieWorker` (`@HiltWorker`) dostane město z `inputData` a vrátí počet dnů. Při chybě vrací `retry()` (nejvýše 3×), pak `failure()`.
- `Planovac.naplanujHistorii()` plánuje unikátní periodickou úlohu na 15 minut, jen se sítí a s nevybitou baterií, s exponenciálním backoffem od 30 s a se značkou `meteo`.
- Stav úlohy se zobrazuje v UI. Context se bere v composable, ne ve ViewModelu.

### Background Task Inspector
Úloha je ve stavu Enqueued, značka `meteo`, podmínky síť + nevybitá baterie.

![Task Details – HistorieWorker](lekce-09-task-details.png)

### Doklad z Logcatu (filtr `HistorieWorker`)
První běh po naplánování. Dva pokusy selhaly na záměrné chybě, třetí uspěl:
```
19:17:19.063  Historie selhala: Historie není k dispozici (pokus 1)
19:17:51.160  Historie selhala: Historie není k dispozici (pokus 2)
19:18:53.274  Historie pro Zlín: 7 dní (pokus 3)
```
Odstupy ~32 s a ~62 s odpovídají exponenciálnímu backoffu (30 s, pak 60 s).

### Vynucení spuštění přes adb
`dumpsys jobscheduler` ukázal dvě úlohy aplikace (číslo 6 a 10). Úlohu číslo 10 jsem spustil příkazem:

    adb shell cmd jobscheduler run -f -n androidx.work.systemjobscheduler cz.utb.meteodenik 10

Plánovač odpověděl `Running job [FORCED]`. Na Androidu 16 používá WorkManager jmenný prostor, proto je v příkazu přepínač `-n`.

## Vysvětlení

**Proč se obrazovka při načítání nezasekne?**
Korutina se při čekání pozastaví a uvolní hlavní vlákno. Blokující práce je přesunuta na jiné vlákno pomocí `withContext`, takže se obrazovka dál kreslí.

**Proč `viewModelScope` a ne obyčejné vlákno nebo `GlobalScope`?**
`viewModelScope` se váže k viewmodelu, takže se zruší, když zanikne ViewModel. Obyčejné vlákno ani `GlobalScope` se samy nezruší, a mohly by tak pracovat pro obrazovku, která už není.

**Proč se `CancellationException` nesmí spolknout?**
Zrušení korutiny probíhá právě touto výjimkou. Kdyby ji obecný `catch` zachytil a nevyhodil dál, korutina by pokračovala, i když ji nikdo nepotřebuje.

**Proč je aktualizace ve WorkManageru a ne v korutině?**
WorkManager úlohu spustí i po zavření aplikace nebo restartu telefonu (až budou splněné podmínky). Přesný čas ale nezaručuje a periodická úloha má minimální interval 15 minut.

**Proč dispatcher dostávám přes Hilt?**
V testu ho můžu nahradit testovacím dispatcherem a test pak běží bez skutečných vláken.

## Kontrola projektu
Hledání `GlobalScope|Thread.sleep|Thread {` v `app/src` najde jen `Thread.sleep(2000)` v `HistorieZdroj.kt`, což je záměrná simulace blokující knihovny.