package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.JobOrganization
import com.example.data.TeletalkCatalog
import com.example.ui.components.TeletalkSubScreenTopBar
import com.example.ui.theme.AlljobsAmber
import com.example.ui.theme.AlljobsCream
import com.example.ui.theme.AlljobsEmerald
import com.example.ui.theme.TeletalkGreen

@Composable
fun AlljobsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var expandedOrgId by remember { mutableStateOf<String?>(null) }

    val filteredOrgs = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) TeletalkCatalog.jobOrganizations
        else TeletalkCatalog.jobOrganizations.filter { org ->
            org.name.lowercase().contains(q) ||
                org.shortCode.lowercase().contains(q) ||
                org.roles.any { it.lowercase().contains(q) }
        }
    }

    val openPortal = {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://alljobs.teletalk.com.bd")))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AlljobsCream)
    ) {
        TeletalkSubScreenTopBar(
            title = "Alljobs by Teletalk",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { openPortal() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open Alljobs Portal",
                        tint = Color.White
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Alljobs by Teletalk",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TeletalkGreen
                    )
                    Text(
                        text = "Bridging Aspirations with Excellence",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AlljobsEmerald
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatHighlightCard(
                        icon = Icons.Rounded.AccountBalance,
                        count = "388",
                        label = "GOVERNMENT JOBS",
                        accent = AlljobsEmerald
                    )
                    StatHighlightCard(
                        icon = Icons.Rounded.Groups,
                        count = "0",
                        label = "PRIVATE JOBS",
                        accent = AlljobsEmerald
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search by organizations/designations/keywords") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("alljobs_search_input")
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AlljobsMetricBox("Live\nJobs", "388", Modifier.weight(1f))
                        AlljobsMetricBox("Posted\nToday", "7", Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AlljobsMetricBox("Deadline\nToday", "73", Modifier.weight(1f))
                        AlljobsMetricBox("Expires\nin 3 days", "81", Modifier.weight(1f))
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Government Jobs",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AlljobsEmerald
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(2.5.dp)
                            .background(AlljobsEmerald)
                    )
                }
            }

            items(filteredOrgs, key = { it.id }) { org ->
                JobOrganizationCard(
                    org = org,
                    expanded = expandedOrgId == org.id,
                    onToggleExpand = {
                        expandedOrgId = if (expandedOrgId == org.id) null else org.id
                    },
                    onApplyOnline = { openPortal() }
                )
            }

            item {
                Button(
                    onClick = { openPortal() },
                    colors = ButtonDefaults.buttonColors(containerColor = AlljobsEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open alljobs.teletalk.com.bd", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StatHighlightCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: String,
    label: String,
    accent: Color
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFD5E3DA)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(count, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = accent)
                Text(label, style = MaterialTheme.typography.labelMedium, color = accent)
            }
        }
    }
}

@Composable
private fun AlljobsMetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = AlljobsEmerald,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 16.sp
            )
            Text(
                text = value,
                fontSize = 20.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun JobOrganizationCard(
    org: JobOrganization,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onApplyOnline: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE0E8E2)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(AlljobsEmerald.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = AlljobsEmerald)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = org.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A241E)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = AlljobsAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Openings: ${org.openings} • ${org.deadline}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4F5E55)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = Color(0xFFF6F8F6),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("See Openings", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF3E4E44))
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = Color(0xFF3E4E44)
                    )
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    org.roles.forEach { role ->
                        Text(
                            text = "• $role",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF2B3830)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onApplyOnline,
                        colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Apply on Alljobs Portal")
                    }
                }
            }
        }
    }
}
