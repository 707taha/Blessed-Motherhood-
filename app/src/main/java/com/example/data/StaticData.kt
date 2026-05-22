package com.example.data

data class DuaItem(
    val title: String,
    val arabic: String,
    val translation: String,
    val reference: String,
    val category: String // Healthy Pregnancy, Fast Labor, Protection, Anxiety
)

data class HadithItem(
    val text: String,
    val source: String,
    val context: String
)

data class WeeklyJourney(
    val week: Int,
    val title: String,
    val babySize: String,
    val sizeComparison: String, // e.g. "Size of a sesame seed"
    val babySizeIcon: String, // Icon/Illustration hint
    val babyDevelopment: String,
    val motherChanges: String,
    val nutritionTip: String,
    val sunnahDua: String,
    val emotionalWellness: String
)

data class DietRecommendation(
    val foodName: String,
    val category: String, // Summer, Winter, Pakistani Desi, Sunnah, Avoid, Trimester-Specific
    val benefit: String,
    val description: String
)

object StaticData {
    val duas = listOf(
        DuaItem(
            title = "Dua for a Righteous Child (Prophet Zakariya AS)",
            arabic = "رَبِّ هَبْ لِي مِنْ لَدُنْكَ ذُرِّيَّةً طَيِّبَةً ۖ إِنَّكَ سَمِيعُ الدُّعَاءِ",
            translation = "My Lord, grant me from Yourself a good offspring. Indeed, You are the Hearer of supplication.",
            reference = "Quran 3:38",
            category = "Healthy Pregnancy"
        ),
        DuaItem(
            title = "Dua for Safekeeping & Ease (Prophet Ibrahim AS)",
            arabic = "رَبِّ اجْعَلْ هَذَا الْبَلَدَ آمِنًا وَاجْنُبْنِي وَبَنِيَّ أَنْ نَعْبُدَ الْأَصْنَامَ",
            translation = "My Lord, make this city secure and keep me and my sons away from worshipping idols.",
            reference = "Quran 14:35",
            category = "Healthy Pregnancy"
        ),
        DuaItem(
            title = "Dua for relief from anxiety & pain",
            arabic = "اللَّهُمَّ رَحْمَتَكَ أَرْجُو فَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ وَأَصْلِحْ لِي شَأْنِي كُلَّهُ لَا إِلَهَ إِلَّا أَنْتَ",
            translation = "O Allah, I hope for Your mercy. Do not leave me to myself even for the blink of an eye, and amend all of my affairs. There is no deity worthy of worship except You.",
            reference = "Abu Dawud 4:324",
            category = "Anxiety"
        ),
        DuaItem(
            title = "Dua of Prophet Yunus AS (for stress & safe labor)",
            arabic = "لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            translation = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            reference = "Quran 21:87",
            category = "Fast Labor"
        ),
        DuaItem(
            title = "Dua for Protection of the Child",
            arabic = "أُعِيذُكُمَا بِكَلِمَاتِ اللَّهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ",
            translation = "I seek refuge for you in the perfect words of Allah from every devil and poisonous pest and from every evil, envious eye.",
            reference = "Sahih al-Bukhari 3371",
            category = "Protection"
        )
    )

    val hadiths = listOf(
        HadithItem(
            text = "“The world and all things in it are precious, and the most precious thing in the world is a virtuous woman.”",
            source = "Sahih Muslim 1467",
            context = "Value and respect for motherhood and women in Islam."
        ),
        HadithItem(
            text = "“Paradise lies under the feet of mothers.”",
            source = "Sunan an-Nasa'i 3106 (Graded Hasan)",
            context = "Honoring maternal hardships and care."
        ),
        HadithItem(
            text = "“Whoever has three daughters or sisters... and behaves excellently with them, they shall enter Paradise.”",
            source = "Jami` at-Tirmidhi 1912",
            context = "The immense blessing of nurturing daughters."
        )
    )

