package com.example.ui.components

import android.annotation.SuppressLint
import android.net.Uri
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.security.WebViewSecurityPolicy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.StudioCyanAccent
import com.example.ui.theme.StudioEmeraldSuccess
import com.example.ui.theme.StudioIndigoPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BackupVaultDialog(
    linkedBackupUri: Uri?,
    lastSyncTime: Long,
    currentPassphrase: String,
    connectedDriveEmail: String,
    driveSessionActive: Boolean,
    savedGmailSuggestions: List<String>,
    onConnectGoogleDriveAccount: (email: String, rawCookies: String) -> Unit,
    onDisconnectGoogleDriveAccount: () -> Unit,
    onGetDecryptedDriveCookies: () -> String,
    onSavePassphrase: (String) -> Unit,
    onLinkAutoBackupUri: (Uri) -> Unit,
    onTriggerManualSync: () -> Unit,
    onRestoreFromCloudSnapshot: (String) -> Unit,
    onRestoreFromUri: (Uri, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var passphrase by remember { mutableStateOf(currentPassphrase) }
    var showPassphrase by remember { mutableStateOf(false) }
    var googleEmailInput by remember(connectedDriveEmail) {
        mutableStateOf(
            connectedDriveEmail.ifBlank {
                savedGmailSuggestions.firstOrNull().orEmpty()
            }
        )
    }
    var showEmbeddedDriveLogin by remember { mutableStateOf(false) }
    var webProgress by remember { mutableIntStateOf(0) }

    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            if (passphrase.trim().length < 8) {
                Toast.makeText(context, "Set a passphrase of at least 8 characters first", Toast.LENGTH_LONG).show()
                return@rememberLauncherForActivityResult
            }
            if (googleEmailInput.isNotBlank()) {
                onConnectGoogleDriveAccount(googleEmailInput, "")
            }
            onSavePassphrase(passphrase.trim())
            onLinkAutoBackupUri(uri)
            Toast.makeText(
                context,
                "Google Drive Auto-Backup linked! Every change now uploads automatically.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val openRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onRestoreFromUri(uri, passphrase)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, StudioEmeraldSuccess.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 14.dp)
                .testTag("backup_vault_dialog")
        ) {
            if (showEmbeddedDriveLogin) {
                // In-App Google Account & Google Drive Login WebView
                Column(modifier = Modifier.fillMaxSize()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = StudioEmeraldSuccess,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Google Drive Account Login",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (googleEmailInput.isNotBlank()) {
                                                "Account: $googleEmailInput (AES-256 Session)"
                                            } else {
                                                "Sign in with your Google Account to bind Drive"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StudioEmeraldSuccess,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        val cookieManager = CookieManager.getInstance()
                                        cookieManager.flush()
                                        val driveCookies = cookieManager.getCookie("https://drive.google.com")
                                            ?: cookieManager.getCookie("https://accounts.google.com")
                                            ?: ""
                                        val finalEmail = googleEmailInput.ifBlank { "Logged-in Google Account" }
                                        onConnectGoogleDriveAccount(finalEmail, driveCookies)
                                        showEmbeddedDriveLogin = false
                                        Toast.makeText(
                                            context,
                                            "Google Drive session saved & encrypted for $finalEmail!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = StudioEmeraldSuccess,
                                        contentColor = Color.Black
                                    ),
                                    modifier = Modifier.testTag("save_drive_login_button")
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Save & Connect", fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { showEmbeddedDriveLogin = false }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close Drive WebView")
                                }
                            }
                            if (webProgress in 1..99) {
                                LinearProgressIndicator(
                                    progress = { webProgress / 100f },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = StudioEmeraldSuccess
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    WebViewSecurityPolicy.configureHardenedWebView(
                                        this,
                                        customUserAgent = "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
                                    )
                                    val cookieManager = CookieManager.getInstance()

                                    // Restore any previously encrypted Google Drive session cookies
                                    val savedCookies = onGetDecryptedDriveCookies()
                                    if (savedCookies.isNotBlank()) {
                                        savedCookies.split(";").forEach { cookiePair ->
                                            val trimmed = cookiePair.trim()
                                            if (trimmed.isNotEmpty()) {
                                                cookieManager.setCookie("https://drive.google.com", trimmed)
                                                cookieManager.setCookie("https://accounts.google.com", trimmed)
                                            }
                                        }
                                        cookieManager.flush()
                                    }

                                    webChromeClient = object : WebChromeClient() {
                                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                            webProgress = newProgress
                                        }
                                    }

                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean {
                                            return !WebViewSecurityPolicy.isAllowedHttpsUrl(
                                                request?.url,
                                                WebViewSecurityPolicy.GOOGLE_DRIVE_DOMAINS
                                            )
                                        }

                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            super.onPageFinished(view, url)
                                            if (url != null) {
                                                val cm = CookieManager.getInstance()
                                                cm.flush()
                                                val cookies = cm.getCookie(url)
                                                if (!cookies.isNullOrBlank() &&
                                                    (url.contains("drive.google.com") || url.contains("myaccount.google.com"))
                                                ) {
                                                    val emailLabel = googleEmailInput.ifBlank { "Google Drive Account" }
                                                    onConnectGoogleDriveAccount(emailLabel, cookies)
                                                }
                                            }
                                        }
                                    }

                                    loadUrl("https://drive.google.com/drive/my-drive")
                                }
                            }
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = StudioEmeraldSuccess,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Google Account Drive Auto-Backup",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "AES-256-GCM Encrypted • Survives Uninstall & Reinstall",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StudioEmeraldSuccess
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Log in or select the Google Account whose Google Drive will automatically store your encrypted Scripts, AI Gmail Logins, and Niche Sessions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // STEP 1: Google Account Login & Binding Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (connectedDriveEmail.isNotBlank() || driveSessionActive) {
                            StudioEmeraldSuccess.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (connectedDriveEmail.isNotBlank() || driveSessionActive) {
                                StudioEmeraldSuccess.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (connectedDriveEmail.isNotBlank()) Icons.Default.CloudDone else Icons.Default.AccountCircle,
                                        contentDescription = null,
                                        tint = if (connectedDriveEmail.isNotBlank()) StudioEmeraldSuccess else StudioCyanAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = if (connectedDriveEmail.isNotBlank()) {
                                                "Connected Google Drive: $connectedDriveEmail"
                                            } else {
                                                "Step 1: Connect Your Google Account"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (driveSessionActive) {
                                                "Google Drive Web Session Encrypted & Active"
                                            } else if (connectedDriveEmail.isNotBlank()) {
                                                "Auto-Syncing Encrypted Vault to this Google Account"
                                            } else {
                                                "Pick a Gmail account below or sign in to Google Drive"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (connectedDriveEmail.isNotBlank()) StudioEmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (connectedDriveEmail.isNotBlank()) {
                                    TextButton(onClick = onDisconnectGoogleDriveAccount) {
                                        Text("Switch", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = googleEmailInput,
                                onValueChange = { googleEmailInput = it },
                                label = { Text("Google Account Email for Drive Backup") },
                                placeholder = { Text("your.account@example.com") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("drive_google_email_input")
                            )

                            if (savedGmailSuggestions.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Quick-pick from your saved Gmail accounts:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    savedGmailSuggestions.distinct().forEach { email ->
                                        FilterChip(
                                            selected = googleEmailInput.equals(email, ignoreCase = true),
                                            onClick = {
                                                googleEmailInput = email
                                                onConnectGoogleDriveAccount(email, "")
                                                Toast.makeText(
                                                    context,
                                                    "Connected Google Drive account: $email",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            label = { Text(email, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (googleEmailInput.isBlank()) {
                                            Toast.makeText(context, "Enter or pick your Gmail address first", Toast.LENGTH_SHORT).show()
                                        } else {
                                            onConnectGoogleDriveAccount(googleEmailInput, "")
                                            Toast.makeText(
                                                context,
                                                "Google Account ($googleEmailInput) linked for automatic Drive backup!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = StudioEmeraldSuccess,
                                        contentColor = Color.Black
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("connect_google_account_button")
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Set Active Account", fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { showEmbeddedDriveLogin = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("open_drive_webview_login_button")
                                ) {
                                    Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (driveSessionActive) "Open My Drive" else "Login Drive Web",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // STEP 2: Real-Time Auto-Sync Status & Google Drive Folder Target
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, StudioCyanAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CloudDone,
                                    contentDescription = null,
                                    tint = StudioEmeraldSuccess,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (linkedBackupUri != null) {
                                        "Auto-Uploading to Google Drive File + Cloud Backup"
                                    } else {
                                        "Android Google Drive Cloud Auto-Backup: ON"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            if (lastSyncTime > 0L) {
                                val formatted = SimpleDateFormat("MMM d, HH:mm:ss", Locale.getDefault()).format(Date(lastSyncTime))
                                Text(
                                    text = "Last automatic AES-256 sync: $formatted",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StudioEmeraldSuccess,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            AnimatedVisibility(visible = linkedBackupUri != null) {
                                Text(
                                    text = "Drive File: ${linkedBackupUri?.lastPathSegment ?: linkedBackupUri.toString()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = {
                                    val cleanAccount = googleEmailInput.substringBefore("@").replace(Regex("[^a-zA-Z0-9._-]"), "_")
                                        .ifBlank { "account" }
                                    createBackupLauncher.launch("omnicreator_${cleanAccount}_drive_backup.json")
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StudioIndigoPrimary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("link_auto_backup_button")
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (linkedBackupUri == null) {
                                        "Pick Google Drive Folder for Direct Auto-Upload"
                                    } else {
                                        "Change Google Drive Auto-Upload File"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedButton(
                                onClick = {
                                    if (passphrase.trim().length < 8) {
                                        Toast.makeText(context, "Passphrase must be at least 8 characters", Toast.LENGTH_SHORT).show()
                                        return@OutlinedButton
                                    }
                                    if (googleEmailInput.isNotBlank()) {
                                        onConnectGoogleDriveAccount(googleEmailInput, "")
                                    }
                                    onSavePassphrase(passphrase.trim())
                                    onTriggerManualSync()
                                    Toast.makeText(
                                        context,
                                        "Encrypted vault synced to Google Drive backup!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sync_now_drive_button")
                            ) {
                                Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp), tint = StudioEmeraldSuccess)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sync Encrypted Vault Now")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // STEP 3: Portable Passphrase + Restore after Reinstall
                    val passphraseTooShort = passphrase.trim().length < 8
                    OutlinedTextField(
                        value = passphrase,
                        onValueChange = { passphrase = it },
                        label = { Text("Portable Recovery Passphrase (AES-256)") },
                        visualTransformation = if (showPassphrase) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassphrase = !showPassphrase }) {
                                Icon(
                                    imageVector = if (showPassphrase) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showPassphrase) "Hide passphrase" else "Show passphrase"
                                )
                            }
                        },
                        isError = passphraseTooShort,
                        supportingText = {
                            Text(
                                if (passphraseTooShort) {
                                    "Minimum 8 characters required to encrypt or save vault passphrase."
                                } else {
                                    "Decrypts your Niche sessions & scripts when restoring on a new or reinstalled device."
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vault_passphrase_input")
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = {
                            if (passphraseTooShort) {
                                Toast.makeText(context, "Passphrase must be at least 8 characters", Toast.LENGTH_SHORT).show()
                            } else {
                                onSavePassphrase(passphrase.trim())
                                Toast.makeText(context, "Recovery passphrase updated", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = !passphraseTooShort,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Passphrase", fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Reinstalled the App? Restore Your Data:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onRestoreFromCloudSnapshot(passphrase)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("restore_cloud_snapshot_button")
                        ) {
                            Icon(Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(16.dp), tint = StudioEmeraldSuccess)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Instant Cloud Restore", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = {
                                openRestoreLauncher.launch(arrayOf("application/json", "text/*", "*/*"))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("restore_backup_button")
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pick Drive Backup File", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
