package com.example.data

/**
 * Seeds Chapter 5 (20 Motivational), Chapter 6 (20 Emotional & Appreciation),
 * Chapter 7 (20 Safe Journey), and Final Chapter (With Love).
 */
object SeedContentMore {

    fun motivationalMessages(chapterId: Long): List<MessageEntity> {
        val items = listOf(
            "Never Give Up" to ("Strong storms never last forever. Keep walking with patience, Neema — your breakthrough may be just one step ahead." to "English"),
            "Usikate Tamaa" to ("Kila mlima mkubwa hupandwa kwa hatua ndogo. Usiangalie urefu wa safari kwa hofu; angalia hatua ya leo." to "Kiswahili"),
            "Patience Builds Empires" to ("Flowers do not bloom the moment seeds are planted. Trust the quiet seasons where your growth is happening underground." to "English"),
            "Subira Yavuta Heri" to ("Subira si kusubiri tu; ni kuendelea kutenda mema kwa utulivu huku ukiamini kuwa wakati wako unakuja." to "Kiswahili"),
            "Fall Seven, Rise Eight" to ("Mistakes are not proof that you failed — they are proof that you were brave enough to try and learn." to "English"),
            "Jiamini Mwenyewe" to ("Sauti ya kwanza inayopaswa kukutia moyo ni yako mwenyewe. Jitambue thamani yako kila asubuhi." to "Kiswahili"),
            "Discipline Beats Mood" to ("Motivation sparks the flame, and gentle daily discipline keeps it burning brightly long after the excitement fades." to "English"),
            "Nguvu ya Uvumilivu" to ("Hata siku yenye changamoto kubwa itapita, na utajikuta una nguvu zaidi kuliko ulivyodhani." to "Kiswahili"),
            "Small Progress Still Counts" to ("Even reading two focused pages on a tired evening moves you closer to your dream than giving up altogether." to "English"),
            "Ndoto Kubwa Zinahitaji Moyo Imara" to ("Endelea kuota kwa ujasiri na kufanya kazi kwa busara. Kila unachokitafuta kwa uhalali kinawezekana." to "Kiswahili"),
            "Protect Your Peace" to ("Not every distraction deserves your energy. Guard your focus for the dreams that truly illuminate your life." to "English"),
            "Kaa Imara" to ("Usipoteze mwelekeo kwa sababu ya maneno ya wengine. Elekeza macho yako kwenye malengo yako mema." to "Kiswahili"),
            "You Have Overcome Before" to ("Look back at hurdles that once frightened you — you walked right through them. You can do it again." to "English"),
            "Courage Is Quiet" to ("Sometimes courage is not a loud speech; it is simply wiping your eyes, picking up your book, and trying once more." to "English"),
            "Heri ya Juhudi" to ("Hakuna jasho la halali linalopotea bure. Kila juhudi yako imeandikwa na itakuletea matunda." to "Kiswahili"),
            "Bloom Where You Are" to ("Even in unfamiliar places, choose to grow with kindness, excellence, and quiet confidence." to "English"),
            "Dream, Plan, Act" to ("Write your goals down, pray over them, and take one steady action each day until they become your story." to "English"),
            "Usijilinganishe na Wengine" to ("Ua la waridi halishindani na alizeti — kila ua huchanua kwa uzuri wake na wakati wake." to "Kiswahili"),
            "Grace in Every Setback" to ("When a plan bends, stay gentle with yourself. Redirection often protects you and guides you to something even better." to "English"),
            "Built for Brighter Days" to ("Keep your chin up, your prayers sincere, and your heart hopeful. Your brightest days are still ahead, Neema." to "English")
        )
        return items.mapIndexed { idx, (title, pair) ->
            MessageEntity(
                chapterId = chapterId,
                title = title,
                body = pair.first,
                category = "Motivational",
                language = pair.second,
                signature = DEFAULT_SIGNATURE,
                fontStyle = "BODY",
                bgTheme = if (idx % 2 == 0) "GOLD_MIST" else "IVORY",
                sticker = if (idx % 2 == 0) "spark" else "butterfly",
                orderIndex = idx
            )
        }
    }

