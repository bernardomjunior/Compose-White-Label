package com.bernardo.whitelabel.sample.dnd.reference.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.data.remote.FakeNetworkClient
import com.bernardo.whitelabel.sample.dnd.common.data.remote.FakeResponse
import com.bernardo.whitelabel.sample.dnd.common.data.remote.testSrdApi
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.reference.domain.FactLabel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocumentModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntryModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceSectionModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.SectionTitle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReferenceRepositoryImplTest {

    private fun repository(body: String) = ReferenceRepositoryImpl(
        testSrdApi(
            FakeNetworkClient {
                FakeResponse.Ok(body)
            },
        ),
    )

    private suspend fun ReferenceRepositoryImpl.load(kind: ReferenceKind, index: String): ReferenceDocumentModel =
        assertIs<DataResult.Success<ReferenceDocumentModel>>(document(kind = kind, index = index)).value

    private fun ReferenceDocumentModel.fact(label: FactLabel) = facts.firstOrNull { it.label == label }?.value

    private fun ReferenceDocumentModel.section(title: SectionTitle): ReferenceSectionModel? =
        sections.firstOrNull { it.title == title }

    @Test
    fun aListIsSortedByNameAndRequestedWithoutFilters() = runTest {
        val client = FakeNetworkClient {
            FakeResponse.Ok(
                """{"count":3,"results":[
                   {"index":"wizard","name":"Wizard"},{"index":"bard","name":"Bard"},
                   {"index":"cleric","name":"cleric"}]}""",
            )
        }

        val result = ReferenceRepositoryImpl(testSrdApi(client)).entries(ReferenceKind.Classes)

        assertEquals(
            expected = listOf(
                ReferenceEntryModel(index = "bard", name = "Bard"),
                ReferenceEntryModel(index = "cleric", name = "cleric"),
                ReferenceEntryModel(index = "wizard", name = "Wizard"),
            ),
            actual = assertIs<DataResult.Success<List<ReferenceEntryModel>>>(result).value,
        )
        assertEquals(expected = "/classes", actual = client.requests.single().path)
        assertEquals(expected = emptyMap(), actual = client.requests.single().queryParams)
    }

    @Test
    fun aClassShowsItsFactsAndSections() = runTest {
        val document = repository(WIZARD).load(kind = ReferenceKind.Classes, index = "wizard")

        assertEquals(expected = "Wizard", actual = document.name)
        assertEquals(expected = "d6", actual = document.fact(FactLabel.HitDie))
        assertEquals(expected = "INT, WIS", actual = document.fact(FactLabel.SavingThrows))
        assertEquals(expected = "INT", actual = document.fact(FactLabel.SpellcastingAbility))
        assertEquals(
            expected = listOf("Daggers, Darts"),
            actual = document.section(SectionTitle.Proficiencies)?.paragraphs,
        )
        assertEquals(
            expected = listOf("Choose two from Arcana, History"),
            actual = document.section(SectionTitle.SkillChoices)?.paragraphs,
        )
        assertEquals(
            expected = listOf("1 × Spellbook", "(a) a quarterstaff or (b) a dagger"),
            actual = document.section(SectionTitle.StartingEquipment)?.paragraphs,
        )
        // Spellcasting rules keep the heading the API gives them.
        assertEquals(expected = listOf("Cantrips"), actual = document.sections.mapNotNull { it.heading })
        assertEquals(expected = listOf("Evocation"), actual = document.section(SectionTitle.Subclasses)?.paragraphs)
    }

    @Test
    fun aRaceShowsSignedAbilityBonusesAndItsTexts() = runTest {
        val document = repository(ELF).load(kind = ReferenceKind.Races, index = "elf")

        assertEquals(expected = "30 ft.", actual = document.fact(FactLabel.Speed))
        assertEquals(expected = "Medium", actual = document.fact(FactLabel.Size))
        assertEquals(expected = "DEX +2, CON -1", actual = document.fact(FactLabel.AbilityBonuses))
        assertEquals(expected = "Common, Elvish", actual = document.fact(FactLabel.Languages))
        assertEquals(expected = listOf("Lives long."), actual = document.section(SectionTitle.Age)?.paragraphs)
        assertEquals(
            expected = listOf("Darkvision, Trance"),
            actual = document.section(SectionTitle.Traits)?.paragraphs,
        )
        assertEquals(expected = listOf("High Elf"), actual = document.section(SectionTitle.Subraces)?.paragraphs)
        assertNull(document.section(SectionTitle.Alignment))
    }

    @Test
    fun aWeaponShowsCostWeightDamageAndRange() = runTest {
        val document = repository(LONGSWORD).load(kind = ReferenceKind.Equipment, index = "longsword")

        assertEquals(expected = "Weapon", actual = document.fact(FactLabel.Category))
        assertEquals(expected = "Martial Melee", actual = document.fact(FactLabel.WeaponType))
        assertEquals(expected = "15 gp", actual = document.fact(FactLabel.Cost))
        assertEquals(expected = "3 lb", actual = document.fact(FactLabel.Weight))
        assertEquals(expected = "1d8 Slashing", actual = document.fact(FactLabel.Damage))
        assertEquals(expected = "1d10 Slashing", actual = document.fact(FactLabel.TwoHandedDamage))
        assertEquals(expected = "5 ft.", actual = document.fact(FactLabel.Range))
        assertEquals(expected = "Versatile", actual = document.fact(FactLabel.Properties))
        // No description and no contents: no empty sections.
        assertEquals(expected = emptyList(), actual = document.sections)
    }

    @Test
    fun armorAndPacksShowTheirOwnFields() = runTest {
        val armor = repository(ARMOR).load(kind = ReferenceKind.Equipment, index = "studded-leather-armor")
        val pack = repository(PACK).load(kind = ReferenceKind.Equipment, index = "burglars-pack")

        assertEquals(expected = "12 + Dex", actual = armor.fact(FactLabel.ArmorClass))
        assertEquals(expected = "2.5 lb", actual = pack.fact(FactLabel.Weight))
        assertEquals(
            expected = listOf("1 × Backpack", "2 × Candle"),
            actual = pack.section(SectionTitle.Contents)?.paragraphs,
        )
        assertEquals(
            expected = listOf("A pack for burglars."),
            actual = pack.section(SectionTitle.Description)?.paragraphs,
        )
    }

    @Test
    fun aConditionTurnsItsDashedLinesIntoBullets() = runTest {
        val document = repository(BLINDED).load(kind = ReferenceKind.Conditions, index = "blinded")

        assertEquals(
            expected = listOf("• Can't see.", "• Attacks have advantage."),
            actual = document.section(SectionTitle.Description)?.paragraphs,
        )
    }

    @Test
    fun aRuleSplitsParagraphsDropsBoldMarksAndNamesItsParent() = runTest {
        val document = repository(TIME).load(kind = ReferenceKind.Rules, index = "time")

        assertEquals(expected = "Adventuring", actual = document.subtitle)
        assertEquals(
            expected = listOf("The scale is **minutes** here.".replace(oldValue = "**", newValue = ""), "Then hours."),
            actual = document.section(SectionTitle.Description)?.paragraphs,
        )
        assertNull(document.section(SectionTitle.SubRules))
    }

    @Test
    fun aTopLevelRuleListsItsChildrenAndHasNoDescription() = runTest {
        val document = repository(ADVENTURING).load(kind = ReferenceKind.Rules, index = "adventuring")

        assertNull(document.subtitle)
        assertNull(document.section(SectionTitle.Description))
        assertEquals(
            expected = listOf("Time, Movement"),
            actual = document.section(SectionTitle.SubRules)?.paragraphs,
        )
    }

    @Test
    fun theDocumentIsRequestedFromTheKindsPath() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(BLINDED) }

        ReferenceRepositoryImpl(testSrdApi(client)).document(kind = ReferenceKind.Conditions, index = "blinded")

        assertEquals(expected = "/conditions/blinded", actual = client.requests.single().path)
    }

    @Test
    fun failuresAreMappedToDataErrors() = runTest {
        val notFound = ReferenceRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Status(404) }))
        val timeout = ReferenceRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Timeout }))

        assertEquals(
            expected = DataError.NotFound,
            actual = assertIs<DataResult.Failure<DataError>>(
                notFound.document(kind = ReferenceKind.Races, index = "x"),
            ).error,
        )
        assertEquals(
            expected = DataError.Network,
            actual = assertIs<DataResult.Failure<DataError>>(timeout.entries(ReferenceKind.Rules)).error,
        )
        assertTrue(timeout.document(kind = ReferenceKind.Classes, index = "x") is DataResult.Failure)
    }

    private companion object {
        val WIZARD = """
            {"index":"wizard","name":"Wizard","hit_die":6,
             "proficiency_choices":[{"desc":"Choose two from Arcana, History","choose":2}],
             "proficiencies":[{"index":"daggers","name":"Daggers"},{"index":"darts","name":"Darts"}],
             "saving_throws":[{"index":"int","name":"INT"},{"index":"wis","name":"WIS"}],
             "starting_equipment":[{"equipment":{"index":"spellbook","name":"Spellbook"},"quantity":1}],
             "starting_equipment_options":[{"desc":"(a) a quarterstaff or (b) a dagger","choose":1}],
             "subclasses":[{"index":"evocation","name":"Evocation"}],
             "spellcasting":{"level":1,"spellcasting_ability":{"index":"int","name":"INT"},
               "info":[{"name":"Cantrips","desc":["You know three cantrips."]}]}}
        """.trimIndent()

        val ELF = """
            {"index":"elf","name":"Elf","speed":30,"size":"Medium",
             "ability_bonuses":[{"ability_score":{"index":"dex","name":"DEX"},"bonus":2},
                                {"ability_score":{"index":"con","name":"CON"},"bonus":-1}],
             "age":"Lives long.",
             "languages":[{"index":"common","name":"Common"},{"index":"elvish","name":"Elvish"}],
             "traits":[{"index":"darkvision","name":"Darkvision"},{"index":"trance","name":"Trance"}],
             "subraces":[{"index":"high-elf","name":"High Elf"}]}
        """.trimIndent()

        val LONGSWORD = """
            {"desc":[],"index":"longsword","name":"Longsword",
             "equipment_category":{"index":"weapon","name":"Weapon"},"category_range":"Martial Melee",
             "cost":{"quantity":15,"unit":"gp"},"weight":3,
             "damage":{"damage_dice":"1d8","damage_type":{"index":"slashing","name":"Slashing"}},
             "two_handed_damage":{"damage_dice":"1d10","damage_type":{"index":"slashing","name":"Slashing"}},
             "range":{"normal":5},"properties":[{"index":"versatile","name":"Versatile"}],"contents":[]}
        """.trimIndent()

        val ARMOR = """
            {"index":"studded-leather-armor","name":"Studded Leather Armor",
             "armor_class":{"base":12,"dex_bonus":true,"max_bonus":null}}
        """.trimIndent()

        val PACK = """
            {"index":"burglars-pack","name":"Burglar's Pack","desc":["A pack for burglars."],"weight":2.5,
             "contents":[{"item":{"index":"backpack","name":"Backpack"},"quantity":1},
                         {"item":{"index":"candle","name":"Candle"},"quantity":2}]}
        """.trimIndent()

        val BLINDED = """
            {"index":"blinded","name":"Blinded","desc":["- Can't see.","- Attacks have advantage."]}
        """.trimIndent()

        val TIME = """
            {"index":"time","name":"Time","desc":"The scale is **minutes** here.\n\nThen hours.",
             "parent":{"index":"adventuring","name":"Adventuring"},"children":[]}
        """.trimIndent()

        val ADVENTURING = """
            {"index":"adventuring","name":"Adventuring",
             "children":[{"index":"time","name":"Time"},{"index":"movement","name":"Movement"}]}
        """.trimIndent()
    }
}
