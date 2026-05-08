package edu.cnm.deepdive.diceroller.domain.db

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter
import edu.cnm.deepdive.diceroller.domain.enums.AppliesTo
import edu.cnm.deepdive.diceroller.domain.enums.BonusType
import edu.cnm.deepdive.diceroller.domain.enums.CastingType
import edu.cnm.deepdive.diceroller.domain.enums.HeightenType
import edu.cnm.deepdive.diceroller.domain.enums.MagicTradition
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank
import edu.cnm.deepdive.diceroller.domain.enums.RollType

@ProvidedTypeConverter
class Converters {

    // ProficiencyRank ↔ Int (via rank.bonus)
    @TypeConverter fun proficiencyRankToInt(value: ProficiencyRank): Int = value.bonus
    @TypeConverter fun intToProficiencyRank(value: Int): ProficiencyRank = ProficiencyRank.fromBonus(value)

    // BonusType ↔ String
    @TypeConverter fun bonusTypeToString(value: BonusType): String = value.name
    @TypeConverter fun stringToBonusType(value: String): BonusType = enumValueOf(value)

    // AppliesTo ↔ String
    @TypeConverter fun appliesToToString(value: AppliesTo): String = value.name
    @TypeConverter fun stringToAppliesTo(value: String): AppliesTo = enumValueOf(value)

    // MagicTradition ↔ String
    @TypeConverter fun magicTraditionToString(value: MagicTradition): String = value.name
    @TypeConverter fun stringToMagicTradition(value: String): MagicTradition = enumValueOf(value)

    // CastingType ↔ String
    @TypeConverter fun castingTypeToString(value: CastingType): String = value.name
    @TypeConverter fun stringToCastingType(value: String): CastingType = enumValueOf(value)

    // RollType ↔ String
    @TypeConverter fun rollTypeToString(value: RollType): String = value.name
    @TypeConverter fun stringToRollType(value: String): RollType = enumValueOf(value)

    // HeightenType ↔ String
    @TypeConverter fun heightenTypeToString(value: HeightenType): String = value.name
    @TypeConverter fun stringToHeightenType(value: String): HeightenType = enumValueOf(value)
}
