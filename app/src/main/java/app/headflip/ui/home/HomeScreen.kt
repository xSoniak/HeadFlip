package app.headflip.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.headflip.R
import app.headflip.domain.model.Deck
import app.headflip.domain.model.GameSettings
import app.headflip.ui.components.NeonPartyButton
import app.headflip.ui.components.PartyClubBackground
import app.headflip.ui.components.RotatingNeonGlowOverlay
import app.headflip.ui.theme.NeonAmber
import app.headflip.ui.theme.NeonBgDark
import app.headflip.ui.theme.NeonBorderSubtle
import app.headflip.ui.theme.NeonCyan
import app.headflip.ui.theme.NeonLime
import app.headflip.ui.theme.NeonMagenta
import app.headflip.ui.theme.NeonRed
import app.headflip.ui.theme.NeonSurface
import app.headflip.ui.theme.NeonSurfaceVariant
import app.headflip.ui.theme.NeonViolet
import app.headflip.ui.theme.TextMuted
import app.headflip.ui.theme.TextPrimary
import app.headflip.ui.theme.TextSecondary
import app.headflip.ui.theme.palette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onStartGame: (deckIds: List<String>) -> Unit,
    onOpenSettings: () -> Unit,
    onEditCustomDeck: (deckId: String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showPreGameSheet by remember { mutableStateOf(false) }
    var pendingExportDeck by remember { mutableStateOf<Deck?>(null) }

    LaunchedEffect(Unit) {
        viewModel.reloadDecks()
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

    val selectedDecks = state.selectedDecks
    val hasSelection = selectedDecks.isNotEmpty()

    Scaffold(
        containerColor = NeonBgDark,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = if (hasSelection) 96.dp else 0.dp)
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Animated Neon Party Club Background
            PartyClubBackground(
                primaryColor = when {
                    state.activeFilter == DeckFilter.ADULT_18 -> NeonRed
                    state.activeFilter == DeckFilter.HYPE -> NeonMagenta
                    state.activeFilter == DeckFilter.CLASSIC -> NeonViolet
                    state.settings.challengeModeEnabled -> NeonAmber
                    else -> NeonMagenta
                },
                secondaryColor = if (state.activeFilter == DeckFilter.ADULT_18) NeonMagenta else NeonCyan,
                tertiaryColor = NeonViolet,
                energyMultiplier = if (hasSelection) 1.4f else 1.05f
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 4.dp,
                    bottom = innerPadding.calculateBottomPadding() + if (hasSelection) 132.dp else 32.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Animated Party Header
                item(span = { GridItemSpan(2) }) {
                    HomeHeader(onOpenSettings = onOpenSettings)
                }

                // Compact Live Party Control Console (1-tap toggles + Shuffle Mix)
                item(span = { GridItemSpan(2) }) {
                    PartyControlConsole(
                        settings = state.settings,
                        isAdultTab = state.activeFilter == DeckFilter.ADULT_18,
                        onCycleDuration = viewModel::cycleRoundDuration,
                        onToggleChallenge = { viewModel.toggleChallengeMode(!state.settings.challengeModeEnabled) },
                        onToggleHints = { viewModel.setShowHints(!state.settings.showHintsEnabled) },
                        onToggleTouch = { viewModel.setTouchControls(!state.settings.touchControlsEnabled) },
                        onShuffleMix = viewModel::surpriseMix
                    )
                }

                // Filter Tabs + Section Header
                item(span = { GridItemSpan(2) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                FunFilterPill(
                                    emoji = "⚡",
                                    label = stringResource(R.string.home_filter_all),
                                    selected = state.activeFilter == DeckFilter.ALL,
                                    accent = NeonCyan,
                                    onClick = { viewModel.setFilter(DeckFilter.ALL) }
                                )
                            }
                            item {
                                FunFilterPill(
                                    emoji = "🔥",
                                    label = stringResource(R.string.home_filter_hype),
                                    selected = state.activeFilter == DeckFilter.HYPE,
                                    accent = NeonMagenta,
                                    onClick = { viewModel.setFilter(DeckFilter.HYPE) }
                                )
                            }
                            item {
                                FunFilterPill(
                                    emoji = "🎭",
                                    label = stringResource(R.string.home_filter_classic),
                                    selected = state.activeFilter == DeckFilter.CLASSIC,
                                    accent = NeonViolet,
                                    onClick = { viewModel.setFilter(DeckFilter.CLASSIC) }
                                )
                            }
                            if (state.settings.showAdultDecks) {
                                item {
                                    FunFilterPill(
                                        emoji = "🔞",
                                        label = stringResource(R.string.home_filter_adult),
                                        selected = state.activeFilter == DeckFilter.ADULT_18,
                                        accent = NeonRed,
                                        onClick = { viewModel.setFilter(DeckFilter.ADULT_18) }
                                    )
                                }
                            }
                        }

                        if (state.builtInDecks.isNotEmpty() || state.customDecks.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = stringResource(R.string.home_section_builtin),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        color = NeonSurfaceVariant.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            text = state.resolvedWordLang.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonCyan,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                if (hasSelection) {
                                    TextButton(
                                        onClick = viewModel::clearSelection,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = null,
                                            tint = NeonRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.home_clear_selection),
                                            color = NeonRed,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                } else {
                                    TextButton(
                                        onClick = viewModel::selectAllVisible,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.SelectAll,
                                            contentDescription = null,
                                            tint = NeonCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.home_select_all),
                                            color = NeonCyan,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }

                            if (!hasSelection) {
                                Text(
                                    text = stringResource(R.string.home_select_hint),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                // Built-in Regular Decks Grid (Tap = Party Mix, Hold = Instant Solo Play)
                items(state.builtInDecks, key = { it.deck.id }) { card ->
                    NeonDeckCard(
                        card = card,
                        selected = card.deck.id in state.selectedDeckIds,
                        onClick = { viewModel.toggleDeckSelection(card.deck.id) },
                        onLongClick = { onStartGame(listOf(card.deck.id)) },
                        onEditClick = null
                    )
                }

                // Regular custom decks (if any exist) stay playable right inside the main grid;
                // creating, importing and managing custom decks lives in Settings.
                if (state.customDecks.isNotEmpty()) {
                    items(state.customDecks, key = { it.deck.id }) { card ->
                        NeonDeckCard(
                            card = card,
                            selected = card.deck.id in state.selectedDeckIds,
                            onClick = { viewModel.toggleDeckSelection(card.deck.id) },
                            onLongClick = { onStartGame(listOf(card.deck.id)) },
                            onEditClick = { onEditCustomDeck(card.deck.id) }
                        )
                    }
                }

                // Dedicated After Dark 18+ VIP Zone (visually separated from standard categories)
                if (state.adultDecks.isNotEmpty()) {
                    item(span = { GridItemSpan(2) }) {
                        AdultZoneBanner(
                            deckCount = state.adultDecks.size,
                            wordLang = state.resolvedWordLang,
                            showTopDivider = state.builtInDecks.isNotEmpty() || state.customDecks.isNotEmpty(),
                            allAdultSelected = state.allAdultSelected,
                            onToggleSelectAllAdult = viewModel::toggleSelectAllAdult
                        )
                    }

                    items(state.adultDecks, key = { it.deck.id }) { card ->
                        NeonDeckCard(
                            card = card,
                            selected = card.deck.id in state.selectedDeckIds,
                            onClick = { viewModel.toggleDeckSelection(card.deck.id) },
                            onLongClick = { onStartGame(listOf(card.deck.id)) },
                            onEditClick = if (card.deck.isBuiltIn) null else { { onEditCustomDeck(card.deck.id) } }
                        )
                    }
                }
            }

            // Floating Animated Party Mix Dock (1-tap Play + quick Options + Clear)
            AnimatedVisibility(
                visible = hasSelection,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(tween(220)),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(180)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                PartyMixDock(
                    selectedDecks = selectedDecks,
                    totalWords = state.selectedTotalWords,
                    onClearClick = viewModel::clearSelection,
                    onOptionsClick = { showPreGameSheet = true },
                    onPlayClick = { onStartGame(selectedDecks.map { it.deck.id }) }
                )
            }
        }
    }

    if (showPreGameSheet && selectedDecks.isNotEmpty()) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPreGameSheet = false },
            sheetState = sheetState,
            containerColor = NeonSurface,
            contentColor = TextPrimary
        ) {
            PreGameMixSheetContent(
                selectedDecks = selectedDecks,
                settings = state.settings,
                onSelectDuration = { viewModel.setRoundDuration(it) },
                onToggleTouch = { viewModel.setTouchControls(it) },
                onToggleHints = { viewModel.setShowHints(it) },
                onStart = {
                    val ids = selectedDecks.map { it.deck.id }
                    showPreGameSheet = false
                    onStartGame(ids)
                },
                onEditSingleCustom = { deckId ->
                    showPreGameSheet = false
                    onEditCustomDeck(deckId)
                },
                onExportSingleCustom = { deck ->
                    pendingExportDeck = deck
                    showPreGameSheet = false
                    exportLauncher.launch("${deck.id}.json")
                }
            )
        }
    }
}

