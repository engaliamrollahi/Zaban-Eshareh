package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R

@Composable
fun GuideScreen(
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_guide_banner),
                            contentDescription = stringResource(R.string.guide_banner_cd),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xFF10182B).copy(alpha = 0.86f))
                                    )
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(50.dp),
                            ) {
                                Text(
                                    text = "راهنمای کامل نسخه ${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Text(
                                text = "آموزش سریع کار با طراحی آبی جدید و منوی یکپارچه",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            item {
                GuideCardItem(
                    icon = Icons.Rounded.GridView,
                    title = "منوی یکپارچه آیکونی (بدون تب پایین)",
                    body = "در طراحی جدید نسخه ۲.۱، نوار تب‌ها حذف شده است. با لمس دکمه منو (≡) در بالای صفحه آبی، شبکه ۲×۳ آیکون‌های رنگی باز می‌شود و به همه بخش‌ها (مترجم، دوربین و گالری، فرهنگ لغات، راهنما، درباره ما و تنظیمات) دسترسی دارید.",
                )
            }
            item {
                GuideCardItem(
                    icon = Icons.Rounded.Face,
                    title = "کاراکتر شناور در صفحه آبی و حباب‌های گفتگو",
                    body = "کاراکتر استودیویی شما (مرد/زن واقعی یا انیمیشنی پیکساری) با دست‌های پیوسته مستقیماً درون پس‌زمینه آبی قرار دارد. آخرین ترجمه به‌صورت حباب گفتگوی مدرن بالای نوار «شروع به نوشتن…» نمایش داده می‌شود و با دکمه‌های زیر حباب می‌توانید امتیاز دهید یا اشاره را تکرار کنید.",
                )
            }
            item {
                GuideCardItem(
                    icon = Icons.Rounded.DarkMode,
                    title = "تغییر سریع تم تاریک و روشن",
                    body = "با آیکون خورشید/ماه در نوار بالای صفحه یا داخل منوی آیکونی و همچنین پوشه «ظاهر و تم» در تنظیمات، می‌توانید بین تم تاریک (آبی سرمه‌ای شب) و تم روشن (آبی نیلی شفاف با حباب‌های سفید) جابه‌جا شوید.",
                )
            }
            item {
                GuideCardItem(
                    icon = Icons.Rounded.HighQuality,
                    title = "تنظیم گرافیک از «خیلی پایین» تا «ماکسیمم»",
                    body = "در تنظیمات ← پوشه «کیفیت گرافیک و کاراکتر»، ۶ سطح کیفیت گرافیکی وجود دارد. روی گوشی‌های قدیمی «خیلی پایین» یا «پایین» بیشترین سرعت و کمترین مصرف باتری را می‌دهد و روی گوشی‌های قوی «فوق‌العاده» و «ماکسیمم» تمام جزئیات نور، بوکه، سایه، بافت لباس و خطوط کف دست را فعال می‌کند.",
                )
            }
            item {
                GuideCardItem(
                    icon = Icons.Rounded.FolderOpen,
                    title = "تنظیمات پوشه‌بندی‌شده و مرتب",
                    body = "تمام تنظیمات درون ۶ پوشه بازشونده مرتب شده‌اند: ظاهر و تم، کیفیت گرافیک و کاراکتر، پخش/انیمیشن/دوربین، صوت فارسی (TTS)، ذخیره بازی و پیشرفت، و به‌روزرسانی و سیستم.",
                )
            }
            item {
                GuideCardItem(
                    icon = Icons.Rounded.Save,
                    title = "حالت ذخیره بازی، سطح و فایل پشتیبان (JSON)",
                    body = "با هر ترجمه، تمرین از فرهنگ لغات یا تشخیص با دوربین، امتیاز (XP) و سطح شما (نمایش در نوار سبز بالای صفحه اصلی) افزایش می‌یابد. از پوشه «ذخیره بازی» می‌توانید پیشرفت را فوری ذخیره کرده، فایل پشتیبان JSON بگیرید یا فایل قبلی را بازیابی کنید.",
                )
            }
            item {
                GuideCardItem(
                    icon = Icons.Rounded.CameraAlt,
                    title = "دوربین زنده و گالری عکس/فیلم",
                    body = "دکمه دوربین کنار کادر نوشتن، تشخیص زنده حرکات چهره و دست را باز می‌کند. همچنین از علامت «+» درون کادر پیام می‌توانید عکس یا فیلم را از گالری انتخاب کنید تا مستقیماً ترجمه شود.",
                )
            }
            item {
                GuideCardItem(
                    icon = Icons.Rounded.RecordVoiceOver,
                    title = "خوانش صوتی فارسی آنلاین و آفلاین",
                    body = "می‌توانید حالت TTS آنلاین (کیفیت طبیعی با هوش مصنوعی Gemini) یا آفلاین (موتور فارسی گوشی) را از نوار ابزار کناری یا پوشه «صوت فارسی» در تنظیمات انتخاب کنید.",
                )
            }
            item {
                GuideCardItem(
                    icon = Icons.Rounded.MenuBook,
                    title = "فرهنگ لغات و انگشت‌نگاری فارسی",
                    body = "برای یادگیری گام‌به‌گام واژگان پرکاربرد به فرهنگ لغات سر بزنید یا با زدن «+» کنار کادر نوشتن، هر متن فارسی را حرف‌به‌حرف انگشت‌نگاری کنید.",
                )
            }
            item {
                GuideCardItem(
                    icon = Icons.Rounded.SystemUpdate,
                    title = "آپدیت کم‌حجم گوگل پلی",
                    body = "به‌کمک ساختار App Bundle و سیستم In-App Updates، در صورت انتشار نسخه جدید در گوگل پلی تنها بخش‌های تغییرکرده در پس‌زمینه دانلود می‌شوند.",
                )
            }
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text(
                            text = "نکته: تمام اطلاعات کاربری و ذخیره بازی به‌صورت امن و بدون نیاز به مجوز دسترسی به حافظه گوشی نگهداری و پشتیبان‌گیری می‌شوند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun GuideCardItem(
    icon: ImageVector,
    title: String,
    body: String,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