    fun appreciationMessages(chapterId: Long): List<MessageEntity> {
        val items = listOf(
            "Thank You for Being You" to ("Thank you for your genuine heart, your gentle kindness, and the quiet joy you bring simply by being yourself." to "English"),
            "Asante Sana, Neema" to ("Asante kwa kuwa mtu mwenye upendo, heshima na moyo mwema. Dunia inapendeza zaidi unapokuwepo." to "Kiswahili"),
            "A Memory Worth Keeping" to ("Every kind conversation and shared laugh becomes a treasure tucked safely inside the pages of memory." to "English"),
            "Your Warmth Stays" to ("Long after a conversation ends, the warmth and gentleness of your words linger happily in the heart." to "English"),
            "Moyo Wako wa Dhahabu" to ("Watu wengi hawajui jinsi ulivyo na moyo safi wa kusaidia na kuheshimu wengine. Usibadilike." to "Kiswahili"),
            "Grateful for Your Smile" to ("May life always repay the kindness you give so freely with peace, sweet surprises, and lasting joy." to "English"),
            "Kumbukumbu Nzuri" to ("Kila wakati mzuri tuliowahi kushiriki una nafasi ya heshima kwenye kitabu hiki cha kumbukumbu." to "Kiswahili"),
            "Graceful Presence" to ("You carry yourself with elegance, humility, and dignity — qualities that shine far brighter than anything temporary." to "English"),
            "Unastahili Furaha" to ("Unastahili kusikilizwa, kuheshimiwa, kuthaminiwa na kupendwa kwa namna ya kweli na yenye amani." to "Kiswahili"),
            "Treasured Moments" to ("May this chapter hold all your favorite photos, little notes, proud milestones, and happy days yet to come." to "English"),
            "Sweet Soul" to ("In a hurried world, your calm and thoughtful spirit is a breath of soft morning air." to "English"),
            "Shukrani za Dhati" to ("Asante kwa uvumilivu wako, tabasamu lako na ukarimu wako ambao mara nyingi haupati sifa za kutosha." to "Kiswahili"),
            "Always Worth Celebrating" to ("You do not need a birthday or graduation to be celebrated — your very life is a gift worth honoring." to "English"),
            "Gentle Reminder" to ("Whenever you doubt how much you are appreciated, flip back here and remember these sincere words." to "English"),
            "Thamani Yako Haishuki" to ("Hata siku ukiwa na huzuni, thamani yako na uzuri wa roho yako haubadiliki kamwe." to "Kiswahili"),
            "Joy Giver" to ("You bring lightness into ordinary days and turn simple moments into stories worth remembering." to "English"),
            "Nafasi Yako ya Kipekee" to ("Hakuna mtu anayeweza kuchukua nafasi yako ya kipekee katika mioyo ya wanaokupenda." to "Kiswahili"),
            "Here's to New Memories" to ("I look forward to seeing all the bright photographs and joyful stories you will add to these pages." to "English"),
            "Kindness Leaves Echoes" to ("Every soft word you speak and every smile you share leaves golden echoes wherever you walk." to "English"),
            "Forever Appreciated" to ("Today and always, thank you for being such a remarkable, unforgettable person, Neema." to "English")
        )
        return items.mapIndexed { idx, (title, pair) ->
            MessageEntity(
                chapterId = chapterId,
                title = title,
                body = pair.first,
                category = "Appreciation",
                language = pair.second,
                signature = DEFAULT_SIGNATURE,
                fontStyle = if (idx % 3 == 0) "HANDWRITTEN" else "BODY",
                bgTheme = if (idx % 2 == 0) "IVORY" else "BLUSH",
                photoPath = if (idx == 0) "drawable:img_neema_portrait" else "",
                photoFrame = "GOLD_OVAL",
                sticker = if (idx % 2 == 0) "rose" else "butterfly",
                orderIndex = idx
            )
        }
    }

