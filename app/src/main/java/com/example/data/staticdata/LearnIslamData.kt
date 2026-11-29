package com.example.data.staticdata

import com.example.data.model.GuideTopic
import com.example.data.model.KalimaItem

data class PillarItem(val titleEn: String, val titleUr: String, val descEn: String, val descUr: String)
data class ArabicLetter(val letter: String, val nameEn: String, val nameUr: String, val sound: String)
data class QuizQuestion(
    val questionEn: String,
    val questionUr: String,
    val optionsEn: List<String>,
    val optionsUr: List<String>,
    val correctIndex: Int
)

object LearnIslamData {
    val sixKalimas: List<KalimaItem> = listOf(
        KalimaItem(
            1, "First Kalima (Tayyibah)", "پہلا کلمہ (طیبہ)",
            "لَا إِلَٰهَ إِلَّا اللَّهُ مُحَمَّدٌ رَّسُولُ اللَّهِ",
            "La ilaha illAllahu Muhammadur Rasulullah",
            "There is none worthy of worship except Allah, and Muhammad ﷺ is the Messenger of Allah.",
            "اللہ کے سوا کوئی معبود نہیں اور محمد ﷺ اللہ کے رسول ہیں۔"
        ),
        KalimaItem(
            2, "Second Kalima (Shahadah)", "دوسرا کلمہ (شہادت)",
            "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
            "Ash-hadu an la ilaha illAllahu wahdahu la sharika lahu wa ash-hadu anna Muhammadan 'abduhu wa rasuluh",
            "I bear witness that none is worthy of worship except Allah alone without partner, and I bear witness that Muhammad ﷺ is His servant and Messenger.",
            "میں گواہی دیتا ہوں کہ اللہ کے سوا کوئی معبود نہیں وہ اکیلا ہے اس کا کوئی شریک نہیں اور میں گواہی دیتا ہوں کہ محمد ﷺ اس کے بندے اور رسول ہیں۔"
        ),
        KalimaItem(
            3, "Third Kalima (Tamjeed)", "تیسرا کلمہ (تمجید)",
            "سُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ وَلَا إِلَٰهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
            "SubhanAllahi wal-hamdulillahi wa la ilaha illAllahu wallahu Akbar, wa la hawla wa la quwwata illa billahil-'Aliyyil-'Azim",
            "Glory be to Allah, all praise is for Allah, there is no deity except Allah, and Allah is the Greatest; there is no power nor strength except through Allah, the Most High, the Supreme.",
            "اللہ پاک ہے، تمام تعریفیں اللہ کے لیے ہیں، اللہ کے سوا کوئی معبود نہیں، اللہ سب سے بڑا ہے، اور نیکی کی طاقت و گناہ سے بچنے کی قوت بلند و عظیم اللہ ہی سے ہے۔"
        ),
        KalimaItem(
            4, "Fourth Kalima (Tawheed)", "چوتھا کلمہ (توحید)",
            "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، يُحْيِي وَيُمِيتُ وَهُوَ حَيٌّ لَّا يَمُوتُ أَبَدًا أَبَدًا، ذُو الْجَلَالِ وَالْإِكْرَامِ، بِيَدِهِ الْخَيْرُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            "La ilaha illAllahu wahdahu la sharika lahu, lahul-mulku wa lahul-hamdu, yuhyi wa yumitu wa Huwa Hayyun la yamutu abadan abada, Dhul-Jalali wal-Ikram, bi-yadihil-khayru wa Huwa 'ala kulli shay'in Qadir",
            "There is no deity except Allah alone without partner; to Him belongs all dominion and praise; He gives life and causes death, and He is Ever-Living who never dies, Possessor of Majesty and Honor; in His hand is all good, and He is over all things Competent.",
            "اللہ کے سوا کوئی معبود نہیں وہ اکیلا ہے اس کا کوئی شریک نہیں، اسی کی بادشاہی اور اسی کی تعریف ہے، وہی زندہ کرتا اور موت دیتا ہے اور وہ ہمیشہ زندہ ہے، جلال و اکرام والا، اسی کے ہاتھ میں بھلائی ہے اور وہ ہر چیز پر قادر ہے۔"
        ),
        KalimaItem(
            5, "Fifth Kalima (Istighfar)", "پانچواں کلمہ (استغفار)",
            "أَسْتَغْفِرُ اللَّهَ رَبِّي مِنْ كُلِّ ذَنْبٍ أَذْنَبْتُهُ عَمَدًا أَوْ خَطَأً سِرًّا أَوْ عَلَانِيَةً وَأَتُوبُ إِلَيْهِ مِنَ الذَّنْبِ الَّذِي أَعْلَمُ وَمِنَ الذَّنْبِ الَّذِي لَا أَعْلَمُ إِنَّكَ أَنْتَ عَلَّامُ الْغُيُوبِ وَسَتَّارُ الْعُيُوبِ وَغَفَّارُ الذُّنُوبِ وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
            "Astaghfirullaha Rabbi min kulli dhanbin adhnabtuhu 'amadan aw khata'an sirran aw 'alaniyatan wa atubu ilayhi minadh-dhanbil-ladhi a'lamu wa minadh-dhanbil-ladhi la a'lamu...",
            "I seek forgiveness from Allah, my Lord, for every sin I committed knowingly or unknowingly, secretly or openly, and I repent to Him from sins I know and sins I know not. Verily You are the Knower of the unseen, Concealer of faults, and Forgiver of sins.",
            "میں اپنے رب اللہ سے ہر اس گناہ کی معافی مانگتا ہوں جو میں نے جان بوجھ کر یا بھول کر، چھپ کر یا کھلم کھلا کیا اور توبہ کرتا ہوں ان گناہوں سے جنہیں میں جانتا ہوں اور جنہیں نہیں جانتا۔"
        ),
        KalimaItem(
            6, "Sixth Kalima (Radd-e-Kufr)", "چھٹا کلمہ (ردِ کفر)",
            "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ أَنْ أُشْرِكَ بِكَ شَيْئًا وَأَنَا أَعْلَمُ بِهِ وَأَسْتَغْفِرُكَ لِمَا لَا أَعْلَمُ بِهِ تُبْتُ عَنْهُ وَتَبَرَّأْتُ مِنَ الْكُفْرِ وَالشِّرْكِ وَالْكِذْبِ وَالْغِيبَةِ وَالْبِدْعَةِ وَالنَّمِيمَةِ وَالْفَوَاحِشِ وَالْبُهْتَانِ وَالْمَعَاصِي كُلِّهَا وَأَسْلَمْتُ وَأَقُولُ لَا إِلَٰهَ إِلَّا اللَّهُ مُحَمَّدٌ رَّسُولُ اللَّهِ",
            "Allahumma inni a'udhu bika min an ushrika bika shay'an wa ana a'lamu bihi wa astaghfiruka lima la a'lamu bihi...",
            "O Allah, I seek refuge in You from associating anything with You knowingly, and seek forgiveness for what I know not. I repent and disassociate from disbelief, shirk, lying, backbiting, innovation, slander, indecency, and all sins; I submit and declare: La ilaha illAllahu Muhammadur Rasulullah ﷺ.",
            "اے اللہ! میں تیری پناہ مانگتا ہوں اس سے کہ جان بوجھ کر تیرا شریک ٹھہراؤں، اور انجانے گناہوں کی معافی چاہتا ہوں۔ میں کفر، شرک، جھوٹ، غیبت، بدعت، چغلی، بے حیائی، بہتان اور تمام گناہوں سے توبہ کرتا ہوں اور اسلام قبول کرتے ہوئے کہتا ہوں کہ اللہ کے سوا کوئی معبود نہیں اور محمد ﷺ اللہ کے رسول ہیں۔"
        )
    )

