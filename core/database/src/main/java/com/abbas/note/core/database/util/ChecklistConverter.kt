package com.abbas.note.core.database.util

import androidx.room.TypeConverter
import com.abbas.note.core.model.ChecklistItem
import org.json.JSONArray
import org.json.JSONObject

class ChecklistConverter {

    @TypeConverter
    fun fromChecklist(checklist: List<ChecklistItem>): String {
        val array = JSONArray()
        for (item in checklist) {
            val obj = JSONObject()
            obj.put("text", item.text)
            obj.put("isChecked", item.isChecked)
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toChecklist(data: String?): List<ChecklistItem> {
        if (data.isNullOrEmpty()) return emptyList()
        val list = mutableListOf<ChecklistItem>()
        try {
            val array = JSONArray(data)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    ChecklistItem(
                        text = obj.optString("text", ""),
                        isChecked = obj.optBoolean("isChecked", false)
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}