@Composable
private fun AdultZoneBanner(
    deckCount: Int,
    wordLang: String,
    showTopDivider: Boolean,
    allAdultSelected: Boolean,
    onToggleSelectAllAdult: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (showTopDivider) 18.dp else 4.dp, bottom = 2.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showTopDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                NeonRed.copy(alpha = 0.75f),
                                NeonMagenta.copy(alpha = 0.85f),
                                NeonRed.copy(alpha = 0.75f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF2B0919),
                            Color(0xFF1A0B24),
                            Color(0xFF26091A)
                        )
                    )
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(listOf(NeonRed, NeonMagenta, NeonRed.copy(alpha = 0.65f))),
                    shape = shape
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(NeonRed.copy(alpha = 0.22f))
                            .border(1.2.dp, NeonRed.copy(alpha = 0.85f), RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🔞", fontSize = 22.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.home_section_adult_title).uppercase(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp,
                                    brush = Brush.linearGradient(listOf(NeonRed, NeonMagenta))
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                color = NeonRed.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = "$deckCount • ${wordLang.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = NeonRed,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.home_section_adult_desc),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = if (allAdultSelected) NeonRed.copy(alpha = 0.26f) else NeonSurfaceVariant.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleSelectAllAdult)
                ) {
                    Text(
                        text = stringResource(
                            if (allAdultSelected) R.string.home_clear_selection else R.string.home_select_all_adult
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (allAdultSelected) TextPrimary else NeonRed,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FunFilterPill(
    emoji: String,
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pillScale"
    )

    Surface(
        color = if (selected) accent.copy(alpha = 0.22f) else NeonSurface.copy(alpha = 0.88f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) accent else NeonBorderSubtle
        ),
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 14.sp)
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.2.sp
                ),
                color = if (selected) accent else TextPrimary
            )
        }
    }
}

