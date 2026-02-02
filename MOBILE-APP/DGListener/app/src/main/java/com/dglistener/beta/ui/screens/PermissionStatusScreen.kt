@file:OptIn(ExperimentalMaterial3Api::class)
package com.dglistener.beta.ui.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dglistener.beta.Constants
import com.dglistener.beta.utils.PermissionStatus
import com.dglistener.beta.utils.PermissionUtils
import kotlinx.coroutines.delay

@Composable
fun PermissionStatusScreen(activity: android.app.Activity) {
    val permissionsStatus = remember { mutableStateOf<Map<String, PermissionStatus>>(emptyMap()) }

    LaunchedEffect(Unit) {
        while (true) {
            permissionsStatus.value = PermissionUtils.getRequiredPermissionsStatus(activity)
            delay(Constants.PERMISSION_REFRESH_INTERVAL)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Notification Listener", fontWeight = FontWeight.Bold)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .background(Color(0xFFF5F5F5)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    "Permission Status",
                    fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (permissionsStatus.value.isEmpty()) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(32.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(permissionsStatus.value.toList()) { (permissionName, status) ->
                            PermissionCard(
                                permissionName = permissionName,
                                status = status
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                InformationCard()

                Spacer(modifier = Modifier.height(16.dp))

                val allGranted = permissionsStatus.value.values.all { it == PermissionStatus.GRANTED }
                OverallStatusCard(allGranted = allGranted)

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    )
}

@Composable
fun PermissionCard(
    permissionName: String,
    status: PermissionStatus
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (status == PermissionStatus.GRANTED) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    permissionName,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.titleMedium.fontSize
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val statusText = if (status == PermissionStatus.GRANTED) "GRANTED" else "DENIED"
                val statusColor = if (status == PermissionStatus.GRANTED) Color(0xFF2E7D32) else Color(0xFFC62828)
                val icon = if (status == PermissionStatus.GRANTED) Icons.Default.Check else Icons.Default.Close

                Icon(
                    imageVector = icon,
                    contentDescription = statusText,
                    tint = statusColor,
                    modifier = Modifier.size(24.dp)
                )

                Text(
                    statusText,
                    fontWeight = FontWeight.Bold,
                    color = statusColor,
                    fontSize = MaterialTheme.typography.titleSmall.fontSize
                )
            }
        }
    }
}

@Composable
fun InformationCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF9C4)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                "Information",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                "• Ensure all permissions are GRANTED for the app to function properly",
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Text(
                "• BIND_NOTIFICATION_LISTENER_SERVICE must be enabled in Settings",
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Text(
                "• Go to Settings > Notifications > Notification Access to enable it",
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
fun OverallStatusCard(allGranted: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (allGranted) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (allGranted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "All permissions granted",
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    "All permissions are granted!",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Some permissions missing",
                    tint = Color(0xFFC62828),
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    "Some permissions are missing",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC62828)
                )
            }
        }
    }
}
