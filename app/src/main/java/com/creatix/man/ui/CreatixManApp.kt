package com.creatix.man.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.creatix.man.BuildConfig
import com.creatix.man.MainViewModel
import com.creatix.man.data.AnimationItem
import com.creatix.man.data.CatalogSnapshot
import com.creatix.man.data.UserSettings
import com.creatix.man.overlay.OverlayAnimationService
import com.creatix.man.overlay.OverlayPermissionManager
import com.creatix.man.share.ShareManager
import com.creatix.man.ui.theme.Cyan
import com.creatix.man.ui.theme.Magenta
import com.creatix.man.ui.theme.Muted
import com.creatix.man.ui.theme.PanelRaised
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

private object Routes {
    const val Gallery = "gallery"
    const val Settings = "settings"
    const val About = "about"
    const val Player = "player/{id}"
    const val Received = "received/{id}"
    const val Permission = "permission/{id}"

    fun player(id: String) = "player/$id"
    fun received(id: String) = "received/$id"
    fun permission(id: String) = "permission/$id"
}

@Composable
fun CreatixManApp(
    viewModel: MainViewModel,
    initialAnimationId: String?,
    incomingLinks: Flow<String>,
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val catalog by viewModel.catalog.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val notice by viewModel.notice.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(initialAnimationId) {
        initialAnimationId?.let { navController.navigate(Routes.received(it)) }
    }
    LaunchedEffect(incomingLinks) {
        incomingLinks.collectLatest { id ->
            navController.navigate(Routes.received(id)) { launchSingleTop = true }
        }
    }
    LaunchedEffect(notice) {
        notice?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearNotice()
        }
    }

    fun launchAnimation(id: String) {
        if (!settings.overlayEnabled || settings.reduceMotion) {
            navController.navigate(Routes.player(id))
        } else if (OverlayPermissionManager.canDraw(context)) {
            if (OverlayAnimationService.start(context, id)) {
                Toast.makeText(context, "CREATIX'MAN est lancé · bouton ARRÊTER toujours visible", Toast.LENGTH_LONG).show()
            }
        } else {
            navController.navigate(Routes.permission(id))
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent,
    ) { outerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Gallery,
            modifier = Modifier.padding(outerPadding),
        ) {
            composable(Routes.Gallery) {
                GalleryScreen(
                    catalog = catalog,
                    onPreview = { navController.navigate(Routes.player(it)) },
                    onLaunch = ::launchAnimation,
                    onShare = { ShareManager.share(context, it) },
                    onSettings = { navController.navigate(Routes.Settings) },
                    onAbout = { navController.navigate(Routes.About) },
                )
            }
            composable(
                route = Routes.Player,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val item = catalog.find(entry.arguments?.getString("id").orEmpty())
                if (item == null) LoadingOrMissingScreen(catalog.items.isEmpty()) { navController.popBackStack() }
                else AnimationPlayerScreen(item, settings.soundEnabled) { navController.popBackStack() }
            }
            composable(
                route = Routes.Received,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("id").orEmpty()
                ReceivedScreen(
                    animation = catalog.find(id),
                    loading = catalog.items.isEmpty(),
                    onBack = { navController.popBackStack() },
                    onPreview = { navController.navigate(Routes.player(id)) },
                    onLaunch = { launchAnimation(id) },
                )
            }
            composable(
                route = Routes.Permission,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("id").orEmpty()
                OverlayPermissionScreen(
                    onBack = { navController.popBackStack() },
                    onFallback = {
                        navController.navigate(Routes.player(id)) {
                            popUpTo(Routes.Gallery)
                        }
                    },
                    onGranted = {
                        if (OverlayAnimationService.start(context, id)) {
                            Toast.makeText(context, "Overlay autorisé et animation lancée", Toast.LENGTH_LONG).show()
                            navController.popBackStack(Routes.Gallery, inclusive = false)
                        }
                    },
                )
            }
            composable(Routes.Settings) {
                SettingsScreen(
                    settings = settings,
                    catalog = catalog,
                    onBack = { navController.popBackStack() },
                    onOverlayChanged = viewModel::setOverlayEnabled,
                    onSoundChanged = viewModel::setSoundEnabled,
                    onCalmModeChanged = viewModel::setReduceMotion,
                    onRefreshCatalog = viewModel::refreshCatalog,
                )
            }
            composable(Routes.About) {
                AboutScreen { navController.popBackStack() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GalleryScreen(
    catalog: CatalogSnapshot,
    onPreview: (String) -> Unit,
    onLaunch: (String) -> Unit,
    onShare: (AnimationItem) -> Unit,
    onSettings: () -> Unit,
    onAbout: () -> Unit,
) {
    RetroBackground(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            TopAppBar(
                title = {
                    Text("CREATIX'MAN", color = Cyan, fontWeight = FontWeight.Black)
                },
                actions = {
                    IconButton(onClick = onAbout) { Icon(Icons.Default.Info, "À propos") }
                    IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, "Paramètres") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    PixelFrame(Modifier.fillMaxWidth(), color = Magenta) {
                        Row(
                            Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            PixelStickman(canvasSize = 86.dp)
                            Column(Modifier.weight(1f)) {
                                Text("SCREENMATES RÉTRO", style = MaterialTheme.typography.titleLarge, color = Magenta)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Petit. Rétro. Imprévisible. Inoffensif. 👾",
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Choisis un sketch, regarde-le dans l'appli ou laisse CREATIX'MAN traverser ton écran.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Muted,
                                )
                            }
                        }
                    }
                }
                item {
                    Text(
                        "COLLECTION · ${catalog.items.count { it.available }}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Cyan,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                if (catalog.items.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Cyan)
                        }
                    }
                }
                items(catalog.items.filter { it.available }, key = { it.sketch.id }) { item ->
                    AnimationCard(item, onPreview, onLaunch, onShare)
                }
            }
        }
    }
}

