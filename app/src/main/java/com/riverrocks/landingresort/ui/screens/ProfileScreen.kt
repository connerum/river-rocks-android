package com.riverrocks.landingresort.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.riverrocks.landingresort.data.models.*
import com.riverrocks.landingresort.ui.theme.*
import com.riverrocks.landingresort.viewmodel.ResortViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: ResortViewModel, modifier: Modifier = Modifier) {
    val user by viewModel.currentUser.collectAsState()
    val authError by viewModel.authError.collectAsState()
    val bracelets by viewModel.bracelets.collectAsState()
    val invoices by viewModel.invoices.collectAsState()
    var showEdit by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    if (user == null) {
        AuthenticationView(viewModel = viewModel, modifier = modifier, authError = authError)
        return
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardBackground),
                actions = { TextButton(onClick = { showEdit = true }) { Icon(Icons.Default.Edit, null); Spacer(Modifier.width(4.dp)); Text("Edit") } },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(PageBackground),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item { ProfileHeader(user!!) }
            item { SectionHeader("Membership") }
            item { MembershipCard(user!!) }
            item { SectionHeader("Stay Details") }
            item { StayDetailsCard(user!!) }
            if (user!!.familyMembers.isNotEmpty()) {
                item { SectionHeader("Family Members") }
                items(user!!.familyMembers, key = { it.id }) { FamilyMemberRow(it) }
            }
            if (bracelets.isNotEmpty()) {
                item { SectionHeader("SafetyLinq Bracelets") }
                items(bracelets, key = { it.id }) { BraceletProfileRow(it) }
            }
            if (user!!.paymentMethods.isNotEmpty()) {
                item { SectionHeader("Payment Methods") }
                items(user!!.paymentMethods, key = { it.id }) { PaymentMethodRow(it) }
                item { ListButton(Icons.Default.AddCircle, "Add Payment Method", DeepBlue) {} }
            }
            if (invoices.isNotEmpty()) {
                item { SectionHeader("Invoices") }
                items(invoices, key = { it.id }) { InvoiceRow(it) }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ListButton(Icons.Default.Logout, "Sign Out", ErrorRed) { viewModel.logout() }
                    ListButton(Icons.Default.Delete, "Delete Account", ErrorRed) { showDelete = true }
                }
            }
        }
    }

    if (showEdit) {
        EditProfileSheet(user = user!!, viewModel = viewModel, onDismiss = { showEdit = false })
    }
    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Delete Account") },
            text = { Text("This will permanently delete your account and all associated data. This action cannot be undone.") },
            confirmButton = { TextButton(onClick = { showDelete = false; viewModel.deleteAccount() }) { Text("Delete", color = ErrorRed) } },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun AuthenticationView(viewModel: ResortViewModel, modifier: Modifier, authError: String?) {
    var isRegister by remember { mutableStateOf(false) }
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var registerEmail by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var accessCode by remember { mutableStateOf("") }
    val isSubmitting by viewModel.isRestoringSession.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(DeepBlue.copy(alpha = 0.20f), RiverBlue.copy(alpha = 0.15f), Color.White)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Welcome to River Rocks Landing", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Sign in to manage your stay, passes, and reservations. Use the same credentials as the River Rocks website.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TertiaryBackground, RoundedCornerShape(10.dp))
                .padding(4.dp),
        ) {
            AuthModeButton("Log In", !isRegister, Modifier.weight(1f)) { isRegister = false }
            AuthModeButton("Create Account", isRegister, Modifier.weight(1f)) { isRegister = true }
        }
        IosCard {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (!isRegister) {
                    FormField("Email", loginEmail, "you@example.com") { loginEmail = it }
                    FormField("Password", loginPassword, "Password", true) { loginPassword = it }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FormField("First Name", firstName, "River", modifier = Modifier.weight(1f)) { firstName = it }
                        FormField("Last Name", lastName, "Guest", modifier = Modifier.weight(1f)) { lastName = it }
                    }
                    FormField("Username", username, "riverfan123") { username = it }
                    FormField("Email", registerEmail, "you@example.com") { registerEmail = it }
                    FormField("Phone Number (Optional)", phone, "(123) 456-7890") { phone = it }
                    FormField("Password", password, "Create a password", true) { password = it }
                    FormField("Confirm Password", confirm, "Confirm password", true) { confirm = it }
                    FormField("Access Code (Optional)", accessCode, "Access Code") { accessCode = it }
                }
                authError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodyMedium) }
                Button(
                    onClick = {
                        if (isRegister) {
                            viewModel.register(firstName, lastName, username, registerEmail, password, confirm, phone.ifBlank { null }, accessCode.ifBlank { null })
                        } else {
                            viewModel.login(loginEmail, loginPassword)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    enabled = !isSubmitting && if (isRegister) firstName.isNotBlank() && lastName.isNotBlank() && username.isNotBlank() && registerEmail.isNotBlank() && password.isNotBlank() && password == confirm else loginEmail.isNotBlank() && loginPassword.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                ) {
                    if (isSubmitting) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp) else Text(if (isRegister) "Create Account" else "Log In", fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = { isRegister = !isRegister }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(if (isRegister) "Already have an account? Log In" else "Need an account? Register")
                }
            }
        }
    }
}