    fun safeJourneyMessages(chapterId: Long): List<MessageEntity> {
        val items = listOf(
            "Safari Njema, Neema" to ("Nakutakia safari njema yenye amani, ulinzi wa Mungu na baraka nyingi kuanzia mwanzo hadi utakapofika salama." to "Kiswahili"),
            "Go Safely & Return Joyful" to ("May every road ahead of you be smooth, every turn protected, and every destination filled with warmth." to "English"),
            "Ulinzi wa Allah" to ("Mungu akulinde dhidi ya kila baya njiani na akufikishe salama ukiwa na afya njema na tabasamu." to "Kiswahili"),
            "Travel With Peace" to ("Breathe deeply as the journey begins. Exciting opportunities and bright horizons are welcoming you forward." to "English"),
            "Malaika Wakulinde" to ("Dua zangu ziko nawe kila kilomita. Uwe na utulivu moyoni ukijua unatakiwa mema sana." to "Kiswahili"),
            "Clear Skies & Open Roads" to ("May gentle breezes, safe companions, and peaceful rest accompany every mile of your travel." to "English"),
            "Kila Hatua Ibarikiwe" to ("Kuanzia mlango unaotoka mpaka mlango unaoingia, hatua zako zote ziwe na heri na usalama." to "Kiswahili"),
            "Warm Welcome Awaits" to ("May the people you meet along your journey treat you with respect, kindness, and genuine hospitality." to "English"),
            "Usisahau Kujihifadhi" to ("Jali usalama wako, kula vizuri njiani, na tujulishe ukifika salama ili mioyo yetu itulie." to "Kiswahili"),
            "Pack Hope & Confidence" to ("Carry your courage in your backpack alongside your books — you are ready for this wonderful new adventure." to "English"),
            "Baraka za Mwanzo Mpya" to ("Kila safari mpya hufungua milango mipya ya kujifunza na kukua. Ifurahie kwa moyo wote." to "Kiswahili"),
            "Protected Wherever You Go" to ("No distance places you beyond God's care or beyond the warm prayers of those who cherish you." to "English"),
            "Njia Yako Iwe Nyepesi" to ("Mungu akuondolee kila kizuizi njiani na akufanyie safari yako kuwa nyepesi na yenye furaha." to "Kiswahili"),
            "Rest Well Along the Way" to ("Take quiet moments during the ride to gaze at the sky and feel proud of how far you have come." to "English"),
            "Ukaribishwe Kwa Furaha" to ("Nakutakia mapokezi mazuri na mazingira tulivu yatakayokufanya ujisikie kama uko nyumbani." to "Kiswahili"),
            "May Every Door Open" to ("Wherever your feet step next, may doors of goodness, wisdom, and opportunity swing open smoothly." to "English"),
            "Salama Salmini" to ("Nakuombea ufike salama salmini, ukiwa na nguvu mpya na hamasa ya kuanza ukurasa huu mzuri." to "Kiswahili"),
            "Carrying Love Across Miles" to ("Even miles away, hold these pages close — love travels effortlessly without luggage or borders." to "English"),
            "Mwisho Mwema wa Safari" to ("Kama safari inavyoanza kwa dua, naiishie kwa shukrani na furaha kubwa moyoni mwako." to "Kiswahili"),
            "See You Shining" to ("Safe travels, dear Neema. Walk forward boldly, stay safe, and return smiling even brighter." to "English")
        )
        return items.mapIndexed { idx, (title, pair) ->
            MessageEntity(
                chapterId = chapterId,
                title = title,
                body = pair.first,
                category = "Safe Journey",
                language = pair.second,
                signature = DEFAULT_SIGNATURE,
                fontStyle = "BODY",
                bgTheme = if (idx % 2 == 0) "IVORY" else "GOLD_MIST",
                sticker = if (idx % 2 == 0) "butterfly" else "spark",
                orderIndex = idx
            )
        }
    }

    fun finalChapterPage(chapterId: Long) = listOf(
        MessageEntity(
            chapterId = chapterId,
            title = "With Love",
            body = "Neema, may your dreams take flight, your heart remain happy and your journey be filled with blessings.\n\nMay Allah protect you wherever you go, guide your decisions, bless your studies and grant you a beautiful future.\n\nNever forget how special you are.\n\nWith Love ❤️",
            category = "Romantic",
            language = "English",
            signature = DEFAULT_SIGNATURE,
            fontStyle = "HANDWRITTEN",
            bgTheme = "BLUSH",
            photoPath = "drawable:img_neema_portrait",
            photoFrame = "WREATH",
            sticker = "heart",
            orderIndex = 0,
            isFavorite = true,
            isFinalPage = true
        )
    )
}
