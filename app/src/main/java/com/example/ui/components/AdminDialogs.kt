package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AdSettings
import com.example.data.BannerSource
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberLight
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoSoft
import com.example.ui.theme.RosePink
import com.example.ui.theme.RosePinkLight
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900

@Composable
fun AdminLoginDialog(
    errorText: String?,
    onLogin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var password by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Slate900),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = AmberGold
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.admin_login_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate800
                        )
                        Text(
                            text = stringResource(R.string.admin_login_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate600
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.close))
                    }
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.admin_password_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input")
                )

                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.labelMedium,
                        color = RosePink,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RosePinkLight)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                Button(
                    onClick = { onLogin(password) },
                    enabled = password.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_login_submit")
                ) {
                    Text(text = "লগইন করুন", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private enum class AdminTab(val label: String) {
    BANNER("ব্যানার ও AdMob"),
    POPUP("Popup অ্যাড"),
    SECURITY("পাসওয়ার্ড")
}

@Composable
fun AdminPanelDialog(
    initialSettings: AdSettings,
    onSave: (AdSettings) -> Unit,
    onUpdatePassword: (String) -> Unit,
    onPreviewPopup: (String, String) -> Unit,
    onLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by remember { mutableStateOf(AdminTab.BANNER) }
    var bannerSource by remember { mutableStateOf(initialSettings.activeBannerSource) }
    var admobAppId by remember { mutableStateOf(initialSettings.admobAppId) }
    var admobBannerId by remember { mutableStateOf(initialSettings.admobBannerId) }
    var admobInterstitialId by remember { mutableStateOf(initialSettings.admobInterstitialId) }
    var sponsorText by remember { mutableStateOf(initialSettings.sponsorText) }
    var popupEnabled by remember { mutableStateOf(initialSettings.popupEnabled) }
    var popupIntervalText by remember { mutableStateOf(initialSettings.popupLetterInterval.toString()) }
    var popupTitle by remember { mutableStateOf(initialSettings.popupTitle) }
    var popupMessage by remember { mutableStateOf(initialSettings.popupMessage) }
    var newPassword by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 24.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            tonalElevation = 10.dp
        ) {
            Column {
                // Dark header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate900)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = AmberGold,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.admin_manager_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.admin_manager_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate200
                        )
                    }
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.Rounded.Logout,
                            contentDescription = stringResource(R.string.admin_logout_btn),
                            tint = RosePinkLight
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = Color.White
                        )
                    }
                }

                // Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate100)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        FilterChip(
                            selected = selected,
                            onClick = { activeTab = tab },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IndigoDeep,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (activeTab) {
                        AdminTab.BANNER -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(AmberLight.copy(alpha = 0.55f))
                                    .border(1.dp, AmberGold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "বটম ব্যানারে কোন অ্যাড সোর্স দেখাবে?",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Slate800
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    BannerSource.entries.forEach { src ->
                                        FilterChip(
                                            selected = bannerSource == src,
                                            onClick = { bannerSource = src },
                                            label = { Text(src.label, fontSize = 12.sp) },
                                            modifier = Modifier.height(48.dp)
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = admobAppId,
                                onValueChange = { admobAppId = it },
                                label = { Text("AdMob App ID") },
                                placeholder = { Text("ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = admobBannerId,
                                onValueChange = { admobBannerId = it },
                                label = { Text("Banner Unit ID") },
                                placeholder = { Text("ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = admobInterstitialId,
                                onValueChange = { admobInterstitialId = it },
                                label = { Text("Interstitial / Popup Unit ID") },
                                placeholder = { Text("ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = sponsorText,
                                onValueChange = { sponsorText = it },
                                label = { Text("কাস্টম স্পনসর ব্যানার মেসেজ") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        AdminTab.POPUP -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Slate50)
                                    .border(1.dp, Slate200, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "পপআপ বিজ্ঞাপন সক্রিয় করুন",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Slate800
                                )
                                Switch(
                                    checked = popupEnabled,
                                    onCheckedChange = { popupEnabled = it }
                                )
                            }

                            OutlinedTextField(
                                value = popupIntervalText,
                                onValueChange = { popupIntervalText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("কতটি বর্ণ/সংখ্যার পর পপআপ (০ = বন্ধ)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = popupTitle,
                                onValueChange = { popupTitle = it },
                                label = { Text("পপআপ টাইটেল") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = popupMessage,
                                onValueChange = { popupMessage = it },
                                label = { Text("পপআপ বিজ্ঞাপন বার্তা") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = { onPreviewPopup(popupTitle, popupMessage) },
                                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = Slate900),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("এখনই পপআপ দেখুন", fontWeight = FontWeight.Bold)
                            }
                        }

                        AdminTab.SECURITY -> {
                            Text(
                                text = "নতুন অ্যাডমিন পাসওয়ার্ড সেট করুন",
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate700
                            )
                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text("কমপক্ষে ৬ অক্ষরের নতুন পাসওয়ার্ড") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onUpdatePassword(newPassword)
                                    if (newPassword.length >= 6) newPassword = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("পাসওয়ার্ড আপডেট করুন", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate50)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(stringResource(R.string.editor_cancel), color = Slate600, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                AdSettings(
                                    activeBannerSource = bannerSource,
                                    admobAppId = admobAppId,
                                    admobBannerId = admobBannerId,
                                    admobInterstitialId = admobInterstitialId,
                                    sponsorText = sponsorText,
                                    popupEnabled = popupEnabled,
                                    popupLetterInterval = popupIntervalText.toIntOrNull() ?: 5,
                                    popupTitle = popupTitle,
                                    popupMessage = popupMessage
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("admin_save_btn")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("সব সেটিংস সেভ করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PopupAdDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title.ifBlank { "স্পেশাল বিজ্ঞাপন" },
                        style = MaterialTheme.typography.labelLarge,
                        color = IndigoDeep
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.close))
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(IndigoSoft)
                        .border(1.dp, Slate200, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = message.ifBlank { "এখানে আপনার স্পনসর বা বিজ্ঞাপনের বার্তা দেখা যাবে।" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate700,
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoDeep),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.close), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
