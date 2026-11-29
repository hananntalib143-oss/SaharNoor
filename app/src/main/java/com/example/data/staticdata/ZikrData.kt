package com.example.data.staticdata

import com.example.data.model.ZikrPreset

object ZikrData {
    val presets: List<ZikrPreset> = listOf(
        ZikrPreset(
            id = "subhanallah",
            titleEn = "SubhanAllah",
            titleUr = "سبحان اللہ",
            arabic = "سُبْحَانَ اللَّهِ",
            transliteration = "SubhanAllah",
            meaningEn = "Glory be to Allah",
            meaningUr = "اللہ ہر عیب سے پاک ہے",
            defaultTarget = 33,
            colorHex = 0xFF34D399
        ),
        ZikrPreset(
            id = "alhamdulillah",
            titleEn = "Alhamdulillah",
            titleUr = "الحمد للہ",
            arabic = "الْحَمْدُ لِلَّهِ",
            transliteration = "Alhamdulillah",
            meaningEn = "All praise is due to Allah",
            meaningUr = "تمام تعریفیں اللہ کے لیے ہیں",
            defaultTarget = 33,
            colorHex = 0xFFD9B45A
        ),
        ZikrPreset(
            id = "allahuakbar",
            titleEn = "Allahu Akbar",
            titleUr = "اللہ اکبر",
            arabic = "اللَّهُ أَكْبَرُ",
            transliteration = "Allahu Akbar",
            meaningEn = "Allah is the Greatest",
            meaningUr = "اللہ سب سے بڑا ہے",
            defaultTarget = 34,
            colorHex = 0xFFF3DC9A
        ),
        ZikrPreset(
            id = "astaghfirullah",
            titleEn = "Astaghfirullah",
            titleUr = "استغفر اللہ",
            arabic = "أَسْتَغْفِرُ اللَّهَ",
            transliteration = "Astaghfirullah",
            meaningEn = "I seek forgiveness from Allah",
            meaningUr = "میں اللہ سے بخشش مانگتا ہوں",
            defaultTarget = 100,
            colorHex = 0xFFF6B8A0
        ),
        ZikrPreset(
            id = "lailaha",
            titleEn = "La ilaha illallah",
            titleUr = "لا الہ الا اللہ",
            arabic = "لَا إِلَٰهَ إِلَّا اللَّهُ",
            transliteration = "La ilaha illallah",
            meaningEn = "There is no deity worthy of worship except Allah",
            meaningUr = "اللہ کے سوا کوئی معبود نہیں",
            defaultTarget = 100,
            colorHex = 0xFF34D399
        ),
        ZikrPreset(
            id = "durood",
            titleEn = "Durood Shareef",
            titleUr = "درود شریف",
            arabic = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ",
            transliteration = "Allahumma salli 'ala Muhammadin wa 'ala ali Muhammad",
            meaningEn = "O Allah, send peace and blessings upon Muhammad ﷺ and his family",
            meaningUr = "اے اللہ، محمد ﷺ اور آلِ محمد ﷺ پر رحمت نازل فرما",
            defaultTarget = 100,
            colorHex = 0xFFD9B45A
        ),
        ZikrPreset(
            id = "hawqalah",
            titleEn = "La hawla wa la quwwata",
            titleUr = "لاحول ولا قوۃ الا باللہ",
            arabic = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "La hawla wa la quwwata illa billah",
            meaningEn = "There is no power nor strength except through Allah",
            meaningUr = "نیکی کی طاقت اور گناہ سے بچنے کی قوت صرف اللہ ہی سے ہے",
            defaultTarget = 33,
            colorHex = 0xFF818CF8
        ),
        ZikrPreset(
            id = "hasbunallah",
            titleEn = "Hasbunallahu wa ni'mal wakeel",
            titleUr = "حسبنا اللہ ونعم الوکیل",
            arabic = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            transliteration = "Hasbunallahu wa ni'mal wakeel",
            meaningEn = "Sufficient for us is Allah, and He is the best Disposer of affairs",
            meaningUr = "ہمیں اللہ کافی ہے اور وہ بہترین کارساز ہے",
            defaultTarget = 33,
            colorHex = 0xFFF6B8A0
        ),
        ZikrPreset(
            id = "subhanallahi_wabihamdihi",
            titleEn = "SubhanAllahi wa bihamdihi",
            titleUr = "سبحان اللہ وبحمدہ",
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            transliteration = "SubhanAllahi wa bihamdihi, SubhanAllahil Azeem",
            meaningEn = "Glory be to Allah and praise Him; Glory be to Allah, the Supreme",
            meaningUr = "اللہ پاک ہے اپنی تعریف کے ساتھ، اللہ عظمت والا پاک ہے",
            defaultTarget = 100,
            colorHex = 0xFF34D399
        )
    )

    // Guided Tasbih-e-Fatima steps: 33 + 33 + 34 = 100
    val fatimaSteps = listOf(
        presets[0] to 33,
        presets[1] to 33,
        presets[2] to 34
    )
}
