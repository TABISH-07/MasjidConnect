package com.example.data.local

object SeedDuas {
    val allDuas: List<DuaEntity> = listOf(
        DuaEntity(
            id = "dua_masjid_entry",
            category = "Masjid Entry Dua",
            titleEn = "Entering the Masjid",
            titleUr = "مسجد میں داخل ہونے کی دعا",
            arabicText = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            transliteration = "Allahummaftah li abwaba rahmatik",
            translationEn = "O Allah, open the doors of Your mercy for me.",
            translationUr = "اے اللہ! میرے لیے اپنی رحمت کے دروازے کھول دے۔",
            reference = "Sahih Muslim 713"
        ),
        DuaEntity(
            id = "dua_masjid_exit",
            category = "Masjid Exit Dua",
            titleEn = "Leaving the Masjid",
            titleUr = "مسجد سے نکلنے کی دعا",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            transliteration = "Allahumma inni as'aluka min fadlik",
            translationEn = "O Allah, indeed I ask You of Your bounty.",
            translationUr = "اے اللہ! بے شک میں تجھ سے تیرا فضل مانگتا ہوں۔",
            reference = "Sahih Muslim 713"
        ),
        DuaEntity(
            id = "dua_wudu_start",
            category = "Wudu Dua",
            titleEn = "Before Starting Wudu",
            titleUr = "وضو شروع کرنے کی دعا",
            arabicText = "بِسْمِ اللَّهِ",
            transliteration = "Bismillah",
            translationEn = "In the name of Allah.",
            translationUr = "اللہ کے نام سے شروع کرتا ہوں۔",
            reference = "Sunan Abi Dawud 101, Jami' at-Tirmidhi 25"
        ),
        DuaEntity(
            id = "dua_wudu_after",
            category = "Wudu Dua",
            titleEn = "After Completing Wudu",
            titleUr = "وضو کے بعد کی دعا",
            arabicText = "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
            transliteration = "Ashhadu an la ilaha illallahu wahdahu la sharika lahu wa ashhadu anna Muhammadan 'abduhu wa rasuluh",
            translationEn = "I bear witness that none has the right to be worshipped except Allah alone, without partner, and I bear witness that Muhammad is His servant and Messenger.",
            translationUr = "میں گواہی دیتا ہوں کہ اللہ کے سوا کوئی معبود نہیں، وہ اکیلا ہے، اس کا کوئی شریک نہیں، اور میں گواہی دیتا ہوں کہ محمد ﷺ اس کے بندے اور رسول ہیں۔",
            reference = "Sahih Muslim 234 (with addition in Tirmidhi 55: Allahummaj'alni minat-tawwabina waj'alni minal-mutatahhirin)"
        ),
        DuaEntity(
            id = "dua_eating_before",
            category = "Eating and Drinking Duas",
            titleEn = "Before Eating or Drinking",
            titleUr = "کھانے پینے سے پہلے کی دعا",
            arabicText = "بِسْمِ اللَّهِ",
            transliteration = "Bismillah (If forgotten at start: Bismillahi awwalahu wa akhirahu)",
            translationEn = "In the name of Allah. (If forgotten at the beginning: In the name of Allah at its beginning and its end.)",
            translationUr = "اللہ کے نام سے (اگر شروع میں بھول جائیں تو پڑھیں: بسم اللہ اولہ و آخرہ)۔",
            reference = "Sahih al-Bukhari 5376, Sunan Abi Dawud 3767"
        ),
        DuaEntity(
            id = "dua_eating_after",
            category = "Eating and Drinking Duas",
            titleEn = "After Eating",
            titleUr = "کھانے کے بعد کی دعا",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَٰذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            transliteration = "Alhamdulillahilladhi at'amani hadha wa razaqanihi min ghayri hawlin minni wa la quwwah",
            translationEn = "All praise is due to Allah who has fed me this and provided it for me without any might or power from myself.",
            translationUr = "تمام تعریفیں اللہ کے لیے ہیں جس نے مجھے یہ کھانا کھلایا اور میری کسی طاقت و قوت کے بغیر مجھے یہ رزق عطا فرمایا۔",
            reference = "Sunan Abi Dawud 4023, Jami' at-Tirmidhi 3458"
        ),
        DuaEntity(
            id = "dua_sleeping",
            category = "Sleeping Dua",
            titleEn = "Before Sleeping",
            titleUr = "سونے سے پہلے کی دعا",
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            transliteration = "Bismika Allahumma amutu wa ahya",
            translationEn = "In Your name, O Allah, I die and I live.",
            translationUr = "اے اللہ! تیرے ہی نام کے ساتھ میں مرتا ہوں (سوتا ہوں) اور جیتا ہوں (جاگتا ہوں)۔",
            reference = "Sahih al-Bukhari 6324"
        ),
        DuaEntity(
            id = "dua_waking_up",
            category = "Waking Up Dua",
            titleEn = "Upon Waking Up",
            titleUr = "نیند سے بیدار ہونے کی دعا",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            transliteration = "Alhamdulillahilladhi ahyana ba'da ma amatana wa ilayhin-nushur",
            translationEn = "All praise is due to Allah who gave us life after causing us to die, and unto Him is the resurrection.",
            translationUr = "تمام تعریفیں اللہ کے لیے ہیں جس نے ہمیں موت (نیند) کے بعد زندہ کیا اور اسی کی طرف لوٹ کر جانا ہے۔",
            reference = "Sahih al-Bukhari 6312"
        ),
        DuaEntity(
            id = "dua_washroom_entry",
            category = "Washroom Entry and Exit Duas",
            titleEn = "Entering the Washroom",
            titleUr = "بیت الخلا میں داخل ہونے کی دعا",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ",
            transliteration = "Allahumma inni a'udhu bika minal-khubuthi wal-khaba'ith",
            translationEn = "O Allah, I seek refuge in You from male and female impure spirits.",
            translationUr = "اے اللہ! میں ناپاک جنوں اور جنیوں (ہر قسم کی خباثت) سے تیری پناہ مانگتا ہوں۔",
            reference = "Sahih al-Bukhari 142, Sahih Muslim 375"
        ),
        DuaEntity(
            id = "dua_washroom_exit",
            category = "Washroom Entry and Exit Duas",
            titleEn = "Leaving the Washroom",
            titleUr = "بیت الخلا سے نکلنے کی دعا",
            arabicText = "غُفْرَانَكَ",
            transliteration = "Ghufranak",
            translationEn = "I seek Your forgiveness.",
            translationUr = "اے اللہ! میں تیری بخشش چاہتا ہوں۔",
            reference = "Sunan Abi Dawud 30, Jami' at-Tirmidhi 7"
        ),
        DuaEntity(
            id = "dua_travelling",
            category = "Travelling Dua",
            titleEn = "Mounting a Vehicle / Beginning Travel",
            titleUr = "سفر شروع کرنے اور سواری پر بیٹھنے کی دعا",
            arabicText = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنْقَلِبُونَ",
            transliteration = "Subhanalladhi sakhkhara lana hadha wa ma kunna lahu muqrinin, wa inna ila rabbina lamunqalibun",
            translationEn = "Glory be to Him who has subjected this to us, and we could never have done it by ourselves, and surely to our Lord we shall return.",
            translationUr = "پاک ہے وہ ذات جس نے اس سواری کو ہمارے تابع کر دیا حالانکہ ہم اسے قابو میں لانے والے نہ تھے، اور بے شک ہم اپنے رب ہی کی طرف لوٹنے والے ہیں۔",
            reference = "Surah Az-Zukhruf 43:13-14; Sahih Muslim 1342"
        ),
        DuaEntity(
            id = "dua_morning_adhkar",
            category = "Morning Adhkar",
            titleEn = "Morning Remembrance",
            titleUr = "صبح کے اذکار",
            arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            transliteration = "Asbahna wa asbahal-mulku lillahi wal-hamdu lillahi la ilaha illallahu wahdahu la sharika lah",
            translationEn = "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone, without partner.",
            translationUr = "ہم نے صبح کی اور اللہ کی بادشاہی نے بھی صبح کی، تمام تعریفیں اللہ کے لیے ہیں، اللہ کے سوا کوئی معبود نہیں وہ اکیلا ہے اس کا کوئی شریک نہیں۔",
            reference = "Sahih Muslim 2723"
        ),
        DuaEntity(
            id = "dua_evening_adhkar",
            category = "Evening Adhkar",
            titleEn = "Evening Remembrance",
            titleUr = "شام کے اذکار",
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            transliteration = "Amsayna wa amsal-mulku lillahi wal-hamdu lillahi la ilaha illallahu wahdahu la sharika lah",
            translationEn = "We have reached the evening and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone, without partner.",
            translationUr = "ہم نے شام کی اور اللہ کی بادشاہی نے بھی شام کی، تمام تعریفیں اللہ کے لیے ہیں، اللہ کے سوا کوئی معبود نہیں وہ اکیلا ہے اس کا کوئی شریک نہیں۔",
            reference = "Sahih Muslim 2723"
        ),
        DuaEntity(
            id = "dua_protection",
            category = "Daily Protection Duas",
            titleEn = "Protection from Harm (Morning & Evening 3x)",
            titleUr = "ہر نقصان سے حفاظت کی دعا (صبح و شام 3 مرتبہ)",
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillahilladhi la yadurru ma'asmihi shay'un fil-ardi wa la fis-sama'i wa huwas-Sami'ul-'Alim",
            translationEn = "In the name of Allah, with whose name nothing on earth or in the heaven can cause harm, and He is the All-Hearing, the All-Knowing.",
            translationUr = "اس اللہ کے نام کے ساتھ جس کے نام کی برکت سے زمین و آسمان کی کوئی چیز نقصان نہیں پہنچا سکتی، اور وہ خوب سننے والا، سب کچھ جاننے والا ہے۔",
            reference = "Sunan Abi Dawud 5088, Jami' at-Tirmidhi 3388"
        ),
        DuaEntity(
            id = "dua_other_leaving_home",
            category = "Other commonly used daily Duas",
            titleEn = "Leaving Home",
            titleUr = "گھر سے نکلنے کی دعا",
            arabicText = "بِسْمِ اللَّهِ تَوَكَّلْتُ عَلَى اللَّهِ لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "Bismillahi tawakkaltu 'alallahi la hawla wa la quwwata illa billah",
            translationEn = "In the name of Allah, I place my trust in Allah; there is no might nor power except through Allah.",
            translationUr = "اللہ کے نام سے، میں نے اللہ پر بھروسہ کیا، نیکی کرنے کی طاقت اور برائی سے بچنے کی قوت صرف اللہ کی توفیق سے ہے۔",
            reference = "Sunan Abi Dawud 5095, Jami' at-Tirmidhi 3426"
        ),
        DuaEntity(
            id = "dua_other_knowledge",
            category = "Other commonly used daily Duas",
            titleEn = "Seeking Beneficial Knowledge",
            titleUr = "علم میں اضافے کی دعا",
            arabicText = "رَبِّ زِدْنِي عِلْمًا",
            transliteration = "Rabbi zidni 'ilma",
            translationEn = "My Lord, increase me in knowledge.",
            translationUr = "اے میرے رب! میرے علم میں اضافہ فرما۔",
            reference = "Surah Ta-Ha 20:114"
        )
    )
}
