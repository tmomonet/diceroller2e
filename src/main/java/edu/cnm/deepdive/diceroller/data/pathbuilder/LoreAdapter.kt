package edu.cnm.deepdive.diceroller.data.pathbuilder

import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.ToJson

class LoreAdapter {
    @FromJson
    fun fromJson(reader: JsonReader): List<LoreJson> {
        val result = mutableListOf<LoreJson>()
        reader.beginArray()
        while (reader.hasNext()) {
            reader.beginArray()
            val name = reader.nextString().trim()
            val bonus = reader.nextInt()
            reader.endArray()
            result.add(LoreJson(name, bonus))
        }
        reader.endArray()
        return result
    }

    @ToJson
    fun toJson(writer: JsonWriter, value: List<LoreJson>) {
        writer.beginArray()
        value.forEach { lore ->
            writer.beginArray()
            writer.value(lore.name)
            writer.value(lore.bonus)
            writer.endArray()
        }
        writer.endArray()
    }
}
