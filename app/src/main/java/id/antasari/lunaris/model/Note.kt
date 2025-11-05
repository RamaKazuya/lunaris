package id.antasari.lunaris.model

data class Note(
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
