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
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.ViewInAr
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
fun AboutScreen(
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
                            painter = painterResource(id = R.drawable.img_about_hero),
                            contentDescription = stringResource(R.string.about_hero_cd),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0xFF06131C).copy(alpha = 0.88f),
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.secondary,
                                    shape = RoundedCornerShape(50.dp),
                                ) {
                                    Text(
                                        text = "نسخه ${BuildConfig.VERSION_NAME}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            Text(
                                text = "مترجم دوطرفه سه‌بعدی با تشخیص چهره، دست و بدن از دوربین و گالری عکس/فیلم",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("درباره این برنامه", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        Text(
                            text = "نسخه ۱.۸ برنامه «زبان اشاره ناشنوایان» را به یک مترجم دوطرفه کامل تبدیل می‌کند: علاوه بر تبدیل متن فارسی به انیمیشن سه‌بعدی، اکنون با دوربین زنده (CameraX) و گالری عکس و فیلم (انتخابگر امن اندروید بدون دسترسی به حافظه)، حالت چهره، فرم دست‌ها و حرکت بدن شخص را تحلیل کرده و به کلمه یا جمله فارسی همراه با پخش صوتی و بازآفرینی سه‌بعدی ترجمه می‌کند.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "فناوری‌های بینایی، گرافیک، صوت و به‌روزرسانی",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        AboutSpecRow(
                            icon = Icons.Rounded.CameraAlt,
                            title = "بینایی چندوجهی دوربین و گالری (CameraX 1.5.0 + Gemini Vision)",
                            subtitle = "تحلیل همزمان چهره، شکل دست و حرکت بدن با ثبت تک‌فریم، عکاسی ۳ فریمی حرکت، اسکن خودکار پیوسته و استخراج خودکار ۴ تا ۸ فریم کلیدی از فیلم‌های گالری با Android Photo Picker.",
                        )
                        AboutSpecRow(
                            icon = Icons.Rounded.SystemUpdate,
                            title = "آپدیت کم‌حجم و منعطف گوگل پلی (App Update KTX 2.1.0)",
                            subtitle = "دریافت نسخه‌های جدید از طریق دانلود پس‌زمینه (Flexible) و تفکیک هوشمند زبان/چگالی/معماری در App Bundle با نمایش زنده پیشرفت بر حسب مگابایت.",
                        )
                        AboutSpecRow(
                            icon = Icons.Rounded.RecordVoiceOver,
                            title = "خوانش صوتی فارسی پایدار (آنلاین Gemini + آفلاین Android)",
                            subtitle = "پخش کامل جریان صوتی PCM بدون قطع‌شدگی، همگام‌سازی ایمن توقف در هر دو حالت آنلاین و آفلاین، و انتخاب صدای مرد/زن متناسب با کاراکتر.",
                        )
                        AboutSpecRow(
                            icon = Icons.Rounded.Animation,
                            title = "انیمیشن فوق‌نرم با منحنی Catmull-Rom و میرایی زنده",
                            subtitle = "شتاب‌گیری C2 درجه ۵، مسیرهای قوسی طبیعی مچ، میرایی نمایی مستقل از نرخ فریم برای دست‌ها و دوربین و ریتم پایه ۱.۸۵× آرام‌تر.",
                        )
                        AboutSpecRow(
                            icon = Icons.Rounded.ViewInAr,
                            title = "۳ پروفایل شیدر سخت‌افزاری OpenGL ES 2.0",
                            subtitle = "OpenGL استاندارد، شیدر MetaHuman (الهام از UE5 با ACES Filmic و SSS عمیق) و شیدر HDRP (الهام از Unity با نور لبه‌ای شفاف).",
                        )
                        AboutSpecRow(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "ترجمه هوشمند جملات فارسی",
                            subtitle = "تبدیل هر کلمه یا جمله دلخواه به ساختار معنایی زبان اشاره ایرانی با کلیدفریم‌های سه‌بعدی و راهنمای گام‌به‌گام.",
                        )
                        AboutSpecRow(
                            icon = Icons.Rounded.AccessibilityNew,
                            title = "۴ کاراکتر آماده + شخصی‌سازی کامل",
                            subtitle = "مرد و زن در دو سبک واقعی و انیمیشنی پیکساری همراه با شخصی‌سازی رنگ پوست، مو، چشم، لباس، پس‌زمینه، تم و اندازه فونت.",
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.NewReleases, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "تغییرات نسخه ${BuildConfig.VERSION_NAME} (کد ${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Text(
                            text = "• افزودن صفحه کامل «دوربین زنده و گالری عکس/فیلم» برای تشخیص کلمات و جملات از چهره، دست و حرکت بدن با CameraX 1.5.0 و Gemini Vision\n• پشتیبانی از ثبت تک‌فریم، عکاسی ۳ فریمی حرکت، اسکن خودکار پیوسته (۳ تا ۸ ثانیه) و جابه‌جایی سریع دوربین جلو/عقب\n• افزودن انتخابگر امن اندروید (Photo Picker) بدون نیاز به مجوز حافظه برای ترجمه کامل عکس و فیلم با استخراج هوشمند ۴ تا ۸ فریم کلیدی\n• نمایش تحلیل مجزای حالت چهره، فرم دست‌ها، مسیر حرکت بدن، درصد اطمینان، تاریخچه نشست و دکمه‌های «پخش سه‌بعدی» و «خواندن صوتی»\n• افزودن بخش تنظیمات دوربین و گالری، و به‌روزرسانی کامل تب‌های راهنما، تنظیمات، درباره ما و README.md",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            item {
                Text(
                    text = "یادآوری: این برنامه یک ابزار کمک‌آموزشی بصری و صوتی است و جایگزین آموزش مستقیم توسط مربیان و جامعه ناشنوایان نمی‌شود.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun AboutSpecRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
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
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
