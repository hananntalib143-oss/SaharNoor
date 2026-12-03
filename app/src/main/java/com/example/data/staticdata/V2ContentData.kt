/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.data.staticdata

import com.example.data.model.DailyAmalItem
import com.example.data.model.GuideTopic
import com.example.data.model.QaidaLesson
import com.example.data.model.SakinahMood
import com.example.data.model.SeerahEvent
import com.example.data.model.SunnahPrayerGuide

object V2ContentData {

    val dailyAmalList: List<DailyAmalItem> = listOf(
        DailyAmalItem("a1", "Smile warmly at a family member or neighbor", "اہلِ خانہ یا ہمسائے سے مسکرا کر ملیں", "Jami' at-Tirmidhi 1956"),
        DailyAmalItem("a2", "Recite SubhanAllahi wa bihamdihi 100 times", "سو مرتبہ سُبْحَانَ اللَّهِ وَبِحَمْدِهِ پڑھیں", "Sahih al-Bukhari 6405"),
        DailyAmalItem("a3", "Check in on your parents or elders with kindness", "والدین یا بزرگوں کی خیریت دریافت کریں", "Surah Al-Isra 17:23"),
        DailyAmalItem("a4", "Recite Ayatul Kursi after every Fard prayer", "ہر فرض نماز کے بعد آیۃ الکرسی پڑھیں", "An-Nasa'i al-Kubra 9928"),
        DailyAmalItem("a5", "Give even a small charity privately today", "آج خفیہ طور پر تھوڑا سا صدقہ ادا کریں", "Sahih al-Bukhari 1423"),
        DailyAmalItem("a6", "Remove a harmful obstacle from a path", "راستے سے تکلیف دہ چیز ہٹا دیں", "Sahih Muslim 1914"),
        DailyAmalItem("a7", "Pray 2 Rakats of Salat al-Duha (Chasht)", "نمازِ چاشت کی دو رکعت ادا کریں", "Sahih Muslim 720"),
        DailyAmalItem("a8", "Send abundant Durood upon the Prophet ﷺ", "نبی کریم ﷺ پر کثرت سے درود بھیجیں", "Sahih Muslim 408"),
        DailyAmalItem("a9", "Say Bismillah before eating and Alhamdulillah after", "کھانے سے پہلے بسم اللہ اور بعد میں الحمد للہ کہیں", "Sahih al-Bukhari 5376"),
        DailyAmalItem("a10", "Speak gently and avoid arguing even if right", "حق پر ہونے کے باوجود بحث و تکرار سے بچیں", "Abu Dawud 4800"),
        DailyAmalItem("a11", "Recite Surah Al-Ikhlas 3 times today", "آج تین مرتبہ سورۃ الاخلاص تلاوت کریں", "Sahih al-Bukhari 5013"),
        DailyAmalItem("a12", "Make sincere dua for someone absent without telling them", "کسی کی پیٹھ پیچھے اس کے لیے دعا کریں", "Sahih Muslim 2733"),
        DailyAmalItem("a13", "Use miswak or brush cleanly before prayer", "نماز سے پہلے مسواک یا صفائی کا اہتمام کریں", "Sahih al-Bukhari 887"),
        DailyAmalItem("a14", "Drink water seated in three calm sips", "بیٹھ کر تین سانسوں میں پانی پئیں", "Sahih Muslim 2028"),
        DailyAmalItem("a15", "Read at least 10 ayahs of Qur'an with meaning", "کم از کم ۱۰ آیاتِ قرآن ترجمہ کے ساتھ پڑھیں", "Sahih Muslim 803"),
        DailyAmalItem("a16", "Forgive someone who hurt you today", "آج کسی کی غلطی کو اللہ کی رضا کے لیے معاف کریں", "Surah Ash-Shura 42:40"),
        DailyAmalItem("a17", "Feed a bird, cat, or plant a seed/water trees", "پرندوں یا پودوں کو پانی و دانہ دیں", "Sahih al-Bukhari 2320"),
        DailyAmalItem("a18", "Seek Istighfar 70+ times with reflection", "کم از کم ۷۰ بار دل سے استغفار کریں", "Sahih al-Bukhari 6307"),
        DailyAmalItem("a19", "Say Salam first when entering your home", "گھر میں داخل ہوتے وقت پہلے سلام کریں", "Surah An-Nur 24:61"),
        DailyAmalItem("a20", "Listen attentively to someone who needs support", "کسی پریشان حال کی بات توجہ سے سنیں", "Sahih Muslim 2699"),
        DailyAmalItem("a21", "Pray 2 Rakats Tahiyyat al-Wudu after ablution", "وضو کے بعد دو رکعت تحیۃ الوضو پڑھیں", "Sahih al-Bukhari 1149"),
        DailyAmalItem("a22", "Recite Surah Al-Mulk before sleeping", "سونے سے پہلے سورۃ الملک کی تلاوت کریں", "Jami' at-Tirmidhi 2892"),
        DailyAmalItem("a23", "Conserve water intentionally during Wudu", "وضو میں پانی کے اسراف سے بچیں", "Ibn Majah 425"),
        DailyAmalItem("a24", "Learn and ponder one Name of Allah today", "آج اللہ کے اسماء الحسنیٰ میں سے ایک نام پر غور کریں", "Sahih al-Bukhari 2736"),
        DailyAmalItem("a25", "Keep your promise or message promptly if delayed", "اپنا وعدہ پورا کریں یا تاخیر کی اطلاع دیں", "Surah Al-Isra 17:34"),
        DailyAmalItem("a26", "Recite SubhanAllahi al-Azeem wa bihamdihi", "سُبْحَانَ اللَّهِ الْعَظِيمِ وَبِحَمْدِهِ پڑھیں", "Sahih al-Bukhari 6406"),
        DailyAmalItem("a27", "Visit or message someone who is unwell", "کسی بیمار کی عیادت یا خیریت دریافت کریں", "Sahih al-Bukhari 5649"),
        DailyAmalItem("a28", "Share beneficial Islamic or worldly knowledge kindly", "کوئی اچھی اور نفع بخش بات نرمی سے سکھائیں", "Sahih Muslim 2674"),
        DailyAmalItem("a29", "Reflect silently for 5 minutes on Allah's blessings", "۵ منٹ خاموشی سے اللہ کی نعمتوں پر شکر ادا کریں", "Surah Ibrahim 14:7"),
        DailyAmalItem("a30", "Guard your tongue from gossip and harsh words", "زبان کو غیبت اور سخت کلامی سے بچائیں", "Sahih al-Bukhari 6474")
    )

