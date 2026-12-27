package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PersonalDeckEntity
import com.example.i18n.KokoroStrings
import com.example.ui.KokoroUiState
import com.example.ui.components.JapaneseReadingText
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NotoSerifJpFamily

private enum class CollectionsTab(val key: String, val labelKey: String) {
    DECKS("decks", "collectionsDecks"),
    SAVED_WORDS("saved_words", "collectionsSavedWords"),
    SAVED_GRAMMAR("saved_grammar", "collectionsSavedGrammar"),
    NOTES("notes", "collectionsNotes")
}

/**
 * Personal Collections, Custom Decks & Local Backup (KOKORO 4.7):
 * - Custom decks & personal words CRUD (persisted in Room v3)
 * - Saved vocabulary bookmarks & saved grammar patterns
 * - Personal word & lesson notes
 * - Zero-permission SAF CSV import/export & JSON full backup/restore with overwrite confirmation
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CollectionsScreen(
    uiState: KokoroUiState,
    onCreateDeck: (String, String) -> Unit,
    onDeleteDeck: (String) -> Unit,
    onAddPersonalWord: (String, String, String, String, String, String, String, String) -> Unit,
    onDeletePersonalWord: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleGrammarFavorite: (String) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onExportDeckCsv: (String?) -> String,
    onImportCsvIntoDeck: (String, String, (Result<Int>) -> Unit) -> Unit,
    onBuildBackupJson: ((String) -> Unit) -> Unit,
    onRestoreBackupJson: (String, (Result<Unit>) -> Unit) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val context = LocalContext.current
    val t = uiState::t
    val locale = uiState.prefs.locale

    var activeTab by remember { mutableStateOf(CollectionsTab.DECKS) }
    var selectedDeckId by remember(uiState.personalDecks) {
        mutableStateOf(uiState.personalDecks.firstOrNull()?.id)
    }
    var showCreateDeckDialog by remember { mutableStateOf(false) }
    var showAddWordDialog by remember { mutableStateOf(false) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }
    var statusBanner by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    // SAF Launchers (Zero broad storage permissions)
    val csvExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val csv = onExportDeckCsv(selectedDeckId)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(csv.toByteArray(Charsets.UTF_8))
            } ?: error("Output stream unavailable")
        }.onSuccess {
            statusBanner = true to t("exportSuccess")
        }.onFailure {
            statusBanner = false to t("exportError")
        }
    }

    val csvImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        val deckId = selectedDeckId ?: return@rememberLauncherForActivityResult
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: error("Input stream unavailable")
        }.onSuccess { csvText ->
            onImportCsvIntoDeck(deckId, csvText) { res ->
                res.onSuccess { count ->
                    statusBanner = true to "${t("importSuccess")}: ${KokoroStrings.pluralWords(count, locale)}"
                }.onFailure {
                    statusBanner = false to t("importError")
                }
            }
        }.onFailure {
            statusBanner = false to t("importError")
        }
    }

    val jsonBackupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        onBuildBackupJson { jsonText ->
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(jsonText.toByteArray(Charsets.UTF_8))
                } ?: error("Output stream unavailable")
            }.onSuccess {
                statusBanner = true to t("backupExportSuccess")
            }.onFailure {
                statusBanner = false to t("exportError")
            }
        }
    }

    val jsonBackupRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: error("Input stream unavailable")
        }.onSuccess { text ->
            pendingRestoreJson = text
        }.onFailure {
            statusBanner = false to t("backupRestoreError")
        }
    }

    val savedWords = remember(uiState.allWords, uiState.bookmarkedWordIds) {
        uiState.allWords.filter { it.id in uiState.bookmarkedWordIds }
    }
    val savedGrammar = remember(uiState.lessons, uiState.grammarMasteryById) {
        uiState.lessons.flatMap { lesson ->
            lesson.grammar.filter { g -> uiState.grammarMasteryById[g.id]?.favorite == true }
                .map { lesson to it }
        }
    }
    val allNotes = remember(uiState.userNotesByKey) {
        uiState.userNotesByKey.values.sortedByDescending { it.updatedAt }
    }
    val wordsInSelectedDeck = remember(uiState.personalWords, selectedDeckId) {
        if (selectedDeckId == null) emptyList()
        else uiState.personalWords.filter { it.deckId == selectedDeckId }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper)
            .imePadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "collections_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = t("collections"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.ink
                )

                statusBanner?.let { (ok, msg) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = (if (ok) colors.feedbackRight else colors.feedbackWrong).copy(alpha = 0.13f),
                        border = BorderStroke(1.dp, if (ok) colors.feedbackRight else colors.feedbackWrong),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (ok) colors.feedbackRight else colors.feedbackWrong,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { statusBanner = null }) {
                                Icon(
                                    imageVector = KokoroIcons.Close,
                                    contentDescription = t("close"),
                                    tint = colors.soft,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Section tabs
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CollectionsTab.entries.forEach { tab ->
                        val active = activeTab == tab
                        val count = when (tab) {
                            CollectionsTab.DECKS -> uiState.personalDecks.size
                            CollectionsTab.SAVED_WORDS -> savedWords.size
                            CollectionsTab.SAVED_GRAMMAR -> savedGrammar.size
                            CollectionsTab.NOTES -> allNotes.size
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) colors.action else colors.card,
                            border = BorderStroke(1.dp, if (active) colors.action else colors.line),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .testTag("collections_tab_${tab.key}")
                                .clickable { activeTab = tab }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${t(tab.labelKey)} ($count)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else colors.ink
                                )
                            }
                        }
                    }
                }
            }
        }

        when (activeTab) {
            CollectionsTab.DECKS -> {
                item(key = "decks_actions") {
                    KokoroPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = t("collectionsDecks"),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = colors.action,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .testTag("collections_create_deck_btn")
                                    .clickable { showCreateDeckDialog = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = KokoroIcons.Add,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = t("createDeck"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        if (uiState.personalDecks.isEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = t("noDecksYet"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.soft
                            )
                        } else {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                uiState.personalDecks.forEach { deck ->
                                    DeckRow(
                                        deck = deck,
                                        wordCount = uiState.personalWords.count { it.deckId == deck.id },
                                        selected = selectedDeckId == deck.id,
                                        locale = locale,
                                        t = t,
                                        onSelect = { selectedDeckId = deck.id },
                                        onDelete = {
                                            onDeleteDeck(deck.id)
                                            if (selectedDeckId == deck.id) {
                                                selectedDeckId = uiState.personalDecks.firstOrNull { it.id != deck.id }?.id
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                selectedDeckId?.let { activeDeckId ->
                    val deck = uiState.personalDecks.firstOrNull { it.id == activeDeckId }
                    if (deck != null) {
                        item(key = "selected_deck_toolbar") {
                            KokoroPanel(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 680.dp)
                            ) {
                                Text(
                                    text = deck.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                if (deck.description.isNotBlank()) {
                                    Text(
                                        text = deck.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.soft
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ActionChip(
                                        label = t("addWord"),
                                        icon = KokoroIcons.Add,
                                        highlighted = true,
                                        tag = "collections_add_word_btn",
                                        onClick = { showAddWordDialog = true }
                                    )
                                    ActionChip(
                                        label = t("importCsv"),
                                        icon = KokoroIcons.Upload,
                                        highlighted = false,
                                        tag = "collections_import_csv_btn",
                                        onClick = {
                                            csvImportLauncher.launch(
                                                arrayOf("text/*", "text/csv", "text/comma-separated-values")
                                            )
                                        }
                                    )
                                    ActionChip(
                                        label = t("exportCsv"),
                                        icon = KokoroIcons.Download,
                                        highlighted = false,
                                        tag = "collections_export_csv_btn",
                                        onClick = {
                                            val safeName = deck.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "deck" }
                                            csvExportLauncher.launch("kokoro_${safeName}.csv")
                                        }
                                    )
                                }
                            }
                        }

                        if (wordsInSelectedDeck.isEmpty()) {
                            item(key = "selected_deck_empty") {
                                KokoroPanel(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 680.dp)
                                ) {
                                    Text(
                                        text = t("noPersonalWordsYet"),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.soft
                                    )
                                }
                            }
                        } else {
                            items(items = wordsInSelectedDeck, key = { it.id }) { pw ->
                                KokoroPanel(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 680.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = pw.kanji.ifBlank { pw.kana },
                                                fontFamily = NotoSerifJpFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                color = colors.ink
                                            )
                                            if (pw.kana.isNotBlank() || pw.romaji.isNotBlank()) {
                                                Text(
                                                    text = listOf(pw.kana, pw.romaji).filter { it.isNotBlank() }.joinToString(" · "),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = colors.soft
                                                )
                                            }
                                            val localizedMeaning = when (locale) {
                                                com.example.i18n.KokoroLocale.RU -> pw.meaningRu.ifBlank { pw.meaningEn.ifBlank { pw.meaningUz } }
                                                com.example.i18n.KokoroLocale.UZ -> pw.meaningUz.ifBlank { pw.meaningEn.ifBlank { pw.meaningRu } }
                                                com.example.i18n.KokoroLocale.EN -> pw.meaningEn.ifBlank { pw.meaningRu.ifBlank { pw.meaningUz } }
                                            }
                                            if (localizedMeaning.isNotBlank()) {
                                                Text(
                                                    text = localizedMeaning,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = colors.accent
                                                )
                                            }
                                            if (pw.note.isNotBlank()) {
                                                Text(
                                                    text = pw.note,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.soft
                                                )
                                            }
                                        }
                                        IconButton(onClick = { onDeletePersonalWord(pw.id) }) {
                                            Icon(
                                                imageVector = KokoroIcons.Delete,
                                                contentDescription = t("delete"),
                                                tint = colors.feedbackWrong
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            CollectionsTab.SAVED_WORDS -> {
                if (savedWords.isEmpty()) {
                    item(key = "no_saved_words") {
                        KokoroPanel(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                        ) {
                            Text(
                                text = t("noSavedWords"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.soft
                            )
                        }
                    }
                } else {
                    items(items = savedWords, key = { it.id }) { word ->
                        KokoroPanel(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    JapaneseReadingText(
                                        text = word.kanji,
                                        prefs = uiState.prefs,
                                        latinOverride = word.romaji,
                                        fontSize = 20.sp,
                                        fontFamily = NotoSerifJpFamily
                                    )
                                    Text(
                                        text = word.meaning.forLocale(locale),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.accent
                                    )
                                }
                                IconButton(onClick = { onToggleBookmark(word.id) }) {
                                    Icon(
                                        imageVector = KokoroIcons.Bookmark,
                                        contentDescription = t("removeBookmark"),
                                        tint = colors.accent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            CollectionsTab.SAVED_GRAMMAR -> {
                if (savedGrammar.isEmpty()) {
                    item(key = "no_saved_grammar") {
                        KokoroPanel(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                        ) {
                            Text(
                                text = t("noSavedGrammar"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.soft
                            )
                        }
                    }
                } else {
                    items(items = savedGrammar, key = { it.second.id }) { (lesson, grammar) ->
                        KokoroPanel(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "${t("lesson")} ${lesson.order} · ${lesson.title.forLocale(locale)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.soft
                                    )
                                    Text(
                                        text = grammar.pattern,
                                        fontFamily = NotoSerifJpFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = colors.ink
                                    )
                                    Text(
                                        text = grammar.text.forLocale(locale),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.soft
                                    )
                                }
                                IconButton(onClick = { onToggleGrammarFavorite(grammar.id) }) {
                                    Icon(
                                        imageVector = KokoroIcons.Bookmark,
                                        contentDescription = t("removeBookmark"),
                                        tint = colors.accent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            CollectionsTab.NOTES -> {
                if (allNotes.isEmpty()) {
                    item(key = "no_notes") {
                        KokoroPanel(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                        ) {
                            Text(
                                text = t("noNotesYet"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.soft
                            )
                        }
                    }
                } else {
                    items(items = allNotes, key = { it.targetKey }) { note ->
                        val label = resolveNoteLabel(note.targetKey, uiState)
                        KokoroPanel(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.accent
                                    )
                                    Text(
                                        text = note.note,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.ink
                                    )
                                }
                                IconButton(onClick = { onSaveNote(note.targetKey, "") }) {
                                    Icon(
                                        imageVector = KokoroIcons.Delete,
                                        contentDescription = t("delete"),
                                        tint = colors.feedbackWrong
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Local Backup & Restore (JSON via SAF)
        item(key = "collections_backup_card") {
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Text(
                    text = t("backupRestoreTitle"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = t("backupRestoreSub"),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.soft
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.action,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .testTag("collections_backup_export")
                            .clickable {
                                jsonBackupExportLauncher.launch("kokoro_backup_4_7.json")
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = KokoroIcons.Download,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = t("exportBackup"),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.paperSubtle,
                        border = BorderStroke(1.dp, colors.line),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .testTag("collections_backup_restore")
                            .clickable {
                                jsonBackupRestoreLauncher.launch(arrayOf("application/json", "text/plain"))
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = KokoroIcons.Upload,
                                contentDescription = null,
                                tint = colors.ink,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = t("restoreBackup"),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    // Create Deck Dialog
    if (showCreateDeckDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDeckDialog = false },
            containerColor = colors.card,
            titleContentColor = colors.ink,
            textContentColor = colors.ink,
            title = { Text(t("createDeck")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true,
                        placeholder = { Text(t("deckNamePlaceholder")) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deck_name_input")
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        singleLine = true,
                        placeholder = { Text(t("deckDescPlaceholder")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreateDeck(name, desc)
                            showCreateDeckDialog = false
                        }
                    }
                ) {
                    Text(t("save"), color = colors.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDeckDialog = false }) {
                    Text(t("cancel"), color = colors.soft)
                }
            }
        )
    }

    // Add Personal Word Dialog
    if (showAddWordDialog && selectedDeckId != null) {
        var kanji by remember { mutableStateOf("") }
        var kana by remember { mutableStateOf("") }
        var romaji by remember { mutableStateOf("") }
        var meaning by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddWordDialog = false },
            containerColor = colors.card,
            titleContentColor = colors.ink,
            textContentColor = colors.ink,
            title = { Text(t("addWord")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kanji,
                        onValueChange = { kanji = it },
                        singleLine = true,
                        placeholder = { Text(t("wordKanjiPlaceholder")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = kana,
                        onValueChange = { kana = it },
                        singleLine = true,
                        placeholder = { Text(t("wordKanaPlaceholder")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = romaji,
                        onValueChange = { romaji = it },
                        singleLine = true,
                        placeholder = { Text(t("wordRomajiPlaceholder")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = meaning,
                        onValueChange = { meaning = it },
                        singleLine = true,
                        placeholder = { Text(t("wordMeaningPlaceholder")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        singleLine = true,
                        placeholder = { Text(t("addNotePlaceholder")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (kanji.isNotBlank() || kana.isNotBlank()) {
                            val m = meaning.trim()
                            onAddPersonalWord(
                                selectedDeckId!!,
                                kanji.trim(),
                                kana.trim(),
                                romaji.trim(),
                                m,
                                m,
                                m,
                                note.trim()
                            )
                            showAddWordDialog = false
                        }
                    }
                ) {
                    Text(t("save"), color = colors.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddWordDialog = false }) {
                    Text(t("cancel"), color = colors.soft)
                }
            }
        )
    }

    // Explicit Overwrite Confirmation Dialog before restoring JSON backup
    pendingRestoreJson?.let { rawJson ->
        AlertDialog(
            onDismissRequest = { pendingRestoreJson = null },
            containerColor = colors.card,
            titleContentColor = colors.ink,
            textContentColor = colors.soft,
            title = { Text(t("restoreBackup")) },
            text = { Text(t("restoreConfirmBody")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingRestoreJson = null
                        onRestoreBackupJson(rawJson) { res ->
                            res.onSuccess {
                                statusBanner = true to t("backupRestoreSuccess")
                            }.onFailure {
                                statusBanner = false to t("backupRestoreError")
                            }
                        }
                    }
                ) {
                    Text(t("restoreBackup"), color = colors.feedbackWrong)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreJson = null }) {
                    Text(t("cancel"), color = colors.ink)
                }
            }
        )
    }
}

@Composable
private fun DeckRow(
    deck: PersonalDeckEntity,
    wordCount: Int,
    selected: Boolean,
    locale: com.example.i18n.KokoroLocale,
    t: (String) -> String,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.tint else colors.paperSubtle,
        border = BorderStroke(1.dp, if (selected) colors.accent else colors.line),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = deck.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) colors.accent else colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = KokoroStrings.pluralWords(wordCount, locale),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.soft
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = KokoroIcons.Delete,
                    contentDescription = t("delete"),
                    tint = colors.soft
                )
            }
        }
    }
}

@Composable
private fun ActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    highlighted: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (highlighted) colors.action else colors.paperSubtle,
        border = BorderStroke(1.dp, if (highlighted) colors.action else colors.line),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(999.dp))
            .testTag(tag)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlighted) Color.White else colors.ink,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (highlighted) Color.White else colors.ink
            )
        }
    }
}

private fun resolveNoteLabel(targetKey: String, uiState: KokoroUiState): String {
    val locale = uiState.prefs.locale
    return when {
        targetKey.startsWith("word:") -> {
            val id = targetKey.removePrefix("word:")
            val word = uiState.allWords.firstOrNull { it.id == id }
            if (word != null) "${word.kanji} · ${word.meaning.forLocale(locale)}" else targetKey
        }
        targetKey.startsWith("lesson:") -> {
            val slug = targetKey.removePrefix("lesson:")
            val lesson = uiState.lessons.firstOrNull { it.slug == slug }
            if (lesson != null) "${uiState.t("lesson")} ${lesson.order} · ${lesson.title.forLocale(locale)}" else targetKey
        }
        else -> targetKey
    }
}
