package com.example.data.staticdata

import com.example.data.model.DuaCategory
import com.example.data.model.DuaItem

object DuasData {
    val categories: List<DuaCategory> = listOf(
        DuaCategory("morning_evening", "Morning & Evening", "صبح و شام کے اذکار"),
        DuaCategory("after_salah", "After Salah", "نماز کے بعد کے اذکار"),
        DuaCategory("before_sleep", "Before Sleep", "سونے کی دعائیں"),
        DuaCategory("waking_up", "Waking Up", "جاگنے کی دعا"),
        DuaCategory("home", "Home", "گھر کی دعائیں"),
        DuaCategory("masjid", "Masjid", "مسجد کی دعائیں"),
        DuaCategory("wudu", "Wudu", "وضو کی دعائیں"),
        DuaCategory("food", "Food & Drink", "کھانے پینے کی دعائیں"),
        DuaCategory("travel", "Travel", "سفر کی دعائیں"),
        DuaCategory("istikhara", "Istikhara", "دعائے استخارہ"),
        DuaCategory("rain", "Rain & Wind", "بارش کی دعا"),
        DuaCategory("sickness", "Sickness & Shifa", "بیماری و شفا کی دعائیں"),
        DuaCategory("anxiety", "Anxiety & Distress", "پریشانی و غم کی دعائیں"),
        DuaCategory("forgiveness", "Forgiveness", "استغفار و توبہ"),
        DuaCategory("protection", "Protection", "حفاظت کی دعائیں"),
        DuaCategory("rabbana", "Qur'anic Duas", "قرآنی دعائیں (ربنا)"),
        DuaCategory("salah_duas", "Salah Duas", "نماز کی دعائیں"),
        DuaCategory("janazah", "Janazah", "جنازہ کی دعا"),
        DuaCategory("ramadan", "Ramadan & Iftar", "رمضان و افطار")
    )