    val sunnahNaflGuides: List<SunnahPrayerGuide> = listOf(
        SunnahPrayerGuide("sn1", "Tahajjud (Night Vigil)", "نمازِ تہجد", "2–8+ Rakats (pairs of 2)", "Last third of night before Fajr", "رات کے آخری تہائی حصے میں فجر سے قبل", "Sahih al-Bukhari 1145"),
        SunnahPrayerGuide("sn2", "Ishraq", "نمازِ اشراق", "2 Rakats", "15–20 mins after Sunrise", "طلوعِ آفتاب کے ۱۵–۲۰ منٹ بعد", "Jami' at-Tirmidhi 586"),
        SunnahPrayerGuide("sn3", "Salat al-Duha (Chasht)", "نمازِ چاشت (ضحیٰ)", "2–8 Rakats", "Mid-morning until before Zawal", "اشراق کے بعد سے زوال سے قبل تک", "Sahih Muslim 719"),
        SunnahPrayerGuide("sn4", "Awwabin", "نمازِ اوابین", "6 Rakats", "After Maghrib Sunnah", "مغرب کی سنتوں کے بعد", "Ibn Majah 1373 (noted weak by some scholars)"),
        SunnahPrayerGuide("sn5", "Tahiyyat al-Masjid", "تحیۃ المسجد", "2 Rakats", "Upon entering a Masjid before sitting", "مسجد میں داخل ہو کر بیٹھنے سے قبل", "Sahih al-Bukhari 444"),
        SunnahPrayerGuide("sn6", "Salat al-Istikhara", "نمازِ استخارہ", "2 Rakats + Dua", "Any non-makruh time when seeking guidance", "مکروہ اوقات کے علاوہ جب خیر طلب کرنی ہو", "Sahih al-Bukhari 1162"),
        SunnahPrayerGuide("sn7", "Tarawih", "نمازِ تراویح", "8 or 20 Rakats (pairs of 2)", "After Isha during Ramadan nights", "رمضان میں نمازِ عشاء کے بعد", "Sahih al-Bukhari 2009")
    )

