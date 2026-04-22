package com.example.a211958_adamfitri_drnazatul_lab4

import android.content.Context // NEW IMPORT FOR STEP 6
import android.content.Intent // NEW IMPORT FOR STEP 6
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext // NEW IMPORT FOR STEP 6
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState // NEW IMPORT FOR STEP 7
import androidx.navigation.compose.rememberNavController

import com.example.a211958_adamfitri_drnazatul_lab4.ui.theme.AppTheme

// ==========================================
// 1. THE ROUTES (UPDATED FOR STEP 7)
// Added title parameters just like the Cupcake lab!
// ==========================================
enum class SewaAduScreen(val title: String) {
    Dashboard("Halaman Utama"),
    ReportForm("Borang Aduan Baru"),
    TicketDetails("Maklumat Tiket")
}

// ==========================================
// 2. THE MAIN ACTIVITY
// ==========================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme(dynamicColor = false) {
                SewaAduApp()
            }
        }
    }
}

// ==========================================
// NEW: APP BAR COMPOSABLE (STEP 7)
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SewaAduAppBar(
    currentScreen: SewaAduScreen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text(currentScreen.title) },
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Kembali"
                    )
                }
            }
        }
    )
}

// ==========================================
// NEW: SHARE INTENT FUNCTION (STEP 6)
// ==========================================
private fun shareAduan(context: Context, subject: String, summary: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    context.startActivity(
        Intent.createChooser(
            intent,
            "Kongsi Aduan Sewa"
        )
    )
}

// ==========================================
// 3. THE NAV-HOST (UPDATED FOR STEP 7)
// ==========================================
@Composable
fun SewaAduApp(
    viewModel: SewaAduViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val currentAduan = viewModel.currentAduan

    // STEP 7: Get the current back stack entry to determine current screen
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = SewaAduScreen.valueOf(
        backStackEntry?.destination?.route ?: SewaAduScreen.Dashboard.name
    )

    fun cancelAndGoHome() {
        viewModel.resetAduan()
        navController.popBackStack(SewaAduScreen.Dashboard.name, inclusive = false)
    }

    // STEP 7: Wrapped the NavHost inside a Scaffold to display the TopAppBar
    Scaffold(
        topBar = {
            SewaAduAppBar(
                currentScreen = currentScreen,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.navigateUp() }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = SewaAduScreen.Dashboard.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = SewaAduScreen.Dashboard.name) {
                HomeDashboardScreen(
                    aduanList = viewModel.aduanList,
                    onNewReportClicked = { navController.navigate(SewaAduScreen.ReportForm.name) }
                )
            }

            composable(route = SewaAduScreen.ReportForm.name) {
                ReportFormScreen(
                    currentPremise = currentAduan.premiseName,
                    currentRent = currentAduan.newRentAmount,
                    onPremiseChanged = { viewModel.updatePremiseName(it) },
                    onRentChanged = { viewModel.updateRentAmount(it) },
                    onSubmitClicked = {
                        viewModel.saveAduan()
                        navController.navigate(SewaAduScreen.TicketDetails.name)
                    },
                    onCancelClicked = { cancelAndGoHome() }
                )
            }

            composable(route = SewaAduScreen.TicketDetails.name) {
                // STEP 6: Get Context and set up share strings
                val context = LocalContext.current
                val shareSubject = "Aduan Sewa: ${currentAduan.premiseName}"
                val shareSummary = "Saya telah melaporkan aduan sewa untuk premis ${currentAduan.premiseName} dengan harga RM ${currentAduan.newRentAmount}."

                TicketDetailScreen(
                    aduanRecord = currentAduan,
                    onBackToHomeClicked = { cancelAndGoHome() },
                    onShareButtonClicked = { shareAduan(context, shareSubject, shareSummary) } // Passed to UI
                )
            }
        }
    }
}

// ==========================================
// 4. THE SCREENS
// ==========================================