    val pillarsOfIslam = listOf(
        PillarItem("1. Shahadah", "۱۔ شہادت", "Testifying that there is no deity worthy of worship except Allah and Muhammad ﷺ is His Messenger.", "گواہی دینا کہ اللہ کے سوا کوئی معبود نہیں اور محمد ﷺ اللہ کے رسول ہیں۔"),
        PillarItem("2. Salah", "۲۔ نماز", "Establishing the five daily obligatory prayers with humility and devotion.", "پانچ وقت کی فرض نمازیں خشوع و خضوع سے ادا کرنا۔"),
        PillarItem("3. Zakat", "۳۔ زکوٰۃ", "Purifying wealth by giving 2.5% annually of eligible savings to those in need.", "نصاب کے مطابق سالانہ ۲.۵ فیصد مال مستحقین کو ادا کرنا۔"),
        PillarItem("4. Sawm", "۴۔ روزہ", "Fasting during the month of Ramadan from dawn until sunset for spiritual mindfulness.", "ماہِ رمضان میں صبح صادق سے غروبِ آفتاب تک روزے رکھنا۔"),
        PillarItem("5. Hajj", "۵۔ حج", "Pilgrimage to Makkah once in a lifetime for those physically and financially able.", "صاحبِ استطاعت کے لیے زندگی میں ایک بار بیت اللہ کا حج کرنا۔")
    )