    val seerahTimeline: List<SeerahEvent> = listOf(
        SeerahEvent("c. 570 CE", "Year of the Elephant", "Birth of Prophet Muhammad ﷺ", "ولادتِ نبوی ﷺ", "Born in Makkah to Abdullah and Aminah on 12 Rabi' al-Awwal (well-known view).", "عام الفیل میں مکہ مکرمہ میں حضرت عبداللہ اور بی بی آمنہ کے ہاں ولادت۔"),
        SeerahEvent("c. 595 CE", "Age 25", "Marriage to Khadijah (RA)", "نکاحِ حضرت خدیجہؓ", "Married the noble Lady Khadijah bint Khuwaylid (RA), partner in virtue and support.", "۲۵ سال کی عمر میں حضرت خدیجہ رضی اللہ عنہا سے نکاحِ مبارک۔"),
        SeerahEvent("610 CE", "17/27 Ramadan", "First Revelation at Cave Hira", "غارِ حرا میں پہلی وحی", "Angel Jibreel (AS) brought Surah Al-'Alaq (96:1–5): 'Read in the name of your Lord.'", "غارِ حرا میں سورۃ العلق کی ابتدائی آیات کے ساتھ نزولِ وحی کا آغاز۔"),
        SeerahEvent("c. 619 CE", "10th Year of Prophethood", "Year of Sorrow ('Am al-Huzn)", "عام الحزن", "Passing of Khadijah (RA) and Abu Talib, followed by the noble perseverance at Ta'if.", "حضرت خدیجہؓ اور ابو طالب کی وفات اور سفرِ طائف کا صبر آزما مرحلہ۔"),
        SeerahEvent("c. 621 CE", "27 Rajab", "Al-Isra wal-Mi'raj", "معراج النبی ﷺ", "Night journey from Makkah to Al-Aqsa and ascension where 5 daily prayers were gifted.", "مسجدِ حرام سے مسجدِ اقصیٰ اور آسمانوں کا سفر، جہاں ۵ نمازوں کا تحفہ ملا۔"),
        SeerahEvent("622 CE", "1 AH", "The Hijrah to Madinah", "ہجرتِ مدینہ", "Migration with Abu Bakr (RA), establishing Masjid al-Nabawi and the Constitution of Madinah.", "حضرت ابوبکر صدیقؓ کے ہمراہ مدینہ منورہ ہجرت اور اسلامی تقویم کا آغاز۔"),
        SeerahEvent("624 CE", "2 AH • 17 Ramadan", "Battle of Badr", "غزوہ بدر", "First decisive defense of the nascent community in Ramadan.", "۱۷ رمضان ۲ ہجری کو حق و باطل کا پہلا عظیم معرکہ۔"),
        SeerahEvent("628 CE", "6 AH", "Treaty of Hudaybiyyah", "صلحِ حدیبیہ", "Strategic peace treaty opening doors for peaceful invitation across Arabia.", "صلحِ حدیبیہ جسے قرآن نے فتحِ مبین قرار دیا۔"),
        SeerahEvent("630 CE", "8 AH • Ramadan", "Peaceful Opening of Makkah", "فتحِ مکہ", "Entered Makkah in humility, forgiving former opponents: 'No blame upon you today.'", "عاجزی و عفوِ عام کے ساتھ مکہ مکرمہ کی فتح اور کعبہ کی تطہیر۔"),
        SeerahEvent("632 CE", "10–11 AH", "Farewell Sermon & Passing", "حجۃ الوداع اور وصال", "Delivered the Farewell Sermon affirming human equality and passed peacefully in Madinah.", "میدانِ عرفات میں خطبہ حجۃ الوداع اور ربیع الاول ۱۱ ہجری میں وصالِ مبارک۔")
    )

