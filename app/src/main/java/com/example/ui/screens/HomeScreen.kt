package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ExtraPentatonicModule
import com.example.model.LessonChapter
import com.example.model.ModuleLevel
import com.example.ui.components.Mini3DLogoBadge
import com.example.ui.components.NeonDeveloperText
import com.example.ui.components.ThreeDActionButton
import com.example.ui.components.ThreeDHeadlineText
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.SplashDeepIndigo
import com.example.ui.theme.SplashElectricCyan
import com.example.ui.theme.SplashMidnightBlue
import com.example.ui.theme.SplashWarmGold
import androidx.compose.ui.text.style.TextAlign

@Composable
fun HomeScreen(
    chapters: List<LessonChapter>,
    completedChapterIds: Set<String>,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onSelectChapter: (LessonChapter) -> Unit,
    onOpenExplorer: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLevel by remember { mutableStateOf<ModuleLevel?>(null) }

    val filteredChapters = remember(chapters, selectedLevel) {
        if (selectedLevel == null) chapters else chapters.filter { it.level == selectedLevel }
    }

    val totalCount = chapters.size.coerceAtLeast(1)
    val completedCount = completedChapterIds.count { id -> chapters.any { it.id == id } }
    val progressRatio = completedCount.toFloat() / totalCount.toFloat()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header with 3D Logo Badge, 3D Title & Raised 3D Theme Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Mini3DLogoBadge()
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            ThreeDHeadlineText(
                                text = stringResource(R.string.app_name),
                                fontSize = 24.sp,
                                lineHeight = 28.sp,
                                letterSpacing = 0.4.sp,
                                textAlign = TextAlign.Start,
                                frontColors = if (isDarkMode) {
                                    listOf(Color.White, SplashElectricCyan)
                                } else {
                                    listOf(MaterialTheme.colorScheme.primary, Color(0xFF3959B8))
                                },
                                extrudeDeepColor = if (isDarkMode) Color(0xFF040A1E) else Color(0xFF0E1B47),
                                extrudeMidColor = if (isDarkMode) Color(0xFF1A468E) else Color(0xFF7D95DC),
                                glowColor = if (isDarkMode) SplashElectricCyan else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            )
                            Text(
                                text = stringResource(R.string.app_tagline),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .shadow(elevation = 6.dp, shape = CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surface,
                                        MaterialTheme.colorScheme.surfaceVariant
                                    )
                                )
                            )
                            .border(
                                width = 1.2.dp,
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
                                shape = CircleShape
                            )
                            .testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = stringResource(R.string.cd_toggle_theme),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Hero Banner Card with generated art
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_music_theory_1796197558997),
                            contentDescription = stringResource(R.string.cd_hero_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(192.dp)
                        )
                        // Readability gradient overlay
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(192.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF0E1938).copy(alpha = 0.92f),
                                            Color(0xFF142454).copy(alpha = 0.72f),
                                            Color(0xFF0E1938).copy(alpha = 0.35f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF5B731).copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, Color(0xFFF5B731).copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "MODUL TEORI MUSIK LENGKAP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFD66E),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Pahami Akor, Progresi & Harmoni Secara Visual",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 2
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ThreeDActionButton(
                                    onClick = onOpenExplorer,
                                    topColor = Color(0xFFFFEC8B),
                                    faceColor = Color(0xFFF5B731),
                                    bottomLipColor = Color(0xFFA66B00),
                                    borderGlowColor = SplashElectricCyan,
                                    contentColor = Color(0xFF1A1E2E),
                                    cornerRadius = 14.dp,
                                    extrusionDepth = 5.dp,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                                    modifier = Modifier.testTag("hero_explore_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Piano,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Lab Piano & Gitar",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Progres: $completedCount/$totalCount Bab",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { progressRatio },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = Color(0xFF4CDAC9),
                                        trackColor = Color.White.copy(alpha = 0.25f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Level Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = selectedLevel == null,
                            onClick = { selectedLevel = null },
                            label = { Text("Semua (${chapters.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("filter_all")
                        )
                    }
                    items(ModuleLevel.entries) { level ->
                        val isSelected = selectedLevel == level
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedLevel = if (isSelected) null else level },
                            label = { Text(level.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("filter_${level.name.lowercase()}")
                        )
                    }
                }
            }

            // Chapter Cards grouped nicely
            items(filteredChapters, key = { it.id }) { chapter ->
                val isCompleted = chapter.id in completedChapterIds
                ChapterCard(
                    chapter = chapter,
                    isCompleted = isCompleted,
                    onClick = { onSelectChapter(chapter) }
                )
            }

            // Developer Attribution Neon Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent,
                    border = BorderStroke(
                        width = 1.5.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                SplashElectricCyan.copy(alpha = 0.85f),
                                SplashWarmGold.copy(alpha = 0.85f),
                                Color(0xFFFF6EC7).copy(alpha = 0.85f)
                            )
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("developer_credit_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        SplashMidnightBlue,
                                        SplashDeepIndigo,
                                        Color(0xFF1A1E47)
                                    )
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            SplashElectricCyan.copy(alpha = 0.25f),
                                            SplashWarmGold.copy(alpha = 0.25f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = stringResource(R.string.developer_label),
                                tint = SplashWarmGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${stringResource(R.string.developer_label)} • © 2026",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = SplashElectricCyan.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            NeonDeveloperText(
                                text = stringResource(R.string.developer_name),
                                textAlign = TextAlign.Start,
                                widthScaleFactor = 0.048f,
                                minSp = 15.5f,
                                maxSp = 21f
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ChapterCard(
    chapter: LessonChapter,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    val levelColor = when (chapter.level) {
        ModuleLevel.DASAR -> MaterialTheme.colorScheme.tertiary
        ModuleLevel.MENENGAH -> MaterialTheme.colorScheme.primary
        ModuleLevel.LANJUT -> MaterialTheme.colorScheme.secondary
        ModuleLevel.REFERENSI -> Color(0xFF7B61FF)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("chapter_card_${chapter.chapterNumber}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) CorrectGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Chapter number badge
            val isExtra = chapter.id == ExtraPentatonicModule.EXTRA_CHAPTER_ID
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(levelColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isExtra) "★" else "${chapter.chapterNumber}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = levelColor
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = levelColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = if (isExtra) "Bab Ekstra" else chapter.level.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = levelColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${chapter.readingMinutes} mnt",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = chapter.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when (chapter.id) {
                            "bab_5_dasar_harmoni" -> "Lab Konsonansi, Kadens & Pemutar Progresi"
                            ExtraPentatonicModule.EXTRA_CHAPTER_ID -> "Lab Pentatonis Mayor/Minor & 5 Tuts Hitam"
                            else -> "${chapter.interactivePresets.size} contoh akor interaktif"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (isCompleted) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Bab selesai",
                    tint = CorrectGreen,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                    contentDescription = "Buka bab",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
