package com.example.data.staticdata

import com.example.data.model.IslamicEvent

object CalendarEventsData {
    val events: List<IslamicEvent> = listOf(
        IslamicEvent(1, 1, "Islamic New Year (1 Muharram)", "اسلامی نیا سال (یکم محرم)", "Marks the Hijrah of the Prophet ﷺ to Madinah.", "ہجرتِ نبوی ﷺ کے نئے سال کا آغاز۔"),
        IslamicEvent(1, 10, "Day of Ashura (10 Muharram)", "یومِ عاشوراء (۱۰ محرم)", "Recommended fast (along with 9th or 11th); day of reflection and charity.", "نفلی روزے (۹ یا ۱۱ کے ساتھ) اور غور و فکر کا دن۔"),
        IslamicEvent(3, 12, "12 Rabi' al-Awwal", "۱۲ ربیع الاول", "Observed in many communities as the birth month/day of Prophet Muhammad ﷺ; increased durood and study of Seerah.", "ماہِ ربیع الاول میں سیرتِ نبوی ﷺ کا مطالعہ اور درود شریف کی کثرت۔"),
        IslamicEvent(7, 27, "Isra' & Mi'raj (27 Rajab)", "شبِ معراج (۲۷ رجب)", "Commemorated in many communities as the Night Journey; remember the gift of the five daily prayers.", "معراجِ نبوی ﷺ کی یاد اور پانچ نمازوں کی اہمیت پر غور۔"),
        IslamicEvent(8, 15, "Mid-Sha'ban (15 Sha'ban)", "نصف شعبان (۱۵ شعبان)", "Encouraged to fast in Sha'ban and seek forgiveness as Ramadan approaches.", "ماہِ شعبان میں روزے اور رمضان کی تیاری۔"),
        IslamicEvent(9, 1, "Start of Ramadan (1 Ramadan)", "آغازِ رمضان المبارک", "Month of fasting, Qur'an revelation, mercy, and night prayers.", "روزوں، نزولِ قرآن اور رحمت و مغفرت کا مہینہ۔"),
        IslamicEvent(9, 21, "Odd Nights of Last 10 Days", "آخری عشرے کی طاق راتیں", "Seek Laylatul Qadr in the odd nights (21, 23, 25, 27, 29 Ramadan).", "آخری عشرے کی طاق راتوں میں شبِ قدر کی تلاش۔"),
        IslamicEvent(9, 27, "27th Night of Ramadan", "۲۷ رمضان المبارک", "Widely observed night of worship while seeking Laylatul Qadr across all odd nights.", "شبِ قدر کی تلاش کے لیے عبادت و دعا کی رات۔"),
        IslamicEvent(10, 1, "Eid al-Fitr (1 Shawwal)", "عید الفطر (یکم شوال)", "Festival of gratitude after Ramadan; remember Zakat al-Fitr before Eid prayer.", "رمضان کے بعد شکرانے کی عید؛ نمازِ عید سے قبل صدقہ فطر ادا کریں۔"),
        IslamicEvent(12, 9, "Day of Arafah (9 Dhul Hijjah)", "یومِ عرفہ (۹ ذوالحجہ)", "Fasting this day (for non-pilgrims) expiates sins of the previous and coming year.", "غیر حاجیوں کے لیے یومِ عرفہ کا روزہ دو سال کے گناہوں کا کفارہ ہے۔"),
        IslamicEvent(12, 10, "Eid al-Adha (10 Dhul Hijjah)", "عید الاضحیٰ (۱۰ ذوالحجہ)", "Festival of sacrifice and devotion in remembrance of Prophet Ibrahim (AS).", "حضرت ابراہیم علیہ السلام کی سنتِ قربانی کی یاد۔")
    )

    data class DailyAyah(val arabic: String, val en: String, val ur: String, val ref: String)

    val dailyAyahs = listOf(
        DailyAyah(
            "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            "For indeed, with hardship comes ease. Indeed, with hardship comes ease.",
            "پس بے شک مشکل کے ساتھ آسانی ہے۔ بے شک مشکل کے ساتھ آسانی ہے۔",
            "Surah Ash-Sharh 94:5-6"
        ),
        DailyAyah(
            "وَهُوَ مَعَكُمْ أَيْنَ مَا كُنتُمْ ۚ وَاللَّهُ بِمَا تَعْمَلُونَ بَصِيرٌ",
            "And He is with you wherever you are. And Allah, of what you do, is Seeing.",
            "اور تم جہاں کہیں بھی ہو وہ تمہارے ساتھ ہے، اور جو کچھ تم کرتے ہو اللہ اسے دیکھ رہا ہے۔",
            "Surah Al-Hadid 57:4"
        ),
        DailyAyah(
            "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            "Unquestionably, by the remembrance of Allah hearts are assured.",
            "سن لو! اللہ کے ذکر ہی سے دلوں کو اطمینان نصیب ہوتا ہے۔",
            "Surah Ar-Ra'd 13:28"
        ),
        DailyAyah(
            "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            "So remember Me; I will remember you. And be grateful to Me and do not deny Me.",
            "پس تم مجھے یاد کرو میں تمہیں یاد کروں گا، اور میرا شکر ادا کرو اور ناشکری نہ کرو۔",
            "Surah Al-Baqarah 2:152"
        ),
        DailyAyah(
            "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            "Allah does not charge a soul except [with that within] its capacity.",
            "اللہ کسی جان پر اس کی طاقت سے بڑھ کر بوجھ نہیں ڈالتا۔",
            "Surah Al-Baqarah 2:286"
        ),
        DailyAyah(
            "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ",
            "And whoever relies upon Allah — then He is sufficient for him.",
            "اور جو شخص اللہ پر توکل کرے تو وہی اس کے لیے کافی ہے۔",
            "Surah At-Talaq 65:3"
        ),
        DailyAyah(
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            "Our Lord, give us in this world [that which is] good and in the Hereafter [that which is] good and protect us from the punishment of the Fire.",
            "اے ہمارے رب! ہمیں دنیا میں بھی بھلائی عطا فرما اور آخرت میں بھی بھلائی، اور ہمیں آگ کے عذاب سے بچا۔",
            "Surah Al-Baqarah 2:201"
        )
    )
}