    val hajjGuides: List<GuideTopic> = listOf(
        GuideTopic(
            "umrah", "Umrah Step-by-Step", "عمرہ کا مکمل طریقہ",
            "Ihram, Tawaf (7 circuits), Sa'i (7 laps), and Halq/Taqsir.",
            "احرام، طواف (۷ چکر)، سعی (۷ چکر) اور حلق یا قصر۔",
            listOf(
                "1. Ihram at Miqat: Perform Ghusl, wear Ihram garments (men), make Niyyah for Umrah and recite Talbiyah: Labbayk Allahumma Labbayk...",
                "2. Tawaf (7 Circuits): Start at the Black Stone (Hajar al-Aswad) counter-clockwise around the Kaaba for 7 rounds, concluding with 2 Rakats behind Maqam Ibrahim if space permits.",
                "3. Drink Zamzam water with heartfelt dua.",
                "4. Sa'i (7 Laps): Walk between Safa and Marwah 7 times (Safa->Marwah = 1, Marwah->Safa = 2...), making dua at each hill.",
                "5. Halq / Taqsir: Men shave or trim hair evenly; women trim a fingertip's length. Umrah is complete."
            ),
            listOf(
                "۱۔ میقات پر احرام: غسل کر کے احرام باندھیں، عمرہ کی نیت کریں اور تلبیہ (لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ) پڑھیں۔",
                "۲۔ طواف (۷ چکر): حجرِ اسود سے شروع کر کے کعبہ کے گرد ۷ چکر لگائیں، پھر مقامِ ابراہیم کے پیچھے ۲ رکعت نفل ادا کریں۔",
                "۳۔ آبِ زمزم نوش فرمائیں اور خوب دعائیں مانگیں۔",
                "۴۔ سعی (۷ چکر): صفا سے مروہ تک ۷ چکر لگائیں اور ہر چکر میں ذکر و دعا کریں۔",
                "۵۔ حلق یا قصر: مرد سر منڈوائیں یا بال کٹوائیں، خواتین انگلی کے پور کے برابر بال کٹوائیں۔"
            )
        ),
        GuideTopic(
            "hajj", "5 Days of Hajj Overview", "حج کے پانچ دنوں کا خلاصہ",
            "8th to 12th/13th Dhul Hijjah rites.", "۸ سے ۱۲/۱۳ ذوالحجہ کے مناسکِ حج۔",
            listOf(
                "Day 1 (8 Dhul Hijjah - Yawm al-Tarwiyah): Enter Ihram for Hajj, travel to Mina, pray Dhuhr, Asr, Maghrib, Isha, and Fajr.",
                "Day 2 (9 Dhul Hijjah - Yawm al-'Arafah): Stand at Arafah from after Dhuhr until sunset in deep dua & Istighfar, then move to Muzdalifah after sunset to pray Maghrib/Isha combined and sleep under the sky.",
                "Day 3 (10 Dhul Hijjah - Yawm al-Nahr): Stone Jamrat al-Aqabah (7 pebbles), perform Qurbani (Tamattu'/Qiran), shave/trim hair, and perform Tawaf al-Ifadah + Sa'i.",
                "Days 4–5 (11–12/13 Dhul Hijjah - Ayyam al-Tashriq): Stay in Mina, stone all 3 Jamarat after Dhuhr each day, and conclude with Tawaf al-Wada before departing Makkah."
            ),
            listOf(
                "پہلا دن (۸ ذوالحجہ): احرام باندھ کر منیٰ روانہ ہوں اور پانچ نمازیں منیٰ میں ادا کریں۔",
                "دوسرا دن (۹ ذوالحجہ - یومِ عرفہ): میدانِ عرفات میں وقوف، ذکر و دعا اور غروبِ آفتاب کے بعد مزدلفہ میں شب بسری۔",
                "تیسرا دن (۱۰ ذوالحجہ): جمرہ عقبہ کی رمی، قربانی، حلق/قصر اور طوافِ زیارت و سعی۔",
                "چوتھا و پانچواں دن (۱۱–۱۳ ذوالحجہ): ایامِ تشریق میں تینوں جمرات کو کنکریاں مارنا اور روانگی سے قبل طوافِ وداع۔"
            )
        )
    )

