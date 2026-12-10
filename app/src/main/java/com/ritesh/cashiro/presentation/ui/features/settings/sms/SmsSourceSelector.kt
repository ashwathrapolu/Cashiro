package com.ritesh.cashiro.presentation.ui.features.settings.sms

import android.Manifest
import android.content.pm.PackageManager
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.ritesh.cashiro.R
import com.ritesh.cashiro.data.manager.SmsSourcePreference
import com.ritesh.cashiro.presentation.ui.components.ListItem

/** Shared by onboarding (before import) and Settings > SMS. */
@Composable
fun SmsSourceSelector(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var selected by remember { mutableIntStateOf(SmsSourcePreference.selected(context)) }
    var subscriptions by remember { mutableStateOf<List<SubscriptionInfo>>(emptyList()) }
    var showDialog by remember { mutableStateOf(false) }
    fun refresh() {
        subscriptions = try {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) ==
                PackageManager.PERMISSION_GRANTED) {
                context.getSystemService(SubscriptionManager::class.java)
                    ?.activeSubscriptionInfoList.orEmpty()
            } else emptyList()
        } catch (_: SecurityException) { emptyList() }
          catch (_: UnsupportedOperationException) { emptyList() }
    }
    LaunchedEffect(Unit) { refresh() }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        refresh()
        showDialog = true
    }
    val chosen = subscriptions.firstOrNull { it.subscriptionId == selected }
    val description = when {
        selected == SmsSourcePreference.ALL -> stringResource(R.string.sms_source_all)
        chosen != null -> stringResource(R.string.sms_source_sim, chosen.simSlotIndex + 1, chosen.displayName.toString())
        else -> stringResource(R.string.sms_source_unavailable)
    }
    ListItem(
        modifier = modifier,
        headline = { Text(stringResource(R.string.sms_source_title)) },
        supporting = { Text(description, style = MaterialTheme.typography.bodySmall) },
        onClick = {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
            } else {
                refresh()
                showDialog = true
            }
        }
    )
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(stringResource(R.string.sms_source_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.sms_source_desc))
                    val choices = listOf(SmsSourcePreference.ALL to stringResource(R.string.sms_source_all)) +
                        subscriptions.map { it.subscriptionId to stringResource(R.string.sms_source_sim, it.simSlotIndex + 1, it.displayName.toString()) }
                    choices.forEach { (id, label) ->
                        val choose = {
                            SmsSourcePreference.select(context, id)
                            selected = id
                            showDialog = false
                        }
                        Row(Modifier.fillMaxWidth().clickable(onClick = choose), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected == id, onClick = choose)
                            Text(label)
                        }
                    }
                    if (subscriptions.isEmpty()) Text(stringResource(R.string.sms_source_no_sims), style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { showDialog = false }) { Text(stringResource(android.R.string.cancel)) } }
        )
    }
}
