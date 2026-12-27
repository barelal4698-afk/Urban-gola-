package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.SimpleBackHeader
import com.example.ui.state.UrbanGolaUiState
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft

@Composable
fun AccountScreen(
    state: UrbanGolaUiState,
    onBack: () -> Unit,
    onRegister: (name: String, mobile: String, pin: String, address: String, landmark: String, onResult: (Boolean, String?) -> Unit) -> Unit,
    onLogin: (mobile: String, pin: String, onResult: (Boolean, String?) -> Unit) -> Unit,
    onSaveProfile: (name: String, address: String, landmark: String) -> Unit,
    onLogout: () -> Unit,
    onOrdersClick: () -> Unit,
    onAdminPortalClick: () -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeCustomer = state.activeCustomer

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SimpleBackHeader(
            title = "Customer Account",
            subtitle = if (activeCustomer != null) "Signed in as ${activeCustomer.name}" else "Login or register for faster checkout",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Local storage transparency notice
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = AmberSoft,
                    border = BorderStroke(1.dp, AmberWarn.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = AmberWarn,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "On-device mode: accounts, products, and orders are stored locally on this phone because cloud sync (Firebase) was declined during setup.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberWarn,
                        )
                    }
                }
            }

            if (activeCustomer == null) {
                item {
                    var authTab by remember { mutableIntStateOf(0) }
                    var name by remember { mutableStateOf("") }
                    var mobile by remember { mutableStateOf("") }
                    var pin by remember { mutableStateOf("") }
                    var address by remember { mutableStateOf("") }
                    var landmark by remember { mutableStateOf("") }
                    var errorText by remember { mutableStateOf<String?>(null) }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            TabRow(
                                selectedTabIndex = authTab,
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = CrimsonPrimary,
                            ) {
                                Tab(
                                    selected = authTab == 0,
                                    onClick = {
                                        authTab = 0
                                        errorText = null
                                    },
                                    text = { Text("Login") },
                                )
                                Tab(
                                    selected = authTab == 1,
                                    onClick = {
                                        authTab = 1
                                        errorText = null
                                    },
                                    text = { Text("Register") },
                                )
                            }
                            Spacer(Modifier.height(14.dp))

                            if (authTab == 1) {
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Full Name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(Modifier.height(10.dp))
                            }

                            OutlinedTextField(
                                value = mobile,
                                onValueChange = { mobile = it.filter(Char::isDigit).take(10) },
                                label = { Text("Mobile Number (10 digits)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("account_mobile_input"),
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = pin,
                                onValueChange = { pin = it.filter(Char::isDigit).take(6) },
                                label = { Text(if (authTab == 0) "4-6 Digit PIN" else "Create 4-6 Digit PIN") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            if (authTab == 1) {
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = address,
                                    onValueChange = { address = it },
                                    label = { Text("Saved Delivery Address (optional)") },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = landmark,
                                    onValueChange = { landmark = it },
                                    label = { Text("Landmark (optional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            if (!errorText.isNullOrBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = errorText!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }

                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    errorText = null
                                    if (authTab == 0) {
                                        onLogin(mobile, pin) { ok, err ->
                                            if (!ok) errorText = err
                                        }
                                    } else {
                                        onRegister(name, mobile, pin, address, landmark) { ok, err ->
                                            if (!ok) errorText = err
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("account_submit_button"),
                            ) {
                                Text(if (authTab == 0) "Login to Account" else "Create Customer Account")
                            }
                        }
                    }
                }
            } else {
                item {
                    var editName by remember(activeCustomer) { mutableStateOf(activeCustomer.name) }
                    var editAddress by remember(activeCustomer) { mutableStateOf(activeCustomer.savedAddress) }
                    var editLandmark by remember(activeCustomer) { mutableStateOf(activeCustomer.landmark) }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    modifier = Modifier.size(52.dp),
                                    shape = CircleShape,
                                    color = CrimsonSoft,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Person,
                                            contentDescription = null,
                                            tint = CrimsonPrimary,
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(activeCustomer.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text("+91 ${activeCustomer.mobile}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it },
                                label = { Text("Customer Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = editAddress,
                                onValueChange = { editAddress = it },
                                label = { Text("Saved Delivery Address") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = editLandmark,
                                onValueChange = { editLandmark = it },
                                label = { Text("Landmark") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { onSaveProfile(editName, editAddress, editLandmark) },
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                            ) {
                                Text("Save Profile Changes")
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onLogout,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.width(8.dp))
                                Text("Logout", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            // Quick Links
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOrdersClick,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Icon(Icons.Outlined.ReceiptLong, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Order History & Live Tracking (${state.visibleOrders.size})")
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(10.dp))
                                Text("Dark Theme", style = MaterialTheme.typography.titleSmall)
                            }
                            Switch(
                                checked = state.session.darkTheme,
                                onCheckedChange = onToggleDarkTheme,
                            )
                        }

                        Button(
                            onClick = onAdminPortalClick,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onBackground),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_admin_login_button"),
                        ) {
                            Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (state.isAdminLoggedIn) "Open Admin Dashboard" else "Store Owner Admin Login")
                        }
                    }
                }
            }
        }
    }
}
