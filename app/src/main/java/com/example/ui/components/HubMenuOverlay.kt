package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppSaveData
import com.example.ui.MainTab
import com.example.ui.theme.CanvasDarkBottom
import com.example.ui.theme.CanvasDarkMid
import com.example.ui.theme.CanvasDarkTop
import com.example.ui.theme.CanvasLightBottom
import com.example.ui.theme.CanvasLightMid
import com.example.ui.theme.CanvasLightTop

private data class HubTileItem(
    val title: String,
    val icon: ImageVector,
    val badgeColors: List<Color>,
    val iconTint: Color,
    val isActive: Boolean,
    val showDot: Boolean = false,
    val testTag: String,
    val onClick: () -> Unit,
)

/**
 * Full-screen unified 2×3 icon Hub menu overlay (replaces bottom/rail navigation tabs completely),
 * styled after the reference Replika menu screenshot with adaptive Dark/Light blue gradient canvas.
 */
@Composable
fun HubMenuOverlay(
    visible: Boolean,
    currentTab: MainTab,
    darkTheme: Boolean,
    saveData: AppSaveData,
    onClose: () -> Unit,
    onSelectTab: (MainTab) -> Unit,
    onOpenCameraGallery: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    onQuickSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.96f),
        exit = fadeOut() + scaleOut(targetScale = 0.96f),
        modifier = modifier,
    ) {
        val bgGradient = if (darkTheme) {
            listOf(CanvasDarkTop, CanvasDarkMid, CanvasDarkBottom)
        } else {
            listOf(CanvasLightTop, CanvasLightMid, CanvasLightBottom)
        }

        val tiles = listOf(
            HubTileItem(
                title = "مترجم",
                icon = Icons.Rounded.ChatBubble,
                badgeColors = listOf(Color(0xFFFFFFFF), Color(0xFFDCE6FF)),
                iconTint = Color(0xFF3E56B0),
                isActive = currentTab == MainTab.TRANSLATOR,
                testTag = "hub_translator",
                onClick = { onSelectTab(MainTab.TRANSLATOR) },
            ),
            HubTileItem(
                title = "دوربین و گالری",
                icon = Icons.Rounded.CameraAlt,
                badgeColors = listOf(Color(0xFF6EF5E0), Color(0xFF1BBFA6)),
                iconTint = Color(0xFF064B41),
                isActive = false,
                showDot = true,
                testTag = "hub_camera_gallery",
                onClick = onOpenCameraGallery,
            ),
            HubTileItem(
                title = "فرهنگ لغات",
                icon = Icons.Rounded.MenuBook,
                badgeColors = listOf(Color(0xFFFF6EA8), Color(0xFFE02B72)),
                iconTint = Color.White,
                isActive = currentTab == MainTab.DICTIONARY,
                testTag = "hub_dictionary",
                onClick = { onSelectTab(MainTab.DICTIONARY) },
            ),
            HubTileItem(
                title = "راهنما",
                icon = Icons.Rounded.School,
                badgeColors = listOf(Color(0xFF5CE1FF), Color(0xFF159CE4)),
                iconTint = Color(0xFF063759),
                isActive = currentTab == MainTab.GUIDE,
                testTag = "hub_guide",
                onClick = { onSelectTab(MainTab.GUIDE) },
            ),
            HubTileItem(
                title = "درباره ما",
                icon = Icons.Rounded.Info,
                badgeColors = listOf(Color(0xFFFFEC85), Color(0xFFF5B627)),
                iconTint = Color(0xFF4A3100),
                isActive = currentTab == MainTab.ABOUT,
                testTag = "hub_about",
                onClick = { onSelectTab(MainTab.ABOUT) },
            ),
            HubTileItem(
                title = "تنظیمات",
                icon = Icons.Rounded.Settings,
                badgeColors = listOf(Color(0xFFE8EDF5), Color(0xFFB5C2D6)),
                iconTint = Color(0xFF2B3548),
                isActive = currentTab == MainTab.SETTINGS,
                testTag = "hub_settings",
                onClick = { onSelectTab(MainTab.SETTINGS) },
            ),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(bgGradient))
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top Close Button (matching reference screenshot)
            Surface(
                color = Color.White.copy(alpha = if (darkTheme) 0.14f else 0.22f),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("hub_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "بستن منو",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            // Progress Badge in top start
            Surface(
                color = Color.White.copy(alpha = if (darkTheme) 0.12f else 0.20f),
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(horizontal = 18.dp, vertical = 18.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFFFD86B),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "سطح ${saveData.level} • ${saveData.xp} امتیاز",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
            }

            // Centered 2×3 Colorful Icon Grid
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                tiles.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        pair.forEach { item ->
                            HubIconTile(
                                item = item,
                                darkTheme = darkTheme,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Bottom quick action chips (Theme Switch + Quick Game Save)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = Color.White.copy(alpha = if (darkTheme) 0.12f else 0.22f),
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .clickable(onClick = onToggleDarkTheme)
                        .testTag("hub_theme_toggle"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (darkTheme) "تم روشن" else "تم تاریک",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                        )
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = if (darkTheme) 0.12f else 0.22f),
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .clickable(onClick = onQuickSave)
                        .testTag("hub_quick_save"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Save,
                            contentDescription = null,
                            tint = Color(0xFF9DF7DE),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "ذخیره پیشرفت",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HubIconTile(
    item: HubTileItem,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    val activeBg = if (item.isActive) {
        Color.White.copy(alpha = if (darkTheme) 0.16f else 0.26f)
    } else {
        Color.Transparent
    }
    val activeBorder = if (item.isActive) {
        BorderStroke(1.2.dp, Color.White.copy(alpha = 0.28f))
    } else {
        null
    }

    Surface(
        color = activeBg,
        shape = RoundedCornerShape(26.dp),
        border = activeBorder,
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = item.onClick)
            .testTag(item.testTag),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 10.dp),
        ) {
            if (item.showDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 6.dp)
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFDE59)),
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .shadow(elevation = 10.dp, shape = RoundedCornerShape(22.dp), clip = false)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(item.badgeColors)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = item.iconTint,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}
