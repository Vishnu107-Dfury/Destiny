package com.viznu.destiny.feature.sos

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyTopAppBar
import org.json.JSONArray
import org.json.JSONObject

data class EmergencyContact(
    val id: String,
    val name: String,
    val phone: String
)

@Composable
fun EmergencySosScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val contacts = remember { mutableStateListOf<EmergencyContact>().apply { addAll(loadContacts(context)) } }
    var sosMessage by remember {
        mutableStateOf("I need assistance. This is my current location. Please contact me as soon as possible.")
    }
    var locationText by remember { mutableStateOf<String?>(null) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    var showAddContactDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }

    var pendingCallTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingSmsTarget by remember { mutableStateOf<EmergencyContact?>(null) }

    @SuppressLint("MissingPermission")
    fun fetchLocation() {
        runCatching {
            LocationServices.getFusedLocationProviderClient(context).lastLocation
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        locationText = "https://maps.google.com/?q=${loc.latitude},${loc.longitude}"
                    }
                }
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission = granted
        if (granted) fetchLocation()
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) fetchLocation()
    }

    val officialServices = listOf(
        "National Emergency (All-in-One)" to "112",
        "Police" to "100",
        "Ambulance" to "108",
        "India Tourist Helpline" to "1363"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF09090B),
        topBar = {
            DestinyTopAppBar(title = "Emergency SOS", onBackClick = onBackClick)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DestinyCard(
                backgroundColor = Color(0xFF3B1111).copy(alpha = 0.5f),
                borderColor = Color(0xFFEF4444).copy(alpha = 0.5f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFCA5A5))
                    Text(
                        text = "Calls and messages always require your confirmation before opening your phone dialer or SMS app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFCA5A5)
                    )
                }
            }

            // Location status
            DestinyCard(backgroundColor = Color(0xFF121217), borderColor = Color(0xFF27272A)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF34D399))
                        Column {
                            Text("Current Location for SOS", style = MaterialTheme.typography.titleSmall, color = Color(0xFFFAFAFA))
                            Text(
                                text = locationText ?: if (hasLocationPermission) "Fetching GPS..." else "Location permission not granted (you can still call/message manually)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFA1A1AA)
                            )
                        }
                    }
                    if (!hasLocationPermission) {
                        TextButton(onClick = { locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }) {
                            Text("Enable", color = Color(0xFFA78BFA))
                        }
                    }
                }
            }

            // Editable SOS Message
            OutlinedTextField(
                value = sosMessage,
                onValueChange = { sosMessage = it },
                label = { Text("Emergency Message") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            // Official Emergency Services
            Text(
                text = "OFFICIAL EMERGENCY SERVICES (INDIA)",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = Color(0xFFFCA5A5)
            )
            officialServices.forEach { (label, number) ->
                DestinyCard(
                    onClick = { pendingCallTarget = label to number },
                    backgroundColor = Color(0xFF121217),
                    borderColor = Color(0xFF27272A)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(label, style = MaterialTheme.typography.titleSmall, color = Color(0xFFFAFAFA))
                            Text("Dial $number", style = MaterialTheme.typography.bodySmall, color = Color(0xFFA1A1AA))
                        }
                        Icon(Icons.Default.Call, contentDescription = "Call", tint = Color(0xFFEF4444))
                    }
                }
            }

            // Personal Emergency Contacts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PERSONAL EMERGENCY CONTACTS",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = Color(0xFFA78BFA)
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFA78BFA))
                        .clickable { showAddContactDialog = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF0A0012), modifier = Modifier.size(14.dp))
                    Text("Add Contact", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0A0012))
                }
            }

            if (contacts.isEmpty()) {
                DestinyCard(backgroundColor = Color(0xFF121217), borderColor = Color(0xFF27272A)) {
                    Text(
                        text = "No personal emergency contacts added yet. Tap Add Contact above.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA1A1AA)
                    )
                }
            } else {
                contacts.forEach { contact ->
                    DestinyCard(backgroundColor = Color(0xFF121217), borderColor = Color(0xFF27272A)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(contact.name, style = MaterialTheme.typography.titleSmall, color = Color(0xFFFAFAFA))
                                Text(contact.phone, style = MaterialTheme.typography.bodySmall, color = Color(0xFFA1A1AA))
                            }
                            Row {
                                IconButton(onClick = { pendingCallTarget = contact.name to contact.phone }) {
                                    Icon(Icons.Default.Call, contentDescription = "Call", tint = Color(0xFF34D399))
                                }
                                IconButton(onClick = { pendingSmsTarget = contact }) {
                                    Icon(Icons.Default.Message, contentDescription = "SMS", tint = Color(0xFFA78BFA))
                                }
                                IconButton(
                                    onClick = {
                                        contacts.removeAll { it.id == contact.id }
                                        saveContacts(context, contacts)
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444))
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showAddContactDialog) {
        AlertDialog(
            onDismissRequest = { showAddContactDialog = false },
            containerColor = Color(0xFF121217),
            title = { Text("Add Emergency Contact", color = Color(0xFFFAFAFA), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Contact Name") }, singleLine = true)
                    OutlinedTextField(value = newPhone, onValueChange = { newPhone = it }, label = { Text("Phone Number") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newName.isNotBlank() && newPhone.isNotBlank()) {
                            contacts.add(EmergencyContact("sos_${System.currentTimeMillis()}", newName.trim(), newPhone.trim()))
                            saveContacts(context, contacts)
                            newName = ""
                            newPhone = ""
                            showAddContactDialog = false
                        }
                    }
                ) { Text("Save", color = Color(0xFFA78BFA)) }
            },
            dismissButton = {
                TextButton(onClick = { showAddContactDialog = false }) { Text("Cancel", color = Color(0xFFA1A1AA)) }
            }
        )
    }

    if (pendingCallTarget != null) {
        val (label, phone) = pendingCallTarget!!
        AlertDialog(
            onDismissRequest = { pendingCallTarget = null },
            containerColor = Color(0xFF121217),
            title = { Text("Confirm Emergency Call", color = Color(0xFFFAFAFA), fontWeight = FontWeight.Bold) },
            text = { Text("Open phone dialer to call $label ($phone)?", color = Color(0xFFA1A1AA)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingCallTarget = null
                        runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))) }
                    }
                ) { Text("Call Now", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingCallTarget = null }) { Text("Cancel", color = Color(0xFFA1A1AA)) }
            }
        )
    }

    if (pendingSmsTarget != null) {
        val target = pendingSmsTarget!!
        val fullMsg = if (locationText != null) "$sosMessage\nLocation: $locationText" else sosMessage
        AlertDialog(
            onDismissRequest = { pendingSmsTarget = null },
            containerColor = Color(0xFF121217),
            title = { Text("Confirm Emergency Message", color = Color(0xFFFAFAFA), fontWeight = FontWeight.Bold) },
            text = { Text("Open SMS app to send to ${target.name} (${target.phone})?\n\n\"$fullMsg\"", color = Color(0xFFA1A1AA)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingSmsTarget = null
                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${target.phone}")).apply {
                            putExtra("sms_body", fullMsg)
                        }
                        runCatching { context.startActivity(intent) }
                    }
                ) { Text("Open SMS App", color = Color(0xFFA78BFA), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingSmsTarget = null }) { Text("Cancel", color = Color(0xFFA1A1AA)) }
            }
        )
    }
}

private fun loadContacts(context: Context): List<EmergencyContact> {
    val raw = context.getSharedPreferences("destiny_sos_prefs", Context.MODE_PRIVATE)
        .getString("contacts_json", "[]") ?: "[]"
    return runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            EmergencyContact(o.optString("id"), o.optString("name"), o.optString("phone"))
        }
    }.getOrDefault(emptyList())
}

private fun saveContacts(context: Context, list: List<EmergencyContact>) {
    val arr = JSONArray()
    list.forEach { c ->
        arr.put(JSONObject().put("id", c.id).put("name", c.name).put("phone", c.phone))
    }
    context.getSharedPreferences("destiny_sos_prefs", Context.MODE_PRIVATE)
        .edit().putString("contacts_json", arr.toString()).apply()
}
