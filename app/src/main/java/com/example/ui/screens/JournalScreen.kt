/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.JournalEntryEntity
import com.example.data.model.UserPreferences
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import java.security.MessageDigest

private fun sha256Pin(pin: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}

@Composable
fun JournalScreen(
    prefs: UserPreferences,
    entries: List<JournalEntryEntity>,
    onUpsertEntry: (id: String?, title: String, body: String, tagsCsv: String, mood: String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language

    var unlocked by remember(prefs.journalPinHash) { mutableStateOf(prefs.journalPinHash.isBlank()) }
    var pinAttempt by remember { mutableStateOf("") }
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var newPinInput by remember { mutableStateOf("") }

    var searchQuery by remember { mutableStateOf("") }
    var showEditor by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var titleInput by remember { mutableStateOf("") }
    var bodyInput by remember { mutableStateOf("") }
    var tagsInput by remember { mutableStateOf("") }
    var moodInput by remember { mutableStateOf("Grateful") }

    val moods = listOf("Grateful", "Hopeful", "Seeking Peace", "Reflective")

    val filteredEntries = remember(entries, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) entries else entries.filter {
            it.title.lowercase().contains(q) ||
                it.body.lowercase().contains(q) ||
                it.tagsCsv.lowercase().contains(q) ||
                it.mood.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            SubScreenHeader(
                title = S.t("Shukr & Dua Journal", "شکر و دعا جرنل", lang),
                subtitle = S.t("Private on-device gratitude & reflection notes", "ذاتی شکرگزاری اور دعاؤں کی ڈائری", lang),
                onBack = onBack,
                trailing = {
                    IconButton(onClick = { showPinSetupDialog = true }) {
                        Icon(
                            imageVector = if (prefs.journalPinHash.isNotBlank()) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = "Manage Journal PIN",
                            tint = sahar.goldAccent
                        )
                    }
                }
            )

            if (!unlocked) {
                GlassCard(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Gold, modifier = Modifier.size(36.dp))
                        Text(S.t("Journal Locked", "جرنل مقفل ہے", lang), style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = pinAttempt,
                            onValueChange = { if (it.length <= 4) pinAttempt = it },
                            label = { Text(S.t("Enter 4-digit PIN", "۴ ہندسوں کا پن درج کریں", lang)) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("journal_pin_input")
                        )
                        Button(
                            onClick = {
                                if (sha256Pin(pinAttempt) == prefs.journalPinHash) {
                                    unlocked = true
                                    pinAttempt = ""
                                } else {
                                    Toast.makeText(context, S.t("Incorrect PIN", "غلط پن", lang), Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(S.t("Unlock Journal", "کھولیں", lang))
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                placeholder = { Text(S.t("Search entries...", "تلاش کریں...", lang)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    editingId = null
                                    titleInput = ""
                                    bodyInput = ""
                                    tagsInput = ""
                                    moodInput = "Grateful"
                                    showEditor = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory),
                                modifier = Modifier.height(52.dp).testTag("journal_new_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "New Journal Entry")
                            }
                        }
                    }

                    if (filteredEntries.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        S.t("Begin your gratitude journal", "اپنی شکرگزاری کی ڈائری شروع کریں", lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = sahar.goldAccent
                                    )
                                    Text(
                                        S.t(
                                            "\"If you are grateful, I will surely increase you.\" (14:7) Tap + to write a blessing or heartfelt dua.",
                                            "آج کی کوئی نعمت، شکر یا دل کی دعا تحریر کریں۔",
                                            lang
                                        ),
                                        color = sahar.subtleText
                                    )
                                }
                            }
                        }
                    }

                    items(filteredEntries, key = { it.id }) { entry ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                editingId = entry.id
                                titleInput = entry.title
                                bodyInput = entry.body
                                tagsInput = entry.tagsCsv
                                moodInput = entry.mood
                                showEditor = true
                            }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = DeepEmerald.copy(alpha = 0.25f)) {
                                        Text(
                                            text = "${entry.mood} • ${entry.dateKey}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = sahar.goldAccent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    IconButton(onClick = { onDeleteEntry(entry.id) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Entry", tint = sahar.subtleText, modifier = Modifier.size(18.dp))
                                    }
                                }
                                if (entry.title.isNotBlank()) {
                                    Text(entry.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                Text(entry.body, style = MaterialTheme.typography.bodyMedium)
                                if (entry.tagsCsv.isNotBlank()) {
                                    Text("#${entry.tagsCsv.replace(",", " #")}", style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(if (editingId == null) S.t("New Journal Entry", "نیا اندراج", lang) else S.t("Edit Entry", "ترمیم", lang)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(moods) { m ->
                            FilterChip(
                                selected = moodInput == m,
                                onClick = { moodInput = m },
                                label = { Text(m) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text(S.t("Title", "عنوان", lang)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bodyInput,
                        onValueChange = { bodyInput = it },
                        label = { Text(S.t("Alhamdulillah for... / My Dua", "آج کا شکر یا دعا", lang)) },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tagsInput,
                        onValueChange = { tagsInput = it },
                        label = { Text(S.t("Tags (comma-separated)", "ٹیگز", lang)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (bodyInput.isNotBlank() || titleInput.isNotBlank()) {
                            onUpsertEntry(editingId, titleInput, bodyInput, tagsInput, moodInput)
                            showEditor = false
                        }
                    }
                ) { Text(S.save(lang)) }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) { Text(S.cancel(lang)) }
            }
        )
    }

    if (showPinSetupDialog) {
        AlertDialog(
            onDismissRequest = { showPinSetupDialog = false },
            title = { Text(S.t("Journal PIN Lock", "جرنل پن لاک", lang)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newPinInput,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) newPinInput = it },
                        label = { Text(S.t("4-digit PIN", "۴ ہندسوں کا پن", lang)) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true
                    )
                    if (prefs.journalPinHash.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                onUpdatePrefs { it.copy(journalPinHash = "") }
                                unlocked = true
                                showPinSetupDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(S.t("Remove PIN Lock", "پن ہٹائیں", lang))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newPinInput.length == 4) {
                            onUpdatePrefs { it.copy(journalPinHash = sha256Pin(newPinInput)) }
                            newPinInput = ""
                            showPinSetupDialog = false
                            Toast.makeText(context, S.t("Journal PIN updated", "پن محفوظ ہو گیا", lang), Toast.LENGTH_SHORT).show()
                        }
                    }
                ) { Text(S.save(lang)) }
            },
            dismissButton = {
                TextButton(onClick = { showPinSetupDialog = false }) { Text(S.cancel(lang)) }
            }
        )
    }
}
