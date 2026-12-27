package app.headflip.ui.editor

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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.headflip.R
import app.headflip.domain.model.NeonTheme
import app.headflip.ui.theme.NeonBgDark
import app.headflip.ui.theme.NeonBorderSubtle
import app.headflip.ui.theme.NeonCyan
import app.headflip.ui.theme.NeonMagenta
import app.headflip.ui.theme.NeonRed
import app.headflip.ui.theme.NeonSurface
import app.headflip.ui.theme.NeonSurfaceVariant
import app.headflip.ui.theme.TextMuted
import app.headflip.ui.theme.TextPrimary
import app.headflip.ui.theme.TextSecondary
import app.headflip.ui.theme.palette
import kotlinx.coroutines.launch

private val PARTY_EMOJIS = listOf(
    "🎉", "🔥", "🎬", "🎧", "🎮", "🍕", "🌶️", "⭐", "🦁",
    "🚀", "🎭", "🪩", "🍻", "🎲", "⚡", "👑", "🧠", "🎸"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomDeckEditorScreen(
    viewModel: CustomDeckEditorViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val encoded = viewModel.exportCurrentDeckJson() ?: return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(encoded.toByteArray(Charsets.UTF_8))
            }
        }.onSuccess {
            scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.export_success)) }
        }.onFailure {
            scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.export_error)) }
        }
    }

    val palette = state.theme.palette()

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
                    Text(
                        text = stringResource(
                            if (state.isEditing) R.string.editor_title_edit else R.string.editor_title_new
                        ),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = {
                        if (viewModel.buildCurrentDeckOrNull() != null) {
                            val fileName = (state.deckId ?: "headflip_deck") + ".json"
                            exportLauncher.launch(fileName)
                        }
                    }) {
                        Icon(
                            Icons.Rounded.Upload,
                            contentDescription = stringResource(R.string.editor_export),
                            tint = NeonCyan
                        )
                    }
                    if (state.isEditing) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.editor_delete),
                                tint = NeonRed
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val textFieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.accent,
                unfocusedBorderColor = NeonBorderSubtle,
                focusedContainerColor = NeonSurface,
                unfocusedContainerColor = NeonSurface,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = palette.accent
            )

            OutlinedTextField(
                value = state.title,
                onValueChange = viewModel::updateTitle,
                label = { Text(stringResource(R.string.editor_name_label)) },
                placeholder = { Text(stringResource(R.string.editor_name_placeholder), color = TextMuted) },
                singleLine = true,
                isError = state.errorKey == EditorError.MISSING_NAME,
                colors = textFieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.description,
                onValueChange = viewModel::updateDescription,
                label = { Text(stringResource(R.string.editor_desc_label)) },
                placeholder = { Text(stringResource(R.string.editor_desc_placeholder), color = TextMuted) },
                singleLine = true,
                colors = textFieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Icon Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.editor_icon_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PARTY_EMOJIS) { emoji ->
                        val selected = state.icon == emoji
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) palette.accent.copy(alpha = 0.25f) else NeonSurface)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) palette.accent else NeonBorderSubtle,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.updateIcon(emoji) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 22.sp)
                        }
                    }
                }
            }

            // Neon Theme Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.editor_theme_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(NeonTheme.entries) { theme ->
                        val p = theme.palette()
                        val selected = state.theme == theme
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(p.fullGradient())
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color.White else NeonBorderSubtle,
                                    shape = CircleShape
                                )
                                .clickable { viewModel.updateTheme(theme) }
                        )
                    }
                }
            }

            // 18+ Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NeonSurface)
                    .border(1.dp, NeonBorderSubtle, RoundedCornerShape(14.dp))
                    .clickable { viewModel.updateAdult(!state.isAdult) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.editor_adult_label),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = state.isAdult,
                    onCheckedChange = viewModel::updateAdult,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NeonBgDark,
                        checkedTrackColor = NeonRed
                    )
                )
            }

            // Words Entry (single or multiline bulk paste)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.editor_words_label, state.words.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (state.errorKey == EditorError.TOO_FEW_WORDS) NeonRed else TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    OutlinedTextField(
                        value = state.wordInput,
                        onValueChange = viewModel::updateWordInput,
                        placeholder = { Text(stringResource(R.string.editor_add_word_placeholder), color = TextMuted) },
                        maxLines = 4,
                        colors = textFieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = viewModel::addWordsFromInput,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = NeonBgDark
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(56.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.editor_add_button), fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = stringResource(R.string.editor_bulk_hint),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = TextMuted
                )

                if (state.words.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        state.words.forEach { word ->
                            InputChip(
                                selected = false,
                                onClick = { viewModel.removeWord(word) },
                                label = { Text(word, color = TextPrimary) },
                                trailingIcon = {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = InputChipDefaults.inputChipColors(
                                    containerColor = NeonSurfaceVariant
                                ),
                                border = BorderStroke(1.dp, NeonBorderSubtle)
                            )
                        }
                    }
                }
            }

            if (state.errorKey != null) {
                Text(
                    text = stringResource(
                        when (state.errorKey) {
                            EditorError.MISSING_NAME -> R.string.editor_error_name
                            EditorError.TOO_FEW_WORDS -> R.string.editor_error_words
                            null -> R.string.editor_error_name
                        }
                    ),
                    color = NeonRed,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(6.dp))

            Button(
                onClick = { viewModel.saveDeck(onSaved = onNavigateBack) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(palette.fullGradient(), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.editor_save),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = NeonBgDark
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = NeonSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text(stringResource(R.string.editor_delete_confirm_title)) },
            text = { Text(stringResource(R.string.editor_delete_confirm_msg)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteDeck(onDeleted = onNavigateBack)
                }) {
                    Text(stringResource(R.string.action_delete), color = NeonRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = NeonCyan)
                }
            }
        )
    }
}
