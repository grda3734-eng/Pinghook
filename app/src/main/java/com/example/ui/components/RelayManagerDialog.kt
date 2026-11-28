package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.RelayProfileEntity
import com.example.data.model.RelayType
import com.example.ui.theme.LocalPingHookColors

@Composable
fun RelayManagerDialog(
    relayProfiles: List<RelayProfileEntity>,
    onAddSocks5Relay: (name: String, host: String, port: Int, user: String, pass: String) -> Unit,
    onImportWireGuardRelay: (name: String, rawConf: String) -> Boolean,
    onTestRelay: (RelayProfileEntity) -> Unit,
    onDeleteRelay: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalPingHookColors.current
    var selectedTab by remember { mutableStateOf(RelayType.SOCKS5) }

    var name by remember { mutableStateOf("") }
    var host by remember { mutableStateOf("") }
    var portText by remember { mutableStateOf("1080") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var wgName by remember { mutableStateOf("") }
    var wgRawConf by remember { mutableStateOf("") }
    var wgError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        title = {
            Text(
                text = stringResource(R.string.relay_manager_title),
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf(
                            RelayType.SOCKS5 to stringResource(R.string.relay_add_socks5),
                            RelayType.WIREGUARD_CONF to stringResource(R.string.relay_import_wg)
                        ).forEach { (tab, label) ->
                            val selected = selectedTab == tab
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .clickable {
                                        selectedTab = tab
                                        wgError = false
                                    }
                                    .testTag("relay_tab_${tab.storageKey}"),
                                shape = CircleShape,
                                color = if (selected) colors.ctaGreen else androidx.compose.ui.graphics.Color.Transparent
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) colors.onAccent else colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                if (selectedTab == RelayType.SOCKS5) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(R.string.relay_name_hint)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("relay_name_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = host,
                            onValueChange = { host = it },
                            label = { Text(stringResource(R.string.relay_host_hint)) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(2f)
                                .testTag("relay_host_input")
                        )
                        OutlinedTextField(
                            value = portText,
                            onValueChange = { portText = it.filter(Char::isDigit) },
                            label = { Text(stringResource(R.string.relay_port_hint)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("relay_port_input")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text(stringResource(R.string.relay_user_hint)) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text(stringResource(R.string.relay_pass_hint)) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    val portInt = portText.toIntOrNull() ?: 0
                    val canSaveSocks5 = host.isNotBlank() && portInt in 1..65535
                    Button(
                        onClick = {
                            if (canSaveSocks5) {
                                onAddSocks5Relay(
                                    name.ifBlank { host.trim() },
                                    host,
                                    portInt,
                                    username,
                                    password
                                )
                                name = ""
                                host = ""
                                portText = "1080"
                                username = ""
                                password = ""
                            }
                        },
                        enabled = canSaveSocks5,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.ctaGreen,
                            contentColor = colors.onAccent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_socks5_relay_btn")
                    ) {
                        Text(stringResource(R.string.relay_add_button), fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedTextField(
                        value = wgName,
                        onValueChange = { wgName = it },
                        label = { Text(stringResource(R.string.relay_name_hint)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wg_name_input")
                    )
                    OutlinedTextField(
                        value = wgRawConf,
                        onValueChange = {
                            wgRawConf = it
                            wgError = false
                        },
                        label = { Text(stringResource(R.string.relay_wg_paste_hint)) },
                        minLines = 3,
                        maxLines = 6,
                        isError = wgError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wg_conf_input")
                    )

                    Button(
                        onClick = {
                            val ok = onImportWireGuardRelay(wgName, wgRawConf)
                            if (ok) {
                                wgName = ""
                                wgRawConf = ""
                                wgError = false
                            } else {
                                wgError = true
                            }
                        },
                        enabled = wgRawConf.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.ctaGreen,
                            contentColor = colors.onAccent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_wg_relay_btn")
                    ) {
                        Text(stringResource(R.string.relay_add_button), fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = colors.border, modifier = Modifier.padding(vertical = 4.dp))

                if (relayProfiles.isEmpty()) {
                    Text(
                        text = stringResource(R.string.no_relays_yet),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                } else {
                    relayProfiles.forEach { relay ->
                        val type = RelayType.fromKey(relay.type)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceElevated,
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = relay.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val pingText = relay.lastPingMs?.let { " • $it ms" } ?: ""
                                    Text(
                                        text = "${type.label} • ${relay.host}:${relay.port}$pingText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (relay.lastPingMs != null) colors.ctaGreen else colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onTestRelay(relay) },
                                    border = BorderStroke(1.dp, colors.border),
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = stringResource(R.string.relay_test_btn),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.accent
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(onClick = { onDeleteRelay(relay.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.delete_cd),
                                        tint = colors.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close), color = colors.textSecondary)
            }
        }
    )
}
