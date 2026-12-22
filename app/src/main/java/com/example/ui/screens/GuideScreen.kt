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
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BurstMode
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timeline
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
                                text = "دوربین زنده، گالری عکس/فیلم و راهنمای کامل (نسخه ۱.۸)",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                            Text(
                                text = "تشخیص زبان اشاره از چهره، دست و بدن با دوربین، ترجمه عکس و فیلم گالری، آپدیت کم‌حجم گوگل پلی، انیمیشن آرام و TTS آنلاین/آفلاین فارسی",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                            )
                        }
                    }
                }
            }

            item {
                GuideSectionCard(
                    title = "تشخیص هوشمند با دوربین زنده و گالری (جدید در نسخه ۱.۸)",
                    items = listOf(
                        GuideItem(
                            icon = Icons.Rounded.CameraAlt,
                            title = "دوربین زنده با تحلیل چهره، دست و بدن",
                            body = "از بالای تب «مترجم» دکمه «دوربین زنده» را بزنید. پس از دادن مجوز دوربین، می‌توانید یک تصویر لحظه‌ای بگیرید تا حالت چهره (ابرو و لب)، شکل و جهت دست‌ها و وضعیت بدن به‌صورت همزمان تحلیل و به کلمه یا جمله فارسی ترجمه شود.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.BurstMode,
                            title = "عکاسی ۳ فریمی حرکت + اسکن خودکار پیوسته",
                            body = "برای نشانه‌هایی که حرکت دست در آن‌ها تعیین‌کننده است، از دکمه «تحلیل حرکت (۳ فریم)» استفاده کنید یا کلید «اسکن خودکار» را فعال نمایید تا برنامه طبق بازه انتخاب‌شده در تنظیمات (۳ تا ۸ ثانیه) به‌صورت پیوسته ترجمه کند.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.PhotoLibrary,
                            title = "ترجمه عکس و فیلم از گالری",
                            body = "دکمه «گالری عکس/فیلم» را بزنید و یک عکس یا ویدیوی زبان اشاره انتخاب کنید. برنامه برای فیلم‌ها چندین فریم کلیدی (۴، ۶ یا ۸ فریم طبق تنظیمات) را در طول ویدیو استخراج کرده و حرکت کامل را به متن فارسی تبدیل می‌کند.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.Security,
                            title = "حریم خصوصی و انتخابگر امن اندروید",
                            body = "انتخاب عکس و فیلم کاملاً از طریق Android Photo Picker بدون نیاز به مجوز دسترسی به حافظه انجام می‌شود. نتیجه تشخیص را می‌توانید فوراً با دکمه‌های «پخش سه‌بعدی» یا «خواندن صوتی» بازآفرینی کنید.",
                        ),
                    ),
                )
            }

            item {
                GuideSectionCard(
                    title = "آپدیت کم‌حجم گوگل پلی و پایداری",
                    items = listOf(
                        GuideItem(
                            icon = Icons.Rounded.SystemUpdate,
                            title = "آپدیت منعطف (Flexible) و کم‌حجم درون‌برنامه‌ای",
                            body = "با اتصال به سرویس رسمی Google Play In-App Updates و تفکیک هوشمند App Bundle، در صورت انتشار نسخه جدید تنها بخش‌های تغییرکرده در پس‌زمینه دانلود می‌شوند و در این فاصله می‌توانید بدون وقفه از برنامه استفاده کنید.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.Verified,
                            title = "نصب یک‌لمسی و بررسی شفاف وضعیت",
                            body = "پس از پایان دانلود، نوار بالایی با دکمه «نصب» نمایش داده می‌شود. همچنین از تب تنظیمات می‌توانید هر زمان وضعیت نسخه جدید را بررسی کنید.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.RecordVoiceOver,
                            title = "پخش پایدار صدای آنلاین و آفلاین فارسی",
                            body = "جریان صوتی Gemini TTS بدون قطع‌شدگی و تا پایان کامل جمله پخش می‌شود و دکمه توقف در هر دو حالت آنلاین و آفلاین بدون تداخل عمل می‌کند.",
                        ),
                    ),
                )
            }

            item {
                GuideSectionCard(
                    title = "حرکت نرم‌تر و خوانش صوتی فارسی (آنلاین و آفلاین)",
                    items = listOf(
                        GuideItem(
                            icon = Icons.Rounded.Animation,
                            title = "منحنی Catmull-Rom و میرایی نمایی دست‌ها",
                            body = "مسیر مچ‌ها با منحنی قوسی پیوسته، شتاب‌گیری درجه ۵ و میرایی زنده مستقل از نرخ فریم اجرا می‌شود تا حرکت دست‌ها، انگشتان، دوربین و سر کاملاً نرم و انسانی باشد.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.SlowMotionVideo,
                            title = "ریتم آرام‌تر و قابل‌یادگیری + اسلایدر نرمی",
                            body = "سرعت پایه اجرا کاهش یافته (پیش‌فرض ۰.۷۵× با ریتم ۱.۸۵ برابر آرام‌تر) تا شکل دقیق انگشتان به‌راحتی دیده شود. دکمه‌های سریع ۰.۴× تا ۱× در مترجم و اسلایدر «نرمی و اینرسی حرکت دست‌ها» در تنظیمات در دسترس است.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.CloudDone,
                            title = "TTS آنلاین فارسی (صدای طبیعی هوش مصنوعی)",
                            body = "با انتخاب حالت «صوت آنلاین»، متن فارسی با صدای طبیعی مرد یا زن (متناسب با کاراکتر انتخابی) از طریق سرویس Gemini TTS پخش می‌شود. این حالت نیازمند اتصال اینترنت است.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.OfflinePin,
                            title = "TTS آفلاین فارسی (موتور بومی اندروید)",
                            body = "حالت «صوت آفلاین» مستقیماً از موتور Text-to-Speech گوشی بدون اینترنت استفاده می‌کند. در صورت نبود بسته صوتی فارسی، از تنظیمات سیستم (Text-to-speech output) بسته زبان فارسی (fa-IR) را دانلود نمایید.",
                        ),
                    ),
                )
            }

            item {
                GuideSectionCard(
                    title = "پروفایل‌های رندر گرافیکی کاراکترها و کنترل صحنه",
                    items = listOf(
                        GuideItem(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "شیدر MetaHuman (سبک Unreal Engine)",
                            body = "منافذ دقیق‌تر پوست، پراکندگی زیرپوستی (SSS) گرم و عمیق، لایه مخملی نور لبه‌ای، بازتاب دوقلوی Kajiya-Kay روی مو و رنگ‌بندی سینمایی ACES.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.LightMode,
                            title = "شیدر HDRP (سبک Unity)",
                            body = "نورپردازی تمیز و زنده استودیویی، جداکنندگی لبه‌ای شفاف فیروزه‌ای-سفید، میان‌تن‌های روشن‌تر و الیاف درخشان‌تر عنبیه چشم.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.Face,
                            title = "۴ کاراکتر انسانی و انیمیشنی + جابه‌جایی سریع",
                            body = "شامل مرد واقعی، زن واقعی، مرد انیمیشنی (پیکساری) و زن انیمیشنی (پیکساری). می‌توانید پروفایل شیدر، حالت صوت و کاراکتر را مستقیماً بالای پنل مترجم یا در تب تنظیمات تغییر دهید.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.Swipe,
                            title = "چرخش ۳۶۰ درجه، زوم دو انگشتی و بازگشت سریع",
                            body = "با یک انگشت صحنه را بچرخانید، با دو انگشت روی دست‌ها زوم کنید و با دو بار ضربه زاویه دوربین را بازنشانی نمایید.",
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
