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
                                text = "کاراکترهای استودیویی واقعی مطابق تصویر (نسخه ۱.۹)",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                            Text(
                                text = "حذف کامل آدمک قبلی و نمایش مستقیم دقیقاً همان ۴ کاراکتر واقعی و انیمیشنی پیکساری همراه با دست‌ها و انگشتان متحرک، دوربین و گالری هوشمند",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                            )
                        }
                    }
                }
            }

            item {
                GuideSectionCard(
                    title = "موتور کاراکتر استودیویی جدید (نسخه ۱.۹)",
                    items = listOf(
                        GuideItem(
                            icon = Icons.Rounded.Face,
                            title = "تطابق صددرصدی با تصاویر تب تنظیمات",
                            body = "مدل کم‌کیفیت قبلی به‌طور کامل حذف شد. اکنون هر ۴ کاراکتر (مرد واقعی، زن واقعی با شال، مرد انیمیشنی پیکساری و زن انیمیشنی پیکساری) دقیقاً با همان چهره، مو، چشم و لباس تصویر انتخابی خودشان زنده و متحرک نمایش داده می‌شوند.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.PanTool,
                            title = "دست‌ها و بازوهای آناتومیک ۵ انگشتی",
                            body = "رنگ پوست دست‌ها و رنگ لباس آستین‌ها به‌صورت خودکار از همان تصویر پرتره نمونه‌برداری می‌شود تا هیچ تفاوت رنگی بین چهره، بدن و دست‌ها وجود نداشته باشد. حرکت مچ، خم آرنج، جهت کف/پشت دست و ناخن‌ها کاملاً طبیعی و نرم است.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "پلک‌زدن طبیعی، تنفس و نورپردازی زنده",
                            body = "کاراکترها به‌طور طبیعی پلک می‌زنند، نفس می‌کشند و سرشان را متناسب با کلمه و حس چهره (لبخند، پرسش، تأکید، ناراحتی) تکان می‌دهند. همچنین سه پروفایل نورپردازی MetaHuman، HDRP و استاندارد روی پس‌زمینه و لبه‌های بدن اعمال می‌شوند.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.Swipe,
                            title = "حرکت عمق و زوم روی دست‌ها",
                            body = "با کشیدن یک انگشت زاویه عمق (پارالاکس) صحنه جابه‌جا می‌شود، با دو انگشت روی دست‌ها و چهره زوم کنید و با دو بار ضربه سریع به نمای پیش‌فرض بازگردید.",
                        ),
                    ),
                )
            }

            item {
                GuideSectionCard(
                    title = "تشخیص هوشمند با دوربین زنده و گالری",
                    items = listOf(
                        GuideItem(
                            icon = Icons.Rounded.CameraAlt,
                            title = "دوربین زنده با تحلیل چهره، دست و بدن",
                            body = "از بالای تب «مترجم» دکمه «دوربین زنده» را بزنید. پس از دادن مجوز دوربین، می‌توانید یک تصویر لحظه‌ای بگیرید تا حالت چهره، شکل و جهت دست‌ها و وضعیت بدن به‌صورت همزمان تحلیل و به کلمه یا جمله فارسی ترجمه شود.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.BurstMode,
                            title = "عکاسی ۳ فریمی حرکت + اسکن خودکار پیوسته",
                            body = "برای نشانه‌های حرکتی از دکمه «تحلیل حرکت (۳ فریم)» استفاده کنید یا کلید «اسکن خودکار» را فعال نمایید تا برنامه طبق بازه انتخاب‌شده در تنظیمات (۳ تا ۸ ثانیه) به‌صورت پیوسته ترجمه کند.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.PhotoLibrary,
                            title = "ترجمه عکس و فیلم از گالری",
                            body = "دکمه «گالری عکس/فیلم» را بزنید و یک عکس یا ویدیوی زبان اشاره انتخاب کنید. برنامه برای فیلم‌ها چندین فریم کلیدی (۴، ۶ یا ۸ فریم) را استخراج کرده و حرکت کامل را به متن فارسی تبدیل می‌کند.",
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
                    title = "حرکت نرم، خوانش صوتی فارسی و آپدیت کم‌حجم",
                    items = listOf(
                        GuideItem(
                            icon = Icons.Rounded.Animation,
                            title = "منحنی Catmull-Rom و میرایی زنده دست‌ها",
                            body = "مسیر مچ‌ها با منحنی قوسی پیوسته، شتاب‌گیری درجه ۵ و میرایی مستقل از نرخ فریم اجرا می‌شود تا حرکت دست‌ها کاملاً آرام، واضح و قابل‌یادگیری باشد.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.SlowMotionVideo,
                            title = "کنترل سرعت و اسلایدر نرمی",
                            body = "با دکمه‌های سریع ۰.۴× تا ۱× در مترجم و اسلایدر «نرمی و اینرسی حرکت دست‌ها» در تنظیمات می‌توانید سرعت یادگیری را شخصی‌سازی کنید.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.CloudDone,
                            title = "TTS آنلاین فارسی (صدای طبیعی هوش مصنوعی)",
                            body = "در حالت «صوت آنلاین»، متن فارسی با صدای طبیعی مرد یا زن (متناسب با کاراکتر انتخابی) از طریق سرویس Gemini TTS بدون قطع‌شدگی پخش می‌شود.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.OfflinePin,
                            title = "TTS آفلاین فارسی (موتور بومی اندروید)",
                            body = "در حالت «صوت آفلاین»، بدون نیاز به اینترنت از موتور Text-to-Speech فارسی نصب‌شده روی گوشی استفاده می‌شود.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.SystemUpdate,
                            title = "آپدیت کم‌حجم گوگل پلی (In-App Updates)",
                            body = "در صورت انتشار نسخه جدید روی گوگل پلی، تنها فایل‌های تغییرکرده در پس‌زمینه دانلود شده و با یک لمس نصب می‌شوند.",
                        ),
                        GuideItem(
                            icon = Icons.Rounded.Verified,
                            title = "۵ رکن زبان اشاره ایرانی (زاا)",
                            body = "شکل دست، جهت کف دست، محل اجرا (سر/چانه/سینه)، مسیر حرکت (با خط دنباله نورانی) و حالت چهره همگی در ترجمه‌ها رعایت می‌شوند.",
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
