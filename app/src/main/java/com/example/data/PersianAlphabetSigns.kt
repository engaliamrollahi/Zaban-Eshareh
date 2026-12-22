package com.example.data

import com.example.model.FacialExpression
import com.example.model.HandPose
import com.example.model.SignKeyframe
import com.example.model.SignSource
import com.example.model.SignWord
import com.example.model.Vec3

/**
 * Full 32-letter Persian Sign Alphabet (الفبای اشاره / انگشت‌نگاری فارسی)
 * with distinct 3D handshapes, wrist tilts, and finger curls.
 */
object PersianAlphabetSigns {

    private data class LetterSpec(
        val letter: String,
        val name: String,
        val curls: List<Float>,
        val spread: Float,
        val pitch: Float,
        val yaw: Float,
        val roll: Float,
        val wristOffset: Vec3 = Vec3.Zero,
        val motionShift: Vec3 = Vec3.Zero,
        val desc: String,
    )

    private val specs = listOf(
        LetterSpec("آ", "آ (الف با کلاه)", listOf(0.05f, 0.94f, 0.96f, 0.96f, 0.96f), 0.1f, 0f, -15f, 0f, Vec3(0f, 0.04f, 0f), Vec3(0.04f, 0.02f, 0f), "شست بالا و مشت بسته؛ حرکت کوتاه به پهلو برای نشانه مدّ"),
        LetterSpec("ا", "الف", listOf(0.05f, 0.96f, 0.97f, 0.97f, 0.97f), 0.08f, 0f, -12f, 0f, Vec3.Zero, Vec3(0f, 0.03f, 0f), "مشت بسته با انگشت شست کاملاً صاف رو به بالا"),
        LetterSpec("ب", "ب", listOf(0.68f, 0.04f, 0.04f, 0.05f, 0.06f), 0.06f, 0f, 0f, 0f, Vec3.Zero, Vec3.Zero, "چهار انگشت صاف و چسبیده به هم، شست روی کف دست"),
        LetterSpec("پ", "پ", listOf(0.68f, 0.04f, 0.04f, 0.05f, 0.06f), 0.08f, 0f, 0f, 0f, Vec3(0f, 0.02f, 0f), Vec3(0f, -0.04f, 0f), "شبیه حرف ب با ضربه آرام رو به پایین"),
        LetterSpec("ت", "ت", listOf(0.58f, 0.02f, 0.94f, 0.96f, 0.95f), 0.15f, 0f, -10f, 0f, Vec3.Zero, Vec3(0.02f, 0.02f, 0f), "انگشت اشاره صاف رو به بالا، باقی انگشتان جمع"),
        LetterSpec("ث", "ث", listOf(0.60f, 0.02f, 0.02f, 0.03f, 0.94f), 0.45f, 0f, -6f, 0f, Vec3.Zero, Vec3.Zero, "سه انگشت اشاره، میانی و انگشتری باز رو به بالا"),
        LetterSpec("ج", "ج", listOf(0.32f, 0.46f, 0.48f, 0.50f, 0.52f), 0.15f, 0f, -45f, 22f, Vec3.Zero, Vec3(-0.04f, -0.02f, 0f), "دست به شکل هلالی (C) با خم ملایم رو به داخل"),
        LetterSpec("چ", "چ", listOf(0.32f, 0.46f, 0.48f, 0.50f, 0.52f), 0.18f, 0f, -45f, 22f, Vec3(0f, 0.02f, 0f), Vec3(0.04f, -0.03f, 0f), "شکل هلالی چ با چرخش ظریف به طرف بیرون"),
        LetterSpec("ح", "ح", listOf(0.28f, 0.42f, 0.42f, 0.44f, 0.46f), 0.14f, 18f, -38f, 12f, Vec3.Zero, Vec3(0f, 0f, 0.04f), "کف دست نیمه‌خمیده نزدیک شانه به شکل نیم‌دایره"),
        LetterSpec("خ", "خ", listOf(0.25f, 0.45f, 0.45f, 0.45f, 0.45f), 0.18f, 10f, -32f, 15f, Vec3(0f, 0.05f, 0f), Vec3(0f, -0.03f, 0.04f), "دست هلالی نزدیک گلو/صورت با حرکت کوتاه رو به جلو"),
        LetterSpec("د", "د", listOf(0.50f, 0.02f, 0.80f, 0.84f, 0.86f), 0.16f, 0f, -15f, 0f, Vec3.Zero, Vec3(0f, 0.01f, 0f), "انگشت اشاره صاف، دیگر انگشتان و شست به شکل حلقه"),
        LetterSpec("ذ", "ذ", listOf(0.48f, 0.02f, 0.78f, 0.82f, 0.84f), 0.16f, 0f, -15f, 0f, Vec3(0f, 0.01f, 0f), Vec3(0.04f, 0.01f, 0f), "شبیه حرف د با لغزش افقی کوتاه به طرف راست"),
        LetterSpec("ر", "ر", listOf(0.65f, 0.05f, 0.08f, 0.94f, 0.96f), 0.02f, 0f, -8f, -8f, Vec3.Zero, Vec3(0f, 0.02f, 0f), "انگشت اشاره و میانی چسبیده و متمایل"),
        LetterSpec("ز", "ز", listOf(0.65f, 0.04f, 0.08f, 0.94f, 0.96f), 0.04f, 0f, -8f, 0f, Vec3.Zero, Vec3(0.05f, -0.02f, 0.02f), "دو انگشت بالا با ترسیم زیگزاگ کوتاه در هوا"),
        LetterSpec("ژ", "ژ", listOf(0.62f, 0.02f, 0.02f, 0.04f, 0.94f), 0.35f, 0f, -10f, 8f, Vec3.Zero, Vec3(0.04f, 0.03f, 0f), "سه انگشت کشیده رو به بالا با لرزش ملایم"),
        LetterSpec("س", "س", listOf(0.76f, 0.92f, 0.94f, 0.94f, 0.92f), 0.08f, 0f, 0f, 0f, Vec3.Zero, Vec3.Zero, "مشت بسته با شست قرارگرفته روی بند اول انگشتان"),
        LetterSpec("ش", "ش", listOf(0.08f, 0.05f, 0.05f, 0.05f, 0.06f), 0.78f, 0f, 0f, 0f, Vec3.Zero, Vec3(0.03f, 0.01f, 0f), "هر پنج انگشت کاملاً باز و پخش‌شده به سمت بیننده"),
        LetterSpec("ص", "ص", listOf(0.54f, 0.60f, 0.62f, 0.64f, 0.65f), 0.14f, 8f, -12f, 0f, Vec3.Zero, Vec3(0.02f, 0f, 0.03f), "مشت نیمه‌باز و گرد نزدیک سینه"),
        LetterSpec("ض", "ض", listOf(0.54f, 0.60f, 0.62f, 0.64f, 0.65f), 0.14f, 8f, -12f, 0f, Vec3(0f, 0.02f, 0f), Vec3(0.04f, -0.02f, 0.02f), "شبیه حرف ص با حرکت کوتاه رو به جلو"),
        LetterSpec("ط", "ط", listOf(0.18f, 0.03f, 0.72f, 0.74f, 0.76f), 0.25f, 12f, -20f, 10f, Vec3.Zero, Vec3(0f, 0.03f, 0f), "اشاره عمودی و شست افقی به شکل دسته ط"),
        LetterSpec("ظ", "ظ", listOf(0.18f, 0.03f, 0.72f, 0.74f, 0.76f), 0.25f, 12f, -20f, 10f, Vec3.Zero, Vec3(0.04f, 0.02f, 0f), "شبیه ط با حرکت نقطه در کنار آن"),
        LetterSpec("ع", "ع", listOf(0.35f, 0.56f, 0.58f, 0.90f, 0.92f), 0.26f, 0f, -24f, 16f, Vec3.Zero, Vec3(0f, 0.02f, 0f), "خم هلالی انگشت شست و اشاره در برابر سینه"),
        LetterSpec("غ", "غ", listOf(0.35f, 0.56f, 0.58f, 0.90f, 0.92f), 0.26f, 0f, -24f, 16f, Vec3(0f, 0.03f, 0f), Vec3(0.04f, 0.02f, 0f), "شبیه حرف ع با حرکت کوچک به بالا و کنار"),
        LetterSpec("ف", "ف", listOf(0.55f, 0.68f, 0.04f, 0.04f, 0.06f), 0.42f, 0f, 0f, 0f, Vec3.Zero, Vec3.Zero, "اتصال نوک شست و اشاره؛ سه انگشت دیگر صاف و باز"),
        LetterSpec("ق", "ق", listOf(0.42f, 0.52f, 0.94f, 0.95f, 0.95f), 0.16f, -35f, -18f, 0f, Vec3.Zero, Vec3(0f, -0.02f, 0.03f), "حالت گیره رو به پایین با شست و اشاره"),
        LetterSpec("ک", "ک", listOf(0.18f, 0.02f, 0.04f, 0.94f, 0.96f), 0.58f, 0f, -12f, 8f, Vec3.Zero, Vec3.Zero, "اشاره و میانی باز به شکل هفت، شست میان آن دو"),
        LetterSpec("گ", "گ", listOf(0.18f, 0.02f, 0.04f, 0.94f, 0.96f), 0.58f, 0f, -12f, 8f, Vec3.Zero, Vec3(0.04f, 0.02f, 0f), "شبیه حرف ک با حرکت کوتاه مورب به طرف راست"),
        LetterSpec("ل", "ل", listOf(0.04f, 0.02f, 0.94f, 0.96f, 0.96f), 0.62f, 0f, 0f, 0f, Vec3.Zero, Vec3.Zero, "انگشت اشاره عمودی و شست افقی به شکل L"),
        LetterSpec("م", "م", listOf(0.68f, 0.72f, 0.72f, 0.72f, 0.92f), 0.08f, -10f, 0f, 0f, Vec3.Zero, Vec3.Zero, "سه انگشت خمیده روی شست جمع‌شده"),
        LetterSpec("ن", "ن", listOf(0.62f, 0.68f, 0.68f, 0.92f, 0.94f), 0.08f, -8f, 0f, 0f, Vec3.Zero, Vec3.Zero, "دو انگشت اشاره و میانی خمیده روی شست"),
        LetterSpec("و", "و", listOf(0.45f, 0.03f, 0.03f, 0.04f, 0.94f), 0.58f, 0f, 0f, 0f, Vec3.Zero, Vec3(0f, 0.01f, 0.02f), "سه انگشت وسط صاف و باز شبیه W"),
        LetterSpec("ه", "ه", listOf(0.50f, 0.60f, 0.60f, 0.60f, 0.60f), 0.14f, 0f, -20f, 0f, Vec3.Zero, Vec3.Zero, "تمام سرانگشتان کنار هم به شکل حلقه دایره‌ای"),
        LetterSpec("ی", "ی", listOf(0.04f, 0.95f, 0.96f, 0.96f, 0.03f), 0.68f, 0f, 0f, 0f, Vec3.Zero, Vec3(0.02f, -0.02f, 0f), "شست و انگشت کوچک باز، سه انگشت میانی بسته"),
    )