@Composable
private fun HomeHeader(onOpenSettings: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "headerParty")
    val badgePulse by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badgePulse"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            // Brand neon emblem matching launcher icon & GitHub logo
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF171235), Color(0xFF0A0B18)))
                    )
                    .border(
                        width = 1.3.dp,
                        brush = Brush.linearGradient(listOf(NeonViolet, NeonMagenta, NeonCyan)),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.size(56.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.app_name).uppercase(),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp,
                            brush = Brush.linearGradient(listOf(NeonCyan, NeonMagenta, NeonViolet))
                        ),
                        maxLines = 1
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = NeonMagenta.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Brush.linearGradient(listOf(NeonMagenta, NeonCyan))),
                        modifier = Modifier.scale(badgePulse)
                    ) {
                        Text(
                            text = "⚡ ${stringResource(R.string.home_party_badge)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 0.8.sp
                            ),
                            color = NeonCyan,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(NeonSurfaceVariant.copy(alpha = 0.92f))
                .border(1.3.dp, Brush.linearGradient(listOf(NeonCyan, NeonViolet)), RoundedCornerShape(14.dp))
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = stringResource(R.string.home_settings),
                tint = NeonCyan
            )
        }
    }
}

@Composable
private fun PartyControlConsole(
    settings: GameSettings,
    isAdultTab: Boolean,
    onCycleDuration: () -> Unit,
    onToggleChallenge: () -> Unit,
    onToggleHints: () -> Unit,
    onToggleTouch: () -> Unit,
    onShuffleMix: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        NeonSurface.copy(alpha = 0.94f),
                        Color(0xFF14132B).copy(alpha = 0.94f)
                    )
                )
            )
            .border(
                width = 1.1.dp,
                brush = Brush.linearGradient(
                    if (isAdultTab) listOf(NeonRed.copy(alpha = 0.6f), NeonMagenta.copy(alpha = 0.5f))
                    else listOf(NeonViolet.copy(alpha = 0.55f), NeonCyan.copy(alpha = 0.45f))
                ),
                shape = shape
            )
            .padding(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            // Live 1-tap party rule toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                ConsoleTogglePill(
                    emoji = "⏱️",
                    label = stringResource(R.string.pregame_seconds_short, settings.roundDurationSec),
                    active = true,
                    accent = NeonCyan,
                    onClick = onCycleDuration,
                    modifier = Modifier.weight(0.85f)
                )
                ConsoleTogglePill(
                    emoji = "⚡",
                    label = stringResource(R.string.home_console_challenge),
                    active = settings.challengeModeEnabled,
                    accent = NeonAmber,
                    onClick = onToggleChallenge,
                    modifier = Modifier.weight(1.15f)
                )
                ConsoleTogglePill(
                    emoji = "💡",
                    label = stringResource(R.string.home_console_hints),
                    active = settings.showHintsEnabled,
                    accent = NeonLime,
                    onClick = onToggleHints,
                    modifier = Modifier.weight(1.2f)
                )
                ConsoleTogglePill(
                    emoji = if (settings.touchControlsEnabled) "👆" else "📱",
                    label = stringResource(
                        if (settings.touchControlsEnabled) R.string.home_console_touch else R.string.home_console_tilt
                    ),
                    active = settings.touchControlsEnabled,
                    accent = NeonMagenta,
                    onClick = onToggleTouch,
                    modifier = Modifier.weight(0.95f)
                )
            }

            // Primary Shuffle Mix CTA
            NeonPartyButton(
                onClick = onShuffleMix,
                gradientColors = if (isAdultTab) {
                    listOf(NeonRed, NeonMagenta, NeonViolet)
                } else {
                    listOf(NeonViolet, NeonMagenta, NeonCyan)
                },
                shape = RoundedCornerShape(14.dp),
                height = 46.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.home_surprise_mix),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.3.sp
                        ),
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun ConsoleTogglePill(
    emoji: String,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (active) accent.copy(alpha = 0.2f) else NeonBgDark.copy(alpha = 0.55f),
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(
            width = if (active) 1.3.dp else 1.dp,
            color = if (active) accent.copy(alpha = 0.85f) else NeonBorderSubtle
        ),
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = emoji, fontSize = 12.sp)
            Spacer(Modifier.width(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.1.sp
                ),
                color = if (active) accent else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NeonDeckCard(
    card: DeckCardUiModel,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onEditClick: (() -> Unit)?
) {
    val palette = card.deck.theme.palette()
    val shape = RoundedCornerShape(18.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val cardScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.95f
            selected -> 1.02f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "deckCardScale"
    )
    val emojiScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 1.18f
            selected -> 1.14f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "emojiScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(174.dp)
            .scale(cardScale)
            .clip(shape)
            .background(NeonSurface.copy(alpha = if (selected) 0.97f else 0.90f))
            .background(
                if (selected) Brush.linearGradient(
                    listOf(palette.start.copy(alpha = 0.44f), palette.end.copy(alpha = 0.24f))
                ) else palette.cardGradient()
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        // Subtle large watermark emoji in bottom-right corner for cyber-card depth
        Text(
            text = card.deck.icon,
            fontSize = 68.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 10.dp, y = 12.dp)
                .rotate(-14f)
                .alpha(if (selected) 0.16f else 0.09f)
        )

        if (selected) {
            RotatingNeonGlowOverlay(
                colors = listOf(palette.start, Color.White, palette.end, palette.start),
                cornerRadius = 18.dp,
                borderWidth = 2.6.dp,
                modifier = Modifier.matchParentSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(1.2.dp, palette.borderGradient(), shape)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Sleek neon icon tile
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(NeonBgDark.copy(alpha = 0.55f))
                        .border(1.1.dp, palette.accent.copy(alpha = 0.65f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = card.deck.icon,
                        fontSize = 24.sp,
                        modifier = Modifier.scale(emojiScale)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onEditClick != null) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(NeonSurfaceVariant.copy(alpha = 0.92f))
                                    .border(1.dp, NeonCyan.copy(alpha = 0.65f), RoundedCornerShape(9.dp))
                                    .clickable(onClick = onEditClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = stringResource(R.string.pregame_edit),
                                    tint = NeonCyan,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        // Sharp neon selection box
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (selected) palette.accent else NeonBgDark.copy(alpha = 0.52f)
                                )
                                .border(
                                    width = 1.6.dp,
                                    color = if (selected) Color.White else palette.accent.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(9.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = selected,
                                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                                exit = scaleOut() + fadeOut()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = NeonBgDark,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    if (card.deck.isAdult) {
                        SmallBadge(text = stringResource(R.string.home_adult_badge), color = NeonRed)
                    } else if (card.deck.onlyForLanguages.contains("pl")) {
                        SmallBadge(text = "PL", color = NeonRed)
                    }
                }
            }

            Column {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    ),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (card.description.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = card.description,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 15.sp),
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = palette.accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = stringResource(R.string.home_words_count, card.totalWords),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (card.remainingWords < card.totalWords) {
                    Text(
                        text = stringResource(R.string.home_words_remaining, card.remainingWords),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }

        // Session progress bar at the bottom edge when some words were played
        if (card.totalWords > 0 && card.remainingWords < card.totalWords) {
            val playedFrac = ((card.totalWords - card.remainingWords).toFloat() / card.totalWords.toFloat())
                .coerceIn(0.05f, 1f)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.08f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(playedFrac)
                        .fillMaxHeight()
                        .background(palette.borderGradient())
                )
            }
        }
    }
}

@Composable
private fun PartyMixDock(
    selectedDecks: List<DeckCardUiModel>,
    totalWords: Int,
    onClearClick: () -> Unit,
    onOptionsClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val countLabel = if (selectedDecks.size == 1) {
        stringResource(R.string.home_dock_decks_one)
    } else {
        stringResource(R.string.home_dock_decks_many, selectedDecks.size)
    }
    val iconsPreview = selectedDecks.take(4).joinToString(" ") { it.deck.icon } +
        if (selectedDecks.size > 4) " +${selectedDecks.size - 4}" else ""

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF0E0F1F))
    ) {
        RotatingNeonGlowOverlay(
            colors = listOf(NeonCyan, NeonMagenta, NeonViolet, NeonCyan),
            cornerRadius = 18.dp,
            borderWidth = 2.2.dp,
            modifier = Modifier.matchParentSize()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Quick clear button right inside dock
            IconButton(
                onClick = onClearClick,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(NeonRed.copy(alpha = 0.16f))
                    .border(1.dp, NeonRed.copy(alpha = 0.55f), RoundedCornerShape(11.dp))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.home_clear_selection),
                    tint = NeonRed,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = iconsPreview,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = "$countLabel • ${stringResource(R.string.home_words_count, totalWords)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Round options sheet trigger (mix details, edit/export custom deck)
            IconButton(
                onClick = onOptionsClick,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NeonSurfaceVariant)
                    .border(1.dp, NeonCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.home_dock_options),
                    tint = NeonCyan,
                    modifier = Modifier.size(20.dp)
                )
            }

            // 1-tap Instant Play button
            NeonPartyButton(
                onClick = onPlayClick,
                gradientColors = listOf(NeonViolet, NeonMagenta, NeonCyan),
                shape = RoundedCornerShape(14.dp),
                height = 46.dp,
                modifier = Modifier.width(122.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = TextPrimary)
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = stringResource(R.string.home_dock_play),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        ),
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallBadge(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.22f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, color)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = color,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreGameMixSheetContent(
    selectedDecks: List<DeckCardUiModel>,
    settings: GameSettings,
    onSelectDuration: (Int) -> Unit,
    onToggleTouch: (Boolean) -> Unit,
    onToggleHints: (Boolean) -> Unit,
    onStart: () -> Unit,
    onEditSingleCustom: (String) -> Unit,
    onExportSingleCustom: (Deck) -> Unit
) {
    val isMix = selectedDecks.size > 1
    val singleCard = selectedDecks.singleOrNull()
    val accentPalette = singleCard?.deck?.theme?.palette()
    val buttonGradient = if (accentPalette != null) {
        listOf(accentPalette.start, accentPalette.end)
    } else {
        listOf(NeonCyan, NeonMagenta, NeonAmber)
    }
    val highlightColor = accentPalette?.accent ?: NeonCyan

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(buttonGradient.map { it.copy(alpha = 0.3f) }))
                    .border(1.5.dp, Brush.linearGradient(buttonGradient), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = if (isMix) "🪩" else singleCard?.deck?.icon ?: "🎉", fontSize = 30.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isMix) {
                        stringResource(R.string.party_mix_title, selectedDecks.size)
                    } else {
                        singleCard?.title.orEmpty()
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = if (isMix) {
                        stringResource(R.string.party_mix_desc, selectedDecks.size) +
                            " (${stringResource(R.string.home_words_count, selectedDecks.sumOf { it.totalWords })})"
                    } else {
                        singleCard?.description.orEmpty()
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        if (isMix) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                selectedDecks.forEach { card ->
                    val p = card.deck.theme.palette()
                    Surface(
                        color = p.start.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, p.accent)
                    ) {
                        Text(
                            text = "${card.deck.icon} ${card.title}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.pregame_round_time),
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameSettings.ALLOWED_DURATIONS.forEach { sec ->
                    val selected = settings.roundDurationSec == sec
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectDuration(sec) },
                        label = {
                            Text(
                                text = stringResource(R.string.pregame_seconds_short, sec),
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = highlightColor.copy(alpha = 0.25f),
                            selectedLabelColor = highlightColor,
                            containerColor = NeonSurfaceVariant,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = NeonBorderSubtle,
                            selectedBorderColor = highlightColor
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(NeonSurfaceVariant)
                .clickable { onToggleTouch(!settings.touchControlsEnabled) }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.pregame_controls),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = stringResource(
                        if (settings.touchControlsEnabled) R.string.pregame_controls_touch
                        else R.string.pregame_controls_tilt
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Switch(
                checked = settings.touchControlsEnabled,
                onCheckedChange = onToggleTouch,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = NeonBgDark,
                    checkedTrackColor = NeonCyan
                )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(NeonSurfaceVariant)
                .clickable { onToggleHints(!settings.showHintsEnabled) }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_hints),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = stringResource(R.string.settings_hints_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Switch(
                checked = settings.showHintsEnabled,
                onCheckedChange = onToggleHints,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = NeonBgDark,
                    checkedTrackColor = NeonAmber
                )
            )
        }

        if (singleCard != null && !singleCard.deck.isBuiltIn) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onEditSingleCustom(singleCard.deck.id) },
                    border = BorderStroke(1.dp, NeonBorderSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.pregame_edit))
                }
                OutlinedButton(
                    onClick = { onExportSingleCustom(singleCard.deck) },
                    border = BorderStroke(1.dp, NeonCyan),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.pregame_export))
                }
            }
        }

        NeonPartyButton(
            onClick = onStart,
            gradientColors = buttonGradient,
            shape = RoundedCornerShape(18.dp),
            height = 60.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = NeonBgDark)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.pregame_start),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = NeonBgDark
                )
            }
        }
    }
}