    val pillarsOfIman = listOf(
        PillarItem("1. Belief in Allah", "۱۔ اللہ پر ایمان", "Believing in His Oneness, Lordship, Names, and Attributes.", "اللہ کی وحدانیت، ربوبیت اور اسماء و صفات پر ایمان۔"),
        PillarItem("2. Angels", "۲۔ فرشتوں پر ایمان", "Believing in noble beings created from light who obey Allah completely.", "نور سے پیدا کردہ فرشتوں پر ایمان جو اللہ کے حکم کے تابع ہیں۔"),
        PillarItem("3. Revealed Books", "۳۔ آسمانی کتابوں پر ایمان", "Believing in original scriptures culminating in the Noble Qur'an.", "تمام آسمانی صحیفوں اور آخری کتاب قرآن مجید پر ایمان۔"),
        PillarItem("4. Messengers", "۴۔ رسولوں پر ایمان", "Believing in all Prophets from Adam (AS) to the final Messenger Muhammad ﷺ.", "حضرت آدم علیہ السلام سے خاتم النبیین محمد ﷺ تک تمام انبیاء پر ایمان۔"),
        PillarItem("5. The Last Day", "۵۔ یومِ آخرت پر ایمان", "Believing in resurrection, accountability, Jannah, and the eternal Hereafter.", "قیامت، حساب کتاب، جنت اور آخرت پر ایمان۔"),
        PillarItem("6. Divine Decree (Qadr)", "۶۔ تقدیر پر ایمان", "Believing that all good and hardship occurs by Allah's infinite wisdom and knowledge.", "اچھی اور بری تقدیر کے اللہ کی طرف سے ہونے پر ایمان۔")
    )

