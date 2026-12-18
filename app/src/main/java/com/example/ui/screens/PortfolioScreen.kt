package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LookEntity
import com.example.ui.FilterSelection
import com.example.ui.PortfolioUiState
import com.example.ui.components.CategoryFilterStrip
import com.example.ui.components.LookPhotoCard
import com.example.ui.theme.appString

@Composable
fun PortfolioScreen(
    uiState: PortfolioUiState,
    onSelectFilter: (FilterSelection) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCaptureClick: () -> Unit,
    onImportClick: () -> Unit,
    onLinkFolderClick: () -> Unit,
    onSyncNowClick: () -> Unit,
    onOpenClientShowcase: () -> Unit,
    onToggleLanguage: () -> Unit,
    onLookClick: (LookEntity) -> Unit,
    onToggleFavorite: (LookEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val studioName = uiState.settings.studioName.ifBlank {
        appString(R.string.default_studio_name)
    }
    val hasLinkedFolder = !uiState.settings.linkedFolderUri.isNullOrBlank()
    val nextLangLabel = if (uiState.settings.languageCode == "bn") "EN" else "বাংলা"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 158.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 104.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Editorial Hero Header
            item(span = { GridItemSpan(maxLineSpan) }) {
                StudioHeroHeader(
                    studioName = studioName,
                    totalCount = uiState.totalCount,
                    bridalCount = uiState.bridalCount,
                    favoritesCount = uiState.favoritesCount,
                    nextLangLabel = nextLangLabel,
                    onToggleLanguage = onToggleLanguage,
                    onOpenClientShowcase = onOpenClientShowcase,
                )
            }

            // Auto-Sync Status Banner
            item(span = { GridItemSpan(maxLineSpan) }) {
                AutoSyncBanner(
                    hasLinkedFolder = hasLinkedFolder,
                    folderLabel = uiState.settings.linkedFolderLabel.orEmpty(),
                    isSyncing = uiState.isSyncing,
                    onLinkFolderClick = onLinkFolderClick,
                    onSyncNowClick = onSyncNowClick,
                )
            }

            // Quick Capture & Import Action Row
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onCaptureClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("capture_look_button"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddAPhoto,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = appString(R.string.action_capture_look),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    FilledTonalButton(
                        onClick = onImportClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("import_photos_button"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = appString(R.string.action_import_gallery),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Search & Filter Strip (shown when there are looks)
            if (uiState.allLooks.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = appString(R.string.search_looks_hint),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = appString(R.string.action_clear_search),
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_looks_input"),
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    CategoryFilterStrip(
                        selectedFilter = uiState.filter,
                        onSelectFilter = onSelectFilter,
                        favoritesLabel = appString(R.string.category_favorites),
                        horizontalPadding = 0.dp,
                    )
                }
            }

            // Empty States or Portfolio Grid
            if (uiState.allLooks.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyLookbookCard(
                        onCaptureClick = onCaptureClick,
                        onLinkFolderClick = onLinkFolderClick,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            } else if (uiState.filteredLooks.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyFilteredState(
                        onResetFilter = {
                            onSelectFilter(FilterSelection.All)
                            onSearchQueryChange("")
                        },
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
            } else {
                items(
                    items = uiState.filteredLooks,
                    key = { it.id },
                ) { look ->
                    LookPhotoCard(
                        look = look,
                        isFavoriteActive = look.isFavorite,
                        onClick = { onLookClick(look) },
                        onFavoriteClick = { onToggleFavorite(look) },
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioHeroHeader(
    studioName: String,
    totalCount: Int,
    bridalCount: Int,
    favoritesCount: Int,
    nextLangLabel: String,
    onToggleLanguage: () -> Unit,
    onOpenClientShowcase: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_studio_hero),
            contentDescription = studioName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xCC3B101E),
                            Color(0xEB4E1629),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.16f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFF6D992),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = appString(R.string.studio_tagline),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.22f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onToggleLanguage)
                        .testTag("language_toggle_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = nextLangLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                }
            }

            Text(
                text = studioName,
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatPill(text = appString(R.string.stats_total_looks, totalCount))
                StatPill(text = appString(R.string.stats_bridal_looks, bridalCount))
                StatPill(text = appString(R.string.stats_favorites, favoritesCount))
            }

            Button(
                onClick = onOpenClientShowcase,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF6E7C8),
                    contentColor = Color(0xFF3E1800),
                ),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_client_showcase_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Slideshow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = appString(R.string.nav_client_mode),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun StatPill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.14f),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun AutoSyncBanner(
    hasLinkedFolder: Boolean,
    folderLabel: String,
    isSyncing: Boolean,
    onLinkFolderClick: () -> Unit,
    onSyncNowClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (hasLinkedFolder) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        },
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (hasLinkedFolder) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Icon(
                        imageVector = if (hasLinkedFolder) Icons.Filled.CloudDone else Icons.Filled.FolderOpen,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = if (hasLinkedFolder) {
                        "${appString(R.string.auto_sync_active_title)} • $folderLabel"
                    } else {
                        appString(R.string.auto_sync_setup_title)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (hasLinkedFolder) {
                        appString(R.string.auto_sync_active_desc)
                    } else {
                        appString(R.string.auto_sync_setup_desc)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (hasLinkedFolder) {
                FilledTonalButton(
                    onClick = onSyncNowClick,
                    enabled = !isSyncing,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("sync_now_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Sync,
                        contentDescription = appString(R.string.action_sync_now),
                        modifier = Modifier.size(18.dp),
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onLinkFolderClick,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("link_folder_banner_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Text(
                        text = appString(R.string.action_connect_folder),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyLookbookCard(
    onCaptureClick: () -> Unit,
    onLinkFolderClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_lookbook),
                contentDescription = appString(R.string.empty_lookbook_title),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(MaterialTheme.shapes.medium),
            )
            Text(
                text = appString(R.string.empty_lookbook_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = appString(R.string.empty_lookbook_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onCaptureClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("empty_capture_button"),
            ) {
                Text(appString(R.string.action_capture_look))
            }
            OutlinedButton(
                onClick = onLinkFolderClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("empty_link_folder_button"),
            ) {
                Text(appString(R.string.action_connect_folder))
            }
        }
    }
}

@Composable
private fun EmptyFilteredState(
    onResetFilter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = appString(R.string.empty_filter_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = appString(R.string.empty_filter_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            FilledTonalButton(
                onClick = onResetFilter,
                modifier = Modifier.height(48.dp),
            ) {
                Text(appString(R.string.category_all))
            }
        }
    }
}
