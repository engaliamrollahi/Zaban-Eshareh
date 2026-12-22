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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.ZoomIn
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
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
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF06131C).copy(alpha = 0.88f),
                                            Color(0xFF06131C).copy(alpha = 0.45f),
                                            Color.Transparent,
                                        )
                                    )
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondary,
                                shape = RoundedCornerShape(50.dp),
                            ) {
                                Text(
                                    text = "راهنمای نسخه ${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Text(
                                text = "راهنمای کامل استودیو سه‌بعدی و شخصی‌سازی",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                            Text(
                                text = "تسلط بر پیش‌نمایش زنده، حالت آینه‌ای، تغییر رنگ مو و چشم، اندازه متن و اصول زبان اشاره ایرانی",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                            )
                        }
                    }
                }
            }

            item {
                GuideSectionCard(
                    title = "کنترل صحنه سه‌بعدی و شخصی‌سازی زنده (نسخه ۱.۳)",
                    items = listOf(
                        GuideItem(
                            icon = Icons.Rounded.Swipe,
                            title = "چرخش روان ۳۶۰ درجه",
                            body = "انگشت خود را روی صحنه بکشید تا زاویه دید به نرمی پیرامون چهره و دستان مدل انسانی بچرخد. دوبار ضربه سریع زاویه دوربین را به حالت پیش‌فرض برمی‌گرداند.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.ZoomIn,
                            title = "بزرگ‌نمایی دو انگشتی (Pinch-to-Zoom)",
                            body = "با باز و بسته کردن دو انگشت روی صحنه می‌توانید روی مفاصل انگشتان، ناخن‌ها، عنبیه چشم و حالت لب‌ها زوم دقیق انجام دهید.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.LightMode,
                            title = "پیش‌نمایش زنده در تب تنظیمات",
                            body = "در نسخه ۱.۳، با تغییر رنگ مو و ابرو، رنگ چشم، رنگ پوست، شال/حجاب، لباس، نورپردازی یا پس‌زمینه استودیو، نتیجه را بلافاصله روی مدل زنده بالای تنظیمات ببینید.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.SlowMotionVideo,
                            title = "حالت آینه‌ای، شدت مسیر و خوانایی متن",
                            body = "حالت آینه‌ای تصویر را افقی قرینه می‌کند تا تمرین کنار صفحه ساده شود. همچنین می‌توانید رنگ اصلی برنامه، اندازه فونت و ضخامت رد نورانی حرکت دست‌ها را تنظیم کنید.",
                        ),
                    ),
                )
            }

            item {
                GuideSectionCard(
                    title = "۵ رکن اصلی در زبان اشاره ایرانی (زاا)",
                    items = listOf(
                        GuideItem(
                            icon = Icons.Rounded.PanTool,
                            title = "۱. شکل دست (Handshape)",
                            body = "حالت باز، مشت، قلاب یا تماس سرانگشتان معنی واژه را مشخص می‌کند. از زاویه «نمای دست‌ها» یا زوم دو انگشتی کمک بگیرید.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.RotateRight,
                            title = "۲. جهت کف دست (Orientation)",
                            body = "چرخش مچ و جهت کف دست نقش فاعل، مفعول و جهت ارتباط با مخاطب را تعیین می‌کند.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.Place,
                            title = "۳. محل اجرا (Location)",
                            body = "ارتفاع دست نسبت به سر، چانه و سینه معنایی مستقل می‌سازد؛ مانند تفاوت «مادر» (چانه) و «پدر» (پیشانی).",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.Timeline,
                            title = "۴. مسیر حرکت (Movement)",
                            body = "خط نورانی سه‌بعدی دنباله دست مسیر قوسی، مستقیم یا تکراری حرکت را شفاف می‌کند.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.Face,
                            title = "۵. حالت چهره و لب‌خوانی (Non-Manual Signals)",
                            body = "بالا رفتن ابروها نشانه پرسش، لبخند نشانه قدردانی و گره ابرو نشانه منفی یا تأکید است.",
                        ),
                    ),
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("ترجمه هوشمند + محور زمان", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Text(
                            text = "• پشت شانه و بدن: گذشته (دیروز)\n• روبه‌روی قفسه سینه: حال (امروز)\n• جلوتر به سمت مخاطب: آینده (فردا)\n• هر جمله جدید فارسی از طریق هوش مصنوعی به توالی حرکات سه‌بعدی و کلیدفریم‌های اختصاصی تبدیل می‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

private data class GuideItem(
    val icon: ImageVector,
    val title: String,
    val body: String,
)

@Composable
private fun GuideSectionCard(
    title: String,
    items: List<GuideItem>,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                        Text(item.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
