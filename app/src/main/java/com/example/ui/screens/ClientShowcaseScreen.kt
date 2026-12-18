package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.LookEntity
import com.example.data.model.LookCategory
import com.example.data.preferences.StudioSettings
import com.example.ui.FilterSelection
import com.example.ui.components.CategoryFilterStrip
import com.example.ui.components.LookPhotoCard
import com.example.ui.components.shareLookToClient
import com.example.ui.theme.appString
import java.io.File

@Composable
fun ClientShowcaseScreen(
    allLooks: List<LookEntity>,
    settings: StudioSettings,
    onToggleClientLiked: (LookEntity) -> Unit,
    onShareLook: (LookEntity) -> Unit,
    onExitShowcase: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visibleLooks = remember(allLooks) {
        allLooks.filter { it.showInClientMode }
    }
    var selectedFilter by remember { mutableStateOf<FilterSelection>(FilterSelection.All) }
    var activePagerIndex by remember { mutableStateOf<Int?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }

    val displayedLooks = remember(visibleLooks, selectedFilter) {
        when (val filter = selectedFilter) {
            FilterSelection.All -> visibleLooks
            FilterSelection.Favorites -> visibleLooks.filter { it.isClientLiked }
            is FilterSelection.Category -> visibleLooks.filter { it.categoryKey == filter.category.storageKey }
        }
    }

    val clientLikedCount = remember(visibleLooks) {
        visibleLooks.count { it.isClientLiked }
    }

    val requestExit: () -> Unit = {
        if (activePagerIndex != null) {
            activePagerIndex = null
        } else if (settings.requireShowcasePin) {
            showPinDialog = true
        } else {
            onExitShowcase()
        }
    }

    BackHandler(onBack = requestExit)

    val studioName = settings.studioName.ifBlank {
        appString(R.string.default_studio_name)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Distraction-free Studio Showcase Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = studioName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = appString(R.string.showcase_header_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                FilledTonalButton(
                    onClick = requestExit,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("exit_showcase_button"),
                ) {
                    if (settings.requireShowcasePin) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = appString(R.string.action_exit_showcase),
                        maxLines = 1,
                    )
                }
            }

            Text(
                text = appString(R.string.showcase_header_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            CategoryFilterStrip(
                selectedFilter = selectedFilter,
                onSelectFilter = { selectedFilter = it },
                favoritesLabel = appString(R.string.showcase_shortlist_filter) +
                    if (clientLikedCount > 0) " ($clientLikedCount)" else "",
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (displayedLooks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = appString(R.string.showcase_empty_title),
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = appString(R.string.showcase_empty_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 162.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 24.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (clientLikedCount > 0) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Favorite,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = appString(R.string.showcase_shortlist_count, clientLikedCount),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    }

                    itemsIndexed(
                        items = displayedLooks,
                        key = { _, look -> look.id },
                    ) { index, look ->
                        LookPhotoCard(
                            look = look,
                            isFavoriteActive = look.isClientLiked,
                            onClick = { activePagerIndex = index },
                            onFavoriteClick = { onToggleClientLiked(look) },
                        )
                    }
                }
            }
        }

        // Full-Screen Swipeable Client Lookbook Pager
        val startIndex = activePagerIndex
        if (startIndex != null && displayedLooks.isNotEmpty()) {
            ShowcaseFullScreenPager(
                looks = displayedLooks,
                initialIndex = startIndex.coerceIn(0, displayedLooks.lastIndex),
                onToggleClientLiked = onToggleClientLiked,
                onShareLook = onShareLook,
                onClose = { activePagerIndex = null },
            )
        }
    }

    if (showPinDialog) {
        ShowcasePinExitDialog(
            expectedPin = settings.showcasePin,
            onSuccess = {
                showPinDialog = false
                onExitShowcase()
            },
            onDismiss = { showPinDialog = false },
        )
    }
}

@Composable
private fun ShowcaseFullScreenPager(
    looks: List<LookEntity>,
    initialIndex: Int,
    onToggleClientLiked: (LookEntity) -> Unit,
    onShareLook: (LookEntity) -> Unit,
    onClose: () -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = initialIndex) { looks.size }
    val currentLook = looks[pagerState.currentPage]
    val category = LookCategory.fromKey(currentLook.categoryKey)
    val context = LocalContext.current

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("showcase_fullscreen_pager"),
        color = Color.Black,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val look = looks[page]
                var scale by remember(look.id) { mutableFloatStateOf(1f) }
                var offset by remember(look.id) { mutableStateOf(Offset.Zero) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(look.id) {
                            detectTapGestures(
                                onDoubleTap = {
                                    scale = if (scale > 1.2f) 1f else 2f
                                    offset = Offset.Zero
                                },
                            )
                        }
                        .pointerInput(look.id) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 4f)
                                scale = newScale
                                offset = if (newScale > 1f) {
                                    offset + pan
                                } else {
                                    Offset.Zero
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(File(look.localFilePath))
                            .crossfade(true)
                            .build(),
                        contentDescription = look.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y,
                            ),
                    )
                }
            }

            // Top Bar Overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("pager_close_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = appString(R.string.action_back),
                            tint = Color.White,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.55f),
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${looks.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }

                IconButton(
                    onClick = { onShareLook(currentLook) },
                    modifier = Modifier.testTag("pager_share_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = appString(R.string.action_share_client),
                            tint = Color.White,
                        )
                    }
                }
            }

            // Bottom Caption & Client Like Action
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                        ),
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary,
                        ) {
                            Text(
                                text = appString(category.labelRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Text(
                            text = currentLook.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (currentLook.notes.isNotBlank()) {
                            Text(
                                text = currentLook.notes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.82f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Button(
                        onClick = { onToggleClientLiked(currentLook) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (currentLook.isClientLiked) {
                                Color(0xFFE94B77)
                            } else {
                                Color.White.copy(alpha = 0.2f)
                            },
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("pager_client_like_button"),
                    ) {
                        Icon(
                            imageVector = if (currentLook.isClientLiked) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Outlined.FavoriteBorder
                            },
                            contentDescription = appString(R.string.action_client_liked),
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(appString(R.string.action_client_liked))
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowcasePinExitDialog(
    expectedPin: String,
    onSuccess: () -> Unit,
    onDismiss: () -> Unit,
) {
    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(appString(R.string.showcase_pin_prompt_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = enteredPin,
                    onValueChange = {
                        enteredPin = it.filter { ch -> ch.isDigit() }.take(4)
                        isError = false
                    },
                    label = { Text(appString(R.string.showcase_pin_prompt_hint)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = isError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("showcase_pin_input"),
                )
                if (isError) {
                    Text(
                        text = appString(R.string.showcase_pin_wrong),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (enteredPin == expectedPin) {
                        onSuccess()
                    } else {
                        isError = true
                    }
                },
                modifier = Modifier.testTag("showcase_pin_confirm_button"),
            ) {
                Text(appString(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(appString(R.string.action_cancel))
            }
        },
    )
}
