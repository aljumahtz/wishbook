package com.example.data

/**
 * Seeds Chapter 1 (Welcome), Chapter 2 (30 Masomo Mema), and Chapter 3 (30 Romantic Messages).
 */
object SeedContent {

    fun welcomePage(chapterId: Long) = listOf(
        MessageEntity(
            chapterId = chapterId,
            title = "Welcome to Your Special Book",
            body = "Dear Neema, this little book carries beautiful words, heartfelt wishes and special feelings created just for you. Every page has something special to tell you.",
            category = "Emotional",
            language = "English",
            signature = DEFAULT_SIGNATURE,
            fontStyle = "HANDWRITTEN",
            bgTheme = "BLUSH",
            photoPath = "drawable:img_neema_portrait",
            photoFrame = "GOLD_OVAL",
            sticker = "rose",
            orderIndex = 0,
            isFavorite = true
        )
    )

    fun masomoMemaMessages(chapterId: Long): List<MessageEntity> {
        val pairs = listOf(
            "Masomo Mema, Neema" to ("Neema, nakutakia masomo mema sana. Kila siku iwe nafasi mpya ya kujifunza, kukua na kusogea karibu na ndoto zako. Usiogope changamoto, kwa sababu kila changamoto ni nafasi ya kujifunza. Ninaamini katika uwezo wako." to "Kiswahili"),
            "A Bright New Chapter" to ("May every morning of school bring fresh curiosity, bright smiles, and gentle confidence in all that you can achieve." to "English"),
            "Hekima na Ufahamu" to ("Nakutakia hekima, ufahamu wa haraka na moyo mtulivu katika kila somo utakalojifunza. Elimu yako iwe mwanga wa maisha yako." to "Kiswahili"),
            "Wisdom in Every Lesson" to ("May difficult topics turn into exciting discoveries, and may your mind absorb wisdom with grace and clarity." to "English"),
            "Ujasiri na Bidii" to ("Simama kwa ujasiri mbele ya kila mtihani. Bidii yako ya leo inajenga kesho yenye heshima na furaha." to "Kiswahili"),
            "Excellence Suits You" to ("You have the heart, the mind, and the discipline to achieve academic excellence. Believe in how capable you truly are." to "English"),
            "Marafiki Wema" to ("Nakuombea upate marafiki wema wanaokutia moyo, wanaokuheshimu, na wanaoshirikiana nawe katika mambo yenye manufaa." to "Kiswahili"),
            "Positive Surroundings" to ("May your school days be surrounded by kind classmates, inspiring teachers, and memories that make you smile for years." to "English"),
            "Nguvu Wakati Mgumu" to ("Kuna siku masomo yatakuwa mazito, lakini kumbuka kuwa wewe ni imara zaidi ya changamoto yoyote. Pumua kwa utulivu, endelea mbele." to "Kiswahili"),
            "Shine in Every Exam" to ("When exam season arrives, walk in calmly knowing you prepared faithfully. Every effort you put in will blossom beautifully." to "English"),
            "Ndoto Zako ni Halali" to ("Ndoto zako kubwa zina thamani sana. Usikubali mtu yeyote akupunguzie mwanga wako au akufanye ujishuku." to "Kiswahili"),
            "Step by Step to Greatness" to ("Great futures are built one quiet page, one assignment, and one brave step at a time. I am cheering for every single step." to "English"),
            "Nidhamu ya Mafanikio" to ("Kila saa unayoiwekeza kwenye vitabu vyako ni zawadi unayojipa mwenyewe na maisha yako ya baadaye." to "Kiswahili"),
            "Curiosity Is Your Gift" to ("Never stop asking thoughtful questions. Your curiosity is one of the brightest sparks that will carry you far." to "English"),
            "Baraka Katika Elimu" to ("Mungu akubariki uwe na afya njema, akili nyepesi na kumbukumbu imara kipindi chote cha masomo yako." to "Kiswahili"),
            "Proud Before You Begin" to ("I am already proud of the woman you are becoming and the courage you show by pursuing your education wholeheartedly." to "English"),
            "Kila Siku ni Mwanzo Mpya" to ("Hata kama jana haikwenda kama ulivyopanga, leo ni ukurasa mpya kabisa wa kuandika mafanikio yako." to "Kiswahili"),
            "Calm Mind, Bright Results" to ("Trust the work you put in. A calm heart thinks clearly, remembers easily, and conquers every test with grace." to "English"),
            "Sauti ya Matumaini" to ("Kila unapohisi kuchoka, soma ukurasa huu na ukumbuke kuwa kuna mtu anayekuamini bila masharti." to "Kiswahili"),
            "Grow Without Limits" to ("May this school journey expand your vision, strengthen your voice, and show you just how limitless your potential is." to "English"),
            "Mafanikio ya Kweli" to ("Mafanikio si alama pekee; ni pia tabia njema, moyo wa huruma na ujasiri unaokua ndani yako kila siku." to "Kiswahili"),
            "Grace Under Pressure" to ("Deadlines and hard subjects will come, yet your calm determination will always rise above the pressure." to "English"),
            "Mwanga wa Familia" to ("Elimu yako ni taji zuri linalong'aa kwako na kwa wote wanaokupenda. Endelea kujitahidi kwa furaha." to "Kiswahili"),
            "Keep Your Notes Neat & Heart Light" to ("Work earnestly during study hours, rest kindly when you are tired, and celebrate every small victory along the way." to "English"),
            "Ushindi Unakusubiri" to ("Endelea kupanda mbegu za bidii bila kuchoka; wakati wa mavuno mazuri utafika kwa wakati sahihi." to "Kiswahili"),
            "Kindness & Brilliance" to ("Intelligence is wonderful, and pairing it with your warm heart makes you truly unforgettable wherever you go." to "English"),
            "Usisahau Kupumzika" to ("Kujali afya yako ya mwili na akili ni sehemu muhimu ya kufaulu. Pata usingizi mzuri na kula vizuri." to "Kiswahili"),
            "Your Future Glows" to ("I picture you standing proud on graduation day, smiling with joy because every dream you worked for came true." to "English"),
            "Hatua kwa Hatua" to ("Hakuna haraka ya kushindana na wengine; mwendo wako mwenyewe wa uhakika utakufikisha kileleni." to "Kiswahili"),
            "Always Rooting for You" to ("Wishing you brilliant teachers, fruitful study nights, joyful friendships, and a truly unforgettable academic year, Neema." to "English")
        )
        return pairs.mapIndexed { idx, (title, contentLang) ->
            MessageEntity(
                chapterId = chapterId,
                title = title,
                body = contentLang.first,
                category = "Educational",
                language = contentLang.second,
                signature = DEFAULT_SIGNATURE,
                fontStyle = if (idx == 0) "HANDWRITTEN" else "BODY",
                bgTheme = if (idx % 3 == 0) "GOLD_MIST" else "IVORY",
                sticker = if (idx % 2 == 0) "graduation" else "star",
                orderIndex = idx,
                isFavorite = idx == 0
            )
        }
    }

