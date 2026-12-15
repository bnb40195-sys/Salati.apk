package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.services.DigitFormatter
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.GoldAccent

data class ArticleDetailSection(
    val headingAr: String,
    val bodyAr: String,
    val highlightAccent: Boolean = false
)

/**
 * Unified Full-Screen Reader Modal modeled after Image 4 (Back, Share, A-, A+, Copy, "نافذة")
 * with an interactive floating Popup Window ("نافذة").
 * Used seamlessly across Battles (غزوة ودان وغيرها), Islamic Info (معلومات الإسلامي), and Stories (قصص).
 */
@Composable
fun FullScreenArticleModalReader(
    titleAr: String,
    subtitleAr: String = "",
    badgeAr: String = "",
    bodyAr: String,
    sections: List<ArticleDetailSection> = emptyList(),
    sharePayload: String,
    digitType: String = "western",
    fontFamily: FontFamily = FontFamily.Default,
    fontSizeDelta: Int = 0,
    isPlaying: Boolean = false,
    onPlayPause: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onPrevious: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    previousLabel: String = "السابق",
    nextLabel: String = "التالي",
    onLaunchAudioPlayer: (() -> Unit)? = null,
    headerContent: (@Composable () -> Unit)? = null,
    onBack: () -> Unit,
    testTagPrefix: String = "article"
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var isCopied by remember(titleAr, bodyAr) { mutableStateOf(false) }

    fun copyContent() {
        clipboardManager.setText(AnnotatedString(DigitFormatter.format(sharePayload, digitType)))
        isCopied = true
    }

    fun shareContent() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, DigitFormatter.format(sharePayload, digitType))
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة $titleAr"))
    }

    Dialog(
        onDismissRequest = onBack,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0E1110))
                .testTag("${testTagPrefix}_fullscreen_reader")
        ) {
            // Image 4 Top Action Bar (Back, Share, A-, A+, Copy, "نافذة", Title)
            Surface(
                color = Color(0xFF0F261F),
                tonalElevation = 4.dp,
                border = BorderStroke(0.5.dp, GoldAccent.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .testTag("${testTagPrefix}_fullscreen_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "العودة",
                                    tint = Color.White
                                )
                            }

                            IconButton(
                                onClick = onDecreaseFont,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("${testTagPrefix}_fullscreen_zoom_out_btn")
                            ) {
                                Text(
                                    text = "A-",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }

                            IconButton(
                                onClick = onIncreaseFont,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("${testTagPrefix}_fullscreen_zoom_in_btn")
                            ) {
                                Text(
                                    text = "A+",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldAccent
                                )
                            }
                        }

                        Text(
                            text = titleAr,
                            color = GoldAccent,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 6.dp, end = 4.dp)
                        )
                    }
                }
            }

            // Full-Screen Scrollable Reading Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                headerContent?.invoke()

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Image1CardSurface,
                    border = BorderStroke(1.dp, if (isPlaying) EmeraldLight else GoldAccent.copy(alpha = 0.24f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image1CardActionHeader(
                            isPlaying = isPlaying,
                            isCopied = isCopied,
                            onPlayPause = onPlayPause,
                            onShare = ::shareContent,
                            onCopy = ::copyContent,
                            trailingBadgeText = badgeAr.ifBlank { null }
                        )

                        Text(
                            text = DigitFormatter.format(titleAr, digitType),
                            fontFamily = fontFamily,
                            fontSize = (22 + (fontSizeDelta / 2)).coerceIn(17, 30).sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GoldAccent,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (subtitleAr.isNotBlank()) {
                            Text(
                                text = DigitFormatter.format(subtitleAr, digitType),
                                fontFamily = fontFamily,
                                fontSize = (13.5f + (fontSizeDelta / 3f)).coerceIn(11f, 20f).sp,
                                color = Color.White.copy(alpha = 0.78f),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

                        if (bodyAr.isNotBlank()) {
                            Text(
                                text = DigitFormatter.format(bodyAr, digitType),
                                fontFamily = fontFamily,
                                fontSize = (16 + fontSizeDelta).coerceIn(13, 28).sp,
                                lineHeight = (27 + fontSizeDelta).coerceIn(21, 44).sp,
                                color = Color.White,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        sections.forEach { sec ->
                            if (sec.bodyAr.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (sec.highlightAccent) GoldAccent.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (sec.highlightAccent) GoldAccent.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.1f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            text = sec.headingAr,
                                            fontFamily = fontFamily,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (sec.highlightAccent) GoldAccent else EmeraldLight,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Text(
                                            text = DigitFormatter.format(sec.bodyAr, digitType),
                                            fontFamily = fontFamily,
                                            fontSize = (15 + fontSizeDelta).coerceIn(12, 27).sp,
                                            lineHeight = (25 + fontSizeDelta).coerceIn(20, 42).sp,
                                            color = Color.White.copy(alpha = 0.94f),
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (onLaunchAudioPlayer != null) {
                    OutlinedButton(
                        onClick = onLaunchAudioPlayer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("فتح في المشغل الصوتي المتكامل", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                    }
                }
            }

            // Bottom Navigation Bar (Previous / Next only)
            if (onPrevious != null || onNext != null) {
                Surface(
                    color = Color(0xFF0F261F),
                    border = BorderStroke(0.5.dp, GoldAccent.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onPrevious != null) {
                            OutlinedButton(
                                onClick = onPrevious,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text(previousLabel, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (onNext != null) {
                            Button(
                                onClick = onNext,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text(nextLabel, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
    }
}