    val guides: List<GuideTopic> = listOf(
        GuideTopic(
            "wudu", "How to Perform Wudu", "وضو کا مسنون طریقہ",
            "Ritual purification required before Salah and touching the Mushaf.",
            "نماز اور تلاوتِ قرآن سے قبل پاکیزگی کا طریقہ۔",
            listOf(
                "1. Make intention (Niyyah) in the heart and say Bismillah.",
                "2. Wash both hands up to the wrists 3 times.",
                "3. Rinse the mouth thoroughly 3 times.",
                "4. Sniff water gently into the nostrils and blow out 3 times.",
                "5. Wash the entire face from hairline to chin, ear to ear, 3 times.",
                "6. Wash both arms up to and including the elbows 3 times (right first).",
                "7. Wipe (Masah) wet hands over the head once, and clean inside/behind ears.",
                "8. Wash both feet up to and including the ankles 3 times (right first), then recite the Dua after Wudu."
            ),
            listOf(
                "۱۔ دل میں نیت کریں اور بسم اللہ پڑھیں۔",
                "۲۔ دونوں ہاتھ گٹوں تک ۳ بار دھوئیں۔",
                "۳۔ ۳ بار کلی کریں۔",
                "۴۔ ۳ بار ناک میں پانی چڑھا کر بائیں ہاتھ سے صاف کریں۔",
                "۵۔ پورا چہرہ پیشانی کے بالوں سے ٹھوڑی کے نیچے اور ایک کان سے دوسرے کان تک ۳ بار دھوئیں۔",
                "۶۔ پہلے دایاں پھر بایاں ہاتھ کہنیوں سمیت ۳ بار دھوئیں۔",
                "۷۔ گیلے ہاتھوں سے سر اور کانوں کا ایک بار مسح کریں۔",
                "۸۔ پہلے دایاں پھر بایاں پاؤں ٹخنوں سمیت ۳ بار دھوئیں اور وضو کے بعد کی دعا پڑھیں۔"
            )
        ),
        GuideTopic(
            "ghusl", "How to Perform Ghusl", "غسل کا طریقہ",
            "Full-body ritual purification.", "مکمل جسمانی طہارت کا مسنون طریقہ۔",
            listOf(
                "1. Make sincere intention and say Bismillah quietly.",
                "2. Wash both hands and clean any impurity from the body.",
                "3. Perform a complete Wudu.",
                "4. Pour water over the head 3 times, reaching the roots of the hair.",
                "5. Wash the entire body thoroughly, starting with the right side then the left, ensuring no dry spot remains."
            ),
            listOf(
                "۱۔ دل میں نیت کریں اور بسم اللہ پڑھیں۔",
                "۲۔ دونوں ہاتھ دھوئیں اور جسم کی نجاست صاف کریں۔",
                "۳۔ مکمل وضو کریں۔",
                "۴۔ سر پر ۳ بار پانی بہائیں تاکہ بالوں کی جڑوں تک پہنچ جائے۔",
                "۵۔ پہلے دائیں اور پھر بائیں جانب پورے جسم پر پانی بہائیں تاکہ کوئی جگہ خشک نہ رہے۔"
            )
        ),
        GuideTopic(
            "tayammum", "Tayammum (Dry Ablution)", "تیمم کا طریقہ",
            "Permissible substitute when water is unavailable or harmful to use.",
            "پانی نہ ملنے یا بیماری کی صورت میں پاکیزگی کا طریقہ۔",
            listOf(
                "1. Make intention (Niyyah) and say Bismillah.",
                "2. Lightly strike both palms onto clean earth, sand, or stone.",
                "3. Blow off excess dust and wipe the entire face once.",
                "4. Strike again (or use the same) and wipe the backs and palms of both hands up to the wrists."
            ),
            listOf(
                "۱۔ نیت کریں اور بسم اللہ پڑھیں۔",
                "۲۔ پاک مٹی یا پتھر پر دونوں ہاتھ ماریں اور جھاڑ لیں۔",
                "۳۔ دونوں ہاتھ پورے چہرے پر ایک بار پھیر لیں۔",
                "۴۔ دوبارہ مٹی پر ہاتھ مار کر دونوں ہاتھ کہنیوں/کلائیوں تک مسح کر لیں۔"
            )
        ),
        GuideTopic(
            "salah", "Salah & Rakat Guide", "نماز کا طریقہ اور رکعات",
            "Step-by-step posture sequence and daily Rakat counts.",
            "پانچ وقت کی نمازوں کی رکعات اور طریقہ۔",
            listOf(
                "Fajr: 2 Sunnah Mu'akkadah + 2 Fard (Total 4)",
                "Dhuhr: 4 Sunnah + 4 Fard + 2 Sunnah + 2 Nafl",
                "Asr: 4 Sunnah Ghayr-Mu'akkadah + 4 Fard",
                "Maghrib: 3 Fard + 2 Sunnah + 2 Nafl",
                "Isha: 4 Sunnah (optional) + 4 Fard + 2 Sunnah + 2 Nafl + 3 Witr",
                "Postures: Qiyam (standing, Takbir, Sana, Fatiha + Surah) -> Ruku -> Qawmah -> Two Sujood -> Tashahhud -> Durood -> Salam."
            ),
            listOf(
                "فجر: ۲ سنت مؤکدہ + ۲ فرض (کل ۴)",
                "ظہر: ۴ سنت + ۴ فرض + ۲ سنت + ۲ نفل",
                "عصر: ۴ سنت غیر مؤکدہ + ۴ فرض",
                "مغرب: ۳ فرض + ۲ سنت + ۲ نفل",
                "عشاء: ۴ سنت + ۴ فرض + ۲ سنت + ۲ نفل + ۳ وتر",
                "ارکان: قیام (تکبیر، ثناء، فاتحہ و سورت) ← رکوع ← قومہ ← دو سجدے ← تشہد ← درود و دعا ← سلام۔"
            )
        ),
        GuideTopic(
            "jumuah", "Jumu'ah & Eid Prayers", "جمعہ اور عیدین کا طریقہ",
            "Weekly congregational Friday prayer and annual Eid guidelines.",
            "جمعہ اور عید الفطر و عید الاضحیٰ کی نماز کا طریقہ۔",
            listOf(
                "Jumu'ah: Perform Ghusl, wear clean clothes, use miswak/perfume, arrive early, recite Surah Al-Kahf, send abundant Durood, listen quietly to the Khutbah, then pray 2 Fard in congregation.",
                "Eid Prayer: 2 Rakats in congregation without Adhan/Iqamah, with extra Takbirs (6 or 12 depending on school) before/during Qiyam, followed by the Eid Khutbah."
            ),
            listOf(
                "جمعہ: غسل کریں، صاف لباس پہنیں، خوشبو لگائیں، مسجد جلدی پہنچیں، سورہ کہف پڑھیں، درود شریف کی کثرت کریں، خطبہ خاموشی سے سنیں اور امام کے ساتھ ۲ فرض ادا کریں۔",
                "نمازِ عید: بغیر اذان و اقامت کے ۲ رکعت باجماعت زائد تکبیرات کے ساتھ ادا کی جاتی ہے اور اس کے بعد خطبہ ہوتا ہے۔"
            )
        ),
        GuideTopic(
            "janazah", "Salat al-Janazah (Funeral Prayer)", "نمازِ جنازہ کا طریقہ",
            "Communal obligation (Fard Kifayah) offered standing with 4 Takbirs.",
            "فرضِ کفایہ جو قیام کی حالت میں چار تکبیرات کے ساتھ پڑھی جاتی ہے۔",
            listOf(
                "1. Make intention and say 1st Takbir, then recite Sana (and/or Al-Fatiha per school).",
                "2. Say 2nd Takbir (without raising hands) and recite Durood Ibrahim.",
                "3. Say 3rd Takbir and recite the Janazah dua for forgiveness of the deceased and Muslims.",
                "4. Say 4th Takbir, pause briefly, and conclude with Salam to the right and left."
            ),
            listOf(
                "۱۔ نیت کر کے پہلی تکبیر کہیں اور ثناء پڑھیں۔",
                "۲۔ دوسری تکبیر کہہ کر درودِ ابراہیمی پڑھیں۔",
                "۳۔ تیسری تکبیر کہہ کر میت اور تمام مسلمانوں کے لیے مغفرت کی دعا پڑھیں۔",
                "۴۔ چوتھی تکبیر کہہ کر دائیں اور بائیں سلام پھیر دیں۔"
            )
        )
    )