@Composable
fun HomeDashboardScreen(
    aduanList: List<AduanRecord>,
    onNewReportClicked: () -> Unit
) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Row 1: Header (Unchanged)
            Row(
                modifier = Modifier.padding(bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(50.dp)) {
                    Image(painter = painterResource(id = R.drawable.gambar), contentDescription = "Avatar", contentScale = ContentScale.Crop, modifier = Modifier.clip(CircleShape))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "Selamat Datang", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "Adam", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
                    Text(text = "A211958", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Status Card (Unchanged)
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = stringResource(R.string.baris_dua), style = MaterialTheme.typography.displayMedium)
                }
            }

            // Row 3: Section Title (Unchanged)
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.baris_tiga), style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
                Text(text = "Lihat Semua >>", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary)
            }

            // Row 4: The Scrollable List of Reports!
            if (aduanList.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), contentAlignment = Alignment.Center) {
                    Text(text = "Tiada aduan direkodkan.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.weight(1f))
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(aduanList) { record ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = record.premiseName, style = MaterialTheme.typography.labelSmall)
                                    Text(text = "RM ${record.newRentAmount}", style = MaterialTheme.typography.bodyMedium)
                                }
                                Icon(Icons.Default.CheckCircle, contentDescription = "Selesai", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            // Row 5: Bottom Navigation Bar (Unchanged)
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Home, contentDescription = "Home", tint = MaterialTheme.colorScheme.primary)
                            Text(text = stringResource(R.string.baris_lima_A), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Semak")
                            Text(text = stringResource(R.string.baris_lima_B), style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Person, contentDescription = "Profil")
                            Text(text = stringResource(R.string.baris_lima_C), style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Settings, contentDescription = "Tetapan")
                            Text(text = stringResource(R.string.baris_lima_D), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                FloatingActionButton(onClick = onNewReportClicked, modifier = Modifier.align(Alignment.TopCenter).offset(y = (-20).dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(30.dp))
                }
            }
        }
    }
}

@Composable
fun ReportFormScreen(
    currentPremise: String,
    currentRent: String,
    onPremiseChanged: (String) -> Unit,
    onRentChanged: (String) -> Unit,
    onSubmitClicked: () -> Unit,
    onCancelClicked: () -> Unit
) {
    Scaffold { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(16.dp).fillMaxSize()) {
            Spacer(modifier = Modifier.height(32.dp))
            Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Borang Aduan Baru", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = currentPremise,
                        onValueChange = onPremiseChanged,
                        label = { Text("Nama Premis/Pemilik") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = currentRent,
                        onValueChange = onRentChanged,
                        label = { Text("Harga Sewa Baru (RM)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onCancelClicked, modifier = Modifier.weight(1f)) { Text("Batal") }
                        Button(onClick = onSubmitClicked, modifier = Modifier.weight(1f)) { Text("Hantar") }
                    }
                }
            }
        }
    }
}

@Composable
fun TicketDetailScreen(
    aduanRecord: AduanRecord,
    onBackToHomeClicked: () -> Unit,
    onShareButtonClicked: () -> Unit // NEW PARAMETER FOR STEP 6
) {
    Scaffold { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(16.dp).fillMaxSize()) {
            Spacer(modifier = Modifier.height(32.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tiket Aduan Berjaya Dimuat Naik!", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Nama Premis: ${aduanRecord.premiseName}", style = MaterialTheme.typography.bodyLarge)
                    Text("Sewa Dilaporkan: RM ${aduanRecord.newRentAmount}", style = MaterialTheme.typography.bodyLarge)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            // STEP 6: Added the Share Button
            OutlinedButton(onClick = onShareButtonClicked, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Share, contentDescription = "Kongsi", modifier = Modifier.padding(end = 8.dp))
                Text("Kongsi Aduan")
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onBackToHomeClicked, modifier = Modifier.fillMaxWidth()) {
                Text("Kembali ke Halaman Utama")
            }
        }
    }
}