    val hajjPackingChecklist = listOf(
        "2 Ihram sheets + safety belt" to "احرام کی دو چادریں اور بیلٹ",
        "Unscented soap & moisturizer" to "بغیر خوشبو والا صابن اور لوشن",
        "Comfortable walking sandals" to "آرام دہ چپل / سینڈل",
        "Refillable water bottle & umbrella" to "پانی کی بوتل اور چھتری",
        "Personal medications & bandages" to "ذاتی ادویات اور فرسٹ ایڈ",
        "Pocket Qur'an / SaharNoor offline" to "جیب والا قرآن یا سحر نور آف لائن",
        "Small pebble pouch for Muzdalifah" to "کنکریوں کے لیے چھوٹی تھیلی",
        "Passport, Nusuk permit & emergency contacts" to "پاسپورٹ، نسک پرمٹ اور اہم نمبر"
    )

    val qaidaLessons: List<QaidaLesson> = listOf(
        QaidaLesson(
            "q1", 1, "Single Letters (Mufradat)", "مفردات (اکیلے حروف)",
            "Master the core Arabic shapes and Makharij",
            listOf("ا" to "Alif", "ب" to "Ba", "ت" to "Ta", "ث" to "Tha", "ج" to "Jeem", "ح" to "Ha", "خ" to "Kha", "د" to "Dal", "ذ" to "Dhal", "ر" to "Ra", "ز" to "Zay", "س" to "Seen")
        ),
        QaidaLesson(
            "q2", 2, "Harakat (Short Vowels)", "حرکات (زبر، زیر، پیش)",
            "Fathah (a), Kasrah (i), Dammah (u)",
            listOf("بَ" to "Ba", "بِ" to "Bi", "بُ" to "Bu", "تَ" to "Ta", "تِ" to "Ti", "تُ" to "Tu", "سَ" to "Sa", "سِ" to "Si", "سُ" to "Su", "مَ" to "Ma", "مِ" to "Mi", "مُ" to "Mu")
        ),
        QaidaLesson(
            "q3", 3, "Tanween (Double Vowels)", "تنوین (دو زبر، دو زیر، دو پیش)",
            "Adds an 'n' sound at the end of a letter",
            listOf("بً" to "Ban", "بٍ" to "Bin", "بٌ" to "Bun", "تً" to "Tan", "تٍ" to "Tin", "تٌ" to "Tun", "رً" to "Ran", "رٍ" to "Rin", "رٌ" to "Run")
        ),
        QaidaLesson(
            "q4", 4, "Sukoon & Shaddah", "سکون (جزم) اور تشدید",
            "Joining stopped letters and doubled consonants",
            listOf("أَبْ" to "Ab", "مِنْ" to "Min", "قُلْ" to "Qul", "رَبِّ" to "Rabbi", "إِنَّ" to "Inna", "حَقٌّ" to "Haqqun", "ثُمَّ" to "Thumma", "كُلُّ" to "Kullu")
        )
    )