    val arabicAlphabet: List<ArabicLetter> = listOf(
        ArabicLetter("ا", "Alif", "الف", "a / aa"),
        ArabicLetter("ب", "Ba", "بے", "b"),
        ArabicLetter("ت", "Ta", "تے", "t"),
        ArabicLetter("ث", "Tha", "ثے", "th (thin)"),
        ArabicLetter("ج", "Jeem", "جیم", "j"),
        ArabicLetter("ح", "Ha", "حے", "sharp h"),
        ArabicLetter("خ", "Kha", "خے", "kh"),
        ArabicLetter("د", "Dal", "دال", "d"),
        ArabicLetter("ذ", "Dhal", "ذال", "dh (this)"),
        ArabicLetter("ر", "Ra", "رے", "r"),
        ArabicLetter("ز", "Zay", "زے", "z"),
        ArabicLetter("س", "Seen", "سین", "s"),
        ArabicLetter("ش", "Sheen", "شین", "sh"),
        ArabicLetter("ص", "Sad", "صاد", "heavy s"),
        ArabicLetter("ض", "Dad", "ضاد", "heavy d"),
        ArabicLetter("ط", "Ta", "طوئے", "heavy t"),
        ArabicLetter("ظ", "Za", "ظوئے", "heavy z"),
        ArabicLetter("ع", "Ayn", "عین", "deep 'a"),
        ArabicLetter("غ", "Ghayn", "غین", "gh"),
        ArabicLetter("ف", "Fa", "فے", "f"),
        ArabicLetter("ق", "Qaf", "قاف", "deep q"),
        ArabicLetter("ك", "Kaf", "کاف", "k"),
        ArabicLetter("ل", "Lam", "لام", "l"),
        ArabicLetter("م", "Meem", "میم", "m"),
        ArabicLetter("ن", "Noon", "نون", "n"),
        ArabicLetter("ه", "Ha", "ہے", "soft h"),
        ArabicLetter("و", "Waw", "واؤ", "w / oo"),
        ArabicLetter("ي", "Ya", "یے", "y / ee")
    )

