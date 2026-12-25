package com.example.data

import com.example.R
import com.example.data.model.AchievementDef
import com.example.data.model.PuzzleCategory
import com.example.data.model.PuzzleItem
import java.util.Calendar

object PuzzleCatalog {

    val allPuzzles: List<PuzzleItem> = listOf(
        // === CATEGORY A: ANIMALS (9 bundled offline photos) ===
        PuzzleItem(
            id = "animal_lion",
            title = "Golden Savannah King",
            category = PuzzleCategory.ANIMALS,
            subcategory = "Lions & Wild",
            drawableRes = R.drawable.pz_lion,
            description = "Majestic African lion portrait in golden hour tall grass.",
            isFeatured = true,
        ),
        PuzzleItem(
            id = "animal_kitten",
            title = "Lavender Tabby",
            category = PuzzleCategory.ANIMALS,
            subcategory = "Cats & Kittens",
            drawableRes = R.drawable.pz_kitten,
            description = "Fluffy emerald-eyed tabby kitten beside blooming lavender.",
        ),
        PuzzleItem(
            id = "animal_puppy",
            title = "Autumn Golden Pup",
            category = PuzzleCategory.ANIMALS,
            subcategory = "Dogs & Puppies",
            drawableRes = R.drawable.pz_puppy,
            description = "Smiling golden retriever puppy nestled in maple leaves.",
        ),
        PuzzleItem(
            id = "animal_elephant",
            title = "Twilight Crossing",
            category = PuzzleCategory.ANIMALS,
            subcategory = "Elephants & Wild",
            drawableRes = R.drawable.pz_elephant,
            description = "Mother elephant and calf reflected beneath twilight clouds.",
            isFeatured = true,
        ),
        PuzzleItem(
            id = "animal_horse",
            title = "Highland Gallop",
            category = PuzzleCategory.ANIMALS,
            subcategory = "Horses & Farm",
            drawableRes = R.drawable.pz_horse,
            description = "White Arabian horse running across misty emerald hills.",
        ),
        PuzzleItem(
            id = "animal_parrot",
            title = "Rainforest Scarlet",
            category = PuzzleCategory.ANIMALS,
            subcategory = "Birds & Parrots",
            drawableRes = R.drawable.pz_parrot,
            description = "Scarlet macaw surrounded by tropical orchids and ferns.",
        ),
        PuzzleItem(
            id = "animal_panda",
            title = "Bamboo Sanctuary",
            category = PuzzleCategory.ANIMALS,
            subcategory = "Pandas & Bears",
            drawableRes = R.drawable.pz_panda,
            description = "Giant panda enjoying fresh bamboo in a misty forest.",
        ),
        PuzzleItem(
            id = "animal_dolphin",
            title = "Coral Horizon Leap",
            category = PuzzleCategory.ANIMALS,
            subcategory = "Dolphins & Ocean",
            drawableRes = R.drawable.pz_dolphin,
            description = "Bottlenose dolphin breaching above glowing turquoise surf.",
            isFeatured = true,
        ),
        PuzzleItem(
            id = "animal_butterfly",
            title = "Dewdrop Morpho",
            category = PuzzleCategory.ANIMALS,
            subcategory = "Butterflies & Macro",
            drawableRes = R.drawable.pz_butterfly,
            description = "Iridescent blue morpho butterfly perched on garden blooms.",
        ),

        // === CATEGORY B: HUMANS (9 bundled offline photos) ===
        PuzzleItem(
            id = "human_family",
            title = "Sunset Meadow Picnic",
            category = PuzzleCategory.HUMANS,
            subcategory = "Families",
            drawableRes = R.drawable.pz_family,
            description = "Multi-generational family sharing warm sunset laughter.",
            isFeatured = true,
        ),
        PuzzleItem(
            id = "human_traditional",
            title = "Royal Silk Courtyard",
            category = PuzzleCategory.HUMANS,
            subcategory = "Traditional Outfits",
            drawableRes = R.drawable.pz_traditional,
            description = "Embroidered magenta and gold silk sari in heritage arches.",
            isFeatured = true,
        ),
        PuzzleItem(
            id = "human_athlete",
            title = "Midnight Sprint",
            category = PuzzleCategory.HUMANS,
            subcategory = "Sports",
            drawableRes = R.drawable.pz_athlete,
            description = "Track sprinter powering beneath purple and cyan floodlights.",
        ),
        PuzzleItem(
            id = "human_chef",
            title = "Artisan Kitchen Craft",
            category = PuzzleCategory.HUMANS,
            subcategory = "Professions",
            drawableRes = R.drawable.pz_chef,
            description = "Smiling chef finishing a vibrant gourmet plate under copper lamps.",
        ),
        PuzzleItem(
            id = "human_children",
            title = "Garden Soap Bubbles",
            category = PuzzleCategory.HUMANS,
            subcategory = "Children",
            drawableRes = R.drawable.pz_children,
            description = "Children laughing amidst shimmering rainbow garden bubbles.",
        ),
        PuzzleItem(
            id = "human_friends",
            title = "Summit Golden Hour",
            category = PuzzleCategory.HUMANS,
            subcategory = "Friends & Social",
            drawableRes = R.drawable.pz_friends,
            description = "Friends sharing warm drinks at a dramatic mountain overlook.",
        ),
        PuzzleItem(
            id = "human_fashion",
            title = "Cobblestone Autumn",
            category = PuzzleCategory.HUMANS,
            subcategory = "Fashion & Lifestyle",
            drawableRes = R.drawable.pz_fashion,
            description = "Tailored emerald coat on a warm European cafe street.",
        ),
        PuzzleItem(
            id = "human_portrait",
            title = "Conservatory Portrait",
            category = PuzzleCategory.HUMANS,
            subcategory = "Portraits & Men",
            drawableRes = R.drawable.pz_portrait,
            description = "Warm natural portrait inside a sunlit botanical glasshouse.",
        ),
        PuzzleItem(
            id = "human_musician",
            title = "Coastal Strings",
            category = PuzzleCategory.HUMANS,
            subcategory = "Culture & Women",
            drawableRes = R.drawable.pz_musician,
            description = "Violinist performing above a glowing twilight harbor town.",
            isFeatured = true,
        ),
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef("first_complete", "First Masterpiece", "Complete your first photo puzzle.", 1, "star"),
        AchievementDef("animal_3", "Wildlife Explorer", "Complete 3 Animal puzzles.", 3, "pets"),
        AchievementDef("human_3", "Portrait Collector", "Complete 3 Human puzzles.", 3, "groups"),
        AchievementDef("perfect_3star", "Precision Artisan", "Earn a 3-star rating on any puzzle.", 1, "workspace_premium"),
        AchievementDef("no_hint_win", "Pure Instinct", "Solve a puzzle without using hints.", 1, "bolt"),
        AchievementDef("medium_win", "Mid-Tier Tactician", "Complete a 48-piece Medium puzzle.", 1, "extension"),
        AchievementDef("hard_win", "Grand Architect", "Complete a 96-piece Hard puzzle.", 1, "military_tech"),
        AchievementDef("expert_win", "Searx Legend", "Complete a 200-piece Expert puzzle.", 1, "emoji_events"),
        AchievementDef("challenge_win", "Neon Tactician", "Win a puzzle in Challenge mode.", 1, "rotate_right"),
        AchievementDef("daily_3", "Daily Devotee", "Complete 3 offline Daily Puzzles.", 3, "calendar_today"),
        AchievementDef("collector_all", "Complete Gallery", "Solve all 18 bundled photo puzzles.", 18, "auto_awesome"),
    )

    fun byId(id: String): PuzzleItem? = allPuzzles.firstOrNull { it.id == id }

    fun byCategory(category: PuzzleCategory): List<PuzzleItem> =
        allPuzzles.filter { it.category == category }

    fun subcategoriesFor(category: PuzzleCategory): List<String> =
        byCategory(category).map { it.subcategory }.distinct()

    fun byCategoryAndSubcategory(category: PuzzleCategory, subcategory: String?): List<PuzzleItem> {
        val catItems = byCategory(category)
        return if (subcategory.isNullOrBlank() || subcategory == "All") {
            catItems
        } else {
            catItems.filter { it.subcategory == subcategory }
        }
    }

    fun getDailyPuzzle(calendar: Calendar = Calendar.getInstance()): PuzzleItem {
        val dayKey = calendar.get(Calendar.YEAR) * 366 + calendar.get(Calendar.DAY_OF_YEAR)
        val index = Math.floorMod(dayKey, allPuzzles.size)
        return allPuzzles[index]
    }

    fun getTodayDateKey(calendar: Calendar = Calendar.getInstance()): String {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        val d = calendar.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }
}
