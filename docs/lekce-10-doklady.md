# Lekce 10 – doklady

## 10.1 Export do CSV a sdílení
- V manifestu je `FileProvider` (`${applicationId}.fileprovider`, `exported="false"`, `grantUriPermissions="true"`), povolená složka je `files/export/` v `file_paths.xml`.
- `CsvExport.vytvorCsv()` zapíše soubor v UTF-8 s BOM, středníkem jako oddělovačem a escapovanými uvozovkami. Zápis běží na `Dispatchers.IO`.
- `CsvExport.sdilejIntent()` posílá `ACTION_SEND` s `text/csv`, `EXTRA_STREAM` a `FLAG_GRANT_READ_URI_PERMISSION`. Ikona sdílení v horní liště otevírá share sheet přes `Intent.createChooser`.
- Ověření sdílení: ikona sdílení otevře share sheet (na emulátoru Quick Share, Disk, Gmail). V Quick Share je přiložený `meteodenik.csv`, jméno souboru si cizí aplikace přečetla z mého FileProvideru.

    ![Quick Share s přiloženým meteodenik.csv](lekce-10-quickshare.png)

- Ověření obsahu: v Device Exploreru (`files/export/meteodenik.csv`) je hlavička `id;mesto;teplota`, jeden řádek na město, diakritika v pořádku.

    ![Obsah exportu meteodenik.csv](lekce-10-device-explorer.png)

## Vysvětlení
**Proč FileProvider a ne `file://`?**
`file://` je jen cesta bez oprávnění. Cizí aplikace se do mé privátní složky nedostane a Android 7+ navíc vyhodí `FileUriExposedException`. FileProvider vydá `content://` adresu a ta nese dočasné oprávnění jen k jednomu souboru.

**Proč `exported="false"` a přesto to funguje?**
Díky `grantUriPermissions="true"` a příznaku `FLAG_GRANT_READ_URI_PERMISSION` dostane čtení jen aplikace, kterou uživatel vybere, a jen k té jedné adrese.