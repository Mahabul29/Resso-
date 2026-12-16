package com.example.ui.screens

import com.example.ui.theme.glassPageBackground
import com.example.ui.theme.glass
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ArtistInfo
import com.example.data.model.Song
import com.example.data.model.UserProfile
import com.example.ui.components.MonetagAd
import com.example.ui.components.SongListRow
import com.example.ui.theme.EvaAccentGradient
import com.example.ui.theme.EvaBackground
import com.example.ui.theme.EvaOrange
import com.example.ui.theme.EvaOutline
import com.example.ui.theme.EvaPinkRed
import com.example.ui.theme.EvaSurface
import com.example.ui.theme.EvaSurfaceElevated
import com.example.ui.theme.EvaTextMuted
import com.example.ui.theme.EvaTextPrimary
import com.example.ui.theme.EvaTextSecondary
import com.example.ui.viewmodel.UiState
import com.example.util.AppConstants

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
    searchQuery: String,
    selectedCategory: String?,
    recentSearches: List<String>,
    trendingState: UiState<List<Song>>,
    searchResultsState: UiState<List<Song>>,
    artistResults: List<ArtistInfo>,
    userResults: List<UserProfile>,
    currentSongId: String?,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onRecentSearchClick: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onPlaySongFromList: (songs: List<Song>, index: Int, contextTitle: String) -> Unit,
    onOpenMenu: (Song) -> Unit,
    onOpenArtist: (artistName: String, imageUrl: String) -> Unit,
    onOpenUser: (uid: String) -> Unit,
    onRetryTrending: () -> Unit,
    aiEnabled: Boolean = false,
    aiState: UiState<List<Song>> = UiState.Loading,
    onRefreshAi: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isSearching = searchQuery.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .glassPageBackground()
            .statusBarsPadding()
    ) {
        // Header + Search Bar
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = stringResource(R.string.nav_explore),
                style = MaterialTheme.typography.headlineLarge.copy(color = EvaTextPrimary)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_hint),
                        style = MaterialTheme.typography.bodyLarge.copy(color = EvaTextMuted)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = EvaTextSecondary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = onClearSearch,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = EvaTextSecondary
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.12f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                    focusedBorderColor = Color.White.copy(alpha = 0.45f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                    focusedTextColor = EvaTextPrimary,
                    unfocusedTextColor = EvaTextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("explore_search_field")
            )
        }

        // Category Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            items(AppConstants.EXPLORE_CATEGORIES) { category ->
                val isSelected = selectedCategory == category && searchQuery.equals(category, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .then(
                            if (isSelected) {
                                Modifier.background(EvaAccentGradient, CircleShape)
                            } else {
                                Modifier.glass(CircleShape)
                            }
                        )
                        .clickable { onCategoryClick(category) }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                        .testTag("category_chip_$category")
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (isSelected) Color.White else EvaTextSecondary
                        )
                    )
                }
            }
        }

        // Body: either Search Results or Recent Searches + Numbered Trending List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Monetag ad - recent searches ke niche
            if (!isSearching) {
                item {
                    MonetagAd(
                        zoneId = com.example.util.AppConstants.ZONE_EXPLORE_RECENT,
                        height = 100.dp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            if (isSearching) {
                // People: someone searching a @username lands on that person's profile.
                if (userResults.isNotEmpty()) {
                    item {
                        Text(
                            text = "People",
                            style = MaterialTheme.typography.titleLarge.copy(color = EvaTextPrimary),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                    items(userResults, key = { "user_${it.uid}" }) { user ->
                        UserResultRow(user = user, onClick = { onOpenUser(user.uid) })
                    }
                }

                // Artists: searching an artist's name shows the artist profile.
                if (artistResults.isNotEmpty()) {
                    item {
                        Text(
                            text = "Artists",
                            style = MaterialTheme.typography.titleLarge.copy(color = EvaTextPrimary),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(artistResults, key = { "artist_${it.name}" }) { artist ->
                                ArtistResultCard(
                                    artist = artist,
                                    onClick = { onOpenArtist(artist.name, artist.imageUrl) }
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Songs for \"${searchQuery.trim()}\"",
                        style = MaterialTheme.typography.titleLarge.copy(color = EvaTextPrimary),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
                when (searchResultsState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = EvaPinkRed)
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Text(
                                text = searchResultsState.message,
                                style = MaterialTheme.typography.bodyLarge.copy(color = EvaTextSecondary),
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                    is UiState.Success -> {
                        val results = searchResultsState.data
                        if (results.isEmpty()) {
                            item {
                                Text(
                                    text = "No matching tracks found.",
                                    style = MaterialTheme.typography.bodyLarge.copy(color = EvaTextSecondary),
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        } else {
                            itemsIndexed(results, key = { idx, s -> "search_${s.id}_$idx" }) { idx, song ->
                                Column {
                                SongListRow(
                                    song = song,
                                    isCurrentlyPlaying = song.id == currentSongId,
                                    onClick = {
                                        onPlaySongFromList(
                                            results,
                                            idx,
                                            "Search: ${searchQuery.trim()}"
                                        )
                                    },
                                    onMenuClick = { onOpenMenu(song) }
                                )
                                if (idx == 4) {
                                    MonetagAd(
                                        zoneId = com.example.util.AppConstants.ZONE_EXPLORE_LIST,
                                        height = 100.dp,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                                }
                            }
                        }
                    }
                }
            } else {
                if (aiEnabled) {
                    item(key = "ai_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = EvaPinkRed,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.ai_suggestions_title),
                                style = MaterialTheme.typography.titleLarge.copy(color = EvaTextPrimary),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onRefreshAi) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = stringResource(R.string.ai_suggestions_refresh),
                                    tint = EvaTextSecondary
                                )
                            }
                        }
                    }
                    when (aiState) {
                        is UiState.Loading -> {
                            item(key = "ai_loading") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 28.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = EvaPinkRed)
                                }
                            }
                        }
                        is UiState.Error -> {
                            item(key = "ai_error") {
                                Text(
                                    text = aiState.message,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = EvaTextSecondary),
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                                )
                            }
                        }
                        is UiState.Success -> {
                            val aiSongs = aiState.data
                            itemsIndexed(aiSongs, key = { idx, s -> "ai_${s.id}_$idx" }) { idx, song ->
                                SongListRow(
                                    song = song,
                                    isCurrentlyPlaying = song.id == currentSongId,
                                    onClick = { onPlaySongFromList(aiSongs, idx, "AI Suggestions") },
                                    onMenuClick = { onOpenMenu(song) }
                                )
                            }
                        }
                    }
                }
                item {
                    Text(
                        text = stringResource(R.string.trending_title),
                        style = MaterialTheme.typography.titleLarge.copy(color = EvaTextPrimary),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
                when (trendingState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = EvaPinkRed)
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = trendingState.message,
                                    style = MaterialTheme.typography.bodyLarge.copy(color = EvaTextSecondary)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onRetryTrending,
                                    colors = ButtonDefaults.buttonColors(containerColor = EvaPinkRed)
                                ) {
                                    Text(stringResource(R.string.retry), color = Color.White)
                                }
                            }
                        }
                    }
                    is UiState.Success -> {
                        val trending = trendingState.data
                        itemsIndexed(trending, key = { idx, s -> "trend_${s.id}_$idx" }) { idx, song ->
                            Column {
                            SongListRow(
                                song = song,
                                rankNumber = idx + 1,
                                isCurrentlyPlaying = song.id == currentSongId,
                                onClick = {
                                    onPlaySongFromList(
                                        trending,
                                        idx,
                                        "Trending Now"
                                    )
                                },
                                onMenuClick = { onOpenMenu(song) }
                            )
                                if (idx == 4) {
                                    MonetagAd(
                                        zoneId = com.example.util.AppConstants.ZONE_EXPLORE_LIST,
                                        height = 100.dp,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArtistResultCard(
    artist: ArtistInfo,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(96.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("artist_result_${artist.name}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .glass(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = artist.name.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                style = MaterialTheme.typography.headlineMedium.copy(color = EvaOrange)
            )
            if (artist.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = artist.imageUrl,
                    contentDescription = artist.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.labelLarge.copy(color = EvaTextPrimary),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun UserResultRow(
    user: UserProfile,
    onClick: () -> Unit
) {
    val shownName = user.displayName.ifBlank { user.username }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("user_result_${user.uid}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(EvaSurfaceElevated)
                .border(1.5.dp, EvaAccentGradient, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val initial = shownName.firstOrNull()?.uppercaseChar()?.toString()
            if (initial != null) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleLarge.copy(color = EvaOrange, fontWeight = FontWeight.Bold)
                )
            } else {
                Icon(Icons.Filled.Person, contentDescription = null, tint = EvaTextSecondary)
            }
            if (user.photoUrl.isNotBlank()) {
                AsyncImage(
                    model = user.photoUrl,
                    contentDescription = shownName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = shownName,
                style = MaterialTheme.typography.titleMedium.copy(color = EvaTextPrimary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (user.username.isNotBlank()) {
                Text(
                    text = "@${user.username}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = EvaTextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