    val allLetters: List<SignWord> = specs.mapIndexed { idx, spec ->
        val baseWrist = Vec3(0.22f, 0.24f, 0.24f) + spec.wristOffset
        val endWrist = baseWrist + spec.motionShift
        val holdPose = HandPose(
            wrist = baseWrist,
            palmPitch = spec.pitch,
            palmYaw = spec.yaw,
            palmRoll = spec.roll,
            fingerCurls = spec.curls,
            fingerSpread = spec.spread,
        )
        val endPose = holdPose.copy(wrist = endWrist)
        SignWord(
            id = "alpha_$idx",
            word = spec.letter,
            category = "الفبای فارسی",
            handshapeDesc = spec.desc,
            locationDesc = "روبه‌روی شانه راست در ارتفاع قفسه سینه",
            movementDesc = if (spec.motionShift == Vec3.Zero) "نگه‌داشتن ثابت و واضح شکل دست" else "حرکت کوتاه و نرم برای نمایش تمایز حرف",
            expressionDesc = "نگاه آرام به مخاطب",
            tip = "در انگشت‌نگاری فارسی، حروف را با ریتم یکنواخت و در یک ناحیه ثابت نشان دهید.",
            durationMs = 1150L,
            source = SignSource.FINGERSPELL,
            trailRight = spec.motionShift != Vec3.Zero,
            trailLeft = false,
            keyframes = listOf(
                SignKeyframe(0.0f, HandPose.RestRight, HandPose.RestLeft, expression = FacialExpression.NEUTRAL),
                SignKeyframe(0.28f, holdPose, HandPose.RestLeft, headYaw = -4f, expression = FacialExpression.NEUTRAL),
                SignKeyframe(0.75f, endPose, HandPose.RestLeft, headYaw = -2f, expression = FacialExpression.SMILE),
                SignKeyframe(1.0f, holdPose.copy(wrist = baseWrist + Vec3(0.01f, -0.02f, 0f)), HandPose.RestLeft, expression = FacialExpression.NEUTRAL),
            ),
        )
    }

    fun normalizeChar(ch: Char): Char = when (ch) {
        'ي', 'ئ' -> 'ی'
        'ك' -> 'ک'
        'ة', 'ۀ' -> 'ه'
        'أ', 'إ' -> 'ا'
        'ؤ' -> 'و'
        else -> ch
    }

    fun findLetter(ch: Char): SignWord? {
        val norm = normalizeChar(ch).toString()
        return allLetters.firstOrNull { it.word == norm }
    }

    fun fingerspellWord(word: String): List<SignWord> {
        return word.mapNotNull { ch -> findLetter(ch) }
    }
}