    fun loveMessages(chapterId: Long): List<MessageEntity> {
        val pairs = listOf(
            "My Dearest Neema" to (
                "My dearest Neema,\n\nSometimes words cannot fully explain what my heart feels for you. I want you to know that you are incredibly special to me.\n\nI love you, and I want to see you happy, successful and fulfilled. Your dreams matter to me, your happiness matters to me, and your future matters to me.\n\nAs you begin this new chapter of your educational journey, always remember that someone believes in you, cares about you and wishes you nothing but the best.\n\nKeep shining, my beautiful Neema. ❤️" to "English"
            ),
            "Nakupenda Sana" to ("Neema, wewe ni wa thamani sana moyoni mwangu. Uwepo wako unaleta amani, tabasamu na mwanga katika maisha yangu." to "Kiswahili"),
            "Your Happiness Matters" to ("Seeing you genuinely happy is one of my sweetest wishes. I hope every day gives you a reason to smile brightly." to "English"),
            "Distance Cannot Fade Care" to ("Even when miles sit between us, distance can never soften how deeply I care for you or how warmly I hold you in my thoughts." to "English"),
            "Ninajivunia Sana" to ("Ninajivunia sana ujasiri wako, moyo wako mzuri na juhudi zako za kufikia ndoto zako. Endelea kung'aa mpenzi wangu." to "Kiswahili"),
            "You Are Irreplaceable" to ("In a world full of passing moments, your kindness, grace, and laughter feel rare and irreplaceable." to "English"),
            "Mpenzi wa Thamani" to ("Kila ninapokuombea, natanguliza amani yako, furaha yako na baraka zako. Wewe ni baraka kubwa maishani mwangu." to "Kiswahili"),
            "My Favorite Thought" to ("Somehow, even on my busiest days, thinking of you brings instant warmth and calm to my heart." to "English"),
            "Your Dreams Matter to Me" to ("Your ambitions are never small to me. I cherish your hopes and want to watch every single dream of yours take wing." to "English"),
            "Tabasamu Lako" to ("Tabasamu lako lina uzuri wa kipekee; natamani maisha yakulinde ili usiwe na sababu ya kulipoteza." to "Kiswahili"),
            "Softness & Strength" to ("I admire the way you carry both gentle sweetness and quiet inner strength in everything you do." to "English"),
            "Hata Tukiwa Mbali" to ("Umbali hauwezi kufuta upendo wala heshima yangu kwako. Moyo wangu unakutakia mema kila saa." to "Kiswahili"),
            "Proud of Your Heart" to ("Long before achievements and trophies, I love you for the sincere, caring soul you are every single day." to "English"),
            "Keep Shining, My Star" to ("When you walk into a room, you bring warmth without even trying. Never dim that lovely light, Neema." to "English"),
            "Kipenzi Changu" to ("Ukiwa na siku nzuri, nashangilia nawe; ukiwa na siku ngumu, nakuombea nguvu na faraja ya kweli." to "Kiswahili"),
            "Forever in My Prayers" to ("My affection for you is written not just in sweet words, but in quiet, sincere prayers for your wellbeing." to "English"),
            "You Deserve the Best" to ("I wish you gentle mornings, loyal friends, peaceful sleep, and love that always makes you feel safe and treasured." to "English"),
            "Wewe ni Wa Kipekee" to ("Hakuna mwingine kama wewe. Moyo wako, sauti yako na ndoto zako vinakufanya uwe wa kipekee kabisa." to "Kiswahili"),
            "A Quiet Promise" to ("Wherever life takes your studies and career, know that my respect, care, and belief in you remain steady." to "English"),
            "Love That Encourages" to ("True love wants to see you soar higher — so go conquer the world, Neema, and keep your heart bright." to "English"),
            "Amani ya Moyo Wangu" to ("Kukufahamu kumekuwa moja ya zawadi nzuri sana. Asante kwa kuwa sehemu nzuri ya maisha yangu." to "Kiswahili"),
            "Every Page Whispers Your Name" to ("If I wrote a thousand pages, I would still find new reasons to appreciate the beauty of who you are." to "English"),
            "My Sweet Encouragement" to ("Remember on quiet evenings that you are deeply loved, wholeheartedly valued, and warmly remembered." to "English"),
            "Upendo wa Dhati" to ("Upendo wangu kwako haupimwi kwa maneno machache tu, bali kwa nia safi ya kukuona unafanikiwa na kuwa na furaha." to "Kiswahili"),
            "You Brighten My World" to ("Like rose gold sunlight on a calm morning, you make everything around you feel softer and lovelier." to "English"),
            "Cherished Always" to ("Hold this book whenever you want a reminder of how much your presence means in my life." to "English"),
            "Furaha Yako ni Yangu" to ("Ninaposikia umefanikiwa au umefurahi, moyo wangu hujawa na shukrani isiyoelezeka." to "Kiswahili"),
            "Beautiful Inside and Out" to ("Your outer grace catches the eye, and your compassionate heart captures lasting admiration." to "English"),
            "Always With You in Spirit" to ("Across every season and every mile, a part of my heart is always smiling and praying for you." to "English"),
            "I Love You, Neema" to ("Simple, sincere, and deep from the heart: I love you, Neema, and I always wish you a lifetime of light and love. ❤️" to "English")
        )
        return pairs.mapIndexed { idx, (title, contentLang) ->
            MessageEntity(
                chapterId = chapterId,
                title = title,
                body = contentLang.first,
                category = "Romantic",
                language = contentLang.second,
                signature = DEFAULT_SIGNATURE,
                fontStyle = if (idx == 0 || idx == 29) "HANDWRITTEN" else "HANDWRITTEN",
                bgTheme = if (idx % 2 == 0) "BLUSH" else "ROSE_VELLUM",
                photoPath = if (idx == 0) "drawable:img_neema_portrait" else "",
                photoFrame = "ROSE_ARCH",
                sticker = if (idx % 2 == 0) "heart" else "rose",
                orderIndex = idx,
                isFavorite = idx == 0 || idx == 29
            )
        }
    }
}
