package id.antasari.lunaris.ui

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import id.antasari.lunaris.model.Note
import id.antasari.lunaris.util.PrefsHelper

// Routes untuk NavGraph
const val ROUTE_LIST = "list"
const val ROUTE_FORM = "form"
const val ROUTE_VIEW = "view"

// --- SCREEN 1: Daftar Catatan ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(navController: NavController, userName: String = "") {
    val context = LocalContext.current
    val prefs = remember { PrefsHelper(context) }

    val notes = remember { mutableStateListOf<Note>().apply { addAll(prefs.loadNotes()) } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (userName.isNotBlank()) "Halo, $userName" else "Daftar Catatan",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(notes) { note ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                navController.navigate("$ROUTE_FORM?mode=edit&timestamp=${note.timestamp}")
                            },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = note.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = note.content,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 14.sp,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { navController.navigate("$ROUTE_FORM?mode=new&timestamp=-1") },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("📝 Buat Catatan Baru")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { navController.navigate(ROUTE_VIEW) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("📂 Lihat Catatan Tersimpan")
            }
        }
    }
}


// --- SCREEN 2: Form Catatan ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    navController: NavController,
    mode: String?,
    timestamp: Long? = null
) {
    val context = LocalContext.current
    val prefs = remember { PrefsHelper(context) }

    var titleState by remember { mutableStateOf("") }
    var contentState by remember { mutableStateOf("") }

    val isEditMode = mode == "edit"
    val isViewMode = mode == "view"

    // Load note untuk edit/view
    LaunchedEffect(isEditMode, timestamp) {
        if ((isEditMode || isViewMode) && timestamp != null) {
            val note = prefs.loadNotes().find { it.timestamp == timestamp }
            note?.let {
                titleState = it.title
                contentState = it.content
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            isViewMode -> "Lihat Catatan"
                            isEditMode -> "Edit Catatan"
                            else -> "Buat Catatan Baru"
                        },
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = titleState,
                onValueChange = { if (!isViewMode) titleState = it },
                label = { Text("Judul Catatan") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isViewMode
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = contentState,
                onValueChange = { if (!isViewMode) contentState = it },
                label = { Text("Isi Catatan") },
                modifier = Modifier.fillMaxWidth().height(200.dp),
                enabled = !isViewMode
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                if (!isViewMode) {
                    Button(
                        onClick = {
                            if (titleState.isNotBlank() && contentState.isNotBlank()) {
                                val note = Note(
                                    title = titleState.trim(),
                                    content = contentState.trim(),
                                    timestamp = if (isEditMode && timestamp != null) timestamp else System.currentTimeMillis()
                                )
                                prefs.saveNote(note)
                                Toast.makeText(context, "✅ Catatan berhasil disimpan!", Toast.LENGTH_SHORT).show()
                                navController.popBackStack(ROUTE_LIST, false)
                            } else {
                                Toast.makeText(context, "❗Isi semua kolom terlebih dahulu", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text("💾 Simpan")
                    }

                    if (isEditMode && timestamp != null) {
                        OutlinedButton(
                            onClick = {
                                val note = Note(
                                    title = titleState,
                                    content = contentState,
                                    timestamp = timestamp
                                )
                                prefs.deleteNote(note)
                                Toast.makeText(context, "❌ Catatan dihapus", Toast.LENGTH_SHORT).show()
                                navController.popBackStack(ROUTE_LIST, false)
                            },
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text("🗑️ Hapus")
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("⬅️ Kembali")
                    }
                }
            }
        }
    }
}

// --- SCREEN 3: Semua Catatan Tersimpan ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewSavedScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = remember { PrefsHelper(context) }
    var notes by remember { mutableStateOf(prefs.loadNotes()) }

    LaunchedEffect(prefs.hasNotes()) {
        notes = prefs.loadNotes()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catatan Tersimpan", color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            if (notes.isEmpty()) {
                Spacer(modifier = Modifier.height(100.dp))
                Text(
                    "📭 Belum ada catatan yang disimpan",
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleMedium
                )
            } else {
                LazyColumn {
                    items(notes) { note ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .clickable {
                                    navController.navigate("$ROUTE_FORM?mode=edit&timestamp=${note.timestamp}")
                                },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            elevation = CardDefaults.cardElevation(6.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(note.title, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(note.content, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    "🕒 Disimpan pada: ${java.text.SimpleDateFormat("dd MMM yyyy, HH:mm").format(note.timestamp)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("⬅️ Kembali")
            }
        }
    }
}