    val kidsQuiz: List<QuizQuestion> = listOf(
        QuizQuestion(
            "How many daily Fard prayers are there in Islam?",
            "اسلام میں روزانہ کتنی فرض نمازیں ہیں؟",
            listOf("3 prayers", "5 prayers", "7 prayers", "4 prayers"),
            listOf("۳ نمازیں", "۵ نمازیں", "۷ نمازیں", "۴ نمازیں"),
            1
        ),
        QuizQuestion(
            "Which Surah is known as the 'Heart of the Qur'an' or opening of every Salah?",
            "نماز کی ہر رکعت میں کون سی سورت پڑھی جاتی ہے؟",
            listOf("Surah Al-Fatiha", "Surah Al-Fil", "Surah Al-Kawthar", "Surah Al-Asr"),
            listOf("سورۃ الفاتحہ", "سورۃ الفیل", "سورۃ الکوثر", "سورۃ العصر"),
            0
        ),
        QuizQuestion(
            "In which Hijri month do Muslims fast from dawn to sunset?",
            "مسلمان کس اسلامی مہینے میں روزے رکھتے ہیں؟",
            listOf("Muharram", "Rajab", "Ramadan", "Shawwal"),
            listOf("محرم", "رجب", "رمضان", "شوال"),
            2
        ),
        QuizQuestion(
            "Which direction do Muslims face during Salah?",
            "مسلمان نماز میں کس سمت رخ کرتے ہیں؟",
            listOf("East", "Toward the Kaaba (Qibla)", "North", "West"),
            listOf("مشرق", "کعبہ شریف (قبلہ)", "شمال", "مغرب"),
            1
        ),
        QuizQuestion(
            "What do we say before starting any good action, like eating or reading?",
            "کوئی بھی اچھا کام شروع کرنے سے پہلے کیا کہتے ہیں؟",
            listOf("Alhamdulillah", "Bismillah", "SubhanAllah", "Allahu Akbar"),
            listOf("الحمد للہ", "بسم اللہ", "سبحان اللہ", "اللہ اکبر"),
            1
        ),
        QuizQuestion(
            "How many Names of Allah are famously taught in the Hadith?",
            "حدیث میں اللہ تعالیٰ کے کتنے صفاتی نام بیان ہوئے ہیں؟",
            listOf("33", "66", "99", "114"),
            listOf("۳۳", "۶۶", "۹۹", "۱۱۴"),
            2
        )
    )
}