    val timeline = listOf(
        WeeklyJourney(
            week = 4,
            title = "The Journey Begins",
            babySize = "Poppy Seed",
            sizeComparison = "Small as a tiny poppy seed (approx 1mm)",
            babySizeIcon = "🍒",
            babyDevelopment = "The blastocyst implants securely in your uterine lining. Cells represent the neural tube forming the brain and spine.",
            motherChanges = "Missed period, mild cramping, or bloating. Hormones like hCG begin surging.",
            nutritionTip = "Ensure you are taking your 400mcg Folic Acid daily for central nervous system protection.",
            sunnahDua = "Recite 'Rabbi hab li min ladunka dhuriyyatan tayyibah' (3:38).",
            emotionalWellness = "Welcome this news with a peaceful heart. Do not worry about future tasks; focus on resting."
        ),
        WeeklyJourney(
            week = 8,
            title = "First Heartbeats",
            babySize = "Raspberry",
            sizeComparison = "Similar to a fresh sweet Raspberry (approx 1.6cm)",
            babySizeIcon = "🍓",
            babyDevelopment = "The tiny heart is beating rapidly, around 150 times per minute! Arm buds, leg buds, and fingers are beginning to sprout.",
            motherChanges = "Nausea, morning sickness, taste changes, and sensitivity to smells. Extreme fatigue.",
            nutritionTip = "Sip ginger water or lemon tea to combat morning sickness. Keep dry crackers by your bedside.",
            sunnahDua = "Acknowledge Allah's beautiful fashioning: 'Ya Khaliq, Ya Baari, Ya Musawwir' (The Creator, Producer, Fashioner).",
            emotionalWellness = "Mood swings are completely natural. Offer sitting prayers if standing causes severe nausea."
        ),
        WeeklyJourney(
            week = 12,
            title = "First Scan Milestone",
            babySize = "Lime",
            sizeComparison = "Size of a bright Lime (approx 5.4cm)",
            babySizeIcon = "🍋",
            babyDevelopment = "Your baby's reflexes are developing. The vocal cords, fingernails, and kidney functions are starting to work.",
            motherChanges = "First trimester is ending. Nausea may begin to subside, and energy might start building back up.",
            nutritionTip = "Incorporate rich proteins and milk. Restock your iron and vitamin supplies.",
            sunnahDua = "Shukur Al-Hamdulillah! Pray for protective ease: 'Allahumma 'afini fi badani' (O Allah, grant ease in my body).",
            emotionalWellness = "Book your official dating scan. Bring your husband to bond and listen to the sweet rapid heartbeat."
        ),
        WeeklyJourney(
            week = 20,
            title = "Anatomy Scan & Halfway",
            babySize = "Banana",
            sizeComparison = "Size of a Pakistani Cavendish Banana (approx 25cm)",
            babySizeIcon = "🍌",
            babyDevelopment = "Baby can hear! They can hear your voice, heartbeat, and local recitations of the Holy Quran.",
            motherChanges = "Your baby bump is clearly visible. You might feel soft 'flutterings' (quickening) for the first time.",
            nutritionTip = "Calcium and vitamin D are vital now as baby's bones are hardening. Eat yogurt and spinach.",
            sunnahDua = "Play peaceful Qur'an audios of Surah Luqman and Surah Maryam for your baby to listen.",
            emotionalWellness = "Cherish these little flutters. They are lovely signs of connection between mother and child."
        ),
        WeeklyJourney(
            week = 28,
            title = "Welcome Trimester 3",
            babySize = "Eggplant",
            sizeComparison = "Matching a solid Eggplant (approx 38cm)",
            babySizeIcon = "🍆",
            babyDevelopment = "Your baby's eyes can open and close, and they can see light from outside. Sleep and wake patterns are forming.",
            motherChanges = "Shortness of breath, backaches, and restless sleep as baby pushes up against your rib cage.",
            nutritionTip = "Eat several small high-fiber meals to avoid severe heartburn. Dates are excellent for cellular strength.",
            sunnahDua = "Pray for easy transit and pain relief. Seek refuge in Allah to protect your baby and yourself.",
            emotionalWellness = "Start kick counting! Make sure you feel 10 kicks in a peaceful 2-hour rest once a day."
        ),
        WeeklyJourney(
            week = 36,
            title = "Hospital Bag Prep",
            babySize = "Watermelon",
            sizeComparison = "Size of a sweet local Watermelon (approx 47cm)",
            babySizeIcon = "🍉",
            babyDevelopment = "Baby's lungs are nearly mature, and they are gaining fat rapidly, getting nice and chubby.",
            motherChanges = "Frequent urination as baby drops lower into the pelvis. Braxton Hicks contractions may start.",
            nutritionTip = "Dates help prepare the cervix for healthy labor. Stay fully hydrated with coconut water.",
            sunnahDua = "Recite Surah Al-Inshiqaq for easy delivery and ease. Keep your tongue wet with Dhikr of Allah.",
            emotionalWellness = "Pack your hospital bag! Include prayer clothes, a clean dates box, Zamzam water, and baby blankets."
        )
    )

