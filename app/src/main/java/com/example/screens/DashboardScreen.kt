package com.example.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.auth.AuthViewModel
import com.example.components.GlassCard
import com.example.components.MusicVisualizer
import com.example.player.MusicUiState
import com.example.player.MusicViewModel
import com.example.player.PlaybackState
import com.example.player.Track
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    authViewModel: AuthViewModel,
    musicViewModel: MusicViewModel,
    modifier: Modifier = Modifier
) {
    val user by authViewModel.currentUser.collectAsState()
    val musicState by musicViewModel.uiState.collectAsState()
    val playState by musicViewModel.playbackState.collectAsState()

    var activeTab by remember { mutableStateOf("home") }
    var isPlayerExpanded by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(DeepMatteBlack),
        bottomBar = {
            Column(modifier = Modifier.background(Color.Transparent)) {
                // Persistent Compact Mini-Player Bar when a song starts playing!
                AnimatedVisibility(
                    visible = playState.currentTrack != null && !isPlayerExpanded,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    MiniPlayerBar(
                        playState = playState,
                        onTogglePlay = { musicViewModel.togglePlayPause() },
                        onExpand = { isPlayerExpanded = true }
                    )
                }

                // Standard modern M3 Bottom Bar Navigation with active pill states
                NavigationBar(
                    containerColor = DarkSurface,
                    tonalElevation = 8.dp,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavigationBarItem(
                        selected = activeTab == "home",
                        onClick = { activeTab = "home" },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Início") },
                        label = { Text("Início") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DeepMatteBlack,
                            selectedTextColor = GlowNeonLime,
                            indicatorColor = GlowNeonLime,
                            unselectedIconColor = MutedText,
                            unselectedTextColor = MutedText
                        )
                    )
                    NavigationBarItem(
                        selected = activeTab == "search",
                        onClick = { activeTab = "search" },
                        icon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                        label = { Text("Buscar") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DeepMatteBlack,
                            selectedTextColor = GlowNeonLime,
                            indicatorColor = GlowNeonLime,
                            unselectedIconColor = MutedText,
                            unselectedTextColor = MutedText
                        )
                    )
                    NavigationBarItem(
                        selected = activeTab == "library",
                        onClick = { activeTab = "library" },
                        icon = { Icon(Icons.Default.LibraryMusic, contentDescription = "Biblioteca") },
                        label = { Text("Biblioteca") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DeepMatteBlack,
                            selectedTextColor = GlowNeonLime,
                            indicatorColor = GlowNeonLime,
                            unselectedIconColor = MutedText,
                            unselectedTextColor = MutedText
                        )
                    )
                    NavigationBarItem(
                        selected = activeTab == "profile",
                        onClick = { activeTab = "profile" },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                        label = { Text("Membro") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DeepMatteBlack,
                            selectedTextColor = GlowNeonLime,
                            indicatorColor = GlowNeonLime,
                            unselectedIconColor = MutedText,
                            unselectedTextColor = MutedText
                        )
                    )
                }
            }
        },
        containerColor = DeepMatteBlack
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (musicState) {
                is MusicUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = GlowNeonLime)
                    }
                }
                is MusicUiState.Success -> {
                    val successState = musicState as MusicUiState.Success
                    
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                        },
                        label = "TabTransition"
                    ) { tab ->
                        when (tab) {
                            "home" -> HomeTabContent(
                                userDisplayName = user?.displayName ?: "Convidado",
                                state = successState,
                                onSelectTrack = { track -> musicViewModel.selectTrack(track, successState.catalog) }
                            )
                            "search" -> SearchTabContent(
                                query = musicViewModel.searchQuery.collectAsState().value,
                                onQueryChange = { musicViewModel.onSearchQueryChanged(it) },
                                state = successState,
                                onSelectTrack = { track -> musicViewModel.selectTrack(track, successState.searchResults) }
                            )
                            "library" -> LibraryTabContent(
                                state = successState,
                                onSelectTrack = { track -> musicViewModel.selectTrack(track, successState.favorites) },
                                onClearHistory = { musicViewModel.clearAllHistory() }
                            )
                            "profile" -> ProfileTabContent(
                                email = user?.email ?: "suporte.vonik@gmail.com",
                                displayName = user?.displayName ?: "Membro VONIK",
                                onLogout = { authViewModel.logout() }
                            )
                        }
                    }
                }
            }
        }
    }

    // Full-Screen Premium Music Player Overlay Sheet
    AnimatedVisibility(
        visible = isPlayerExpanded,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
    ) {
        val currentTrack = playState.currentTrack
        if (currentTrack != null) {
            FullMusicPlayerSheet(
                track = currentTrack,
                playState = playState,
                onCollapse = { isPlayerExpanded = false },
                onTogglePlay = { musicViewModel.togglePlayPause() },
                onSeek = { musicViewModel.seekTo(it) },
                onSkipNext = { musicViewModel.skipToNext() },
                onSkipPrevious = { musicViewModel.skipToPrevious() },
                onToggleShuffle = { musicViewModel.toggleShuffle() },
                onToggleRepeat = { musicViewModel.toggleRepeat() },
                onToggleFavorite = { musicViewModel.toggleFavorite(currentTrack) },
                onVolumeChange = { musicViewModel.setVolume(it) },
                onToggleMute = { musicViewModel.toggleMute() }
            )
        }
    }
}

