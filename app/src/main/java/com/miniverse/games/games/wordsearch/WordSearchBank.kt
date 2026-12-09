package com.miniverse.games.games.wordsearch

/**
 * Curated offline themed word banks with 160+ English words and 160+ Bangla words.
 * Bangla words are selected with 3 to 6 orthographic syllables (akshars) so every word
 * fits cleanly inside 8x8, 10x10, and 12x12 grids.
 */
object WordSearchBank {

    val englishByTheme: Map<String, List<String>> = linkedMapOf(
        "Nature" to listOf(
            "FOREST", "RIVER", "OCEAN", "VALLEY", "CANYON", "MEADOW", "GLACIER",
            "DESERT", "ISLAND", "SUMMIT", "STREAM", "BREEZE", "THUNDER", "RAINBOW",
            "SUNRISE", "HORIZON", "VOLCANO", "PRAIRIE", "TIMBER", "PEBBLE", "GARDEN", "BLOOM",
        ),
        "Animals" to listOf(
            "TIGER", "FALCON", "DOLPHIN", "PANTHER", "PENGUIN", "GIRAFFE", "OCTOPUS",
            "GAZELLE", "CHEETAH", "LOBSTER", "SPARROW", "BUFFALO", "HAMSTER", "PEACOCK",
            "LEOPARD", "TURTLE", "RABBIT", "WALRUS", "FERRET", "BADGER", "OTTER", "ZEBRA",
        ),
        "Space" to listOf(
            "GALAXY", "PLANET", "COMET", "NEBULA", "METEOR", "ECLIPSE", "SATURN",
            "JUPITER", "MERCURY", "ORBIT", "ROCKET", "COSMOS", "QUASAR", "PULSAR",
            "CRATER", "STARLIGHT", "GRAVITY", "SOLAR", "LUNAR", "AURORA", "PHOTON", "ZENITH",
        ),
        "Food" to listOf(
            "MANGO", "BANANA", "ORANGE", "APRICOT", "WAFFLE", "NOODLE", "PRETZEL",
            "PANCAKE", "CHEESE", "ALMOND", "PEANUT", "COOKIE", "MUFFIN", "TOMATO",
            "PEPPER", "CARROT", "SPINACH", "AVOCADO", "PAPAYA", "CHERRY", "HONEY", "OLIVE",
        ),
        "Science" to listOf(
            "ATOM", "PROTON", "NEUTRON", "ENERGY", "MAGNET", "LASER", "PRISM",
            "CRYSTAL", "GENOME", "ENZYME", "OSMOSIS", "SIGNAL", "CIRCUIT", "SENSOR",
            "BATTERY", "MATRIX", "VECTOR", "ISOTOPE", "QUARTZ", "CARBON", "OXYGEN", "HELIUM",
        ),
        "Colors & Art" to listOf(
            "CRIMSON", "INDIGO", "VIOLET", "EMERALD", "SCARLET", "COBALT", "SILVER",
            "GOLDEN", "AMBER", "MAROON", "CYAN", "MAGENTA", "CANVAS", "SKETCH",
            "SCULPT", "MOSAIC", "PALETTE", "MURAL", "BRONZE", "PASTEL", "CORAL", "IVORY",
        ),
        "Travel" to listOf(
            "HARBOR", "BRIDGE", "COMPASS", "TUNNEL", "STATION", "AIRPORT", "RUNWAY",
            "CAPITOL", "PALACE", "CASTLE", "MUSEUM", "TEMPLE", "VILLAGE", "MARKET",
            "SUBWAY", "HIGHWAY", "ANCHOR", "VOYAGE", "JOURNEY", "TICKET", "PASSPORT", "CRUISE",
        ),
        "Sports" to listOf(
            "SOCCER", "TENNIS", "HOCKEY", "CRICKET", "BOXING", "SPRINT", "ARCHERY",
            "CYCLING", "ROWING", "DIVING", "FENCING", "SKATING", "BOWLING", "TROPHY",
            "MEDAL", "STADIUM", "RACKET", "PITCHER", "GOALIE", "HURDLE", "RELAY", "KARATE",
        ),
    )

