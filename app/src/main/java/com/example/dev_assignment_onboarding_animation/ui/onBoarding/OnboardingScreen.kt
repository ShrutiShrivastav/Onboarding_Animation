package com.example.dev_assignment_onboarding_animation.ui.onBoarding


import androidx.compose.animation.*
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Scaffold
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.core.graphics.toColorInt
import com.example.dev_assignment_onboarding_animation.ui.theme.DarkBackground
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel = remember { OnboardingViewModel() }
) {
    val uiState = viewModel.uiState
    val visiblePages = viewModel.visiblePages
    val animationCompleted = viewModel.animationCompleted
    val phase by remember { viewModel::phase }
    var selectedPageForBg by remember { mutableStateOf<OnboardingPage?>(null) }
    val bgBrush = when {
        !animationCompleted && visiblePages.isNotEmpty() -> {
            gradientBrushForPage(visiblePages.last())
        }

        selectedPageForBg != null -> {
            gradientBrushForPage(selectedPageForBg!!)
        }

        else -> {
            Brush.verticalGradient(colors = listOf(DarkBackground, DarkBackground))
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        when (phase) {
            OnboardingPhase.WELCOME -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF201929)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Welcome to",
                            color = Color.White,
                            fontSize = 24.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Onboarding",
                            color = Color(0xFFF8DC83),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            OnboardingPhase.ANIMATION -> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            modifier = Modifier.padding(top = 30.dp),
                            title = {
                                Text(
                                    "Onboarding",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            },
                            navigationIcon = {
                                IconButton(onClick = {
                                    viewModel.phase = OnboardingPhase.WELCOME
                                }) {
                                    Icon(
                                        Icons.Default.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White
                                    )
                                }
                            },
                            backgroundColor = Color.Transparent,
                            elevation = 0.dp
                        )
                    },
                    backgroundColor = Color.Transparent
                ) { innerPadding ->
                    AnimatedExpandableOnboardingList(
                        pages = viewModel.visiblePages,
                        animationCompleted = viewModel.animationCompleted,
                        expandedMapForPhased = viewModel.expandedMapForPhased,
                        tiltMap = viewModel.tiltMap,
                        selectedPageForBg = selectedPageForBg,
                        phase = phase,
                        modifier = Modifier.padding(innerPadding),
                        onPageClick = { clickedPage ->
                            selectedPageForBg = clickedPage
                        }
                    )

                }
            }

            OnboardingPhase.LANDING -> {
                OnboardingLandingPage(
                    onBack = { viewModel.phase = OnboardingPhase.ANIMATION }
                )
            }
        }

        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }

        uiState.error?.let { errorMsg ->
            Text(
                text = errorMsg,
                color = Color.Red,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
fun AnimatedExpandableOnboardingList(
    pages: List<OnboardingPage>,
    animationCompleted: Boolean,
    expandedMapForPhased: SnapshotStateMap<Int, Boolean>,
    tiltMap: SnapshotStateMap<Int, Float>,
    selectedPageForBg: OnboardingPage?,
    phase: OnboardingPhase,
    onPageClick: (OnboardingPage?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    var lastActivePage by remember { mutableStateOf(selectedPageForBg) }

    LaunchedEffect(pages.size, phase) {
        if (phase == OnboardingPhase.ANIMATION && !animationCompleted && pages.isNotEmpty()) {
            val newIndex = pages.lastIndex
            expandedMapForPhased[newIndex] = true
            lastActivePage = pages.last()
            onPageClick(lastActivePage)

            // Tilt the previous item briefly
            if (newIndex > 0) {
                val prevIndex = newIndex - 1
                tiltMap[prevIndex] = if (prevIndex % 2 == 0) 10f else -10f

                launch {
                    delay(1000L)
                    tiltMap[prevIndex] = 0f
                }

                expandedMapForPhased[prevIndex] = false
            }

            try {
                listState.animateScrollToItem(0)
            } catch (_: Exception) {
            }
        }
    }

    LazyColumn(
        state = listState,
        reverseLayout = true,
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp)
    ) {
        itemsIndexed(pages, key = { _, page -> page.hashCode() }) { index, page ->
            val isExpanded = expandedMapForPhased[index] ?: true
            val tiltAngle = tiltMap[index] ?: 0f
            val clickEnabled = animationCompleted
            val containerColor = lastActivePage?.let {
                Color(it.startGradient.toColorInt()).darken(factor = 0.7f, alpha = 0.85f)
            } ?: Color(page.startGradient.toColorInt()).darken(factor = 0.7f, alpha = 0.85f)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationZ = tiltAngle
                        transformOrigin = TransformOrigin(0.5f, 0.3f) // tilt pivot slightly upwards
                    }
                    .animateItem()
                    .clickable(enabled = clickEnabled) {
                        expandedMapForPhased[index] = !(expandedMapForPhased[index] ?: false)
                        lastActivePage = page
                        onPageClick(page)
                    },
                shape = RoundedCornerShape(30.dp),
                elevation = 6.dp,
                backgroundColor = containerColor
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                        .padding(12.dp)
                ) {
                    if (!isExpanded) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = page.imageUrl,
                                contentDescription = page.collapsedText,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = page.collapsedText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )

                            IconButton(
                                onClick = { if (clickEnabled) expandedMapForPhased[index] = true },
                                enabled = clickEnabled
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 2 },
                        exit = fadeOut(tween(300)) + slideOutVertically(tween(300)) { it / 2 }
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            AsyncImage(
                                model = page.imageUrl,
                                contentDescription = page.expandedText,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(340.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(30.dp))
                            Text(
                                modifier = Modifier.fillMaxWidth(),
                                text = splitExpandedText(page.expandedText),
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

fun splitExpandedText(text: String): String {
    return if (text.contains(",")) {
        // split at first comma
        val parts = text.split(",", limit = 2)
        parts.joinToString("\n") { it.trim() }
    } else {
        // split at third space
        val words = text.split(" ")
        if (words.size > 3) {
            val firstLine = words.take(3).joinToString(" ")
            val secondLine = words.drop(3).joinToString(" ")
            "$firstLine\n$secondLine"
        } else {
            text
        }
    }
}

@Composable
fun OnboardingLandingPage(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.padding(top = 30.dp),
                title = {
                    Text(
                        text = "Landing Page",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                backgroundColor = DarkBackground
            )
        },
        backgroundColor = DarkBackground,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Landing page",
                style = MaterialTheme.typography.h5,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun gradientBrushForPage(page: OnboardingPage): Brush {
    val base = parseColorOrDefault(page.startGradient, DarkBackground)

    val start = parseColorOrDefault(page.startGradient, base)
    val end = parseColorOrDefault(page.endGradient, base)

    return if (start != end) {
        // Use JSON-provided gradient
        Brush.verticalGradient(colors = listOf(start, end))
    } else {
        val darker = start.copy(
            red = (start.red * 0.4f).coerceAtLeast(0f),
            green = (start.green * 0.4f).coerceAtLeast(0f),
            blue = (start.blue * 0.4f).coerceAtLeast(0f),
        )
        Brush.verticalGradient(
            colors = listOf(darker, start)
        )
    }
}


fun parseColorOrDefault(hex: String?, default: Color = Color.Black): Color {
    return try {
        if (hex.isNullOrBlank()) default else Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        default
    }
}

fun Color.darken(factor: Float = 0.85f, alpha: Float = 0.9f): Color {
    val r = (red * factor).coerceIn(0f, 1f)
    val g = (green * factor).coerceIn(0f, 1f)
    val b = (blue * factor).coerceIn(0f, 1f)
    return Color(r, g, b, alpha = alpha)
}