@Composable
private fun AnimationCard(
    item: AnimationItem,
    onPreview: (String) -> Unit,
    onLaunch: (String) -> Unit,
    onShare: (AnimationItem) -> Unit,
) {
    val accent = Color(item.accentColorArgb)
    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.75f)),
        colors = CardDefaults.cardColors(containerColor = PanelRaised.copy(alpha = 0.94f)),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PixelStickman(color = accent, canvasSize = 68.dp)
                Column(Modifier.weight(1f).padding(start = 13.dp)) {
                    Text(item.sketch.name, style = MaterialTheme.typography.titleLarge, color = accent)
                    Text(
                        "${item.sketch.category} · ${formatDuration(item.sketch.durationMs)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Muted,
                    )
                }
            }
            Text(item.sketch.description, style = MaterialTheme.typography.bodyMedium)
            HorizontalDivider(color = accent.copy(alpha = 0.22f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onPreview(item.sketch.id) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Visibility, null, Modifier.size(18.dp))
                    Text(" APERÇU")
                }
                Button(
                    onClick = { onLaunch(item.sketch.id) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF070A12)),
                ) {
                    Icon(Icons.Default.PlayArrow, null, Modifier.size(19.dp))
                    Text(" LANCER")
                }
            }
            TextButton(onClick = { onShare(item) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Share, null, Modifier.size(18.dp))
                Text(" PARTAGER LE LIEN")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReceivedScreen(
    animation: AnimationItem?,
    loading: Boolean,
    onBack: () -> Unit,
    onPreview: () -> Unit,
    onLaunch: () -> Unit,
) {
    StandardScreen("CREATIX'MAN REÇU", onBack) {
        if (loading) {
            CircularProgressIndicator(color = Cyan)
            return@StandardScreen
        }
        if (animation == null || !animation.available) {
            Text("Ce CREATIX'MAN n'existe pas encore dans ton catalogue.", textAlign = TextAlign.Center)
            Text("Mets le catalogue à jour dans les paramètres puis réessaie.", color = Muted, textAlign = TextAlign.Center)
            return@StandardScreen
        }
        PixelFrame(Modifier.fillMaxWidth(), color = Magenta) {
            Column(
                Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("👾", style = MaterialTheme.typography.displaySmall)
                Text("Un CREATIX'MAN vient de t'être envoyé.", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Text(animation.sketch.name, style = MaterialTheme.typography.headlineMedium, color = Color(animation.accentColorArgb), textAlign = TextAlign.Center)
                Text(animation.sketch.description, color = Muted, textAlign = TextAlign.Center)
            }
        }
        Text(
            "Par sécurité, un lien reçu ne lance jamais l'overlay automatiquement.",
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
            textAlign = TextAlign.Center,
        )
        OutlinedButton(onClick = onPreview, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Visibility, null)
            Text(" VOIR L'APERÇU")
        }
        Button(onClick = onLaunch, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.PlayArrow, null)
            Text(" LANCER MOI-MÊME")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OverlayPermissionScreen(
    onBack: () -> Unit,
    onFallback: () -> Unit,
    onGranted: () -> Unit,
) {
    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        onGranted()
    }
    val overlayLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (OverlayPermissionManager.canDraw(context)) {
            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onGranted()
            }
        }
    }
    StandardScreen("AUTORISATION OVERLAY", onBack) {
        PixelStickman(canvasSize = 116.dp)
        Text("Afficher par-dessus les autres applis", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            "Android doit recevoir ton accord explicite. CREATIX'MAN n'essaie jamais de contourner ce réglage.",
            color = Muted,
            textAlign = TextAlign.Center,
        )
        PixelFrame(Modifier.fillMaxWidth(), color = Cyan) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("✓ Overlay transparent et temporaire")
                Text("✓ Aucun toucher intercepté sur le reste de l'écran")
                Text("✓ Bouton ARRÊTER toujours visible")
                Text("✓ Notification avec arrêt immédiat")
            }
        }
        Button(
            onClick = { overlayLauncher.launch(OverlayPermissionManager.settingsIntent(context)) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("OUVRIR LE RÉGLAGE ANDROID")
        }
        OutlinedButton(onClick = onFallback, modifier = Modifier.fillMaxWidth()) {
            Text("UTILISER L'APERÇU SANS OVERLAY")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(
    settings: UserSettings,
    catalog: CatalogSnapshot,
    onBack: () -> Unit,
    onOverlayChanged: (Boolean) -> Unit,
    onSoundChanged: (Boolean) -> Unit,
    onCalmModeChanged: (Boolean) -> Unit,
    onRefreshCatalog: () -> Unit,
) {
    val context = LocalContext.current
    var overlayGranted by remember { mutableStateOf(OverlayPermissionManager.canDraw(context)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        overlayGranted = OverlayPermissionManager.canDraw(context)
    }
    StandardScreen("PARAMÈTRES", onBack) {
        SettingSwitch(
            title = "Animations au-dessus des applis",
            description = "Utilise l'overlay uniquement après ton autorisation Android.",
            checked = settings.overlayEnabled,
            onCheckedChange = onOverlayChanged,
        )
        SettingSwitch(
            title = "Sons rétro",
            description = "Petits bips synthétiques, sans fichier audio téléchargé.",
            checked = settings.soundEnabled,
            onCheckedChange = onSoundChanged,
        )
        SettingSwitch(
            title = "Mode calme",
            description = "Garde les animations dans l'application et évite les overlays.",
            checked = settings.reduceMotion,
            onCheckedChange = onCalmModeChanged,
        )
        PixelFrame(Modifier.fillMaxWidth(), if (overlayGranted) Cyan else Magenta) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (overlayGranted) "OVERLAY · AUTORISÉ" else "OVERLAY · NON AUTORISÉ", fontWeight = FontWeight.Bold)
                Text(
                    if (overlayGranted) "Tu peux retirer cette autorisation quand tu veux dans Android."
                    else "Le mode aperçu reste disponible sans cette autorisation.",
                    color = Muted,
                )
                OutlinedButton(onClick = { launcher.launch(OverlayPermissionManager.settingsIntent(context)) }) {
                    Text("GÉRER L'AUTORISATION")
                }
            }
        }
        PixelFrame(Modifier.fillMaxWidth(), color = Cyan) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("CATALOGUE · v${catalog.catalogVersion}", fontWeight = FontWeight.Bold)
                Text("${catalog.items.size} animations · source ${catalog.source.name.lowercase()}", color = Muted)
                OutlinedButton(onClick = onRefreshCatalog) {
                    Icon(Icons.Default.Refresh, null)
                    Text(" VÉRIFIER MAINTENANT")
                }
            }
        }
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = Muted)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun AboutScreen(onBack: () -> Unit) {
    StandardScreen("À PROPOS", onBack) {
        PixelStickman(canvasSize = 126.dp)
        Text("CREATIX'MAN", style = MaterialTheme.typography.headlineMedium, color = Cyan)
        AssistChip(onClick = {}, label = { Text("VERSION ${BuildConfig.VERSION_NAME}") })
        Text(
            "Une collection de screenmates rétro inspirée des desktop toys, du pixel art et des petits programmes humoristiques des années 1995–2005.",
            textAlign = TextAlign.Center,
        )
        PixelFrame(Modifier.fillMaxWidth(), color = Magenta) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("INOFFENSIF PAR CONCEPTION", fontWeight = FontWeight.Bold, color = Magenta)
                Text("Aucun fichier supprimé ou modifié.")
                Text("Aucune saisie ni donnée personnelle interceptée.")
                Text("Aucun code téléchargé puis exécuté.")
                Text("Aucune installation silencieuse.")
                Text("Chaque overlay peut être arrêté immédiatement.")
            }
        }
        Text("CR3@TIX — De l'imagination à la conception", color = Muted, textAlign = TextAlign.Center)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StandardScreen(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    RetroBackground(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            TopAppBar(
                title = { Text(title, color = Cyan) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Retour") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item { Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) { content() } }
            }
        }
    }
}

@Composable
private fun LoadingOrMissingScreen(loading: Boolean, onBack: () -> Unit) {
    StandardScreen("ANIMATION", onBack) {
        if (loading) CircularProgressIndicator(color = Cyan)
        else Text("Animation introuvable ou incompatible avec cette version.", textAlign = TextAlign.Center)
    }
}

private fun formatDuration(durationMs: Long): String {
    val seconds = (durationMs / 1_000L).coerceAtLeast(1L)
    return "≈ ${seconds}s"
}