@Composable
fun MiniPlayerBar(
    playState: PlaybackState,
    onTogglePlay: () -> Unit,
    onExpand: () -> Unit
) {
    val track = playState.currentTrack ?: return
    
    val progressFraction = if (track.durationMs > 0L) {
        playState.progressMs.toFloat() / track.durationMs.toFloat()
    } else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onExpand),
        colors = CardDefaults.cardColors(containerColor = Color(0xEB1A1A1A)),
        border = BorderStroke(1.dp, Color(0x1EFFFFFF))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cover thumbnail
                AsyncImage(
                    model = track.coverUrl,
                    contentDescription = "Cover",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Titles
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        color = FrostWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = track.artist,
                            color = MutedText,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // Tiny equalized badge reflecting status
                        Box(modifier = Modifier.size(10.dp)) {
                            MusicVisualizer(isPlaying = playState.isPlaying, barCount = 3, barColor = GlowNeonLime)
                        }
                    }
                }

                // Controls
                IconButton(onClick = onTogglePlay) {
                    Icon(
                        imageVector = if (playState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = PureWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Slim Bottom progress line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Color(0x33FFFFFF))
                    .align(Alignment.BottomStart)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = progressFraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(GlowNeonLime)
                )
            }
        }
    }
}

@Composable
fun HomeTabContent(
    userDisplayName: String,
    state: MusicUiState.Success,
    onSelectTrack: (Track) -> Unit
) {
    val scrollState = rememberScrollState()
    
    // Auto-scrolling revolving promo banner
    val systemTimeHour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val greetingMessage = when (systemTimeHour) {
        in 0..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        else -> "Boa noite"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Welcome and logo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "$greetingMessage, $userDisplayName",
                    color = MutedText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "VONIK | GANNY",
                    color = FrostWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }
            
            // Neon Glow Orb
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(GlowNeonLime)
                    .blur(2.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Dynamic revolving banner card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            cornerRadius = 24.dp
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Absolute Background image
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=800",
                    contentDescription = "Promo Banner",
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.35f),
                    contentScale = ContentScale.Crop
                )
                
                // Color fade gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(DeepMatteBlack.copy(alpha = 0.9f), Color.Transparent)
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .background(GlowNeonLime, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "DESTAQUE",
                            color = DeepMatteBlack,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }

                    Column {
                        Text(
                            text = "Hyperdrive LP",
                            color = FrostWhite,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Sinta o auge da velocidade com a trilha sonora definitiva da VONIK Cyber.",
                            color = FrostWhite.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Music Categories horizontally
        Text(
            text = "Mais Tocadas",
            color = FrostWhite,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 14.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(state.catalog) { track ->
                VerticalMusicCard(track = track, onSelect = { onSelectTrack(track) })
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Recommendations Category list
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recomendadas",
                color = FrostWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Ver tudo",
                color = GlowNeonLime,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable {  }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Pick odd indices or half catalog cleanly as recommendation pool
            state.catalog.take(3).forEach { track ->
                HorizontalMusicRow(track = track, onSelect = { onSelectTrack(track) })
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Novidades Release Category list
        Text(
            text = "Novidades",
            color = FrostWhite,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 14.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            state.catalog.takeLast(2).forEach { track ->
                HorizontalMusicRow(track = track, onSelect = { onSelectTrack(track) })
            }
        }
        
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun VerticalMusicCard(
    track: Track,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .clickable(onClick = onSelect),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141414)),
        border = BorderStroke(1.dp, Color(0x12FFFFFF))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            AsyncImage(
                model = track.coverUrl,
                contentDescription = track.title,
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = track.title,
                color = FrostWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = track.artist,
                color = MutedText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun HorizontalMusicRow(
    track: Track,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF141414))
            .border(1.dp, Color(0x06FFFFFF), RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = track.coverUrl,
            contentDescription = track.title,
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = FrostWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist,
                color = MutedText,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        // Action Play Orb decoration
        Surface(
            modifier = Modifier.size(34.dp),
            shape = CircleShape,
            color = Color(0x1AFFFFFF),
            contentColor = PureWhite
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Tocar", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun SearchTabContent(
    query: String,
    onQueryChange: (String) -> Unit,
    state: MusicUiState.Success,
    onSelectTrack: (Track) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Busca Inteligente",
            color = FrostWhite,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Custom stylized glowing search input field outline
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_field_input"),
            placeholder = { Text("Pesquise por músicas, artistas ou álbuns...", color = MutedText, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = MutedText) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpar", tint = MutedText)
                    }
                }
            } else null,
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = FrostWhite,
                unfocusedTextColor = FrostWhite,
                focusedContainerColor = CardBackground,
                unfocusedContainerColor = Color(0xFF141414),
                focusedBorderColor = GlowNeonLime,
                unfocusedBorderColor = Color(0x33FFFFFF)
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (state.searchResults.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Vazio",
                        tint = MutedText,
                        modifier = Modifier.size(68.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Não encontramos nenhuma faixa correspondente",
                        color = MutedText,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(state.searchResults) { track ->
                    HorizontalMusicRow(track = track, onSelect = { onSelectTrack(track) })
                }
            }
        }
    }
}

@Composable
fun LibraryTabContent(
    state: MusicUiState.Success,
    onSelectTrack: (Track) -> Unit,
    onClearHistory: () -> Unit
) {
    var activeLibrarySubTab by remember { mutableStateOf("favorites") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Sua Biblioteca",
            color = FrostWhite,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Custom sub tab switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { activeLibrarySubTab = "favorites" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeLibrarySubTab == "favorites") GlowNeonLime else CardBackground
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Favoritos",
                    color = if (activeLibrarySubTab == "favorites") DeepMatteBlack else FrostWhite,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = { activeLibrarySubTab = "history" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeLibrarySubTab == "history") GlowNeonLime else CardBackground
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Histórico",
                    color = if (activeLibrarySubTab == "history") DeepMatteBlack else FrostWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (activeLibrarySubTab == "favorites") {
            if (state.favorites.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = "Favoritos",
                            tint = MutedText,
                            modifier = Modifier.size(68.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Toque na estrela ou coração para salvar suas favoritas e acessá-las aqui.",
                            color = MutedText,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(state.favorites) { track ->
                        HorizontalMusicRow(track = track, onSelect = { onSelectTrack(track) })
                    }
                }
            }
        } else {
            // History
            if (state.history.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Histórico",
                            tint = MutedText,
                            modifier = Modifier.size(68.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Nenhuma trilha reproduzida recentemente.",
                            color = MutedText,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Histórico recente", color = MutedText, fontSize = 13.sp)
                    Text(
                        text = "Limpar tudo",
                        color = Color.Red,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onClearHistory)
                    )
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(state.history) { track ->
                        HorizontalMusicRow(track = track, onSelect = { onSelectTrack(track) })
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileTabContent(
    email: String,
    displayName: String,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // User Profile Card Frame
        Surface(
            modifier = Modifier.size(100.dp),
            shape = CircleShape,
            color = GlowSoftPurple
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = displayName.first().toString().uppercase(),
                    color = DeepMatteBlack,
                    fontWeight = FontWeight.Bold,
                    fontSize = 42.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = displayName,
            color = FrostWhite,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = email,
            color = MutedText,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        // Subscription details
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Plano VONIK Premium", color = FrostWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Áudio de altíssima fidelidade ativo", color = MutedText, fontSize = 12.sp)
                }

                Box(
                    modifier = Modifier
                        .background(GlowNeonLime, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(text = "ATIVO", color = DeepMatteBlack, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Logout Button
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.1f)),
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(50.dp)
                .border(1.dp, Color.Red.copy(alpha = 0.5f), RoundedCornerShape(25.dp))
                .testTag("logout_app_button"),
            shape = RoundedCornerShape(25.dp)
        ) {
            Text(text = "SAIR DA CONTA", color = Color.Red, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
    }
}

// Synced lyrics dynamic scroll list logic inside full player sheet!
@Composable
fun SyncedLyricsSection(
    lyrics: List<com.example.player.LyricLine>,
    currentProgressMs: Long,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    
    // Find active lyric index
    val activeIndex = lyrics.indexOfLast { currentProgressMs >= it.timestampMs }

    // Auto scroll list as playback advances
    LaunchedEffect(activeIndex) {
        if (activeIndex != -1) {
            listState.animateScrollToItem(activeIndex)
        }
    }

    if (lyrics.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Instrumental ou Sem letra disponível", color = MutedText, fontSize = 14.sp)
        }
    } else {
        LazyColumn(
            state = listState,
            modifier = modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 120.dp) // Large top/bottom spacing bounds for centered focus
        ) {
            items(lyrics.size) { i ->
                val line = lyrics[i]
                val isActive = i == activeIndex

                val scale by animateFloatAsState(targetValue = if (isActive) 1.08f else 0.95f, label = "LScale")
                val textAlpha by animateFloatAsState(targetValue = if (isActive) 1.0f else 0.40f, label = "TAlpha")
                val textColor = if (isActive) GlowNeonLime else FrostWhite

                Text(
                    text = line.text,
                    color = textColor,
                    fontSize = if (isActive) 20.sp else 16.sp,
                    fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(textAlpha)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .padding(horizontal = 24.dp)
                )
            }
        }
    }
}

@Composable
fun FullMusicPlayerSheet(
    track: Track,
    playState: PlaybackState,
    onCollapse: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Long) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit
) {
    var showSyncedLyricsTab by remember { mutableStateOf(false) }

    val formattedDuration = remember(track.durationMs) { formatDuration(track.durationMs) }
    val formattedProgress = remember(playState.progressMs) { formatDuration(playState.progressMs) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepMatteBlack)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Blur background reflection from actual track cover art
        AsyncImage(
            model = track.coverUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(80.dp)
                .alpha(0.18f),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header back button & lyrics mode toggles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onCollapse) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Fechar Player", tint = FrostWhite, modifier = Modifier.size(32.dp))
                }

                // Sub tab switcher between Cover visual mode VS Lyrics visual mode
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x33FFFFFF))
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!showSyncedLyricsTab) Color.White.copy(alpha = 0.1f) else Color.Transparent)
                            .clickable { showSyncedLyricsTab = false }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(text = "Capa", color = FrostWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (showSyncedLyricsTab) Color.White.copy(alpha = 0.1f) else Color.Transparent)
                            .clickable { showSyncedLyricsTab = true }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(text = "Letra", color = FrostWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                IconButton(onClick = onToggleFavorite) {
                    val isFavorite = playState.favorites.contains(track.id)
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favoritar",
                        tint = if (isFavorite) Color.Red else FrostWhite,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // Main Interactive Display Zone
            if (showSyncedLyricsTab) {
                // Synced Lyrics active scrolled list
                SyncedLyricsSection(
                    lyrics = track.lyrics,
                    currentProgressMs = playState.progressMs,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                // Standard Album Design with Equalizer
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Card(
                        modifier = Modifier
                            .size(280.dp)
                            .drawBehind {
                                // Draw luxurious drop shadow glow backing
                                drawIntoCanvas { canvas ->
                                    val paint = android.graphics.Paint().apply {
                                        color = Color.White.copy(alpha = 0.15f).toArgb()
                                        setShadowLayer(40f, 0f, 15f, Color.White.copy(alpha = 0.15f).toArgb())
                                    }
                                    canvas.nativeCanvas.drawRoundRect(
                                        0f, 0f, size.width, size.height,
                                        24.dp.toPx(), 24.dp.toPx(),
                                        paint
                                    )
                                }
                            },
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                    ) {
                        AsyncImage(
                            model = track.coverUrl,
                            contentDescription = track.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(30.dp))

                    Text(
                        text = track.title,
                        color = FrostWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = track.artist,
                        color = GlowNeonLime,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Bouncing animated equalizer visualizer spectrum
                    Box(
                        modifier = Modifier
                            .width(180.dp)
                            .height(40.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        MusicVisualizer(isPlaying = playState.isPlaying, barCount = 18, barColor = GlowSoftPurple)
                    }
                }
            }

            // Seeker Slider control
            Column(modifier = Modifier.fillMaxWidth()) {
                val currentPositionFraction = if (track.durationMs > 0) {
                    playState.progressMs.toFloat() / track.durationMs.toFloat()
                } else 0f

                Slider(
                    value = currentPositionFraction,
                    onValueChange = { fraction ->
                        val targetMs = (fraction * track.durationMs).toLong()
                        onSeek(targetMs)
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = PureWhite,
                        activeTrackColor = GlowNeonLime,
                        inactiveTrackColor = Color(0x33FFFFFF)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = formattedProgress, color = MutedText, fontSize = 12.sp)
                    Text(text = formattedDuration, color = MutedText, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Playback buttons control row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleShuffle) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (playState.isShuffle) GlowNeonLime else MutedText,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(onClick = onSkipPrevious) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Anterior",
                        tint = FrostWhite,
                        modifier = Modifier.size(36.dp)
                    )
                }

                FloatingActionButton(
                    onClick = onTogglePlay,
                    containerColor = PureWhite,
                    contentColor = DeepMatteBlack,
                    shape = CircleShape,
                    modifier = Modifier.size(68.dp)
                ) {
                    Icon(
                        imageVector = if (playState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        modifier = Modifier.size(36.dp)
                    )
                }

                IconButton(onClick = onSkipNext) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Próxima",
                        tint = FrostWhite,
                        modifier = Modifier.size(36.dp)
                    )
                }

                IconButton(onClick = onToggleRepeat) {
                    Icon(
                        imageVector = Icons.Default.Repeat,
                        contentDescription = "Repetir",
                        tint = if (playState.isRepeat) GlowNeonLime else MutedText,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Volume horizontal adjustment bar detail
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(onClick = onToggleMute) {
                    Icon(
                        imageVector = if (playState.isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = "Mudo",
                        tint = MutedText,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Slider(
                    value = if (playState.isMuted) 0f else playState.volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = FrostWhite,
                        activeTrackColor = FrostWhite,
                        inactiveTrackColor = Color(0x22FFFFFF)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// Sound timing formatting converter utilities
private fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%d:%02d", minutes, seconds)
}
