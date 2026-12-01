package com.viznu.destiny.feature.bills

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.components.DestinyTopAppBar
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate

data class BillRecord(
    val id: String,
    val title: String,
    val amount: Double,
    val category: String,
    val shopName: String,
    val date: String,
    val tripName: String,
    val notes: String,
    val imageUri: String
)

@Composable
fun BillsRecordsScreen(
    activeTripName: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bills = remember { mutableStateListOf<BillRecord>().apply { addAll(loadBills(context)) } }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var capturedUri by remember { mutableStateOf<Uri?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var previewBill by remember { mutableStateOf<BillRecord?>(null) }
    var showAddForm by remember { mutableStateOf(false) }

    var titleInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("Food") }
    var shopInput by remember { mutableStateOf("") }
    var notesInput by remember { mutableStateOf("") }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && tempCameraUri != null) {
            capturedUri = tempCameraUri
            showAddForm = true
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            capturedUri = uri
            showAddForm = true
        }
    }

    fun launchCamera() {
        val dir = File(context.cacheDir, "bills").apply { mkdirs() }
        val file = File(dir, "bill_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        tempCameraUri = uri
        cameraLauncher.launch(uri)
    }

    val categories = listOf("All", "Transportation", "Accommodation", "Food", "Shopping", "Attractions", "Fuel", "Other")
    val filtered = bills.filter { b ->
        (selectedCategory == "All" || b.category.equals(selectedCategory, ignoreCase = true)) &&
            (searchQuery.isBlank() || b.title.contains(searchQuery, ignoreCase = true) || b.shopName.contains(searchQuery, ignoreCase = true))
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF09090B),
        topBar = {
            DestinyTopAppBar(title = "Bills & Records", onBackClick = onBackClick)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Capture / Gallery Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFA78BFA))
                        .clickable { launchCamera() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color(0xFF0A0012), modifier = Modifier.size(18.dp))
                        Text("Capture Bill", style = MaterialTheme.typography.labelLarge, color = Color(0xFF0A0012))
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF18181F))
                        .border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))
                        .clickable {
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color(0xFFA78BFA), modifier = Modifier.size(18.dp))
                        Text("From Gallery", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFAFAFA))
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search bills or shops...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val selected = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) Color(0xFFA78BFA).copy(alpha = 0.22f) else Color(0xFF121217))
                            .border(1.dp, if (selected) Color(0xFFA78BFA) else Color(0xFF27272A), RoundedCornerShape(999.dp))
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(cat, style = MaterialTheme.typography.labelSmall, color = if (selected) Color(0xFFEDE9FE) else Color(0xFFA1A1AA))
                    }
                }
            }

            if (filtered.isEmpty()) {
                DestinyCard(backgroundColor = Color(0xFF121217), borderColor = Color(0xFF27272A)) {
                    Text(
                        text = "No saved bills yet. Use Capture Bill or From Gallery above to store receipts privately under your account.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA1A1AA)
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.id }) { bill ->
                        DestinyCard(
                            onClick = { previewBill = bill },
                            backgroundColor = Color(0xFF121217),
                            borderColor = Color(0xFF27272A)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = bill.imageUri,
                                    contentDescription = bill.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF18181F))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bill.title, style = MaterialTheme.typography.titleSmall, color = Color(0xFFFAFAFA))
                                    Text("${bill.shopName} • ${bill.category} • ${bill.date}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFA1A1AA))
                                    Text("₹${bill.amount.toInt()}", style = MaterialTheme.typography.labelLarge, color = Color(0xFF34D399))
                                }
                                IconButton(
                                    onClick = {
                                        bills.removeAll { it.id == bill.id }
                                        saveBills(context, bills)
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddForm && capturedUri != null) {
        AlertDialog(
            onDismissRequest = { showAddForm = false },
            containerColor = Color(0xFF121217),
            title = { Text("Save Bill Record", color = Color(0xFFFAFAFA), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsyncImage(
                        model = capturedUri,
                        contentDescription = "Bill Preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    OutlinedTextField(value = titleInput, onValueChange = { titleInput = it }, label = { Text("Bill Title") }, singleLine = true)
                    OutlinedTextField(value = amountInput, onValueChange = { amountInput = it }, label = { Text("Amount (₹)") }, singleLine = true)
                    OutlinedTextField(value = shopInput, onValueChange = { shopInput = it }, label = { Text("Shop / Restaurant Name") }, singleLine = true)
                    OutlinedTextField(value = categoryInput, onValueChange = { categoryInput = it }, label = { Text("Category (Food, Fuel, etc.)") }, singleLine = true)
                    OutlinedTextField(value = notesInput, onValueChange = { notesInput = it }, label = { Text("Notes (Optional)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = "bill_${System.currentTimeMillis()}"
                        val uri = capturedUri!!
                        val record = BillRecord(
                            id = id,
                            title = titleInput.ifBlank { "Travel Bill" },
                            amount = amountInput.toDoubleOrNull() ?: 0.0,
                            category = categoryInput.ifBlank { "Other" },
                            shopName = shopInput.ifBlank { "Merchant" },
                            date = LocalDate.now().toString(),
                            tripName = activeTripName,
                            notes = notesInput,
                            imageUri = uri.toString()
                        )
                        bills.add(0, record)
                        saveBills(context, bills)

                        // Upload securely to Firebase Storage + Firestore if signed in
                        val uid = Firebase.auth.currentUser?.uid
                        if (uid != null) {
                            scope.launch {
                                runCatching {
                                    val ref = Firebase.storage.reference.child("users/$uid/bills/$id.jpg")
                                    ref.putFile(uri)
                                    Firebase.firestore.collection("users").document(uid)
                                        .collection("bills").document(id)
                                        .set(
                                            mapOf(
                                                "id" to record.id,
                                                "title" to record.title,
                                                "amount" to record.amount,
                                                "category" to record.category,
                                                "shopName" to record.shopName,
                                                "date" to record.date,
                                                "tripName" to record.tripName,
                                                "storagePath" to "users/$uid/bills/$id.jpg"
                                            )
                                        )
                                }
                            }
                        }
                        titleInput = ""
                        amountInput = ""
                        shopInput = ""
                        notesInput = ""
                        showAddForm = false
                    }
                ) { Text("Save Bill", color = Color(0xFFA78BFA), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddForm = false }) { Text("Cancel", color = Color(0xFFA1A1AA)) }
            }
        )
    }

    if (previewBill != null) {
        val b = previewBill!!
        AlertDialog(
            onDismissRequest = { previewBill = null },
            containerColor = Color(0xFF121217),
            title = { Text(b.title, color = Color(0xFFFAFAFA), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsyncImage(
                        model = b.imageUri,
                        contentDescription = b.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Text("Amount: ₹${b.amount.toInt()} • ${b.category}", color = Color(0xFF34D399))
                    Text("Merchant: ${b.shopName} • ${b.date}", color = Color(0xFFA1A1AA))
                    if (b.notes.isNotBlank()) Text(b.notes, color = Color(0xFFD4D4D8))
                }
            },
            confirmButton = {
                DestinyPrimaryButton(text = "Close", onClick = { previewBill = null })
            }
        )
    }
}

private fun loadBills(context: Context): List<BillRecord> {
    val raw = context.getSharedPreferences("destiny_bills_prefs", Context.MODE_PRIVATE)
        .getString("bills_json", "[]") ?: "[]"
    return runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            BillRecord(
                id = o.optString("id"),
                title = o.optString("title"),
                amount = o.optDouble("amount", 0.0),
                category = o.optString("category"),
                shopName = o.optString("shopName"),
                date = o.optString("date"),
                tripName = o.optString("tripName"),
                notes = o.optString("notes"),
                imageUri = o.optString("imageUri")
            )
        }
    }.getOrDefault(emptyList())
}

private fun saveBills(context: Context, list: List<BillRecord>) {
    val arr = JSONArray()
    list.forEach { b ->
        arr.put(
            JSONObject()
                .put("id", b.id)
                .put("title", b.title)
                .put("amount", b.amount)
                .put("category", b.category)
                .put("shopName", b.shopName)
                .put("date", b.date)
                .put("tripName", b.tripName)
                .put("notes", b.notes)
                .put("imageUri", b.imageUri)
        )
    }
    context.getSharedPreferences("destiny_bills_prefs", Context.MODE_PRIVATE)
        .edit().putString("bills_json", arr.toString()).apply()
}