    val dietPlans = listOf(
        DietRecommendation("Lemon Water", "Summer", "Prevents dehydration and nausea", "A glass of cool lemon water with black salt prevents maternal fatigue and balances body heat in hot summer days."),
        DietRecommendation("Yogurt Lassi", "Summer", "Probiotic ease and high calcium", "Cool Pakistani yogurt sweet/salted lassi cools the digestive tract and provides crucial density nutrients."),
        DietRecommendation("Watermelon", "Summer", "Pure hydration and sweet energy", "Almost 92% water; helps relieve swelling (oedema) and morning sickness during hot trimesters."),
        DietRecommendation("Dates with Milk", "Winter", "Cervical elasticity & strong blood", "Dates are a Sunnah food. Soaking dates in warm milk overnight provides great sweet energy and builds rich red cells."),
        DietRecommendation("Pakistani Mutton Soup (Yakhni)", "Winter", "Deep tissue warming & rich protein", "Warm homemade lamb broth spiced with black pepper speeds joint health and wards off seasonal colds."),
        DietRecommendation("Desi Ghee Panjeeri", "Winter", "Postpartum & late pregnancy strength", "Traditional mixture of roasted semolina, dry fruits, and nuts in pure Desi Ghee. Boosts maternal calorie reserves gently."),
        DietRecommendation("Ajwa Dates", "Sunnah", "Ultimate safety & cellular defense", "Seven Ajwa dates daily are historically recommended for protection. Extremely rich in calcium, phosphorus, and fibers."),
        DietRecommendation("Honey & Warm Water", "Sunnah", "Excellent detox & stomach comfort", "A teaspoon of organic honey dissolved in warm water heals flatulence and provides natural energy bursts."),
        DietRecommendation("Fennel Seeds (Saunf)", "Pakistani Desi", "Digestive relief from bloating", "Chewing a pinch of saunf after spicy Pakistani food reduces severe acidity and flatulence safely."),
        DietRecommendation("Kheer / Rice Pudding", "Pakistani Desi", "Weight support & soothing sweet", "Traditional milk pudding sweetened with brown sugar contains robust carbohydrates for growing moms."),
        DietRecommendation("Papaya (Green)", "Avoid", "Risk of early uterine contractions", "Green papaya contains high latex concentrations that stimulate dangerous contraction hormones. Avoid during pregnancy."),
        DietRecommendation("Unpasteurized Cheese", "Avoid", "Risk of Listeria bacteria infection", "Soft cheeses like blue cheese or feta made from raw milk may carry Listeria, harming fetal cells."),
        DietRecommendation("High Mercury Fish", "Avoid", "Risk of fetal nervous system damage", "Avoid king mackerel, swordfish, and canned tuna in excess. Opt for safe local cod or salmon instead.")
    )

    val prayerRulings = listOf(
        "Sitting Prayer Instruction: If standing causes you dizziness, backaches, or high blood pressure, you can pray sitting down on a chair or on the floor. Tilt your upper body slightly forward for Ruku, and more forward for Sujud.",
        "Fatigue Dispensation: If you are extremely exhausted, you are allowed to shorten optional prayers (Nawafil) and focus purely on completed Fard (obligatory) core prayers.",
        "Namas and Purification: If vaginal bleeding/spotting occurs before labor, it is considered Istihadah (irregular/chronic bleeding) rather than Nifas, so Namaz remains obligatory. Clean yourself, apply a pad, perform Wudu for each prayer time, and pray."
    )
}