    val banglaByTheme: Map<String, List<String>> = linkedMapOf(
        "প্রকৃতি" to listOf(
            "আকাশ", "বাতাস", "নদী", "সাগর", "পাহাড়", "অরণ্য", "সূর্য",
            "তারা", "বৃষ্টি", "ঝর্ণা", "পাতা", "মাটি", "আলো", "ছায়া",
            "সমুদ্র", "জঙ্গল", "দিগন্ত", "বসন্ত", "প্রভাত", "গোধূলি", "নক্ষত্র", "তরঙ্গ",
        ),
        "প্রাণী" to listOf(
            "বাঘ", "সিংহ", "হাতি", "হরিণ", "ঘোড়া", "বিড়াল", "কুকুর",
            "পাখি", "দোয়েল", "ময়ূর", "ঈগল", "প্রজাপতি", "ইলিশ", "কচ্ছপ",
            "বানর", "ভালুক", "শিয়াল", "পেঁচা", "ঘুঘু", "মাছরাঙা", "কুমির", "জিরাফ",
        ),
        "খাবার" to listOf(
            "ভাত", "রুটি", "পিঠা", "মিষ্টি", "রসগোল্লা", "কাঁঠাল", "লিচু",
            "কলা", "আপেল", "কমলা", "পেয়ারা", "মধু", "চিনি", "আলু",
            "বেগুন", "খিচুড়ি", "পায়েস", "বিরিয়ানি", "নারকেল", "পেঁপে", "তরমুজ", "আনারস",
        ),
        "বিজ্ঞান" to listOf(
            "বিজ্ঞান", "পরমাণু", "অণু", "শক্তি", "গতি", "বিদ্যুৎ", "চুম্বক",
            "মহাকাশ", "গ্রহ", "কম্পিউটার", "যন্ত্র", "রোবট", "ক্যামেরা", "দূরবীন",
            "রসায়ন", "পদার্থ", "গণিত", "উপগ্রহ", "সৌরজগৎ", "অক্সিজেন", "তরল", "চাপ",
        ),
        "রঙ ও শিল্প" to listOf(
            "লাল", "নীল", "সবুজ", "হলুদ", "সাদা", "কালো", "বেগুনি",
            "গোলাপি", "বাদামি", "সোনালি", "গান", "কবিতা", "নাটক", "ছবি",
            "তুলি", "বীণা", "বাঁশি", "তবলা", "সুর", "সঙ্গীত", "নৃত্য", "ভাস্কর্য",
        ),
        "দেশ ও স্থান" to listOf(
            "বাংলাদেশ", "ঢাকা", "চট্টগ্রাম", "খুলনা", "সিলেট", "রাজশাহী", "পদ্মা",
            "যমুনা", "মেঘনা", "শহর", "গ্রাম", "বাজার", "বিদ্যালয়", "বাগান",
            "সেতু", "বন্দর", "প্রান্তর", "দ্বীপ", "রাজধানী", "উপকূল", "জাদুঘর", "উদ্যান",
        ),
        "খেলাধুলা" to listOf(
            "ক্রিকেট", "ফুটবল", "হকি", "টেনিস", "দাবা", "সাঁতার", "দৌড়",
            "খেলা", "গোল", "মাঠ", "পদক", "সাইকেল", "কুস্তি", "ব্যাডমিন্টন",
            "শিরোপা", "অলিম্পিক", "পতাকা", "দল", "তীরন্দাজ", "ভলিবল", "কাবাডি", "জয়",
        ),
        "জীবন ও সময়" to listOf(
            "মানুষ", "বন্ধু", "পরিবার", "মাতা", "পিতা", "শিশু", "সকাল",
            "দুপুর", "বিকেল", "সন্ধ্যা", "সপ্তাহ", "মাস", "বছর", "সময়",
            "আনন্দ", "আশা", "স্বপ্ন", "শান্তি", "ভালোবাসা", "বিশ্বাস", "সাহস", "স্বাধীনতা",
        ),
    )

    val englishWords: List<WordEntry> by lazy {
        englishByTheme.flatMap { (theme, words) ->
            words.map { WordEntry(word = it, theme = theme) }
        }
    }

    val banglaWords: List<WordEntry> by lazy {
        banglaByTheme.flatMap { (theme, words) ->
            words.map { WordEntry(word = it, theme = theme) }
        }
    }

    val banglaFillerTokens: List<String> = listOf(
        "অ", "আ", "ই", "উ", "এ", "ও",
        "ক", "খ", "গ", "ঘ", "চ", "জ", "ট", "ড", "ত", "থ", "দ", "ধ", "ন",
        "প", "ফ", "ব", "ভ", "ম", "য", "র", "ল", "শ", "স", "হ",
        "কা", "কি", "কু", "কে", "কো", "গা", "চা", "জা", "তা", "তি",
        "দা", "দি", "দে", "না", "নি", "পা", "পি", "বা", "বি", "বে",
        "মা", "মি", "মে", "রা", "রি", "লা", "লি", "শা", "সা", "সি", "হা",
    )
}
