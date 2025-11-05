package id.antasari.lunaris.util

import android.content.Context
import android.util.Log
import id.antasari.lunaris.model.Note
import org.json.JSONArray
import org.json.JSONObject

class PrefsHelper(context: Context) {
    private val prefs = context.getSharedPreferences("notes_prefs", Context.MODE_PRIVATE)
    private val keyNotesList = "notes_list"

    // 💾 Simpan catatan baru atau update jika sudah ada
    fun saveNote(note: Note) {
        try {
            val notes = loadNotes().toMutableList()
            // Cek apakah note sudah ada berdasarkan timestamp
            val index = notes.indexOfFirst { it.timestamp == note.timestamp }
            if (index >= 0) {
                notes[index] = note // update
            } else {
                notes.add(note) // tambah baru
            }
            val jsonArray = JSONArray()
            notes.forEach { n ->
                val obj = JSONObject().apply {
                    put("title", n.title ?: "")
                    put("content", n.content ?: "")
                    put("timestamp", n.timestamp ?: System.currentTimeMillis())
                }
                jsonArray.put(obj)
            }
            prefs.edit().putString(keyNotesList, jsonArray.toString()).apply()
        } catch (e: Exception) {
            Log.e("PrefsHelper", "Gagal menyimpan catatan: ${e.message}")
        }
    }

    // 📂 Ambil semua catatan
    fun loadNotes(): List<Note> {
        val data = prefs.getString(keyNotesList, null) ?: return emptyList()
        return try {
            val array = JSONArray(data)
            val list = mutableListOf<Note>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    Note(
                        title = obj.optString("title", ""),
                        content = obj.optString("content", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
            list
        } catch (e: Exception) {
            Log.e("PrefsHelper", "Gagal memuat catatan: ${e.message}")
            emptyList()
        }
    }

    // ❌ Hapus satu catatan berdasarkan timestamp
    fun deleteNote(note: Note) {
        try {
            val notes = loadNotes().toMutableList()
            notes.removeAll { it.timestamp == note.timestamp }
            val jsonArray = JSONArray()
            notes.forEach { n ->
                val obj = JSONObject().apply {
                    put("title", n.title ?: "")
                    put("content", n.content ?: "")
                    put("timestamp", n.timestamp ?: System.currentTimeMillis())
                }
                jsonArray.put(obj)
            }
            prefs.edit().putString(keyNotesList, jsonArray.toString()).apply()
        } catch (e: Exception) {
            Log.e("PrefsHelper", "Gagal menghapus catatan: ${e.message}")
        }
    }

    // ✅ Cek apakah ada catatan tersimpan
    fun hasNotes(): Boolean = loadNotes().isNotEmpty()

    // ❌ Hapus semua catatan
    fun clearAllNotes() {
        prefs.edit().remove(keyNotesList).apply()
    }
}
