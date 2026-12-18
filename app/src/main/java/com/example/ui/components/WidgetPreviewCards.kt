package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.DailyInspirationItem
import com.example.data.local.IslamicDataset
import com.example.data.local.WidgetCustomConfig
import com.example.widget.QuranWidgetPlayerState
import com.example.widget.WidgetAppearanceConfig
import com.example.widget.WidgetAyahEntry

internal fun Color.withWidgetAlpha(percent: Int): Color =
    this.copy(alpha = (percent.coerceIn(20, 100) / 100f))

@Composable
fun AyahWidgetPreviewCard(
    entry: WidgetAyahEntry,
    config: WidgetAppearanceConfig,
    onRefresh: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val amiriFont = remember { FontFamily(Font(R.font.amiri)) }
    val bgColor = Color(config.bgColorHex).withWidgetAlpha(config.bgAlphaPercent)
    val textColor = Color(config.textColorHex)
    val refColor = Color(config.secondaryTextColorHex)
    val displayText = config.customText.ifBlank { entry.textAr }
    val displayRef = config.customReference.ifBlank { entry.referenceAr }
    val textSp = (19f * config.fontScale).coerceIn(13f, 26f)
    val refSp = (12.5f * config.fontScale).coerceIn(10f, 17f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ayah_widget_preview_card"),
        shape = RoundedCornerShape(config.cornerDp.coerceIn(0, 32).dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 148.dp)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(bottom = if (config.showRefreshButton) 26.dp else 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = displayText,
                    fontFamily = amiriFont,
                    fontSize = textSp.sp,
                    lineHeight = (textSp * 1.62f).sp,
                    color = textColor,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                if (config.showReference && displayRef.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = displayRef,
                        fontSize = refSp.sp,
                        color = refColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (config.showRefreshButton) {
                Box(modifier = Modifier.matchParentSize()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            IconButton(
                                onClick = { onRefresh?.invoke() },
                                enabled = onRefresh != null,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .testTag("ayah_widget_preview_refresh")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Autorenew,
                                    contentDescription = stringResource(R.string.widget_ayah_refresh_cd),
                                    tint = textColor,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerWidgetPreviewCard(
    playerState: QuranWidgetPlayerState,
    config: WidgetAppearanceConfig,
    appIconBitmap: ImageBitmap?,
    onToggleFav: (() -> Unit)? = null,
    onPrev: (() -> Unit)? = null,
    onPlayPause: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    onToggleRepeat: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bgColor = Color(config.bgColorHex).withWidgetAlpha(config.bgAlphaPercent)
    val primaryTint = Color(config.textColorHex)
    val secondaryTint = Color(config.secondaryTextColorHex)
    val accentTint = Color(config.accentColorHex)
    val titleSp = (17f * config.fontScale).coerceIn(13f, 22f)
    val subtitleSp = (11f * config.fontScale).coerceIn(9f, 15f)
    val qariLabel = remember(config.customQariId, playerState.qariNameAr) {
        when {
            config.customQariId.isNotBlank() ->
                IslamicDataset.qaris.firstOrNull { it.id == config.customQariId }?.nameAr.orEmpty()
            playerState.qariNameAr.isNotBlank() -> playerState.qariNameAr
            else -> ""
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .testTag("player_widget_preview_card"),
            shape = RoundedCornerShape(config.cornerDp.coerceIn(0, 32).dp),
            colors = CardDefaults.cardColors(containerColor = bgColor),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = playerState.surahTitleAr,
                        style = TextStyle(
                            fontSize = titleSp.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryTint,
                            shadow = Shadow(
                                color = Color(0x40000000),
                                offset = Offset(0f, 1f),
                                blurRadius = 3f
                            )
                        ),
                        textAlign = TextAlign.Right,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 6.dp)
                    )
                    if (config.showSubtitle && qariLabel.isNotBlank()) {
                        Text(
                            text = qariLabel,
                            fontSize = subtitleSp.sp,
                            color = secondaryTint,
                            textAlign = TextAlign.Right,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 6.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (config.showFavButton) {
                            IconButton(
                                onClick = { onToggleFav?.invoke() },
                                enabled = onToggleFav != null,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_widget_preview_fav")
                            ) {
                                Icon(
                                    imageVector = if (playerState.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = stringResource(R.string.widget_player_favorite_cd),
                                    tint = if (playerState.isFavorite) Color(0xFFFACC15) else primaryTint,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { onPrev?.invoke() },
                            enabled = onPrev != null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("player_widget_preview_prev")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SkipPrevious,
                                contentDescription = stringResource(R.string.widget_player_prev_cd),
                                tint = primaryTint,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        IconButton(
                            onClick = { onPlayPause?.invoke() },
                            enabled = onPlayPause != null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("player_widget_preview_play")
                        ) {
                            Icon(
                                imageVector = if (playerState.isPlaying || playerState.isBuffering) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = stringResource(R.string.widget_player_play_cd),
                                tint = primaryTint,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        IconButton(
                            onClick = { onNext?.invoke() },
                            enabled = onNext != null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("player_widget_preview_next")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SkipNext,
                                contentDescription = stringResource(R.string.widget_player_next_cd),
                                tint = primaryTint,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        if (config.showRepeatButton) {
                            IconButton(
                                onClick = { onToggleRepeat?.invoke() },
                                enabled = onToggleRepeat != null,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_widget_preview_repeat")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Repeat,
                                    contentDescription = stringResource(R.string.widget_player_repeat_cd),
                                    tint = if (playerState.isLooping) accentTint else primaryTint,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                if (config.showArtwork) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xF7FFFFFF),
                        border = BorderStroke(1.dp, Color(0x26000000)),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (appIconBitmap != null) {
                                Image(
                                    bitmap = appIconBitmap,
                                    contentDescription = stringResource(R.string.app_name),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = stringResource(R.string.app_name),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuoteHadithWidgetPreviewCard(
    item: DailyInspirationItem,
    config: WidgetAppearanceConfig,
    onRefresh: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val amiriFont = remember { FontFamily(Font(R.font.amiri)) }
    val bgColor = Color(config.bgColorHex).withWidgetAlpha(config.bgAlphaPercent)
    val textColor = Color(config.textColorHex)
    val refColor = Color(config.secondaryTextColorHex)
    val accentColor = Color(config.accentColorHex)
    val displayText = config.customText.ifBlank { item.textAr }
    val displayRef = config.customReference.ifBlank { item.referenceAr }
    val textSp = (when {
        displayText.length > 130 -> 13.5f
        displayText.length > 90 -> 15f
        displayText.length > 60 -> 16.5f
        else -> 18f
    } * config.fontScale).coerceIn(11f, 24f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("quote_widget_preview_card"),
        shape = RoundedCornerShape(config.cornerDp.coerceIn(0, 32).dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 152.dp)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(bottom = if (config.showRefreshButton) 26.dp else 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (config.showBadgeHeader) {
                    Text(
                        text = item.type.titleAr,
                        fontSize = (11.5f * config.fontScale).coerceIn(9.5f, 15f).sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Text(
                    text = displayText,
                    fontFamily = amiriFont,
                    fontSize = textSp.sp,
                    lineHeight = (textSp * 1.55f).sp,
                    color = textColor,
                    textAlign = TextAlign.Center,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis
                )
                if (config.showReference && displayRef.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = displayRef,
                        fontSize = (12f * config.fontScale).coerceIn(9.5f, 16f).sp,
                        color = refColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (config.showRefreshButton) {
                Box(modifier = Modifier.matchParentSize()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            IconButton(
                                onClick = { onRefresh?.invoke() },
                                enabled = onRefresh != null,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .testTag("quote_widget_preview_refresh")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Autorenew,
                                    contentDescription = stringResource(R.string.widget_quote_refresh_cd),
                                    tint = textColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrayerMiniPreviewCard(
    config: WidgetCustomConfig,
    modifier: Modifier = Modifier
) {
    val bgColor = Color(config.bgColorHex).withWidgetAlpha(config.bgAlphaPercent)
    val primaryText = Color(config.textPrimaryHex)
    val secondaryText = Color(config.textSecondaryHex)
    val accent = Color(config.accentHex)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("prayer_widget_preview_card"),
        shape = RoundedCornerShape(config.cardCornerDp.coerceIn(0, 32).dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (config.showNextPrayer) {
                        Text(
                            text = "الصلاة القادمة: العصر",
                            fontSize = (13f * config.fontScale).coerceIn(10f, 17f).sp,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                    if (config.showCountdown) {
                        Text(
                            text = "متبقي 01:25",
                            fontSize = (11.5f * config.fontScale).coerceIn(9.5f, 15f).sp,
                            color = secondaryText
                        )
                    }
                }
                if (config.showClock) {
                    Text(
                        text = "02:15",
                        fontSize = (22f * config.fontScale).coerceIn(16f, 28f).sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryText
                    )
                }
            }
            if (config.showLocation || config.showHijriDate) {
                Text(
                    text = listOfNotNull(
                        config.customCityLabel.ifBlank { "مكة المكرمة" }.takeIf { config.showLocation },
                        "6 رجب 1446".takeIf { config.showHijriDate }
                    ).joinToString(" • "),
                    fontSize = 11.sp,
                    color = secondaryText
                )
            }
            if (config.showPrayersRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("فجر" to "05:12", "ظهر" to "12:24", "عصر" to "03:40", "مغرب" to "06:08", "عشاء" to "07:38")
                        .forEach { (name, time) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(name, fontSize = 10.sp, color = if (name == "عصر") accent else secondaryText)
                                Text(time, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = if (name == "عصر") accent else primaryText)
                            }
                        }
                }
            }
            if (config.showDhikr && config.dhikrText.isNotBlank()) {
                Text(
                    text = config.dhikrText,
                    fontSize = 11.5.sp,
                    color = primaryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
