package app.headflip.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.headflip.BuildConfig
import app.headflip.R
import app.headflip.domain.DeckParseResult
import app.headflip.domain.model.Deck
import app.headflip.domain.model.GameSettings
import app.headflip.domain.model.LanguageOption
import app.headflip.ui.common.messageRes
import app.headflip.ui.theme.NeonAmber
import app.headflip.ui.theme.NeonBgDark
import app.headflip.ui.theme.NeonBorderSubtle
import app.headflip.ui.theme.NeonCyan
import app.headflip.ui.theme.NeonMagenta
import app.headflip.ui.theme.NeonRed
import app.headflip.ui.theme.NeonSurface
import app.headflip.ui.theme.NeonSurfaceVariant
import app.headflip.ui.theme.TextPrimary
import app.headflip.ui.theme.TextSecondary
import app.headflip.ui.theme.palette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    onCreateCustomDeck: () -> Unit,
    onEditCustomDeck: (String) -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val customDecks by viewModel.customDecks.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var pendingExportDeck by remember { mutableStateOf<Deck?>(null) }

    LaunchedEffect(Unit) {
        viewModel.reloadDecks()
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        }.onSuccess { raw ->
            if (raw == null) {
                scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.import_error_json)) }
                return@onSuccess
            }
            viewModel.importDeckJson(raw) { result ->
                scope.launch {
                    when (result) {
                        is DeckParseResult.Success -> {
                            val title = result.deck.localizedTitle(viewModel.resolvedUiLang())
                            snackbarHostState.showSnackbar(context.getString(R.string.import_success, title))
                        }
                        is DeckParseResult.Failure -> {
                            snackbarHostState.showSnackbar(context.getString(result.reason.messageRes()))
                        }
                    }
                }
            }
        }.onFailure {
            scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.import_error_json)) }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        val deckToExport = pendingExportDeck
        pendingExportDeck = null
        if (uri == null || deckToExport == null) return@rememberLauncherForActivityResult
        runCatching {
            val encoded = viewModel.exportDeckJson(deckToExport)
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(encoded.toByteArray(Charsets.UTF_8))
            }
        }.onSuccess {
            scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.export_success)) }
        }.onFailure {
            scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.export_error)) }
        }
    }

    Scaffold(
        containerColor = NeonBgDark,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NeonBgDark,
                    titleContentColor = TextPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = TextPrimary
                        )
                    }
                },
                title = {
                    Text(stringResource(R.string.settings_title), fontWeight = FontWeight.Bold)
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle(stringResource(R.string.settings_section_gameplay))

            // Round Duration
            SettingsCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.settings_round_duration),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GameSettings.ALLOWED_DURATIONS.forEach { sec ->
                            val selected = settings.roundDurationSec == sec
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setRoundDuration(sec) },
                                label = {
                                    Text(
                                        text = stringResource(R.string.pregame_seconds_short, sec),
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.24f),
                                    selectedLabelColor = NeonCyan,
                                    containerColor = NeonSurfaceVariant,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = NeonBorderSubtle,
                                    selectedBorderColor = NeonCyan
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            ToggleSettingCard(
                title = stringResource(R.string.settings_sound),
                description = stringResource(R.string.settings_sound_desc),
                checked = settings.soundEnabled,
                accent = NeonCyan,
                onCheckedChange = viewModel::setSoundEnabled
            )

            ToggleSettingCard(
                title = stringResource(R.string.settings_vibration),
                description = stringResource(R.string.settings_vibration_desc),
                checked = settings.vibrationEnabled,
                accent = NeonCyan,
                onCheckedChange = viewModel::setVibrationEnabled
            )

            ToggleSettingCard(
                title = stringResource(R.string.settings_touch),
                description = stringResource(R.string.settings_touch_desc),
                checked = settings.touchControlsEnabled,
                accent = NeonMagenta,
                onCheckedChange = viewModel::setTouchControlsEnabled
            )

            ToggleSettingCard(
                title = stringResource(R.string.settings_hints),
                description = stringResource(R.string.settings_hints_desc),
                checked = settings.showHintsEnabled,
                accent = NeonAmber,
                onCheckedChange = viewModel::setShowHintsEnabled
            )

            ToggleSettingCard(
                title = stringResource(R.string.settings_challenge),
                description = stringResource(R.string.settings_challenge_desc),
                checked = settings.challengeModeEnabled,
                accent = NeonAmber,
                onCheckedChange = viewModel::setChallengeModeEnabled
            )

            Spacer(Modifier.height(4.dp))
            SectionTitle(stringResource(R.string.settings_section_content))

            ToggleSettingCard(
                title = stringResource(R.string.settings_adult),
                description = stringResource(R.string.settings_adult_desc),
                checked = settings.showAdultDecks,
                accent = NeonRed,
                onCheckedChange = viewModel::setShowAdultDecks
            )

            LanguageSelectorCard(
                title = stringResource(R.string.settings_ui_language),
                selected = settings.uiLanguage,
                onSelect = viewModel::setUiLanguage
            )

            LanguageSelectorCard(
                title = stringResource(R.string.settings_word_language),
                selected = settings.wordLanguage,
                onSelect = viewModel::setWordLanguage
            )

            // Reset Session Pool
            Surface(
                color = NeonSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, NeonBorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        viewModel.resetSessionWords()
                        scope.launch {
                            snackbarHostState.showSnackbar(context.getString(R.string.settings_reset_done))
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_reset_session),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.settings_reset_session_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = NeonCyan)
                }
            }

            Spacer(Modifier.height(4.dp))
            SectionTitle(stringResource(R.string.home_section_custom))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCreateCustomDeck,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonMagenta,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.home_new_deck), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                    border = BorderStroke(1.3.dp, NeonCyan),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.home_import_json), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            if (customDecks.isEmpty()) {
                SettingsCard {
                    Text(
                        text = stringResource(R.string.home_empty_custom),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            } else {
                val uiLang = viewModel.resolvedUiLang()
                val wordLang = viewModel.resolvedWordLang()
                customDecks.forEach { deck ->
                    val palette = deck.theme.palette()
                    val wordCount = deck.wordsForLanguage(wordLang).size
                    Surface(
                        color = NeonSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEditCustomDeck(deck.id) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NeonBgDark.copy(alpha = 0.65f))
                                    .border(1.dp, palette.accent.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = deck.icon, fontSize = 21.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = deck.localizedTitle(uiLang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(R.string.home_words_count, wordCount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accent
                                )
                            }
                            IconButton(onClick = { onEditCustomDeck(deck.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = stringResource(R.string.pregame_edit),
                                    tint = NeonCyan
                                )
                            }
                            IconButton(
                                onClick = {
                                    pendingExportDeck = deck
                                    exportLauncher.launch("${deck.id}.json")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Upload,
                                    contentDescription = stringResource(R.string.pregame_export),
                                    tint = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            SectionTitle(stringResource(R.string.settings_section_about))

            SettingsCard {
                Text(
                    text = stringResource(R.string.settings_about_desc, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = NeonCyan,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(
        color = NeonSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, NeonBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun ToggleSettingCard(
    title: String,
    description: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        color = NeonSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (checked) accent.copy(alpha = 0.45f) else NeonBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(text = description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = NeonBgDark,
                    checkedTrackColor = accent
                )
            )
        }
    }
}

@Composable
private fun LanguageSelectorCard(
    title: String,
    selected: LanguageOption,
    onSelect: (LanguageOption) -> Unit
) {
    SettingsCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val items = listOf(
                    LanguageOption.SYSTEM to R.string.settings_lang_system,
                    LanguageOption.EN to R.string.settings_lang_en,
                    LanguageOption.PL to R.string.settings_lang_pl
                )
                items.forEach { (option, labelRes) ->
                    val isSelected = selected == option
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelect(option) },
                        label = {
                            Text(
                                text = stringResource(labelRes),
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonMagenta.copy(alpha = 0.24f),
                            selectedLabelColor = NeonMagenta,
                            containerColor = NeonSurfaceVariant,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = NeonBorderSubtle,
                            selectedBorderColor = NeonMagenta
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