    val sakinahMoods: List<SakinahMood> = listOf(
        SakinahMood(
            "grateful", "Grateful", "شکر گزار",
            "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Alhamdulillahi Rabbil-'Alamin",
            "rb_1", "Surah Ibrahim 14:7",
            "لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
            "If you are grateful, I will surely increase you [in favor].",
            "اگر تم شکر ادا کرو گے تو میں تمہیں اور زیادہ عطا کروں گا۔"
        ),
        SakinahMood(
            "anxious", "Anxious", "پریشان / بے چین",
            "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ", "Hasbunallahu wa ni'mal Wakeel",
            "ax_1", "Surah Ar-Ra'd 13:28",
            "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            "Unquestionably, by the remembrance of Allah hearts are assured.",
            "آگاہ ہو جاؤ! اللہ کے ذکر ہی سے دلوں کو اطمینان نصیب ہوتا ہے۔"
        ),
        SakinahMood(
            "sad", "Sad", "اداس / غمگین",
            "لَا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ", "La ilaha illa Anta Subhanaka inni kuntu minaz-zalimin",
            "ax_2", "Surah Ash-Sharh 94:6",
            "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            "Indeed, with hardship comes ease.",
            "بے شک ہر مشکل کے ساتھ آسانی ہے۔"
        ),
        SakinahMood(
            "angry", "Angry", "غصے میں",
            "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ", "A'udhu billahi minash-Shaytanir-rajim",
            "fg_1", "Surah Ali 'Imran 3:134",
            "وَالْكَاظِمِينَ الْغَيْظَ وَالْعَافِينَ عَنِ النَّاسِ",
            "...those who restrain anger and who pardon the people.",
            "اور غصہ پی جانے والے اور لوگوں کو معاف کر دینے والے۔"
        ),
        SakinahMood(
            "tired", "Tired", "تھکا ہوا",
            "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "La hawla wa la quwwata illa billah",
            "ax_3", "Surah Al-Baqarah 2:286",
            "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            "Allah does not burden a soul beyond that it can bear.",
            "اللہ کسی جان پر اس کی طاقت سے بڑھ کر بوجھ نہیں ڈالتا۔"
        ),
        SakinahMood(
            "lost", "Seeking Direction", "رہنمائی کا طالب",
            "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Ihdinas-Siratal-Mustaqim",
            "rb_2", "Surah Ad-Duha 93:7",
            "وَوَجَدَكَ ضَالًّا فَهَدَىٰ",
            "And He found you lost and guided [you].",
            "اور اس نے آپ کو راہِ طلب میں پایا تو ہدایت دی۔"
        ),
        SakinahMood(
            "happy", "Peaceful & Happy", "پُرسکون و خوش",
            "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "SubhanAllahi wa bihamdihi",
            "me_1", "Surah Yunus 10:58",
            "فَبِذَٰلِكَ فَلْيَفْرَحُوا هُوَ خَيْرٌ مِّمَّا يَجْمَعُونَ",
            "In that let them rejoice; it is better than what they accumulate.",
            "پس انہیں چاہیے کہ اسی پر خوشی منائیں، یہ ان کے جمع کردہ مال سے بہتر ہے۔"
        )
    )

    val dailyQuizQuestions: List<QuizQuestion> = LearnIslamData.kidsQuiz + listOf(
        QuizQuestion(
            "Which Surah has no Bismillah at its opening?",
            "قرآن کی کس سورت کے آغاز میں بسم اللہ نہیں ہے؟",
            listOf("Surah Al-Kahf", "Surah At-Tawbah", "Surah Yasin", "Surah Ar-Rahman"),
            listOf("سورۃ الکہف", "سورۃ التوبہ", "سورۃ یٰسین", "سورۃ الرحمٰن"),
            1
        ),
        QuizQuestion(
            "Which prayer is encouraged during the middle of the morning after Ishraq?",
            "اشراق کے بعد دن چڑھے کون سی نفل نماز مسنون ہے؟",
            listOf("Salat al-Duha", "Salat al-Kusuf", "Witr", "Asr"),
            listOf("نمازِ چاشت (ضحیٰ)", "نمازِ کسوف", "وتر", "عصر"),
            0
        ),
        QuizQuestion(
            "What percentage of eligible savings is standard annual Zakat?",
            "نصاب پر سالانہ زکوٰۃ کی شرح کتنی فیصد ہے؟",
            listOf("1%", "2.5%", "5%", "10%"),
            listOf("۱٪", "۲.۵٪", "۵٪", "۱۰٪"),
            1
        ),
        QuizQuestion(
            "In which Hijri month was the Noble Qur'an first revealed?",
            "قرآنِ مجید کا نزول کس مبارک مہینے میں شروع ہوا؟",
            listOf("Sha'ban", "Rajab", "Ramadan", "Dhul Hijjah"),
            listOf("شعبان", "رجب", "رمضان", "ذوالحجہ"),
            2
        )
    )
}