    val all: List<DuaItem> = listOf(
        // Morning & Evening
        DuaItem(
            id = "me_1", categoryId = "morning_evening",
            titleEn = "Sayyidul Istighfar (Master Supplication for Forgiveness)",
            titleUr = "سید الاستغفار",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allahumma Anta Rabbi la ilaha illa Anta, khalaqtani wa ana 'abduka, wa ana 'ala 'ahdika wa wa'dika mastata'tu, a'udhu bika min sharri ma sana'tu, abu'u laka bini'matika 'alayya wa abu'u bidhanbi faghfir li fa'innahu la yaghfirudh-dhunuba illa Anta.",
            english = "O Allah, You are my Lord, none has the right to be worshiped except You. You created me and I am Your servant, and I abide by Your covenant and promise as best I can. I seek refuge in You from the evil of what I have done. I acknowledge Your favor upon me and I acknowledge my sin, so forgive me, for verily none can forgive sins except You.",
            urdu = "اے اللہ! تو میرا رب ہے، تیرے سوا کوئی معبود نہیں۔ تو نے مجھے پیدا کیا اور میں تیرا بندہ ہوں، میں اپنی طاقت کے مطابق تیرے عہد اور وعدے پر قائم ہوں۔ میں اپنے کیے کے شر سے تیری پناہ مانگتا ہوں، میں تجھ پر اپنی نعمتوں کا اور اپنے گناہوں کا اقرار کرتا ہوں، پس مجھے بخش دے کیونکہ تیرے سوا کوئی گناہ معاف نہیں کر سکتا۔",
            reference = "Sahih al-Bukhari 6306", repeatCount = 1, isMorning = true, isEvening = true
        ),
        DuaItem(
            id = "me_2", categoryId = "morning_evening",
            titleEn = "Entering the Morning upon Islam",
            titleUr = "صبح کے وقت اسلام پر ثابت قدمی کی دعا",
            arabic = "أَصْبَحْنَا عَلَىٰ فِطْرَةِ الْإِسْلَامِ، وَعَلَىٰ كَلِمَةِ الْإِخْلَاصِ، وَعَلَىٰ دِينِ نَبِيِّنَا مُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ، وَعَلَىٰ مِلَّةِ أَبِينَا إِبْرَاهِيمَ حَنِيفًا مُسْلِمًا وَمَا كَانَ مِنَ الْمُشْرِكِينَ",
            transliteration = "Asbahna 'ala fitratil-Islam, wa 'ala kalimatil-ikhlas, wa 'ala dini nabiyyina Muhammadin ﷺ, wa 'ala millati abina Ibrahima hanifan musliman wa ma kana minal-mushrikin.",
            english = "We have reached the morning upon the natural religion of Islam, the word of pure faith, the religion of our Prophet Muhammad ﷺ, and the way of our forefather Ibrahim, upright and Muslim, and he was not of the polytheists.",
            urdu = "ہم نے فطرتِ اسلام، کلمہ اخلاص، اپنے نبی محمد ﷺ کے دین اور اپنے باپ ابراہیم علیہ السلام کی ملت پر صبح کی جو یکسو اور فرمانبردار تھے اور مشرکوں میں سے نہ تھے۔",
            reference = "Ahmad 3/406 (Sahih)", repeatCount = 1, isMorning = true
        ),
        DuaItem(
            id = "me_3", categoryId = "morning_evening",
            titleEn = "Protection in the Name of Allah",
            titleUr = "ہر نقصان سے حفاظت کا ذکر",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillahil-ladhi la yadurru ma'as-mihi shay'un fil-ardi wa la fis-sama'i wa Huwas-Sami'ul-'Alim.",
            english = "In the name of Allah, with whose name nothing on earth or in the heaven can cause harm, and He is the All-Hearing, All-Knowing.",
            urdu = "اس اللہ کے نام سے جس کے نام کی برکت سے زمین و آسمان کی کوئی چیز نقصان نہیں پہنچا سکتی اور وہ سب کچھ سننے اور جاننے والا ہے۔",
            reference = "Abu Dawud 5088, Tirmidhi 3388", repeatCount = 3, isMorning = true, isEvening = true
        ),
        DuaItem(
            id = "me_4", categoryId = "morning_evening",
            titleEn = "Pleased with Allah, Islam, and Muhammad ﷺ",
            titleUr = "اللہ، اسلام اور رسول ﷺ پر راضی ہونے کی دعا",
            arabic = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            transliteration = "Raditu billahi Rabban, wa bil-Islami dinan, wa bi-Muhammadin ﷺ nabiyyan.",
            english = "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad ﷺ as my Prophet.",
            urdu = "میں اللہ کے رب ہونے، اسلام کے دین ہونے اور محمد ﷺ کے نبی ہونے پر دل سے راضی ہوں۔",
            reference = "Abu Dawud 5072, Tirmidhi 3389", repeatCount = 3, isMorning = true, isEvening = true
        ),
        DuaItem(
            id = "me_5", categoryId = "morning_evening",
            titleEn = "Allah is Sufficient for Me",
            titleUr = "اللہ کافی ہے",
            arabic = "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            transliteration = "HasbiyAllahu la ilaha illa Huwa 'alayhi tawakkaltu wa Huwa Rabbul-'Arshil-'Azim.",
            english = "Allah is sufficient for me; there is no deity except Him. Upon Him I have relied, and He is the Lord of the Great Throne.",
            urdu = "مجھے اللہ کافی ہے، اس کے سوا کوئی معبود نہیں، میں نے اسی پر بھروسہ کیا اور وہ عرشِ عظیم کا مالک ہے۔",
            reference = "Surah At-Tawbah 9:129 / Abu Dawud 5081", repeatCount = 7, isMorning = true, isEvening = true
        ),
        DuaItem(
            id = "me_6", categoryId = "morning_evening",
            titleEn = "Evening Affirmation of Dominion",
            titleUr = "شام کی دعا",
            arabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            transliteration = "Amsayna wa amsal-mulku lillah, wal-hamdulillahi, la ilaha illAllahu wahdahu la sharika lah.",
            english = "We have reached the evening and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshiped except Allah alone, without partner.",
            urdu = "ہم نے شام کی اور تمام بادشاہی اللہ کے لیے ہے، تمام تعریفیں اللہ ہی کے لیے ہیں، اللہ کے سوا کوئی معبود نہیں، وہ اکیلا ہے اس کا کوئی شریک نہیں۔",
            reference = "Sahih Muslim 2723", repeatCount = 1, isEvening = true
        ),

        // After Salah
        DuaItem(
            id = "as_1", categoryId = "after_salah",
            titleEn = "Istighfar & Peace After Salam",
            titleUr = "سلام پھیرنے کے بعد استغفار اور سلامتی کی دعا",
            arabic = "أَسْتَغْفِرُ اللَّهَ (ثَلَاثًا) اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            transliteration = "Astaghfirullah (3x). Allahumma Antas-Salamu wa minkas-salamu, tabarakta ya Dhal-Jalali wal-Ikram.",
            english = "I seek the forgiveness of Allah (3x). O Allah, You are Peace and from You comes peace. Blessed are You, O Possessor of Majesty and Honor.",
            urdu = "میں اللہ سے بخشش مانگتا ہوں (۳ بار)۔ اے اللہ! تو ہی سلامتی والا ہے اور تیری ہی طرف سے سلامتی ہے، تو بابرکت ہے اے جلال اور اکرام والے۔",
            reference = "Sahih Muslim 591", repeatCount = 1
        ),
        DuaItem(
            id = "as_2", categoryId = "after_salah",
            titleEn = "Help in Remembrance & Gratitude",
            titleUr = "ذکر، شکر اور اچھی عبادت کی دعا",
            arabic = "اللَّهُمَّ أَعِنِّي عَلَىٰ ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ",
            transliteration = "Allahumma a'inni 'ala dhikrika, wa shukrika, wa husni 'ibadatik.",
            english = "O Allah, help me to remember You, to give thanks to You, and to worship You in the best of manners.",
            urdu = "اے اللہ! اپنے ذکر، اپنے شکر اور اپنی بہترین عبادت پر میری مدد فرما۔",
            reference = "Abu Dawud 1522, Nasa'i 1303", repeatCount = 1
        ),

        // Before Sleep
        DuaItem(
            id = "bs_1", categoryId = "before_sleep",
            titleEn = "Before Sleeping",
            titleUr = "سونے سے پہلے کی دعا",
            arabic = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            transliteration = "BismikAllahumma amutu wa ahya.",
            english = "In Your name, O Allah, I die and I live.",
            urdu = "اے اللہ! میں تیرے ہی نام کے ساتھ مرتا (سوتا) ہوں اور جیتا (جاگتا) ہوں۔",
            reference = "Sahih al-Bukhari 6324", repeatCount = 1, isEvening = true
        ),
        DuaItem(
            id = "bs_2", categoryId = "before_sleep",
            titleEn = "Surrender Before Sleep",
            titleUr = "سوتے وقت اللہ کے سپرد کرنے کی دعا",
            arabic = "اللَّهُمَّ أَسْلَمْتُ نَفْسِي إِلَيْكَ، وَفَوَّضْتُ أَمْرِي إِلَيْكَ، وَوَجَّهْتُ وَجْهِي إِلَيْكَ، وَأَلْجَأْتُ ظَهْرِي إِلَيْكَ",
            transliteration = "Allahumma aslamtu nafsi ilayka, wa fawwadtu amri ilayka, wa wajjahtu wajhi ilayka, wa alja'tu zahri ilayka.",
            english = "O Allah, I submit my soul to You, entrust my affair to You, turn my face to You, and rely completely upon You.",
            urdu = "اے اللہ! میں نے اپنی جان تیرے سپرد کر دی، اپنا معاملہ تیرے حوالے کر دیا، اپنا رخ تیری طرف کر لیا اور تجھ ہی پر بھروسہ کیا۔",
            reference = "Sahih al-Bukhari 6311", repeatCount = 1
        ),

        // Waking Up
        DuaItem(
            id = "wu_1", categoryId = "waking_up",
            titleEn = "Upon Waking Up",
            titleUr = "نیند سے بیدار ہونے کی دعا",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            transliteration = "Alhamdulillahil-ladhi ahyana ba'da ma amatana wa ilayhin-nushur.",
            english = "All praise is for Allah who gave us life after having taken it from us, and unto Him is the resurrection.",
            urdu = "تمام تعریفیں اس اللہ کے لیے ہیں جس نے ہمیں موت (نیند) کے بعد زندہ کیا اور اسی کی طرف لوٹنا ہے۔",
            reference = "Sahih al-Bukhari 6312", repeatCount = 1, isMorning = true
        ),

        // Home
        DuaItem(
            id = "hm_1", categoryId = "home",
            titleEn = "Leaving the Home",
            titleUr = "گھر سے نکلتے وقت کی دعا",
            arabic = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "Bismillahi, tawakkaltu 'alAllahi, wa la hawla wa la quwwata illa billah.",
            english = "In the name of Allah, I place my trust in Allah, and there is no might nor power except with Allah.",
            urdu = "اللہ کے نام سے، میں نے اللہ پر بھروسہ کیا، اور نیکی کی طاقت اور گناہ سے بچنے کی قوت اللہ ہی کی مدد سے ہے۔",
            reference = "Abu Dawud 5095, Tirmidhi 3426", repeatCount = 1
        ),
        DuaItem(
            id = "hm_2", categoryId = "home",
            titleEn = "Entering the Home",
            titleUr = "گھر میں داخل ہوتے وقت کی دعا",
            arabic = "بِسْمِ اللَّهِ وَلَجْنَا، وَبِسْمِ اللَّهِ خَرَجْنَا، وَعَلَى اللَّهِ رَبِّنَا تَوَكَّلْنَا",
            transliteration = "Bismillahi walajna, wa bismillahi kharajna, wa 'alAllahi Rabbina tawakkalna.",
            english = "In the name of Allah we enter, and in the name of Allah we leave, and upon Allah our Lord we rely.",
            urdu = "اللہ کے نام سے ہم داخل ہوئے، اللہ کے نام سے ہم نکلے، اور اپنے رب اللہ ہی پر ہم نے بھروسہ کیا۔",
            reference = "Abu Dawud 5096", repeatCount = 1
        ),

        // Masjid
        DuaItem(
            id = "ms_1", categoryId = "masjid",
            titleEn = "Entering the Masjid",
            titleUr = "مسجد میں داخل ہونے کی دعا",
            arabic = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            transliteration = "Allahummaftah li abwaba rahmatik.",
            english = "O Allah, open for me the gates of Your mercy.",
            urdu = "اے اللہ! میرے لیے اپنی رحمت کے دروازے کھول دے۔",
            reference = "Sahih Muslim 713", repeatCount = 1
        ),
        DuaItem(
            id = "ms_2", categoryId = "masjid",
            titleEn = "Leaving the Masjid",
            titleUr = "مسجد سے نکلنے کی دعا",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            transliteration = "Allahumma inni as'aluka min fadlik.",
            english = "O Allah, I ask You from Your bounty.",
            urdu = "اے اللہ! میں تجھ سے تیرے فضل کا سوال کرتا ہوں۔",
            reference = "Sahih Muslim 713", repeatCount = 1
        ),

        // Wudu
        DuaItem(
            id = "wd_1", categoryId = "wudu",
            titleEn = "Before Starting Wudu",
            titleUr = "وضو سے پہلے کی دعا",
            arabic = "بِسْمِ اللَّهِ",
            transliteration = "Bismillah.",
            english = "In the name of Allah.",
            urdu = "اللہ کے نام سے شروع۔",
            reference = "Abu Dawud 101", repeatCount = 1
        ),
        DuaItem(
            id = "wd_2", categoryId = "wudu",
            titleEn = "Upon Completing Wudu",
            titleUr = "وضو کے بعد کی دعا",
            arabic = "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ، اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ",
            transliteration = "Ash-hadu an la ilaha illAllahu wahdahu la sharika lah, wa ash-hadu anna Muhammadan 'abduhu wa rasuluh. Allahummaj'alni minat-tawwabina waj'alni minal-mutatahhirin.",
            english = "I bear witness that none has the right to be worshiped except Allah alone, without partner, and I bear witness that Muhammad ﷺ is His servant and Messenger. O Allah, make me among those who turn in repentance and make me among those who purify themselves.",
            urdu = "میں گواہی دیتا ہوں کہ اللہ کے سوا کوئی معبود نہیں وہ اکیلا ہے اس کا کوئی شریک نہیں اور گواہی دیتا ہوں کہ محمد ﷺ اس کے بندے اور رسول ہیں۔ اے اللہ! مجھے توبہ کرنے والوں اور پاک رہنے والوں میں شامل فرما۔",
            reference = "Sahih Muslim 234, Tirmidhi 55", repeatCount = 1
        ),

        // Food
        DuaItem(
            id = "fd_1", categoryId = "food",
            titleEn = "Before Eating",
            titleUr = "کھانے سے پہلے کی دعا",
            arabic = "بِسْمِ اللَّهِ وَعَلَىٰ بَرَكَةِ اللَّهِ",
            transliteration = "Bismillahi wa 'ala barakatillah.",
            english = "In the name of Allah and with the blessings of Allah. (If forgotten: Bismillahi fi awwalihi wa akhirihi.)",
            urdu = "اللہ کے نام سے اور اللہ کی برکت پر۔ (بھول جائیں تو: بِسْمِ اللَّهِ فِي أَوَّلِهِ وَآخِرِهِ)",
            reference = "Abu Dawud 3767, Tirmidhi 1858", repeatCount = 1
        ),
        DuaItem(
            id = "fd_2", categoryId = "food",
            titleEn = "After Eating",
            titleUr = "کھانے کے بعد کی دعا",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَٰذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            transliteration = "Alhamdulillahil-ladhi at'amani hadha wa razaqanihi min ghayri hawlin minni wa la quwwah.",
            english = "All praise is for Allah who fed me this and provided it for me without any might or power on my part.",
            urdu = "تمام تعریفیں اللہ کے لیے ہیں جس نے مجھے یہ کھلایا اور میری کسی طاقت و قوت کے بغیر مجھے یہ رزق عطا فرمایا۔",
            reference = "Abu Dawud 4023, Tirmidhi 3458", repeatCount = 1
        ),

        // Travel
        DuaItem(
            id = "tr_1", categoryId = "travel",
            titleEn = "Boarding a Vehicle / Travel Dua",
            titleUr = "سفر کی دعا",
            arabic = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ، وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ",
            transliteration = "Subhanal-ladhi sakh-khara lana hadha wa ma kunna lahu muqrinin, wa inna ila Rabbina lamunqalibun.",
            english = "Glory be to Him who has subjected this to us, and we could not have subdued it ourselves. And indeed, to our Lord we will surely return.",
            urdu = "پاک ہے وہ ذات جس نے اسے ہمارے تابع کر دیا حالانکہ ہم اسے قابو کرنے کی طاقت نہ رکھتے تھے، اور بے شک ہمیں اپنے رب ہی کی طرف لوٹنا ہے۔",
            reference = "Surah Az-Zukhruf 43:13-14, Sahih Muslim 1342", repeatCount = 1
        ),

        // Istikhara
        DuaItem(
            id = "is_1", categoryId = "istikhara",
            titleEn = "Dua al-Istikhara (Seeking Goodness in Decisions)",
            titleUr = "دعائے استخارہ",
            arabic = "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ، وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيمِ، فَإِنَّكَ تَقْدِرُ وَلَا أَقْدِرُ، وَتَعْلَمُ وَلَا أَعْلَمُ، وَأَنْتَ عَلَّامُ الْغُيُوبِ",
            transliteration = "Allahumma inni astakhiruka bi'ilmika, wa astaqdiruka biqudratika, wa as'aluka min fadlikal-'azim, fa'innaka taqdiru wa la aqdiru, wa ta'lamu wa la a'lamu, wa Anta 'Allamul-ghuyub.",
            english = "O Allah, I seek Your guidance by Your knowledge, and I seek ability by Your power, and I ask You of Your great bounty. For You have power and I do not, You know and I do not, and You are the Knower of the unseen.",
            urdu = "اے اللہ! میں تیرے علم کے ذریعے تجھ سے بھلائی مانگتا ہوں، تیری قدرت کے ذریعے تجھ سے طاقت مانگتا ہوں، اور تیرے عظیم فضل کا سوال کرتا ہوں۔ بے شک تو قادر ہے اور میں عاجز، تو جانتا ہے اور میں نہیں جانتا، اور تو غیبوں کا خوب جاننے والا ہے۔",
            reference = "Sahih al-Bukhari 1162", repeatCount = 1
        ),

        // Rain
        DuaItem(
            id = "rn_1", categoryId = "rain",
            titleEn = "When Rain Falls",
            titleUr = "بارش کے وقت کی دعا",
            arabic = "اللَّهُمَّ صَيِّبًا نَافِعًا",
            transliteration = "Allahumma sayyiban nafi'a.",
            english = "O Allah, make it a beneficial downpour.",
            urdu = "اے اللہ! اسے نفع بخش بارش بنا دے۔",
            reference = "Sahih al-Bukhari 1032", repeatCount = 1
        ),

        // Sickness
        DuaItem(
            id = "sk_1", categoryId = "sickness",
            titleEn = "Dua for Healing (Shifa)",
            titleUr = "بیماری سے شفا کی دعا",
            arabic = "أَذْهِبِ الْبَأْسَ رَبَّ النَّاسِ، وَاشْفِ أَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            transliteration = "Adh-hibil-ba'sa Rabban-nasi, washfi Antash-Shafi, la shifa'a illa shifa'uka, shifa'an la yughadiru saqama.",
            english = "Remove the hardship, O Lord of mankind, and heal, for You are the Healer. There is no healing except Your healing—a healing that leaves no illness behind.",
            urdu = "اے لوگوں کے رب! تکلیف دور فرما دے اور شفا عطا کر، تو ہی شفا دینے والا ہے، تیری شفا کے سوا کوئی شفا نہیں، ایسی شفا عطا فرما جو کوئی بیماری باقی نہ چھوڑے۔",
            reference = "Sahih al-Bukhari 5675", repeatCount = 1
        ),
        DuaItem(
            id = "sk_2", categoryId = "sickness",
            titleEn = "Visiting the Sick (7x)",
            titleUr = "عیادتِ مریض کی دعا",
            arabic = "أَسْأَلُ اللَّهَ الْعَظِيمَ رَبَّ الْعَرْشِ الْعَظِيمِ أَنْ يَشْفِيَكَ",
            transliteration = "As'alullahal-'Azim Rabbal-'Arshil-'Azim an yashfiyak.",
            english = "I ask Allah the Almighty, Lord of the Mighty Throne, to heal you.",
            urdu = "میں عظمت والے اللہ، عرشِ عظیم کے مالک سے دعا کرتا ہوں کہ وہ تمہیں شفا عطا فرمائے۔",
            reference = "Abu Dawud 3106, Tirmidhi 2083", repeatCount = 7
        ),

        // Anxiety & Distress
        DuaItem(
            id = "ax_1", categoryId = "anxiety",
            titleEn = "Dua for Anxiety and Sorrow",
            titleUr = "پریشانی اور غم دور کرنے کی دعا",
            arabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْبُخْلِ وَالْجُبْنِ، وَضَلَعِ الدَّيْنِ وَغَلَبَةِ الرِّجَالِ",
            transliteration = "Allahumma inni a'udhu bika minal-hammi wal-hazan, wal-'ajzi wal-kasal, wal-bukhli wal-jubn, wa dala'id-dayni wa ghalabatir-rijal.",
            english = "O Allah, I seek refuge in You from anxiety and grief, from weakness and laziness, from miserliness and cowardice, and from being overwhelmed by debt and overpowered by people.",
            urdu = "اے اللہ! میں فکر و غم، عاجزی و سستی، بخل و بزدلی، قرض کے بوجھ اور لوگوں کے غلبے سے تیری پناہ مانگتا ہوں۔",
            reference = "Sahih al-Bukhari 6369", repeatCount = 1
        ),
        DuaItem(
            id = "ax_2", categoryId = "anxiety",
            titleEn = "Dua of Prophet Yunus (AS) in Distress",
            titleUr = "مصیبت میں حضرت یونس علیہ السلام کی دعا",
            arabic = "لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            transliteration = "La ilaha illa Anta subhanaka inni kuntu minaz-zalimin.",
            english = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            urdu = "تیرے سوا کوئی معبود نہیں، تو ہر عیب سے پاک ہے، بے شک میں ہی قصورواروں میں سے تھا۔",
            reference = "Surah Al-Anbiya 21:87, Tirmidhi 3505", repeatCount = 3
        ),
        DuaItem(
            id = "ax_3", categoryId = "anxiety",
            titleEn = "Relief from Grief",
            titleUr = "کرب اور سختی کے وقت کی دعا",
            arabic = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَىٰ نَفْسِي طَرْفَةَ عَيْنٍ",
            transliteration = "Ya Hayyu ya Qayyum birahmatika astaghith, aslih li sha'ni kullahu wa la takilni ila nafsi tarfata 'ayn.",
            english = "O Ever-Living, O Sustainer, in Your mercy I seek relief! Rectify all my affairs and do not leave me to myself even for the blink of an eye.",
            urdu = "اے ہمیشہ زندہ اور قائم رکھنے والے! میں تیری رحمت کے وسیلے سے فریاد کرتا ہوں، میرے تمام معاملات سنوار دے اور پلک جھپکنے کے برابر بھی مجھے میرے نفس کے حوالے نہ فرما۔",
            reference = "Al-Hakim 1/545, An-Nasa'i (Sahih)", repeatCount = 1
        ),

        // Forgiveness
        DuaItem(
            id = "fg_1", categoryId = "forgiveness",
            titleEn = "Comprehensive Istighfar",
            titleUr = "جامع استغفار",
            arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ وَأَتُوبُ إِلَيْهِ",
            transliteration = "Astaghfirullahal-'Azim al-ladhi la ilaha illa Huwal-Hayyul-Qayyumu wa atubu ilayh.",
            english = "I seek forgiveness from Allah the Almighty, besides whom there is no deity, the Ever-Living, the Sustainer, and I repent to Him.",
            urdu = "میں عظمت والے اللہ سے مغفرت مانگتا ہوں جس کے سوا کوئی معبود نہیں، جو زندہ و قائم ہے، اور میں اسی کی طرف توبہ کرتا ہوں۔",
            reference = "Abu Dawud 1517, Tirmidhi 3577", repeatCount = 3
        ),
        DuaItem(
            id = "fg_2", categoryId = "forgiveness",
            titleEn = "Dua of Adam & Hawwa (AS)",
            titleUr = "حضرت آدم علیہ السلام کی دعائے مغفرت",
            arabic = "رَبَّنَا ظَلَمْنَا أَنفُسَنَا وَإِن لَّمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ",
            transliteration = "Rabbana zalamna anfusana wa in lam taghfir lana wa tarhamna lanakunanna minal-khasirin.",
            english = "Our Lord, we have wronged ourselves, and if You do not forgive us and have mercy upon us, we will surely be among the losers.",
            urdu = "اے ہمارے رب! ہم نے اپنی جانوں پر ظلم کیا، اور اگر تو نے ہمیں نہ بخشا اور ہم پر رحم نہ کیا تو ہم یقیناً نقصان اٹھانے والوں میں ہو جائیں گے۔",
            reference = "Surah Al-A'raf 7:23", repeatCount = 1
        ),

        // Protection (Ayat al-Kursi & 3 Quls)
        DuaItem(
            id = "pr_1", categoryId = "protection",
            titleEn = "Ayat al-Kursi (Verse of the Throne)",
            titleUr = "آیت الکرسی",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            transliteration = "Allahu la ilaha illa Huwal-Hayyul-Qayyum. La ta'khudhuhu sinatun wa la nawm...",
            english = "Allah — there is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth... And He is the Most High, the Most Great.",
            urdu = "اللہ وہ ہے جس کے سوا کوئی معبود نہیں، وہ زندہ ہے، سب کو تھامنے والا ہے۔ اسے نہ اونگھ آتی ہے نہ نیند۔ آسمانوں اور زمین میں جو کچھ ہے سب اسی کا ہے۔۔۔ اور وہ سب سے بلند اور عظمت والا ہے۔",
            reference = "Surah Al-Baqarah 2:255 (Hisnul Muslim)", repeatCount = 1, isMorning = true, isEvening = true
        ),
        DuaItem(
            id = "pr_2", categoryId = "protection",
            titleEn = "Surah Al-Ikhlas",
            titleUr = "سورۃ الاخلاص",
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
            transliteration = "Qul HuwAllahu Ahad. Allahus-Samad. Lam yalid wa lam yulad. Wa lam yakun lahu kufuwan ahad.",
            english = "Say, 'He is Allah, [who is] One, Allah, the Eternal Refuge. He neither begets nor is born, nor is there to Him any equivalent.'",
            urdu = "کہہ دیجیے کہ وہ اللہ ایک ہے۔ اللہ بے نیاز ہے۔ نہ اس کی کوئی اولاد ہے اور نہ وہ کسی کی اولاد ہے، اور کوئی اس کا ہمسر نہیں۔",
            reference = "Surah Al-Ikhlas 112:1-4", repeatCount = 3, isMorning = true, isEvening = true
        ),
        DuaItem(
            id = "pr_3", categoryId = "protection",
            titleEn = "Surah Al-Falaq",
            titleUr = "سورۃ الفلق",
            arabic = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ",
            transliteration = "Qul a'udhu biRabbil-falaq. Min sharri ma khalaq. Wa min sharri ghasiqin idha waqab. Wa min sharrin-naffathati fil-'uqad. Wa min sharri hasidin idha hasad.",
            english = "Say, 'I seek refuge in the Lord of daybreak, from the evil of that which He created, and from the evil of darkness when it settles, and from the evil of blowers in knots, and from the evil of an envier when he envies.'",
            urdu = "کہہ دیجیے میں صبح کے رب کی پناہ میں آتا ہوں، ہر اس چیز کے شر سے جو اس نے پیدا کی، اور اندھیری رات کے شر سے جب وہ چھا جائے، اور گرہوں میں پھونکنے والیوں کے شر سے، اور حسد کرنے والے کے شر سے جب وہ حسد کرے۔",
            reference = "Surah Al-Falaq 113:1-5", repeatCount = 3, isMorning = true, isEvening = true
        ),
        DuaItem(
            id = "pr_4", categoryId = "protection",
            titleEn = "Surah An-Nas",
            titleUr = "سورۃ الناس",
            arabic = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ",
            transliteration = "Qul a'udhu biRabbin-nas. Malikin-nas. Ilahin-nas. Min sharril-waswasil-khannas. Alladhi yuwaswisu fi sudurin-nas. Minal-jinnati wan-nas.",
            english = "Say, 'I seek refuge in the Lord of mankind, the Sovereign of mankind, the God of mankind, from the evil of the retreating whisperer, who whispers into the breasts of mankind, from among the jinn and mankind.'",
            urdu = "کہہ دیجیے میں لوگوں کے رب کی پناہ میں آتا ہوں، لوگوں کے بادشاہ، لوگوں کے معبود کی، پیچھے ہٹ کر وسوسہ ڈالنے والے کے شر سے جو لوگوں کے سینوں میں وسوسے ڈالتا ہے، خواہ وہ جنوں میں سے ہو یا انسانوں میں سے۔",
            reference = "Surah An-Nas 114:1-6", repeatCount = 3, isMorning = true, isEvening = true
        ),

        // Rabbana Qur'anic Duas
        DuaItem(
            id = "rb_1", categoryId = "rabbana",
            titleEn = "Good in This World & Hereafter",
            titleUr = "دنیا و آخرت کی بھلائی کی دعا",
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            transliteration = "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar.",
            english = "Our Lord, give us in this world that which is good and in the Hereafter that which is good, and protect us from the punishment of the Fire.",
            urdu = "اے ہمارے رب! ہمیں دنیا میں بھی بھلائی عطا فرما اور آخرت میں بھی بھلائی، اور ہمیں آگ کے عذاب سے بچا۔",
            reference = "Surah Al-Baqarah 2:201", repeatCount = 1
        ),
        DuaItem(
            id = "rb_2", categoryId = "rabbana",
            titleEn = "Steadfast Hearts",
            titleUr = "دلوں کی ہدایت اور استقامت کی دعا",
            arabic = "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ",
            transliteration = "Rabbana la tuzigh qulubana ba'da idh hadaytana wa hab lana min ladunka rahmah, innaka Antal-Wahhab.",
            english = "Our Lord, let not our hearts deviate after You have guided us and grant us from Yourself mercy. Indeed, You are the Bestower.",
            urdu = "اے ہمارے رب! ہدایت دینے کے بعد ہمارے دلوں کو ٹیڑھا نہ کر، اور ہمیں اپنے پاس سے رحمت عطا فرما، بے شک تو ہی بڑا عطا فرمانے والا ہے۔",
            reference = "Surah Ali 'Imran 3:8", repeatCount = 1
        ),
        DuaItem(
            id = "rb_3", categoryId = "rabbana",
            titleEn = "Parents & Righteous Family",
            titleUr = "والدین اور اہلِ خانہ کے لیے دعا",
            arabic = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            transliteration = "Rabbana hab lana min azwajina wa dhurriyyatina qurrata a'yunin waj'alna lil-muttaqina imama.",
            english = "Our Lord, grant us from among our spouses and offspring comfort to our eyes and make us an example for the righteous.",
            urdu = "اے ہمارے رب! ہمیں ہماری بیویوں اور اولاد کی طرف سے آنکھوں کی ٹھنڈک عطا فرما اور ہمیں پرہیزگاروں کا امام بنا۔",
            reference = "Surah Al-Furqan 25:74", repeatCount = 1
        ),
        DuaItem(
            id = "rb_4", categoryId = "rabbana",
            titleEn = "Forgiveness for Parents",
            titleUr = "والدین کے لیے رحم کی دعا",
            arabic = "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            transliteration = "Rabbir-hamhuma kama rabbayani saghira.",
            english = "My Lord, have mercy upon them (my parents) as they brought me up when I was small.",
            urdu = "اے میرے رب! ان دونوں (والدین) پر رحم فرما جیسا کہ انہوں نے بچپن میں میری پرورش کی۔",
            reference = "Surah Al-Isra 17:24", repeatCount = 1
        ),

        // Salah Duas (Sana, Tashahhud, Durood Ibrahim, Qunoot)
        DuaItem(
            id = "sl_1", categoryId = "salah_duas",
            titleEn = "Sana (Opening Supplication in Salah)",
            titleUr = "ثناء",
            arabic = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، وَتَبَارَكَ اسْمُكَ، وَتَعَالَىٰ جَدُّكَ، وَلَا إِلَٰهَ غَيْرُكَ",
            transliteration = "SubhanakAllahumma wa bihamdika, wa tabarakasmuka, wa ta'ala jadduka, wa la ilaha ghayruk.",
            english = "Glory be to You, O Allah, and praise be to You. Blessed is Your name, exalted is Your majesty, and there is no deity besides You.",
            urdu = "اے اللہ! تو پاک ہے اپنی تعریف کے ساتھ، تیرا نام بابرکت ہے، تیری شان بلند ہے، اور تیرے سوا کوئی معبود نہیں۔",
            reference = "Abu Dawud 776, Tirmidhi 243", repeatCount = 1
        ),
        DuaItem(
            id = "sl_2", categoryId = "salah_duas",
            titleEn = "Tashahhud (At-Tahiyyat)",
            titleUr = "تشہد (التحیات)",
            arabic = "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ، السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ، السَّلَامُ عَلَيْنَا وَعَلَىٰ عِبَادِ اللَّهِ الصَّالِحِينَ، أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
            transliteration = "At-tahiyyatu lillahi was-salawatu wat-tayyibat. As-salamu 'alayka ayyuhan-Nabiyyu wa rahmatullahi wa barakatuh. As-salamu 'alayna wa 'ala 'ibadillahis-salihin. Ash-hadu an la ilaha illAllahu wa ash-hadu anna Muhammadan 'abduhu wa rasuluh.",
            english = "All greetings, prayers, and pure words belong to Allah. Peace be upon you, O Prophet ﷺ, and the mercy of Allah and His blessings. Peace be upon us and upon the righteous servants of Allah. I bear witness that none has the right to be worshiped except Allah, and I bear witness that Muhammad ﷺ is His servant and Messenger.",
            urdu = "تمام قولی، بدنی اور مالی عبادتیں اللہ ہی کے لیے ہیں۔ اے نبی ﷺ! آپ پر سلام ہو اور اللہ کی رحمتیں اور برکتیں ہوں۔ ہم پر اور اللہ کے نیک بندوں پر سلام ہو۔ میں گواہی دیتا ہوں کہ اللہ کے سوا کوئی معبود نہیں اور گواہی دیتا ہوں کہ محمد ﷺ اللہ کے بندے اور رسول ہیں۔",
            reference = "Sahih al-Bukhari 831, Muslim 402", repeatCount = 1
        ),
        DuaItem(
            id = "sl_3", categoryId = "salah_duas",
            titleEn = "Durood Ibrahim",
            titleUr = "درودِ ابراہیمی",
            arabic = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَىٰ إِبْرَاهِيمَ وَعَلَىٰ آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَىٰ إِبْرَاهِيمَ وَعَلَىٰ آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            transliteration = "Allahumma salli 'ala Muhammadin wa 'ala ali Muhammadin kama sallayta 'ala Ibrahima wa 'ala ali Ibrahima innaka Hamidun Majid. Allahumma barik 'ala Muhammadin wa 'ala ali Muhammadin kama barakta 'ala Ibrahima wa 'ala ali Ibrahima innaka Hamidun Majid.",
            english = "O Allah, send prayers upon Muhammad ﷺ and upon the family of Muhammad, as You sent prayers upon Ibrahim and upon the family of Ibrahim; indeed You are Praiseworthy and Glorious. O Allah, bless Muhammad ﷺ and the family of Muhammad, as You blessed Ibrahim and the family of Ibrahim; indeed You are Praiseworthy and Glorious.",
            urdu = "اے اللہ! محمد ﷺ اور آلِ محمد ﷺ پر رحمت نازل فرما جیسا کہ تو نے ابراہیم علیہ السلام اور آلِ ابراہیم پر رحمت نازل فرمائی، بے شک تو تعریف کے لائق اور بزرگی والا ہے۔ اے اللہ! محمد ﷺ اور آلِ محمد ﷺ پر برکت نازل فرما جیسا کہ تو نے ابراہیم علیہ السلام اور آلِ ابراہیم پر برکت نازل فرمائی، بے شک تو تعریف کے لائق اور بزرگی والا ہے۔",
            reference = "Sahih al-Bukhari 3370", repeatCount = 1
        ),
        DuaItem(
            id = "sl_4", categoryId = "salah_duas",
            titleEn = "Dua Qunoot (Witr)",
            titleUr = "دعائے قنوت",
            arabic = "اللَّهُمَّ إِنَّا نَسْتَعِينُكَ وَنَسْتَغْفِرُكَ وَنُؤْمِنُ بِكَ وَنَتَوَكَّلُ عَلَيْكَ وَنُثْنِي عَلَيْكَ الْخَيْرَ، وَنَشْكُرُكَ وَلَا نَكْفُرُكَ وَنَخْلَعُ وَنَتْرُكُ مَنْ يَفْجُرُكَ، اللَّهُمَّ إِيَّاكَ نَعْبُدُ وَلَكَ نُصَلِّي وَنَسْجُدُ وَإِلَيْكَ نَسْعَىٰ وَنَحْفِدُ وَنَرْجُو رَحْمَتَكَ وَنَخْشَىٰ عَذَابَكَ إِنَّ عَذَابَكَ بِالْكُفَّارِ مُلْحِقٌ",
            transliteration = "Allahumma inna nasta'inuka wa nastaghfiruka wa nu'minu bika wa natawakkalu 'alayka wa nuthni 'alaykal-khayr...",
            english = "O Allah, we seek Your help and Your forgiveness, we believe in You and rely upon You, and we praise You with all good. We thank You and are not ungrateful to You... O Allah, You alone we worship, to You we pray and prostrate, toward You we strive and hasten, we hope for Your mercy and fear Your punishment.",
            urdu = "اے اللہ! ہم تجھ سے مدد مانگتے ہیں، تجھ سے بخشش طلب کرتے ہیں، تجھ پر ایمان لاتے ہیں اور تجھ ہی پر بھروسہ کرتے ہیں۔ اے اللہ! ہم تیری ہی عبادت کرتے ہیں، تیرے ہی لیے نماز پڑھتے اور سجدہ کرتے ہیں، تیری رحمت کے امیدوار ہیں اور تیرے عذاب سے ڈرتے ہیں۔",
            reference = "Musannaf Ibn Abi Shaybah / Sunan al-Bayhaqi (Sahih)", repeatCount = 1
        ),

        // Janazah
        DuaItem(
            id = "jn_1", categoryId = "janazah",
            titleEn = "Dua for the Deceased in Janazah Prayer",
            titleUr = "نمازِ جنازہ کی دعا",
            arabic = "اللَّهُمَّ اغْفِرْ لِحَيِّنَا وَمَيِّتِنَا، وَشَاهِدِنَا وَغَائِبِنَا، وَصَغِيرِنَا وَكَبِيرِنَا، وَذَكَرِنَا وَأُنْثَانَا، اللَّهُمَّ مَنْ أَحْيَيْتَهُ مِنَّا فَأَحْيِهِ عَلَى الْإِسْلَامِ، وَمَنْ تَوَفَّيْتَهُ مِنَّا فَتَوَفَّهُ عَلَى الْإِيمَانِ",
            transliteration = "Allahummagh-fir lihayyina wa mayyitina, wa shahidina wa gha'ibina, wa saghirina wa kabirina, wa dhakarina wa unthana. Allahumma man ahyaytahu minna fa'ahyihi 'alal-Islam, wa man tawaffaytahu minna fatawaffahu 'alal-Iman.",
            english = "O Allah, forgive our living and our dead, those present and those absent, our young and our old, our males and our females. O Allah, whomsoever of us You keep alive, keep him alive upon Islam, and whomsoever of us You cause to die, cause him to die upon faith.",
            urdu = "اے اللہ! ہمارے زندہ اور فوت شدگان، حاضر اور غائب، چھوٹے اور بڑے، مرد اور عورت سب کی مغفرت فرما۔ اے اللہ! ہم میں سے جسے تو زندہ رکھے اسے اسلام پر زندہ رکھ اور جسے موت دے اسے ایمان پر موت دے۔",
            reference = "Abu Dawud 3201, Tirmidhi 1024", repeatCount = 1
        ),

        // Ramadan / Iftar / Laylatul Qadr
        DuaItem(
            id = "rm_1", categoryId = "ramadan",
            titleEn = "Dua Upon Breaking the Fast (Iftar)",
            titleUr = "افطار کی دعا",
            arabic = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
            transliteration = "Dhahabaz-zama'u wabtallatil-'uruqu, wa thabatal-ajru in sha'Allah.",
            english = "The thirst is gone, the veins are moistened, and the reward is confirmed, if Allah wills.",
            urdu = "پیاس بجھ گئی، رگیں تر ہو گئیں اور ان شاء اللہ اجر ثابت ہو گیا۔",
            reference = "Abu Dawud 2357 (Hasan)", repeatCount = 1
        ),
        DuaItem(
            id = "rm_2", categoryId = "ramadan",
            titleEn = "Dua for Laylatul Qadr",
            titleUr = "شبِ قدر کی دعا",
            arabic = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            transliteration = "Allahumma innaka 'Afuwwun tuhibbul-'afwa fa'fu 'anni.",
            english = "O Allah, You are Pardoning and love to pardon, so pardon me.",
            urdu = "اے اللہ! تو معاف فرمانے والا ہے اور معافی کو پسند فرماتا ہے، پس مجھے معاف فرما دے۔",
            reference = "Jami` at-Tirmidhi 3513 (Sahih)", repeatCount = 3
        )
    )
}