@Composable
private fun AuthModeButton(title: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = if (selected) Color.White else Color.Transparent, contentColor = if (selected) DeepBlue else TextSecondary),
        elevation = null,
    ) { Text(title, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) }
}

@Composable
private fun FormField(label: String, value: String, placeholder: String, password: Boolean = false, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text(placeholder) },
            singleLine = true,
            visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = TertiaryBackground, unfocusedContainerColor = TertiaryBackground, focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent),
        )
    }
}

@Composable
private fun ProfileHeader(user: ResortUser) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.AccountCircle, contentDescription = null, tint = RiverBlue, modifier = Modifier.size(56.dp))
        Spacer(Modifier.width(16.dp))
        Column {
            Text(user.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(user.email, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            if (user.phone.isNotEmpty()) Text(user.phone, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun MembershipCard(user: ResortUser) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(listOf(DeepBlue, RiverBlue)), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(user.membershipTier.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                user.resortPassExpires?.let { Text("Expires ${dateText(it)}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.72f)) }
            }
            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = GoldAccent)
        }
        Divider(color = Color.White.copy(alpha = 0.3f))
        Text("Benefits", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.72f), fontWeight = FontWeight.SemiBold)
        user.membershipTier.benefits.forEach {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
            }
        }
    }
}

@Composable
private fun StayDetailsCard(user: ResortUser) {
    IosCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            user.checkInDate?.let { ProfileInfoRow(Icons.Default.ArrowCircleRight, "Check-in", dateText(it)) }
            user.checkOutDate?.let { ProfileInfoRow(Icons.Default.ArrowCircleLeft, "Check-out", dateText(it)) }
            ProfileInfoRow(Icons.Default.VerifiedUser, "Status", user.stayStatus.title, SuccessGreen)
        }
    }
}

@Composable
private fun FamilyMemberRow(member: FamilyMember) {
    IosCard {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleIcon(Icons.Default.Person, null, RiverBlue)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(member.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(member.relationship, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            if (member.braceletId != null) InfoLine(Icons.Default.Watch, "SafetyLinq", color = ForestGreen)
        }
    }
}

@Composable
private fun BraceletProfileRow(bracelet: SafetyLinqBracelet) {
    IosCard {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleIcon(Icons.Default.Watch, null, if (bracelet.isActive) ForestGreen else SlateGray)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(bracelet.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(bracelet.wearerName, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            InfoLine(Icons.Default.Battery5Bar, "${bracelet.batteryLevel}%", color = if (bracelet.batteryLevel < 20) ErrorRed else SuccessGreen)
        }
    }
}

@Composable
private fun PaymentMethodRow(method: PaymentMethod) {
    IosCard {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CreditCard, contentDescription = null, tint = DeepBlue)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("${method.type} •••• ${method.lastFour}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("Expires ${method.expiryDate}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            if (method.isDefault) ChipLabel("Default")
        }
    }
}

@Composable
private fun InvoiceRow(invoice: Invoice) {
    IosCard {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleIcon(invoiceIcon(invoice.category), null, DeepBlue)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(invoice.description, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Row {
                    ChipLabel(invoice.category.title)
                    Spacer(Modifier.width(8.dp))
                    Text(dateText(invoice.date), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(currency(invoice.amount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(if (invoice.isPaid) "Paid" else "Due", style = MaterialTheme.typography.labelSmall, color = if (invoice.isPaid) SuccessGreen else WarningOrange)
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, valueColor: Color = TextSecondary) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = DeepBlue)
        Spacer(Modifier.width(8.dp))
        Text(label)
        Spacer(Modifier.weight(1f))
        Text(value, color = valueColor, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = TextSecondary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 2.dp))
}

@Composable
private fun ChipLabel(title: String) {
    Text(title, style = MaterialTheme.typography.labelSmall, color = DeepBlue, modifier = Modifier.background(DeepBlue.copy(alpha = 0.10f), RoundedCornerShape(14.dp)).padding(horizontal = 8.dp, vertical = 3.dp))
}

@Composable
private fun ListButton(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, color: Color, onClick: () -> Unit) {
    IosCard {
        TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            Icon(icon, contentDescription = null, tint = color)
            Spacer(Modifier.width(10.dp))
            Text(title, color = color, modifier = Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileSheet(user: ResortUser, viewModel: ResortViewModel, onDismiss: () -> Unit) {
    var firstName by remember { mutableStateOf(user.firstName) }
    var lastName by remember { mutableStateOf(user.lastName) }
    var email by remember { mutableStateOf(user.email) }
    var phone by remember { mutableStateOf(user.phone) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Edit Profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            FormField("First Name", firstName, "First Name") { firstName = it }
            FormField("Last Name", lastName, "Last Name") { lastName = it }
            FormField("Email", email, "Email") { email = it }
            FormField("Phone", phone, "Phone") { phone = it }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(onClick = { viewModel.updateProfile(firstName, lastName, email, phone); onDismiss() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = DeepBlue)) { Text("Save") }
            }
        }
    }
}
