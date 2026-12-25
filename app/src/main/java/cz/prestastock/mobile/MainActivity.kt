package cz.prestastock.mobile

import android.content.res.Configuration
import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Build
import android.content.pm.PackageManager
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.provider.OpenableColumns
import android.os.Bundle
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.media.AudioAttributes
import android.view.HapticFeedbackConstants
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.camera2.interop.Camera2Interop
import androidx.camera.core.FocusMeteringAction
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.camera.view.transform.CoordinateTransform
import androidx.camera.view.transform.ImageProxyTransformFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect as ComposeRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStream
import java.io.ByteArrayOutputStream
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.Executors
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

private const val GANZO_API_URL = "https://www.ganzo.cz/module/ganzoinventory/api"
private const val SRM_API_URL = "https://srmknives.cz/module/srminventory/api"
private const val PREFS = "prestastockmobile"
private const val PREF_API_URL = "api_url"
private const val PREF_API_TOKEN = "api_token"
private const val PREF_SCAN_MODE = "scan_mode"
private const val PREF_MANUAL_EAN_CONFIRM = "manual_ean_confirm"
private const val PREF_DUPLICATE_DELAY = "duplicate_delay"
private const val PREF_SINGLE_DELAY = "single_delay"
private const val PREF_SCANNER_HEIGHT = "scanner_height"
private const val PREF_TTS_ENABLED = "tts_enabled"
private const val PREF_TORCH_ENABLED = "torch_enabled"
private const val PREF_VIBRATION_MS = "vibration_ms"
private const val PREF_GLOVE_MODE = "glove_mode"
private const val PREF_QUICK_INVENTORY = "quick_inventory"
private const val PREF_DARK_THEME = "dark_theme"
private const val PREF_LANGUAGE_EN = "language_en"
private const val PREF_CATALOG_JSON = "catalog_json"
private const val PREF_CATALOG_SYNCED_AT = "catalog_synced_at"
private const val PREF_DRAFT_TITLE = "draft_title"
private const val PREF_DRAFT_ROWS = "draft_rows"
private const val PREF_DRAFT_SCAN_HISTORY = "draft_scan_history"
private const val PREF_SRM_COLOR_CACHE = "srm_color_cache_v3"

enum class BrandProfile(val id: String, val displayName: String, val site: String, val defaultApiUrl: String) {
    GANZO("ganzo", "GANZO", "ganzo.cz", GANZO_API_URL),
    SRM("srm", "SRM", "srmknives.cz", SRM_API_URL)
}

enum class ScanMode { CONTINUOUS, SINGLE }
enum class ManualEanConfirm { AUTOMATIC, TAP }
enum class MainTab { SCAN, ITEMS, RECOGNIZE, SETTINGS }
enum class ScannerOverlayState { SEARCHING, SUCCESS, ERROR }

data class ConfirmedScan(val ean: String, val name: String, val reference: String, val imageUrl: String, val price: Double, val currency: String)
data class FailedScan(val detectedEan: String, val error: String)
data class ProductMatch(val ean: String, val name: String, val reference: String, val imageUrl: String, val price: Double, val currency: String)
private data class BatchFoundItem(val item: ConfirmedScan, val quantity: Int)
private data class PhotoBarcodeHit(val ean: String, val cx: Float, val cy: Float)
data class InventoryItem(val ean: String, val name: String, val reference: String, val quantity: Int, val imageUrl: String, val price: Double, val currency: String)
data class ApiLookupResult(val product: ProductMatch? = null, val error: String? = null)
data class CatalogProduct(
    val ean: String,
    val name: String,
    val reference: String,
    val internalCode: String,
    val imageUrl: String,
    val price: Double,
    val currency: String,
    val quantity: Int,
    val productUrl: String
)
data class CatalogResult(val products: List<CatalogProduct> = emptyList(), val error: String? = null)
data class TrackedBarcode(val box: RectF)
data class ScanFeedback(val title: String, val subtitle: String, val success: Boolean, val imageUrl: String = "", val quantity: Int = 0)
data class ScanHistoryEntry(val ean: String, val name: String, val reference: String, val imageUrl: String, val scannedAt: Long)


private object UiLanguage {
    @Volatile var english: Boolean = false
}

private fun tr(text: String): String {
    if (!UiLanguage.english) return text
    val leading = text.takeWhile { it.isWhitespace() }
    val trailing = text.takeLastWhile { it.isWhitespace() }
    val core = text.trim()
    val exact = mapOf(
        "PrestaStockMobile" to "PrestaStockMobile",
        "Co spravujeme?" to "What do we manage?",
        "Vyberte značku pro inventuru" to "Choose a brand for inventory",
        "Spravujeme Ganzo" to "Manage Ganzo",
        "Spravujeme SRM" to "Manage SRM",
        "Aktuální značka" to "Current brand",
        "Změnit značku" to "Change brand",
        "Databáze značek jsou oddělené." to "Brand databases are kept separate.",
        "Oddělené databáze" to "Separate databases",
        "Synchronizace" to "Synchronization",
        "Inventura" to "Inventory",
        "Inventura nožů GANZO" to "GANZO knife inventory",
        "Inventura nožů SRM" to "SRM knife inventory",
        "Červená inventura" to "Red inventory",
        "Modrá inventura" to "Blue inventory",
        "VYBRAT GANZO  ›" to "SELECT GANZO  ›",
        "VYBRAT SRM  ›" to "SELECT SRM  ›",
        "Aktivní" to "Active",
        "Ukončit skenování EAN" to "Stop EAN scanning",
        "Skenovat EAN" to "Scan EAN",
        "Synchronizuji…" to "Synchronizing…",
        "Synchronizovat katalog" to "Synchronize catalog",
        "Analyzuji…" to "Analyzing…",
        "Hledat podle fotografie" to "Search by photo",
        "Není skladem" to "Out of stock",
        "Synchronizovat" to "Synchronize",
        "Načíst QR" to "Scan QR",
        "Zavřít QR" to "Close QR",
        "Přidat počet kusů" to "Quantity to add",
        "Nepřipojeno" to "Not connected",
        "Ukončit" to "Stop",
        "Zapnout LED" to "Turn on LED",
        "Vypnout LED" to "Turn off LED",
        "Načíst QR" to "Scan QR",
        "Zavřít QR" to "Close QR",
        "Odebrat poslední položku" to "Remove last item",
        "Výběr EAN automaticky" to "Automatic EAN selection",
        "Klepnutím do okna načíst EAN" to "Tap the scan area to read EAN",
        "Nalezené položky" to "Found items",
        "Hledám EAN kódy v celé fotografii i ve zvětšených výřezech…" to "Searching for EAN codes in the full photo and enlarged crops…",
        "Interní kód" to "Internal code",
        "Cena" to "Price",
        "Skladem" to "In stock",
        "Přidáno" to "Added",
        "Foto" to "Photo",
        "LED" to "LED",
        "ZOOM" to "ZOOM",
        "Režim skenování" to "Scanning mode",
        "Režimy skenování" to "Scanning modes",
        "Ruční" to "Manual",
        "Ruční skenování" to "Manual scanning",
        "Kontinuální" to "Continuous",
        "Kontinuální skenování" to "Continuous scanning",
        "Rychlá" to "Quick",
        "Rychlá inventura" to "Quick inventory",
        "Klepnutím" to "Tap to confirm",
        "Automaticky" to "Automatic",
        "Spustit skenování" to "Start scanning",
        "Zadat ručně jiný kód" to "Enter another code manually",
        "Skenovat z fotografie" to "Scan from photo",
        "Najdi položku" to "Find item",
        "Zadat ručně EAN" to "Enter EAN manually",
        "Zadat EAN ručně" to "Enter EAN manually",
        "Zadat položku ručně" to "Enter item manually",
        "Položky" to "Items",
        "Skenovat" to "Scan",
        "Nastavení" to "Settings",
        "Export" to "Export",
        "Název inventury" to "Inventory name",
        "Název" to "Name",
        "EAN" to "EAN",
        "Interní / dodavatelský kód" to "Internal / supplier code",
        "Najdi" to "Search",
        "Detail" to "Detail",
        "Vložit" to "Insert",
        "Přidat" to "Add",
        "Přidat kus" to "Add one",
        "Přidat do inventury" to "Add to inventory",
        "Přidat vše" to "Add all",
        "Ignorovat" to "Ignore",
        "Zrušit" to "Cancel",
        "Zavřít" to "Close",
        "Zpět" to "Back",
        "Uložit" to "Save",
        "Vymazat inventuru" to "Clear inventory",
        "Galerie" to "Gallery",
        "Vyfotit" to "Take photo",
        "Povolit fotoaparát" to "Allow camera",
        "Pro fotografování povolte přístup k fotoaparátu." to "Allow camera access to take photos.",
        "Pro použití lupy povolte přístup k fotoaparátu." to "Allow camera access to use the magnifier.",
        "Pro skenování povolte přístup k fotoaparátu." to "Allow camera access for scanning.",
        "Propojení s PrestaShopem" to "PrestaShop connection",
        "API adresa" to "API address",
        "Přístupový token" to "Access token",
        "Hlasová odezva" to "Voice feedback",
        "Skladník v rukavicích" to "Glove mode",
        "Větší ovládací prvky při skenování a ručním zadávání." to "Larger controls for scanning and manual entry.",
        "Výběr EAN automaticky" to "Automatic EAN selection",
        "Výběr EAN ručně – klepnutím do okna" to "Manual EAN selection – tap the scan area",
        "EAN lze načíst automaticky po zaměření, nebo až po klepnutí do skenovacího okna." to "EAN can be read automatically after aiming, or only after tapping the scan area.",
        "EAN se načte automaticky a po nastavené prodlevě se hledá další kód." to "EAN is read automatically and the next code is searched after the configured delay.",
        "Bez potvrzovacího proužku a dialogů; pouze pípnutí, vibrace a zvýšení počtu." to "No confirmation banner or dialogs; only beep, vibration and quantity increase.",
        "Délka vibrace" to "Vibration duration",
        "0 ms = vibrace vypnuta" to "0 ms = vibration off",
        "Databáze nožů" to "Knife database",
        "Poslední synchronizace" to "Last sync",
        "Katalog ještě nebyl synchronizován." to "Catalog has not been synchronized yet.",
        "Vzhled" to "Appearance",
        "Světlý vzhled" to "Light theme",
        "Tmavý vzhled" to "Dark theme",
        "Přepínání světlého a tmavého motivu aplikace." to "Switch between light and dark app themes.",
        "Jazyk" to "Language",
        "Čeština" to "Czech",
        "Angličtina" to "English",
        "O aplikaci" to "About",
        "Poslední skenování" to "Recent scans",
        "Vymazat poslední" to "Delete latest",
        "Vrátit mazání" to "Undo delete",
        "Hledej" to "Search",
        "Typ nože, model nebo kód" to "Knife type, model or code",
        "Odebrat kus" to "Remove one",
        "↶ Odebrat poslední položku" to "↶ Remove last item",
        "EAN úspěšně načten" to "EAN successfully scanned",
        "EAN nebyl nalezen" to "EAN not found",
        "Nalezené položky" to "Found items",
        "Analyzuji fotografii" to "Analyzing photo",
        "Hledám EAN kódy v celé fotografii i ve zvětšených výřezech…" to "Searching for EAN codes in the full photo and enlarged crops…",
        "Čitelné EAN" to "Readable EAN",
        "Otevřít na ganzo.cz" to "Open on ganzo.cz",
        "Klepnutím na fotografii otevřít produkt" to "Tap the photo to open the product",
        "Název, model, interní kód nebo EAN" to "Name, model, internal code or EAN",
        "Vyhledejte podle názvu, interního kódu, EAN nebo fotografie." to "Search by name, internal code, EAN or photo.",
        "Zadejte alespoň 3 znaky." to "Enter at least 3 characters.",
        "Zadejte název položky a interní, dodavatelský nebo skladový kód, například 576-231." to "Enter the item name and internal, supplier or stock code, for example 576-231.",
        "Lupa – zadání jiného kódu" to "Magnifier – enter another code",
        "Podle zvětšeného obrazu opište název a interní, dodavatelský nebo skladový kód." to "Use the magnified image to enter the name and internal, supplier or stock code.",
        "Otevřít fotoaparát s lupou (3×)" to "Open camera with magnifier (3×)",
        "Výběr EAN automaticky" to "Automatic EAN selection",
        "Připraveno" to "Ready",
        "Připraveno na další položku" to "Ready for next item",
        "Skenování ukončeno" to "Scanning stopped",
        "Položka byla ignorována" to "Item ignored",
        "EAN byl ignorován" to "EAN ignored",
        "Nejprve načtěte QR kód z modulu." to "First scan the QR code from the module.",
        "Na fotografii nebyl nalezen žádný EAN kód." to "No EAN code was found in the photo.",
        "Excel byl uložen." to "Excel file saved.",
        "LED osvětlení se nepodařilo zapnout." to "Could not turn on the LED light.",
        "Propojení bylo načteno z QR kódu." to "Connection loaded from QR code.",
        "Vyhledat" to "Search",
        "Hledám…" to "Searching…",
        "Nenalezeno" to "Not found",
        "ks celkem" to "pcs total",
        "položek" to "items"
    )
    exact[core]?.let { return leading + it + trailing }
    val translated = when {
        core.startsWith("Čitelné EAN: ") -> "Readable EAN: " + core.substringAfter(": ")
        core.startsWith("Export se nezdařil: ") -> "Export failed: " + core.substringAfter(": ")
        core.startsWith("Fotografování selhalo: ") -> "Taking photo failed: " + core.substringAfter(": ")
        core.startsWith("Délka vibrace: ") -> "Vibration duration: " + core.substringAfter(": ")
        core.startsWith("Prodleva mezi skeny: ") -> "Delay between scans: " + core.substringAfter(": ")
        core.startsWith("Prodleva po potvrzení: ") -> "Delay after confirmation: " + core.substringAfter(": ")
        core.startsWith("Celkem k přidání: ") -> "Total to add: " + core.substringAfter(": ")
        core.startsWith("Nenalezeno v databázi: ") -> "Not found in database: " + core.substringAfter(": ")
        core.startsWith("Poslední synchronizace: ") -> "Last sync: " + core.substringAfter(": ").replace(" produktů", " products")
        core.startsWith("EAN: ") -> core
        core.startsWith("Kód: ") -> "Code: " + core.substringAfter(": ")
        core.startsWith("Interní kód: ") -> "Internal code: " + core.substringAfter(": ")
        core.startsWith("Celkem: ") -> "Total: " + core.substringAfter(": ").replace(" ks", " pcs")
        core.startsWith("Skladem: ") -> "In stock: " + core.substringAfter(": ").replace(" ks", " pcs")
        core.endsWith(" produktů") -> core.removeSuffix(" produktů") + " products"
        core.contains(" produktů • ") -> core.replace(" produktů", " products")
        core.startsWith("Přidáno: ") -> "Added: " + core.substringAfter(": ")
        core.startsWith("Nalezeno: ") -> "Found: " + core.substringAfter(": ")
        core.startsWith("Načítám EAN ") -> "Loading EAN " + core.substringAfter("Načítám EAN ")
        core.startsWith("Další sken za ") -> "Next scan in " + core.substringAfter("Další sken za ")
        core.startsWith("Vráceno zpět: ") -> "Reverted: " + core.substringAfter(": ")
        core.startsWith("Z fotografie nalezeno ") -> core.replace("Z fotografie nalezeno ", "Found ").replace(" čárových kódů. Zkontrolujte výsledek.", " barcodes in the photo. Check the result.")
        core.startsWith("Z fotografie přidáno ") -> core.replace("Z fotografie přidáno ", "Added ").replace(" ks.", " pcs from photo.")
        core.contains(" položek  •  ") -> core.replace(" položek", " items").replace(" ks", " pcs")
        core.endsWith(" ks") -> core.removeSuffix(" ks") + " pcs"
        else -> core
    }
    return leading + translated + trailing
}

private val PrestastockPurple = Color(0xFF5636A8)
private val PrestastockPurpleDark = Color(0xFF3D247D)
private val PrestastockPurpleSoft = Color(0xFFEDE7F8)
private val PrestastockBackground = Color(0xFFFAF8FC)
private val PrestastockSuccess = Color(0xFF138A55)
private val PrestastockError = Color(0xFFC62828)

private val GanzoRed = Color(0xFFE31B23)
private val GanzoRedDark = Color(0xFF7D0B0F)
private val GanzoRedSoft = Color(0xFFFFE6E7)
private val SrmBlue = Color(0xFF1473E6)
private val SrmBlueDark = Color(0xFF073B7A)
private val SrmBlueSoft = Color(0xFFE5F0FF)

private fun brandAccentColor(brand: BrandProfile): Color = if (brand == BrandProfile.GANZO) GanzoRed else SrmBlue
private fun brandDarkColor(brand: BrandProfile): Color = if (brand == BrandProfile.GANZO) GanzoRedDark else SrmBlueDark
private fun brandSoftColor(brand: BrandProfile): Color = if (brand == BrandProfile.GANZO) GanzoRedSoft else SrmBlueSoft

private val PrestastockColorScheme = lightColorScheme(
    primary = PrestastockPurple,
    onPrimary = Color.White,
    primaryContainer = PrestastockPurpleSoft,
    onPrimaryContainer = PrestastockPurpleDark,
    secondary = Color(0xFF6E5A9A),
    background = PrestastockBackground,
    surface = Color.White,
    surfaceVariant = Color(0xFFF3F0F7),
    outline = Color(0xFFD5CEDF),
    error = PrestastockError
)

private val PrestastockDarkColorScheme = darkColorScheme(
    primary = Color(0xFFCDBDFF),
    onPrimary = Color(0xFF2A125E),
    primaryContainer = Color(0xFF49318B),
    onPrimaryContainer = Color(0xFFE8DFFF),
    secondary = Color(0xFFCAB8F3),
    background = Color(0xFF121016),
    surface = Color(0xFF1B1820),
    surfaceVariant = Color(0xFF2A2530),
    outline = Color(0xFF8E8797),
    error = Color(0xFFFFB4AB)
)

private val GanzoLightColorScheme = lightColorScheme(
    primary = GanzoRed, onPrimary = Color.White,
    primaryContainer = GanzoRedSoft, onPrimaryContainer = GanzoRedDark,
    secondary = Color(0xFF8E3A3D), background = Color(0xFFFFF9F9),
    surface = Color.White, surfaceVariant = Color(0xFFFFF0F0),
    outline = Color(0xFFD9B9BA), error = PrestastockError
)

private val GanzoDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF5A60), onPrimary = Color(0xFF3A0003),
    primaryContainer = Color(0xFF6B0D11), onPrimaryContainer = Color(0xFFFFDADB),
    secondary = Color(0xFFFFB3B5), background = Color(0xFF0C0909),
    surface = Color(0xFF171212), surfaceVariant = Color(0xFF2A2020),
    outline = Color(0xFF9D8586), error = Color(0xFFFFB4AB)
)

private val SrmLightColorScheme = lightColorScheme(
    primary = SrmBlue, onPrimary = Color.White,
    primaryContainer = SrmBlueSoft, onPrimaryContainer = SrmBlueDark,
    secondary = Color(0xFF3E6591), background = Color(0xFFF8FAFF),
    surface = Color.White, surfaceVariant = Color(0xFFEDF4FF),
    outline = Color(0xFFB9C9DC), error = PrestastockError
)

private val SrmDarkColorScheme = darkColorScheme(
    primary = Color(0xFF65A6FF), onPrimary = Color(0xFF001B3E),
    primaryContainer = Color(0xFF0A3C78), onPrimaryContainer = Color(0xFFD8E8FF),
    secondary = Color(0xFFA8C8F0), background = Color(0xFF070A0F),
    surface = Color(0xFF10161D), surfaceVariant = Color(0xFF1B2734),
    outline = Color(0xFF7D8C9D), error = Color(0xFFFFB4AB)
)

private fun colorSchemeFor(brand: BrandProfile?, darkTheme: Boolean) = when (brand) {
    BrandProfile.GANZO -> if (darkTheme) GanzoDarkColorScheme else GanzoLightColorScheme
    BrandProfile.SRM -> if (darkTheme) SrmDarkColorScheme else SrmLightColorScheme
    null -> PrestastockDarkColorScheme
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PrestaStockRoot() }
    }
}

@Composable
private fun PrestaStockRoot() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var darkTheme by remember { mutableStateOf(prefs.getBoolean(PREF_DARK_THEME, false)) }
    var english by remember { mutableStateOf(prefs.getBoolean(PREF_LANGUAGE_EN, false)) }
    // Obnovit značku synchronně ještě před prvním vykreslením.
    // Tím při otočení telefonu nevznikne mezistav s úvodní obrazovkou.
    var selectedBrand by remember {
        mutableStateOf<BrandProfile?>(
            prefs.getString("selected_brand_id", null)
                ?.let { savedId -> BrandProfile.entries.firstOrNull { it.id == savedId } }
        )
    }
    UiLanguage.english = english
    val updateScope = rememberCoroutineScope()
    var availableUpdate by remember { mutableStateOf<AppUpdate?>(null) }
    var updateMessage by remember { mutableStateOf<String?>(null) }
    var checkingUpdate by remember { mutableStateOf(false) }
    fun checkForUpdate(manual: Boolean) {
        if (checkingUpdate) return
        checkingUpdate = true
        updateScope.launch {
            try {
                val result = GitHubUpdates.check()
                if (result != null && (manual || GitHubUpdates.dismissedVersion != result.version)) {
                    availableUpdate = result
                } else if (manual) {
                    updateMessage = if (english) "You have the latest version." else "Máte nejnovější verzi aplikace."
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (manual) updateMessage = if (english) "Update check failed. Try again later." else "Kontrola aktualizací se nezdařila. Zkuste to později."
            } finally {
                checkingUpdate = false
            }
        }
    }
    LaunchedEffect(Unit) { checkForUpdate(false) }
    MaterialTheme(colorScheme = colorSchemeFor(selectedBrand, darkTheme)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val brand = selectedBrand
            if (brand == null) {
                BrandSelector(onSelect = { selected ->
                    selectedBrand = selected
                    prefs.edit().putString("selected_brand_id", selected.id).apply()
                })
            } else {
                key(brand.id) {
                    InventoryApp(
                        brand = brand,
                        onChangeBrand = {
                            selectedBrand = null
                            prefs.edit().remove("selected_brand_id").apply()
                        },
                        darkTheme = darkTheme,
                        onDarkThemeChange = { enabled ->
                            darkTheme = enabled
                            prefs.edit().putBoolean(PREF_DARK_THEME, enabled).apply()
                        },
                        english = english,
                        checkingUpdate = checkingUpdate,
                        onCheckUpdate = { checkForUpdate(true) },
                        onLanguageChange = { enabled ->
                            english = enabled
                            UiLanguage.english = enabled
                            prefs.edit().putBoolean(PREF_LANGUAGE_EN, enabled).apply()
                        }
                    )
                }
            }
            availableUpdate?.let { release ->
                AlertDialog(
                    onDismissRequest = {
                        GitHubUpdates.dismissedVersion = release.version
                        availableUpdate = null
                    },
                    title = { Text(if (english) "Update available" else "Je dostupná nová verze") },
                    text = {
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            Text("PrestaStockMobile ${release.version}", fontWeight = FontWeight.Bold)
                            Text(if (english) "Installed: ${BuildConfig.VERSION_NAME}" else "Nainstalováno: ${BuildConfig.VERSION_NAME}")
                            if (release.notes.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(release.notes)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(if (english) "Download the APK and open it to confirm installation." else "Stáhněte APK a otevřete jej pro potvrzení instalace.")
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(release.apkUrl)))
                                GitHubUpdates.dismissedVersion = release.version
                                availableUpdate = null
                            } catch (_: Exception) {
                                availableUpdate = null
                                updateMessage = if (english) "Could not open the download." else "Stažení se nepodařilo otevřít."
                            }
                        }) { Text(if (english) "Download APK" else "Stáhnout APK") }
                    },
                    dismissButton = {
                        OutlinedButton(onClick = {
                            GitHubUpdates.dismissedVersion = release.version
                            availableUpdate = null
                        }) { Text(if (english) "Later" else "Později") }
                    }
                )
            }
            updateMessage?.let { message ->
                AlertDialog(
                    onDismissRequest = { updateMessage = null },
                    title = { Text(if (english) "App updates" else "Aktualizace aplikace") },
                    text = { Text(message) },
                    confirmButton = { Button(onClick = { updateMessage = null }) { Text("OK") } }
                )
            }
        }
    }
}

@Composable
private fun BrandSelector(onSelect: (BrandProfile) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "PrestaStockMobile",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "${BuildConfig.VERSION_NAME} – Multi-Brand",
                color = Color(0xFF48C86B),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(26.dp))
            Text(tr("Co spravujeme?"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(tr("Vyberte značku pro inventuru"), color = Color(0xFFB8B8B8), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(22.dp))
            BrandCard(BrandProfile.GANZO, R.drawable.brand_ganzo, GanzoRed, onSelect)
            Spacer(Modifier.height(16.dp))
            BrandCard(BrandProfile.SRM, R.drawable.brand_srm, SrmBlue, onSelect)
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Text("✓ ${tr("Oddělené databáze")}", color = Color(0xFF57C879), style = MaterialTheme.typography.labelMedium)
                Text("✓ Offline", color = Color(0xFF57C879), style = MaterialTheme.typography.labelMedium)
                Text("✓ ${tr("Synchronizace")}", color = Color(0xFF57C879), style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(18.dp))
            Text("PrestaStockMobile • Multi-Brand", color = Color(0xFF777777), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun BrandCard(brand: BrandProfile, logoRes: Int, accent: Color, onSelect: (BrandProfile) -> Unit) {
    val site = brand.site
    val label = tr(if (brand == BrandProfile.GANZO) "Inventura nožů GANZO" else "Inventura nožů SRM")
    val colorLabel = tr(if (brand == BrandProfile.GANZO) "Červená inventura" else "Modrá inventura")
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.5.dp, accent), RoundedCornerShape(24.dp))
            .clickable { onSelect(brand) },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(accent.copy(alpha = 0.28f), Color(0xFF080808), Color.Black)
                    )
                )
                .padding(22.dp)
        ) {
            Image(
                painter = painterResource(logoRes),
                contentDescription = brand.displayName,
                modifier = Modifier.fillMaxWidth().height(70.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.height(10.dp))
            Text(site, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(16.dp))
            Text(label, color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text(colorLabel, color = accent, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { onSelect(brand) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(tr(if (brand == BrandProfile.GANZO) "VYBRAT GANZO  ›" else "VYBRAT SRM  ›"), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RecognizedProductPanel(
    lastItem: ScanHistoryEntry?,
    quantity: Int,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        if (compact) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (lastItem != null) {
                    AsyncImage(
                        model = lastItem.imageUrl,
                        contentDescription = lastItem.name,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            tr("Rozpoznaná položka"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(lastItem.name, fontWeight = FontWeight.Bold, maxLines = 2)
                        if (lastItem.reference.isNotBlank()) {
                            Text(
                                lastItem.reference,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                    Text(
                        tr("$quantity ks"),
                        color = PrestastockSuccess,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                } else {
                    Icon(
                        Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(tr("Rozpoznaná položka"), fontWeight = FontWeight.SemiBold)
                        Text(
                            tr("Čekám na první položku"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    tr("Rozpoznaná položka"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))
                if (lastItem != null) {
                    AsyncImage(
                        model = lastItem.imageUrl,
                        contentDescription = lastItem.name,
                        modifier = Modifier
                            .size(104.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        lastItem.name,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                    if (lastItem.reference.isNotBlank()) {
                        Text(
                            lastItem.reference,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        tr("Celkem: $quantity ks"),
                        color = PrestastockSuccess,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                    Icon(
                        Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        tr("Čekám na první položku"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InventoryApp(brand: BrandProfile, onChangeBrand: () -> Unit, darkTheme: Boolean, onDarkThemeChange: (Boolean) -> Unit, english: Boolean, checkingUpdate: Boolean, onCheckUpdate: () -> Unit, onLanguageChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    val brandAccent = brandAccentColor(brand)
    val brandDark = brandDarkColor(brand)
    val brandSoft = brandSoftColor(brand)
    val brandLogoRes = if (brand == BrandProfile.GANZO) R.drawable.brand_ganzo else R.drawable.brand_srm
    val localView = LocalView.current
    val prefsName = if (brand == BrandProfile.GANZO) PREFS else "${PREFS}_${brand.id}"
    val prefs = remember(brand) { context.getSharedPreferences(prefsName, Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    var currentTab by remember(brand.id) {
        mutableStateOf(
            prefs.getString("current_tab_${brand.id}", null)
                ?.let { saved -> MainTab.entries.firstOrNull { it.name == saved } }
                ?: MainTab.SCAN
        )
    }
    LaunchedEffect(currentTab, brand.id) {
        prefs.edit().putString("current_tab_${brand.id}", currentTab.name).apply()
    }
    var title by remember { mutableStateOf(prefs.getString(PREF_DRAFT_TITLE, "Výstava") ?: "Výstava") }
    var scanning by remember { mutableStateOf(false) }
    var scanLocked by remember { mutableStateOf(false) }
    var confirmedScan by remember { mutableStateOf<ConfirmedScan?>(null) }
    var failedScan by remember { mutableStateOf<FailedScan?>(null) }
    var scanMode by remember {
        mutableStateOf(runCatching {
            ScanMode.valueOf(prefs.getString(PREF_SCAN_MODE, ScanMode.CONTINUOUS.name) ?: ScanMode.CONTINUOUS.name)
        }.getOrDefault(ScanMode.CONTINUOUS))
    }
    var manualEanConfirm by remember {
        mutableStateOf(runCatching {
            ManualEanConfirm.valueOf(prefs.getString(PREF_MANUAL_EAN_CONFIRM, ManualEanConfirm.AUTOMATIC.name) ?: ManualEanConfirm.AUTOMATIC.name)
        }.getOrDefault(ManualEanConfirm.AUTOMATIC))
    }
    var duplicateDelaySeconds by remember { mutableStateOf(prefs.getFloat(PREF_DUPLICATE_DELAY, 1.4f)) }
    var singleDelaySeconds by remember { mutableStateOf(prefs.getFloat(PREF_SINGLE_DELAY, 1.5f)) }
    var scannerHeightDp by remember { mutableStateOf(prefs.getFloat(PREF_SCANNER_HEIGHT, 336f).coerceIn(180f, 370f)) }
    var ttsEnabled by remember { mutableStateOf(prefs.getBoolean(PREF_TTS_ENABLED, true)) }
    val database = remember(brand) { InventoryDatabase(context.applicationContext, brand) }
    val catalog = remember { mutableStateListOf<CatalogProduct>().apply {
        val dbItems = database.loadCatalog()
        addAll(if (dbItems.isNotEmpty()) dbItems else loadCatalog(prefs.getString(PREF_CATALOG_JSON, "").orEmpty()))
    } }
    var catalogQuery by remember { mutableStateOf("") }
    var itemSearchQuery by remember { mutableStateOf("") }
    var itemSearchVisible by remember { mutableStateOf(false) }
    var lastDeletedScan by remember { mutableStateOf<ScanHistoryEntry?>(null) }
    var selectedCatalogProduct by remember { mutableStateOf<CatalogProduct?>(null) }
    var catalogSyncing by remember { mutableStateOf(false) }
    var catalogSyncMessage by remember { mutableStateOf("") }
    var photoSearchBusy by remember { mutableStateOf(false) }
    var photoSearchMessage by remember { mutableStateOf("") }
    var batchCameraOpen by remember { mutableStateOf(false) }
    var batchPhotoBusy by remember { mutableStateOf(false) }
    var batchFoundItems by remember { mutableStateOf<List<BatchFoundItem>>(emptyList()) }
    var batchMissingCount by remember { mutableStateOf(0) }
    var catalogSyncedAt by remember { mutableStateOf(prefs.getLong(PREF_CATALOG_SYNCED_AT, 0L)) }
    var continuousNotice by remember { mutableStateOf<ConfirmedScan?>(null) }
    var scanFeedback by remember { mutableStateOf<ScanFeedback?>(null) }
    var overlayState by remember { mutableStateOf(ScannerOverlayState.SEARCHING) }
    var configScanning by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(prefs.getBoolean(PREF_TORCH_ENABLED, false)) }
    var vibrationMs by remember { mutableStateOf(prefs.getFloat(PREF_VIBRATION_MS, 120f).coerceIn(0f, 500f)) }
    var gloveMode by remember { mutableStateOf(prefs.getBoolean(PREF_GLOVE_MODE, false)) }
    var quickInventory by remember { mutableStateOf(prefs.getBoolean(PREF_QUICK_INVENTORY, false)) }
    var scannerZoom by remember { mutableStateOf(1f) }
    var recognizeEanScanning by remember { mutableStateOf(false) }
    var manualCodeEntryOpen by remember { mutableStateOf(false) }
    var manualCodeTorchEnabled by remember { mutableStateOf(false) }
    var manualMagnifierOpen by remember { mutableStateOf(false) }
    var manualCode by remember { mutableStateOf("") }
    var manualCodeName by remember { mutableStateOf("") }
    var manualCodeBusy by remember { mutableStateOf(false) }
    var manualEntryOpen by remember { mutableStateOf(false) }
    var manualEanTorchEnabled by remember { mutableStateOf(false) }
    var manualName by remember { mutableStateOf("") }
    var manualEan by remember { mutableStateOf("") }
    var apiUrl by remember(brand) { mutableStateOf(prefs.getString(PREF_API_URL, brand.defaultApiUrl) ?: brand.defaultApiUrl) }
    var apiToken by remember { mutableStateOf(prefs.getString(PREF_API_TOKEN, "") ?: "") }
    var status by remember { mutableStateOf(if (apiToken.isBlank()) "Nejprve nastavte propojení s PrestaShopem." else "Připraveno") }
    val rows = remember { mutableStateListOf<InventoryItem>().apply {
        val databaseDraft = database.loadDraft()
        addAll(if (databaseDraft.isNotEmpty()) databaseDraft else loadDraftRows(prefs.getString(PREF_DRAFT_ROWS, "").orEmpty()))
    } }
    val scanHistory = remember { mutableStateListOf<String>().apply { addAll(loadDraftScanHistory(prefs.getString(PREF_DRAFT_SCAN_HISTORY, "").orEmpty())) } }
    val historyEntries = remember { mutableStateListOf<ScanHistoryEntry>().apply { addAll(database.loadHistory(5)) } }
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
    }
    LaunchedEffect(ttsReady) {
        if (ttsReady) tts.language = if (english) Locale.US else Locale("cs", "CZ")
    }
    LaunchedEffect(currentTab) {
        if (currentTab != MainTab.SCAN) {
            scanning = false
            scanLocked = false
            confirmedScan = null
            failedScan = null
            overlayState = ScannerOverlayState.SEARCHING
            scanFeedback = null
        }
        if (currentTab != MainTab.RECOGNIZE) recognizeEanScanning = false
    }
    DisposableEffect(tts) {
        onDispose { tts.stop(); tts.shutdown(); database.close() }
    }

    fun speak(text: String) {
        val naturalText = prepareCzechSpeech(text)
        if (ttsEnabled && ttsReady) tts.speak(naturalText, TextToSpeech.QUEUE_FLUSH, null, "prestastock")
    }

    fun saveConnection() {
        apiUrl = apiUrl.trim().trimEnd('/')
        apiToken = apiToken.trim()
        prefs.edit().putString(PREF_API_URL, apiUrl).putString(PREF_API_TOKEN, apiToken).apply()
        status = if (apiToken.isBlank()) "Token není vyplněn." else "Připojení bylo uloženo."
    }

    fun saveScanSettings() {
        prefs.edit()
            .putString(PREF_SCAN_MODE, scanMode.name)
            .putString(PREF_MANUAL_EAN_CONFIRM, manualEanConfirm.name)
            .putFloat(PREF_DUPLICATE_DELAY, duplicateDelaySeconds)
            .putFloat(PREF_SINGLE_DELAY, singleDelaySeconds)
            .putFloat(PREF_SCANNER_HEIGHT, scannerHeightDp)
            .putBoolean(PREF_TTS_ENABLED, ttsEnabled)
            .putBoolean(PREF_TORCH_ENABLED, torchEnabled)
            .putFloat(PREF_VIBRATION_MS, vibrationMs)
            .putBoolean(PREF_GLOVE_MODE, gloveMode)
            .putBoolean(PREF_QUICK_INVENTORY, quickInventory)
            .apply()
    }

    fun saveDraft() {
        val snapshot = rows.toList()
        database.saveDraft(snapshot)
        prefs.edit()
            .putString(PREF_DRAFT_TITLE, title)
            .putString(PREF_DRAFT_ROWS, encodeDraftRows(snapshot))
            .putString(PREF_DRAFT_SCAN_HISTORY, JSONArray(scanHistory.toList()).toString())
            .commit()
    }

    // Záloha rozpracované inventury při každé změně stavu Compose.
    LaunchedEffect(title, rows.toList(), scanHistory.toList()) {
        delay(100L)
        saveDraft()
    }

    fun vibrateSuccess() {
        // Na některých telefonech jsou velmi krátké impulzy potlačeny systémem.
        // Každá nenulová hodnota proto dostane praktické minimum 60 ms.
        val duration = vibrationMs.toLong().let { if (it <= 0L) 0L else it.coerceIn(60L, 1000L) }
        if (duration == 0L) return

        scope.launch(Dispatchers.Main.immediate) {
            val appContext = context.applicationContext
            val started = runCatching {
                val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }
                if (vibrator?.hasVibrator() != true) return@runCatching false

                vibrator.cancel()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    // Jednoduchý jednorázový impuls je spolehlivější na Xiaomi/MIUI
                    // než waveform s AudioAttributes.
                    val effect = VibrationEffect.createOneShot(
                        duration,
                        VibrationEffect.DEFAULT_AMPLITUDE
                    )
                    vibrator.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(duration)
                }
                true
            }.getOrDefault(false)

            // Současně vyvoláme haptickou odezvu přes aktivní View. Některé telefony
            // blokují přímé vibrace, ale systémovou haptiku přesto provedou.
            localView.isHapticFeedbackEnabled = true
            localView.performHapticFeedback(
                if (duration >= 180L) HapticFeedbackConstants.LONG_PRESS else HapticFeedbackConstants.KEYBOARD_TAP,
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING or HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
            )

            if (!started) {
                // Poslední záloha pro starší nebo nestandardní zařízení.
                @Suppress("DEPRECATION")
                runCatching {
                    val legacy = appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                    legacy?.vibrate(duration.coerceAtLeast(100L))
                }
            }
        }
    }

    fun beepSuccess() {
        ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90).apply {
            startTone(ToneGenerator.TONE_PROP_BEEP, 180)
            scope.launch { delay(250); release() }
        }
    }

    fun addProduct(item: ConfirmedScan, recordHistory: Boolean = true, speakFeedback: Boolean = true) {
        val index = rows.indexOfFirst { it.ean == item.ean }
        if (index >= 0) rows[index] = rows[index].copy(quantity = rows[index].quantity + 1)
        else rows.add(InventoryItem(item.ean, item.name, item.reference, 1, item.imageUrl, item.price, item.currency))
        if (recordHistory) {
            scanHistory.add(item.ean)
            val entry = ScanHistoryEntry(item.ean, item.name, item.reference, item.imageUrl, System.currentTimeMillis())
            historyEntries.add(0, entry)
            while (historyEntries.size > 5) historyEntries.removeLast()
            database.addHistory(entry)
        }
        status = "Přidáno: ${item.name}"
        val total = rows.firstOrNull { it.ean == item.ean }?.quantity ?: 1
        val addedText = when {
            total == 1 -> "Přidán jeden kus. Celkem jeden kus."
            total in 2..4 -> "Přidán jeden kus. Celkem $total kusy."
            else -> "Přidán jeden kus. Celkem $total kusů."
        }
        if (speakFeedback) speak("${item.name}. $addedText")
        saveDraft()
    }

    fun undoLastScan() {
        val ean = scanHistory.removeLastOrNull() ?: return
        val index = rows.indexOfFirst { it.ean == ean }
        if (index >= 0) {
            val row = rows[index]
            val deletedEntry = historyEntries.firstOrNull()?.takeIf { it.ean == ean }
                ?: ScanHistoryEntry(row.ean, row.name, row.reference, row.imageUrl, System.currentTimeMillis())
            lastDeletedScan = deletedEntry
            if (row.quantity <= 1) rows.removeAt(index) else rows[index] = row.copy(quantity = row.quantity - 1)
            if (historyEntries.isNotEmpty()) historyEntries.removeAt(0)
            database.deleteLatestHistory()
            status = "Vráceno zpět: ${row.name}"
            speak("Poslední položka odebrána")
            saveDraft()
        }
    }

    fun restoreLastDeletedScan() {
        val entry = lastDeletedScan ?: return
        val index = rows.indexOfFirst { it.ean == entry.ean }
        if (index >= 0) rows[index] = rows[index].copy(quantity = rows[index].quantity + 1)
        else {
            val catalogItem = catalog.firstOrNull { it.ean == entry.ean }
            rows.add(InventoryItem(entry.ean, entry.name, entry.reference, 1, entry.imageUrl, catalogItem?.price ?: 0.0, catalogItem?.currency ?: "CZK"))
        }
        scanHistory.add(entry.ean)
        val restored = entry.copy(scannedAt = System.currentTimeMillis())
        historyEntries.add(0, restored)
        while (historyEntries.size > 5) historyEntries.removeLast()
        database.addHistory(restored)
        lastDeletedScan = null
        status = "Obnoveno: ${entry.name}"
        saveDraft()
    }

    fun stopScanning() {
        scanning = false
        scanLocked = false
        confirmedScan = null
        failedScan = null
        overlayState = ScannerOverlayState.SEARCHING
        scanFeedback = null
        status = "Skenování ukončeno"
    }

    fun unlockAfterSingleDelay() {
        scanLocked = true
        scope.launch {
            if (singleDelaySeconds > 0f) {
                status = "Další sken za ${"%.1f".format(singleDelaySeconds)} s"
                delay((singleDelaySeconds * 1000).toLong())
            }
            scanLocked = false
            status = "Připraveno na další položku"
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedCatalogProduct = null
            photoSearchBusy = true
            photoSearchMessage = "Analyzuji novou fotografii…"
            scope.launch {
                val result = ProductApi.lookupPhoto(context, apiUrl, apiToken, uri)
                photoSearchBusy = false
                if (result.product != null) {
                    val p = result.product
                    selectedCatalogProduct = CatalogProduct(p.ean, p.name, p.reference, p.reference, p.imageUrl, p.price, p.currency, 0, "")
                    photoSearchMessage = "Nalezena položka: ${p.name}"
                } else {
                    photoSearchMessage = result.error ?: "Položku se nepodařilo podle fotografie určit."
                }
            }
        }
    }

    fun analyzeBatchPhoto(uri: Uri) {
        status = "Analyzuji fotografii ve více průchodech…"
        batchPhotoBusy = true
        scope.launch {
            val detected = detectBarcodesMultiPass(context, uri)
            if (detected.isEmpty()) {
                batchPhotoBusy = false
                status = "Na fotografii nebyl nalezen žádný EAN kód."
                Toast.makeText(context, tr(status), Toast.LENGTH_LONG).show()
                return@launch
            }
            val counts = linkedMapOf<String, Int>()
            detected.forEach { ean -> counts[ean] = (counts[ean] ?: 0) + 1 }
            val found = mutableListOf<BatchFoundItem>()
            var missing = 0
            counts.forEach { (ean, count) ->
                val result = ProductApi.lookup(apiUrl, apiToken, ean)
                val product = result.product
                if (product == null) missing += count
                else found += BatchFoundItem(
                    ConfirmedScan(product.ean, product.name, product.reference, product.imageUrl, product.price, product.currency),
                    count
                )
            }
            batchPhotoBusy = false
            batchFoundItems = found
            batchMissingCount = missing
            status = "Z fotografie nalezeno ${detected.size} čárových kódů. Zkontrolujte výsledek."
        }
    }

    val batchEanPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            batchCameraOpen = false
            analyzeBatchPhoto(uri)
        }
    }

    val createExcel = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        if (uri != null) scope.launch {
            val rowSnapshot = rows.toList()
            val catalogSnapshot = catalog.toList()
            if (brand == BrandProfile.SRM) status = "Zjišťuji barvy SRM pro Excel…"
            runCatching {
                val srmColors = if (brand == BrandProfile.SRM) {
                    SrmColorResolver.resolve(rowSnapshot, catalogSnapshot, prefs)
                } else emptyMap()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use {
                        SimpleXlsx.write(it, title, rowSnapshot, brand, srmColors)
                    } ?: error("Soubor se nepodařilo otevřít.")
                }
            }.onSuccess {
                status = "Excel byl uložen."
                Toast.makeText(context, tr("Excel byl uložen."), Toast.LENGTH_LONG).show()
            }.onFailure {
                status = "Export se nezdařil: ${it.message}"
                Toast.makeText(context, tr("Export se nezdařil: ${it.message}"), Toast.LENGTH_LONG).show()
            }
        }
    }

    if (batchCameraOpen) {
        Dialog(
            onDismissRequest = { batchCameraOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
        ) {
            Surface(Modifier.fillMaxSize(), color = Color.Black) {
                BatchPhotoCamera(
                    onCaptured = { uri -> batchCameraOpen = false; analyzeBatchPhoto(uri) },
                    onGallery = { batchEanPhotoPicker.launch("image/*") },
                    onClose = { batchCameraOpen = false }
                )
            }
        }
    }

    if (batchPhotoBusy) {
        AlertDialog(onDismissRequest = {}, title = { Text(tr("Analyzuji fotografii")) }, text = { Text(tr("Hledám EAN kódy v celé fotografii i ve zvětšených výřezech…")) }, confirmButton = {})
    }

    if (batchFoundItems.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { batchFoundItems = emptyList(); batchMissingCount = 0 },
            title = { Text(tr("Nalezené položky")) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    batchFoundItems.forEach { found ->
                        Text(tr("${found.item.name} – ${found.quantity} ks"), fontWeight = FontWeight.SemiBold)
                        if (found.item.reference.isNotBlank()) Text(tr(found.item.reference), style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(6.dp))
                    }
                    if (batchMissingCount > 0) Text(tr("Nenalezeno v databázi: $batchMissingCount ks"), color = Color(0xFFB71C1C))
                    Text(tr("Celkem k přidání: ${batchFoundItems.sumOf { it.quantity }} ks"), fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(onClick = {
                    var added = 0
                    batchFoundItems.forEach { found -> repeat(found.quantity) { addProduct(found.item, speakFeedback = false); added++ } }
                    if (added > 0) { beepSuccess(); vibrateSuccess() }
                    status = "Z fotografie přidáno $added ks."
                    batchFoundItems = emptyList(); batchMissingCount = 0
                }) { Text(tr("Přidat vše")) }
            },
            dismissButton = { OutlinedButton(onClick = { batchFoundItems = emptyList(); batchMissingCount = 0 }) { Text(tr("Zrušit")) } }
        )
    }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (!isLandscape) {
                TopAppBar(
                    title = {
                        Column {
                            Text("${brand.displayName} ${tr("Inventura")}", fontWeight = FontWeight.SemiBold, color = Color.White)
                            Text(brand.site, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                        }
                    },
                    actions = {
                        Surface(
                            color = Color.Black.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(end = 10.dp).clickable { onChangeBrand() }
                        ) {
                            Image(
                                painter = painterResource(brandLogoRes),
                                contentDescription = brand.displayName,
                                modifier = Modifier.width(88.dp).height(36.dp).padding(horizontal = 8.dp, vertical = 6.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = brandDark,
                        titleContentColor = Color.White
                    )
                )
            }
        },
        bottomBar = {
            if (!isLandscape) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                val navColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = brandAccent,
                    selectedTextColor = brandAccent,
                    indicatorColor = brandAccent.copy(alpha = if (darkTheme) 0.20f else 0.13f),
                    unselectedIconColor = Color(0xFF57515F),
                    unselectedTextColor = Color(0xFF57515F)
                )
                NavigationBarItem(
                    selected = currentTab == MainTab.SCAN,
                    onClick = { currentTab = MainTab.SCAN },
                    icon = { Icon(Icons.Default.QrCodeScanner, null) },
                    label = { Text(tr("Skenovat"), textAlign = TextAlign.Center, maxLines = 1) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = currentTab == MainTab.ITEMS,
                    onClick = { stopScanning(); currentTab = MainTab.ITEMS },
                    icon = { Icon(Icons.Default.Inventory2, null) },
                    label = { Text(tr("Položky"), textAlign = TextAlign.Center, maxLines = 1) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = currentTab == MainTab.RECOGNIZE,
                    onClick = { stopScanning(); recognizeEanScanning = false; currentTab = MainTab.RECOGNIZE },
                    icon = { Icon(Icons.Default.PhotoCamera, null) },
                    label = { Text(tr("Najdi"), textAlign = TextAlign.Center, maxLines = 1) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = currentTab == MainTab.SETTINGS,
                    onClick = { stopScanning(); currentTab = MainTab.SETTINGS },
                    icon = { Icon(Icons.Default.Settings, null) },
                    label = { Text(tr("Nastavení"), textAlign = TextAlign.Center, maxLines = 1) },
                    colors = navColors
                )
            }
        }
    ) { padding ->
        Row(Modifier.padding(padding).fillMaxSize()) {
            if (isLandscape) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(112.dp)
                        .background(MaterialTheme.colorScheme.surface),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = brandDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onChangeBrand() }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "${brand.displayName} ${tr("Inventura")}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                brand.site,
                                color = Color.White.copy(alpha = 0.72f),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                    val railColors = NavigationRailItemDefaults.colors(
                        selectedIconColor = brandAccent,
                        selectedTextColor = brandAccent,
                        indicatorColor = brandAccent.copy(alpha = if (darkTheme) 0.20f else 0.13f),
                        unselectedIconColor = Color(0xFF57515F),
                        unselectedTextColor = Color(0xFF57515F)
                    )
                    NavigationRailItem(
                        selected = currentTab == MainTab.SCAN,
                        onClick = { currentTab = MainTab.SCAN },
                        icon = { Icon(Icons.Default.QrCodeScanner, null) },
                        label = { Text(tr("Skenovat"), maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                        colors = railColors
                    )
                    NavigationRailItem(
                        selected = currentTab == MainTab.ITEMS,
                        onClick = { stopScanning(); currentTab = MainTab.ITEMS },
                        icon = { Icon(Icons.Default.Inventory2, null) },
                        label = { Text(tr("Položky"), maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                        colors = railColors
                    )
                    NavigationRailItem(
                        selected = currentTab == MainTab.RECOGNIZE,
                        onClick = { stopScanning(); recognizeEanScanning = false; currentTab = MainTab.RECOGNIZE },
                        icon = { Icon(Icons.Default.PhotoCamera, null) },
                        label = { Text(tr("Najdi"), maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                        colors = railColors
                    )
                    NavigationRailItem(
                        selected = currentTab == MainTab.SETTINGS,
                        onClick = { stopScanning(); currentTab = MainTab.SETTINGS },
                        icon = { Icon(Icons.Default.Settings, null) },
                        label = { Text(tr("Nastavení"), maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                        colors = railColors
                    )
                    }
                }
            }
            val contentModifier = Modifier
                .weight(1f)
                .padding(
                    horizontal = 14.dp,
                    vertical = if (isLandscape) 6.dp else 10.dp
                )
                .fillMaxHeight()

            Column(contentModifier) {
                when (currentTab) {
                MainTab.SCAN -> {
                    if (!scanning) {
                        Column(
                            modifier = if (isLandscape)
                                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                            else Modifier.fillMaxSize()
                        ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                OutlinedTextField(
                                    title,
                                    { title = it; prefs.edit().putString(PREF_DRAFT_TITLE, it).apply() },
                                    label = { Text(tr("Název inventury")) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(tr("${rows.size} položek  •  ${rows.sumOf { it.quantity }} ks"), fontWeight = FontWeight.SemiBold)
                                    Text(
                                        tr(if (apiToken.isBlank()) "Nepřipojeno" else "Aktivní"),
                                        color = if (apiToken.isBlank()) PrestastockError else PrestastockSuccess,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(tr("Režim skenování"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = scanMode == ScanMode.SINGLE && !quickInventory,
                                onClick = { scanMode = ScanMode.SINGLE; quickInventory = false; saveScanSettings() },
                                label = { Text(tr("Ruční")) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = scanMode == ScanMode.CONTINUOUS && !quickInventory,
                                onClick = { scanMode = ScanMode.CONTINUOUS; quickInventory = false; saveScanSettings() },
                                label = { Text(tr("Kontinuální")) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = quickInventory,
                                onClick = { scanMode = ScanMode.CONTINUOUS; quickInventory = true; saveScanSettings() },
                                label = { Text(tr("Rychlá")) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (scanMode == ScanMode.SINGLE && !quickInventory) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = manualEanConfirm == ManualEanConfirm.TAP,
                                    onClick = { manualEanConfirm = ManualEanConfirm.TAP; saveScanSettings() },
                                    label = { Text(tr("Klepnutím")) }, modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = manualEanConfirm == ManualEanConfirm.AUTOMATIC,
                                    onClick = { manualEanConfirm = ManualEanConfirm.AUTOMATIC; saveScanSettings() },
                                    label = { Text(tr("Automaticky")) }, modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            modifier = Modifier.fillMaxWidth().height(if (gloveMode) 64.dp else 54.dp),
                            shape = RoundedCornerShape(14.dp),
                            onClick = {
                                if (apiToken.isBlank()) {
                                    currentTab = MainTab.SETTINGS
                                    status = "Nejprve načtěte QR kód z modulu."
                                } else scanning = true
                            }
                        ) { Icon(Icons.Default.QrCodeScanner, null); Text(tr("  Spustit skenování"), fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            onClick = { manualCodeName = ""; manualCode = ""; manualCodeTorchEnabled = false; manualCodeEntryOpen = true }
                        ) { Icon(Icons.Default.Edit, null); Text(tr("  Zadat ručně jiný kód")) }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                modifier = Modifier.weight(1f).height(82.dp),
                                shape = RoundedCornerShape(14.dp),
                                onClick = {
                                    if (apiToken.isBlank()) {
                                        currentTab = MainTab.SETTINGS; status = "Nejprve načtěte QR kód z modulu."
                                    } else batchCameraOpen = true
                                }
                            ) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.PhotoCamera, null); Text(tr("Skenovat z fotografie"), textAlign = TextAlign.Center, maxLines = 2) } }
                            OutlinedButton(
                                modifier = Modifier.weight(1f).height(82.dp),
                                shape = RoundedCornerShape(14.dp),
                                onClick = { currentTab = MainTab.RECOGNIZE }
                            ) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.Inventory2, null); Text(tr("Najdi položku")) } }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            onClick = { manualName = ""; manualEan = ""; manualEanTorchEnabled = false; manualEntryOpen = true }
                        ) { Text(tr("Zadat ručně EAN")) }
                        if (status.isNotBlank() && status != "Připraveno") {
                            Spacer(Modifier.height(8.dp)); Text(tr(status), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(8.dp))
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(tr(if (scanMode == ScanMode.CONTINUOUS) "Kontinuální skenování" else "Ruční skenování"))
                            OutlinedButton(onClick = { stopScanning() }) {
                                Icon(Icons.Default.Close, null)
                                Text(tr(" Ukončit"))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        scanFeedback?.let { feedback ->
                            var feedbackPulse by remember(feedback.title, feedback.quantity) { mutableStateOf(0.92f) }
                            val feedbackScale by animateFloatAsState(feedbackPulse, label = "feedbackBannerScale")
                            LaunchedEffect(feedback.title, feedback.quantity) { feedbackPulse = 1f }
                            Card(
                                modifier = Modifier.fillMaxWidth().scale(feedbackScale),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (feedback.success) Color(0xFF176B27) else Color(0xFFB71C1C),
                                    contentColor = Color.White
                                )
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(tr(if (feedback.success) "✓" else "!"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Column(Modifier.weight(1f)) {
                                        Text(tr(feedback.title), fontWeight = FontWeight.Bold, maxLines = 1)
                                        if (feedback.subtitle.isNotBlank()) Text(tr(feedback.subtitle), style = MaterialTheme.typography.bodySmall, maxLines = 1)
                                    }
                                    if (feedback.quantity > 0) Text(tr("${feedback.quantity} ks"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                        Box(
                            Modifier
                                .then(if (isLandscape) Modifier.weight(1f) else Modifier.fillMaxWidth())
                                .height(scannerHeightDp.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.Black),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            ScannerView(
                                scanQr = false,
                                enabled = !scanLocked && confirmedScan == null && failedScan == null,
                                duplicateDelayMs = if (scanMode == ScanMode.CONTINUOUS) (duplicateDelaySeconds * 1000).toLong() else 0L,
                                heightDp = scannerHeightDp,
                                allowZoom = true,
                                zoomRatio = scannerZoom,
                                torchEnabled = torchEnabled,
                                overlayState = overlayState,
                                manualConfirm = scanMode == ScanMode.SINGLE && manualEanConfirm == ManualEanConfirm.TAP,
                                searchColor = brandAccent
                            ) { ean ->
                            if (scanLocked || confirmedScan != null || failedScan != null) return@ScannerView
                            scanLocked = true
                            status = "Načítám EAN $ean…"
                            scope.launch {
                                val result = ProductApi.lookup(apiUrl, apiToken, ean)
                                val product = result.product
                                if (product == null) {
                                    status = result.error ?: "EAN $ean nebyl nalezen."
                                    overlayState = ScannerOverlayState.ERROR
                                    scanFeedback = ScanFeedback("Kód nebyl nalezen", ean, false)
                                    speak("Kód nebyl nalezen")
                                    failedScan = FailedScan(ean, status)
                                } else {
                                    beepSuccess()
                                    vibrateSuccess()
                                    overlayState = ScannerOverlayState.SUCCESS
                                    val found = ConfirmedScan(product.ean, product.name, product.reference, product.imageUrl, product.price, product.currency)
                                    if (scanMode == ScanMode.SINGLE && !quickInventory) {
                                        confirmedScan = found
                                        status = "Nalezeno: ${product.name}"
                                    } else {
                                        addProduct(found, speakFeedback = !quickInventory)
                                        continuousNotice = if (quickInventory) null else found
                                        val total = rows.firstOrNull { it.ean == found.ean }?.quantity ?: 1
                                        scanFeedback = if (quickInventory) null else ScanFeedback(found.name, "Celkem: $total ks", true, found.imageUrl, total)
                                        scope.launch {
                                            val cooldownMs = (duplicateDelaySeconds * 1000f).toLong().coerceAtLeast(0L)
                                            delay(minOf(1800L, cooldownMs.takeIf { it > 0L } ?: 1800L))
                                            if (continuousNotice?.ean == found.ean) continuousNotice = null
                                            if (scanFeedback?.title == found.name) scanFeedback = null
                                            val remaining = cooldownMs - minOf(1800L, cooldownMs)
                                            if (remaining > 0L) delay(remaining)
                                            overlayState = ScannerOverlayState.SEARCHING
                                            scanLocked = false
                                        }
                                    }
                                }
                            }
                                }
                            }
                            if (isLandscape) {
                                val lastItem = historyEntries.firstOrNull()
                                val qty = lastItem?.let { item -> rows.firstOrNull { it.ean == item.ean }?.quantity } ?: 0
                                RecognizedProductPanel(
                                    lastItem = lastItem,
                                    quantity = qty,
                                    compact = false,
                                    modifier = Modifier.width(220.dp).height(scannerHeightDp.dp)
                                )
                            }
                        }
                        if (!isLandscape) {
                            Spacer(Modifier.height(8.dp))
                            val lastItem = historyEntries.firstOrNull()
                            val qty = lastItem?.let { item -> rows.firstOrNull { it.ean == item.ean }?.quantity } ?: 0
                            RecognizedProductPanel(
                                lastItem = lastItem,
                                quantity = qty,
                                compact = true,
                                modifier = Modifier.fillMaxWidth().height(96.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                modifier = Modifier.weight(1f).height(56.dp),
                                shape = RoundedCornerShape(28.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                onClick = { torchEnabled = !torchEnabled; prefs.edit().putBoolean(PREF_TORCH_ENABLED, torchEnabled).apply() },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (torchEnabled) Color(0xFFFFF3CD) else Color.White,
                                    contentColor = Color.Black
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.FlashlightOn, null)
                                        if (torchEnabled) {
                                            Canvas(Modifier.fillMaxSize()) {
                                                drawLine(
                                                    color = Color.Black,
                                                    start = Offset(size.width * 0.15f, size.height * 0.15f),
                                                    end = Offset(size.width * 0.85f, size.height * 0.85f),
                                                    strokeWidth = 2.5f
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.width(7.dp))
                                    Text(tr("LED"), maxLines = 1, textAlign = TextAlign.Center)
                                }
                            }
                            OutlinedButton(
                                modifier = Modifier.weight(1f).height(56.dp),
                                shape = RoundedCornerShape(28.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                onClick = { scannerZoom = when { scannerZoom < 1.5f -> 2f; scannerZoom < 2.5f -> 3f; else -> 1f } },
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Color.Black)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🔍", style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.width(7.dp))
                                    Text("${scannerZoom.toInt()}×", maxLines = 1, textAlign = TextAlign.Center)
                                }
                            }
                            OutlinedButton(
                                modifier = Modifier.weight(if (isLandscape) 1.25f else 1.45f).height(56.dp),
                                shape = RoundedCornerShape(28.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                onClick = { undoLastScan() },
                                enabled = scanHistory.isNotEmpty(),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = Color.Black,
                                    disabledContainerColor = Color.White.copy(alpha = 0.75f),
                                    disabledContentColor = Color.Gray
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("↶", style = MaterialTheme.typography.titleLarge)
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        tr("Odebrat poslední položku"),
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    scannerHeightDp = (scannerHeightDp - 20f).coerceIn(180f, 370f)
                                    saveScanSettings()
                                }
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = tr("Zmenšit"))
                            }
                            Slider(
                                modifier = Modifier.weight(1f),
                                value = scannerHeightDp,
                                onValueChange = { scannerHeightDp = it.coerceIn(180f, 370f) },
                                onValueChangeFinished = { saveScanSettings() },
                                valueRange = 180f..370f,
                                steps = 46
                            )
                            IconButton(
                                onClick = {
                                    scannerHeightDp = (scannerHeightDp + 20f).coerceIn(180f, 370f)
                                    saveScanSettings()
                                }
                            ) {
                                Icon(Icons.Default.Add, contentDescription = tr("Zvětšit"))
                            }
                        }
                    }
                }

                MainTab.ITEMS -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(tr("${rows.size}"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = brandAccent)
                                Text(tr("položek"), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(tr("${rows.sumOf { it.quantity }}"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = brandAccent)
                                Text(tr("ks celkem"), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        OutlinedButton(
                            modifier = Modifier.weight(1f).height(66.dp),
                            shape = RoundedCornerShape(14.dp),
                            enabled = rows.isNotEmpty(),
                            onClick = {
                                val safeName = title.ifBlank { "inventura" }.replace(Regex("[\\/:*?\"<>|]"), "-")
                                createExcel.launch("$safeName.xlsx")
                            }
                        ) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.FileDownload, null); Text(tr("Export")) } }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (historyEntries.isNotEmpty()) {
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.History, null, tint = brandAccent); Spacer(Modifier.width(6.dp)); Text(tr("Poslední skenování"), fontWeight = FontWeight.SemiBold) }
                                historyEntries.take(5).forEach { entry -> Text(tr("${formatHistoryTime(entry.scannedAt)}  •  ${entry.name}"), style = MaterialTheme.typography.bodySmall, maxLines = 1) }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            enabled = scanHistory.isNotEmpty(),
                            onClick = { undoLastScan() }
                        ) {
                            Icon(Icons.Default.Remove, null)
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Vymazat poslední"), maxLines = 1)
                        }
                        OutlinedButton(
                            modifier = Modifier.width(54.dp),
                            enabled = lastDeletedScan != null,
                            contentPadding = PaddingValues(0.dp),
                            onClick = { restoreLastDeletedScan() }
                        ) {
                            Text("↶", style = MaterialTheme.typography.headlineSmall)
                        }
                        OutlinedButton(
                            modifier = Modifier.weight(0.72f),
                            onClick = {
                                itemSearchVisible = !itemSearchVisible
                                if (!itemSearchVisible) itemSearchQuery = ""
                            }
                        ) {
                            Icon(Icons.Default.Search, null)
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Hledej"))
                        }
                    }
                    if (itemSearchVisible) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = itemSearchQuery,
                            onValueChange = { itemSearchQuery = it },
                            label = { Text(tr("Typ nože, model nebo kód")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    val filteredRows = if (itemSearchQuery.isBlank()) rows else {
                        val q = itemSearchQuery.trim().lowercase(Locale.getDefault())
                        rows.filter { row ->
                            row.name.lowercase(Locale.getDefault()).contains(q) ||
                            row.reference.lowercase(Locale.getDefault()).contains(q) ||
                            row.ean.lowercase(Locale.getDefault()).contains(q)
                        }
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filteredRows, key = { it.ean }) { row ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(15.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (row.imageUrl.isNotBlank()) AsyncImage(
                                        model = row.imageUrl, contentDescription = row.name,
                                        modifier = Modifier.size(62.dp), contentScale = ContentScale.Fit
                                    ) else Box(Modifier.size(62.dp), contentAlignment = Alignment.Center) { Icon(Icons.Default.Inventory2, null, tint = Color.Gray) }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(tr(row.name), fontWeight = FontWeight.Bold, maxLines = 2)
                                        Text(tr(row.reference.ifBlank { row.ean }), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (row.reference.isNotBlank()) Text(tr(row.ean), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(tr("${row.quantity} ks"), fontWeight = FontWeight.Bold, color = brandAccent)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { val i = rows.indexOfFirst { it.ean == row.ean }; if (i >= 0) if (row.quantity <= 1) rows.removeAt(i) else rows[i] = row.copy(quantity = row.quantity - 1) }) { Icon(Icons.Default.Remove, "Odebrat kus") }
                                            Text(tr("${row.quantity}"), fontWeight = FontWeight.SemiBold)
                                            IconButton(onClick = { val i = rows.indexOfFirst { it.ean == row.ean }; if (i >= 0) rows[i] = row.copy(quantity = row.quantity + 1) }) { Icon(Icons.Default.Add, "Přidat kus") }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            OutlinedButton(
                                modifier = Modifier.fillMaxWidth(),
                                enabled = rows.isNotEmpty(),
                                onClick = { rows.clear(); scanHistory.clear(); saveDraft() }
                            ) { Text(tr("Vymazat inventuru")) }
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                }

                MainTab.RECOGNIZE -> {
                    Text(tr("Najdi položku"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text(tr("Vyhledejte podle názvu, interního kódu, EAN nebo fotografie."), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = catalogQuery,
                        onValueChange = { catalogQuery = it },
                        label = { Text(tr("Název, model, interní kód nebo EAN")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { recognizeEanScanning = !recognizeEanScanning }
                    ) {
                        Icon(if (recognizeEanScanning) Icons.Default.Close else Icons.Default.QrCodeScanner, null)
                        Text(tr(if (recognizeEanScanning) " Ukončit skenování EAN" else " Skenovat EAN"))
                    }
                    if (recognizeEanScanning) {
                        Spacer(Modifier.height(8.dp))
                        ScannerView(
                            scanQr = false,
                            enabled = true,
                            duplicateDelayMs = 1500L,
                            heightDp = 300f,
                            allowZoom = true,
                            torchEnabled = torchEnabled,
                            overlayState = ScannerOverlayState.SEARCHING,
                            searchColor = brandAccent
                        ) { ean ->
                            catalogQuery = ean
                            recognizeEanScanning = false
                            photoSearchMessage = "EAN $ean byl vložen do hledání."
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            enabled = !catalogSyncing && apiToken.isNotBlank(),
                            onClick = {
                                catalogSyncing = true
                                catalogSyncMessage = "Synchronizuji katalog…"
                                scope.launch {
                                    val result = ProductApi.catalog(apiUrl, apiToken)
                                    catalogSyncing = false
                                    if (result.error != null) {
                                        catalogSyncMessage = result.error
                                    } else {
                                        catalog.clear(); catalog.addAll(result.products)
                                        val now = System.currentTimeMillis()
                                        catalogSyncedAt = now
                                        database.replaceCatalog(result.products)
                                        prefs.edit()
                                            .remove(PREF_CATALOG_JSON)
                                            .putLong(PREF_CATALOG_SYNCED_AT, now)
                                            .apply()
                                        catalogSyncMessage = "Synchronizováno ${result.products.size} produktů. Fotografie ukládám pro offline použití."
                                        preloadProductImages(context, result.products)
                                    }
                                }
                            }
                        ) { Text(tr(if (catalogSyncing) "Synchronizuji…" else "Synchronizovat katalog")) }
                        OutlinedButton(
                            enabled = !photoSearchBusy && apiToken.isNotBlank(),
                            onClick = { photoPicker.launch("image/*") }
                        ) {
                            Icon(Icons.Default.PhotoCamera, null)
                            Text(tr(if (photoSearchBusy) " Analyzuji…" else " Hledat podle fotografie"))
                        }
                    }
                    if (catalogSyncMessage.isNotBlank()) {
                        Spacer(Modifier.height(6.dp)); Text(tr(catalogSyncMessage))
                    }
                    if (photoSearchMessage.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            tr(photoSearchMessage),
                            color = if (photoSearchMessage.startsWith("Nalezena")) Color(0xFF1B5E20) else Color(0xFFB71C1C),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (catalogSyncedAt > 0L) {
                        Text(tr("Poslední synchronizace: ${formatSyncTime(catalogSyncedAt)} • ${catalog.size} produktů"))
                    } else {
                        Text(tr("Katalog ještě nebyl synchronizován."))
                    }
                    Spacer(Modifier.height(8.dp))
                    val q = catalogQuery.trim().lowercase(Locale.getDefault())
                    val filteredCatalog = when {
                        q.isBlank() -> catalog.take(30)
                        q.length < 3 -> emptyList()
                        else -> catalog.filter {
                        it.name.lowercase(Locale.getDefault()).contains(q) ||
                            it.reference.lowercase(Locale.getDefault()).contains(q) ||
                            it.internalCode.lowercase(Locale.getDefault()).contains(q) ||
                            it.ean.contains(q)
                    }.take(60)
                    }
                    if (q.isNotBlank() && q.length < 3) {
                        Text(tr("Zadejte alespoň 3 znaky."))
                    } else if (q.length >= 3) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .border(
                                    2.dp,
                                    if (filteredCatalog.isEmpty()) Color(0xFFB71C1C) else Color(0xFF1B5E20),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(10.dp)
                        ) {
                            Text(
                                tr(if (filteredCatalog.isEmpty()) "Žádná položka nebyla nalezena." else "Nalezeno: ${filteredCatalog.size} položek"),
                                color = if (filteredCatalog.isEmpty()) Color(0xFFB71C1C) else Color(0xFF1B5E20),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    LazyColumn {
                        items(filteredCatalog) { product ->
                            ListItem(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .border(2.dp, Color(0xFF1B5E20), RoundedCornerShape(12.dp)),
                                leadingContent = {
                                    if (product.imageUrl.isNotBlank()) AsyncImage(
                                        model = product.imageUrl,
                                        contentDescription = product.name,
                                        modifier = Modifier.size(120.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                },
                                headlineContent = { Text(tr(product.name), fontWeight = FontWeight.Bold) },
                                supportingContent = {
                                    Column {
                                        Text(tr(listOf(product.reference, product.internalCode, product.ean).filter { it.isNotBlank() }.distinct().joinToString(" • ")))
                                        Text(tr(formatPrice(product.price, product.currency)), style = MaterialTheme.typography.titleMedium)
                                        Text(tr(if (product.quantity > 0) "Skladem: ${product.quantity} ks" else "Není skladem"))
                                    }
                                },
                                trailingContent = { OutlinedButton(onClick = { selectedCatalogProduct = product }) { Text(tr("Detail")) } }
                            )
                            HorizontalDivider()
                        }
                    }
                }

                MainTab.SETTINGS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 24.dp)
                    ) {
                    OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(tr("Aktuální značka"), style = MaterialTheme.typography.labelMedium)
                                Text("${brand.displayName} • ${brand.site}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(onClick = onChangeBrand) { Text(tr("Změnit značku")) }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(tr("Propojení s PrestaShopem"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(apiUrl, { apiUrl = it }, label = { Text(tr("API adresa")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(apiToken, { apiToken = it }, label = { Text(tr("Přístupový token")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { saveConnection() }) { Text(tr("Uložit")) }
                        OutlinedButton(onClick = { configScanning = !configScanning }) {
                            Icon(Icons.Default.QrCodeScanner, null)
                            Text(tr(if (configScanning) " Zavřít QR" else " Načíst QR"))
                        }
                    }
                    if (configScanning) {
                        Spacer(Modifier.height(8.dp))
                        ScannerView(scanQr = true, enabled = true, duplicateDelayMs = 1200L, heightDp = scannerHeightDp, allowZoom = true, searchColor = brandAccent) { value ->
                            parseConfigurationQr(value)?.let { config ->
                                apiUrl = config.first
                                apiToken = config.second
                                saveConnection()
                                configScanning = false
                                Toast.makeText(context, tr("Propojení bylo načteno z QR kódu."), Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(tr("Režimy skenování"), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = scanMode == ScanMode.SINGLE, onClick = { scanMode = ScanMode.SINGLE; saveScanSettings() })
                                Text(tr("Ruční skenování"), style = MaterialTheme.typography.titleSmall)
                            }
                            Text(tr("EAN lze načíst automaticky po zaměření, nebo až po klepnutí do skenovacího okna."))
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = manualEanConfirm == ManualEanConfirm.TAP, onClick = { manualEanConfirm = ManualEanConfirm.TAP; scanMode = ScanMode.SINGLE; saveScanSettings() })
                                Text(tr("Výběr EAN ručně – klepnutím do okna"))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = manualEanConfirm == ManualEanConfirm.AUTOMATIC, onClick = { manualEanConfirm = ManualEanConfirm.AUTOMATIC; scanMode = ScanMode.SINGLE; saveScanSettings() })
                                Text(tr("Výběr EAN automaticky"))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(tr("Prodleva po potvrzení: ${"%.1f".format(singleDelaySeconds)} s"))
                            Slider(
                                value = singleDelaySeconds,
                                onValueChange = { singleDelaySeconds = it },
                                onValueChangeFinished = { saveScanSettings() },
                                valueRange = 0f..10f,
                                steps = 99
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = scanMode == ScanMode.CONTINUOUS, onClick = { scanMode = ScanMode.CONTINUOUS; saveScanSettings() })
                                Text(tr("Kontinuální skenování"), style = MaterialTheme.typography.titleSmall)
                            }
                            Text(tr("EAN se načte automaticky a po nastavené prodlevě se hledá další kód."))
                            Spacer(Modifier.height(8.dp))
                            Text(tr("Prodleva mezi skeny: ${"%.1f".format(duplicateDelaySeconds)} s"))
                            Slider(
                                value = duplicateDelaySeconds,
                                onValueChange = { duplicateDelaySeconds = it },
                                onValueChangeFinished = { saveScanSettings() },
                                valueRange = 0f..10f,
                                steps = 99
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Switch(checked = quickInventory, onCheckedChange = { quickInventory = it; saveScanSettings() })
                            Spacer(Modifier.size(8.dp))
                            Column {
                                Text(tr("Rychlá inventura"), style = MaterialTheme.typography.titleSmall)
                                Text(tr("Bez potvrzovacího proužku a dialogů; pouze pípnutí, vibrace a zvýšení počtu."), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Switch(checked = ttsEnabled, onCheckedChange = { ttsEnabled = it; saveScanSettings() })
                        Spacer(Modifier.size(8.dp))
                        Text(tr("Hlasová odezva"))
                    }
                    Spacer(Modifier.height(18.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text(tr("Databáze nožů"), style = MaterialTheme.typography.titleSmall)
                    Text(tr(if (catalogSyncedAt > 0L) "${catalog.size} produktů • ${formatSyncTime(catalogSyncedAt)}" else "Katalog ještě nebyl synchronizován"))
                    Spacer(Modifier.height(12.dp))
                    Text(tr("Délka vibrace: ${vibrationMs.toInt()} ms"))
                    Slider(
                        value = vibrationMs,
                        onValueChange = { vibrationMs = it },
                        onValueChangeFinished = { saveScanSettings() },
                        valueRange = 0f..500f,
                        steps = 9
                    )
                    Text(tr("0 ms = vibrace vypnuta"), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Switch(
                            checked = gloveMode,
                            onCheckedChange = { gloveMode = it; saveScanSettings() }
                        )
                        Spacer(Modifier.size(8.dp))
                        Column {
                            Text(tr("Skladník v rukavicích"), style = MaterialTheme.typography.titleSmall)
                            Text(tr("Větší ovládací prvky při skenování a ručním zadávání."), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text(tr("Vzhled"), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Switch(
                            checked = darkTheme,
                            onCheckedChange = onDarkThemeChange
                        )
                        Spacer(Modifier.size(8.dp))
                        Column {
                            Text(tr(if (darkTheme) "Tmavý vzhled" else "Světlý vzhled"), style = MaterialTheme.typography.titleSmall)
                            Text(tr("Přepínání světlého a tmavého motivu aplikace."), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(tr("Jazyk"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !english,
                            onClick = { onLanguageChange(false) },
                            label = { Text(tr("Čeština")) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = english,
                            onClick = { onLanguageChange(true) },
                            label = { Text(tr("Angličtina")) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(tr(status))
                    Spacer(Modifier.height(18.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null)
                        Spacer(Modifier.size(8.dp))
                        Column {
                            Text(tr("O aplikaci"), style = MaterialTheme.typography.titleSmall)
                            Text(tr("PrestaStockMobile ${BuildConfig.VERSION_NAME}"))
                            Text(if (english) "Automatic updates via GitHub" else "Automatické aktualizace přes GitHub")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onCheckUpdate,
                        enabled = !checkingUpdate,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (checkingUpdate) {
                            if (english) "Checking…" else "Kontroluji…"
                        } else {
                            if (english) "Check for updates" else "Zkontrolovat aktualizace"
                        })
                    }
                    Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
        }
    }

    if (manualEntryOpen) {
        DisposableEffect(manualEntryOpen) {
            onDispose { setDeviceTorch(context, false) }
        }
        AlertDialog(
            onDismissRequest = {
                setDeviceTorch(context, false)
                manualEanTorchEnabled = false
                manualEntryOpen = false
            },
            title = { Text(tr("Zadat položku ručně")) },
            text = {
                Column {
                    OutlinedTextField(
                        value = manualName,
                        onValueChange = { manualName = it },
                        label = { Text(tr("Název")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = manualEan,
                        onValueChange = { manualEan = it.filter(Char::isDigit) },
                        label = { Text(tr("EAN")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            manualEanTorchEnabled = !manualEanTorchEnabled
                            if (!setDeviceTorch(context, manualEanTorchEnabled)) {
                                manualEanTorchEnabled = false
                                Toast.makeText(context, tr("LED osvětlení se nepodařilo zapnout."), Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.FlashlightOn, contentDescription = null)
                        Text(tr(if (manualEanTorchEnabled) " Vypnout LED" else " Zapnout LED"))
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = manualName.isNotBlank() && manualEan.isNotBlank(),
                    onClick = {
                        addProduct(
                            ConfirmedScan(
                                ean = manualEan.trim(),
                                name = manualName.trim(),
                                reference = "",
                                imageUrl = "",
                                price = 0.0,
                                currency = "CZK"
                            )
                        )
                        setDeviceTorch(context, false)
                        manualEanTorchEnabled = false
                        manualEntryOpen = false
                        currentTab = MainTab.SCAN
                        scanning = true
                    }
                ) { Text(tr("Přidat")) }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    setDeviceTorch(context, false)
                    manualEanTorchEnabled = false
                    manualEntryOpen = false
                }) { Text(tr("Zrušit")) }
            }
        )
    }

    if (manualCodeEntryOpen) {
        DisposableEffect(manualCodeEntryOpen) {
            onDispose { setDeviceTorch(context, false) }
        }
        AlertDialog(
            onDismissRequest = {
                manualCodeTorchEnabled = false
                setDeviceTorch(context, false)
                manualCodeEntryOpen = false
            },
            title = { Text(tr("Zadat ručně jiný kód")) },
            text = {
                Column {
                    Text(tr("Zadejte název položky a interní, dodavatelský nebo skladový kód, například 576-231."))
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = manualCodeName,
                        onValueChange = { manualCodeName = it },
                        label = { Text(tr("Název")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = manualCode,
                        onValueChange = { manualCode = it },
                        label = { Text(tr("Interní / dodavatelský kód")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            manualCodeTorchEnabled = !manualCodeTorchEnabled
                            if (!setDeviceTorch(context, manualCodeTorchEnabled)) {
                                manualCodeTorchEnabled = false
                                Toast.makeText(context, tr("LED osvětlení se nepodařilo zapnout."), Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (manualCodeTorchEnabled) Color(0xFFFFF3CD) else Color.Transparent,
                            contentColor = Color.Black
                        )
                    ) {
                        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.FlashlightOn, null)
                            if (manualCodeTorchEnabled) {
                                Canvas(Modifier.fillMaxSize()) {
                                    drawLine(Color.Red, Offset(3.dp.toPx(), 21.dp.toPx()), Offset(21.dp.toPx(), 3.dp.toPx()), 2.5.dp.toPx(), StrokeCap.Round)
                                }
                            }
                        }
                        Text(tr(if (manualCodeTorchEnabled) " Vypnout LED" else " Zapnout LED"))
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            setDeviceTorch(context, false)
                            manualCodeTorchEnabled = false
                            manualCodeEntryOpen = false
                            manualMagnifierOpen = true
                        }
                    ) {
                        Text(tr("🔍 Otevřít fotoaparát s lupou (3×)"))
                    }
                }
            },
            confirmButton = {
                Button(enabled = manualCodeName.isNotBlank() && manualCode.isNotBlank(), onClick = {
                    val code = manualCode.trim()
                    val name = manualCodeName.trim()
                    addProduct(
                        ConfirmedScan(
                            ean = code,
                            name = name,
                            reference = code,
                            imageUrl = "",
                            price = 0.0,
                            currency = "CZK"
                        )
                    )
                    manualCodeTorchEnabled = false
                    setDeviceTorch(context, false)
                    manualCodeEntryOpen = false
                    scanning = true
                    currentTab = MainTab.SCAN
                }) { Text(tr("Vložit")) }
            },
            dismissButton = { OutlinedButton(onClick = {
                manualCodeTorchEnabled = false
                setDeviceTorch(context, false)
                manualCodeEntryOpen = false
            }) { Text(tr("Zrušit")) } }
        )
    }

    if (manualMagnifierOpen) {
        AlertDialog(
            onDismissRequest = { manualMagnifierOpen = false },
            title = { Text(tr("Lupa – zadání jiného kódu")) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    MagnifierView(defaultZoom = 3f, heightDp = 260f)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        tr("Podle zvětšeného obrazu opište název a interní, dodavatelský nebo skladový kód."),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = manualCodeName,
                        onValueChange = { manualCodeName = it },
                        label = { Text(tr("Název")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = manualCode,
                        onValueChange = { manualCode = it },
                        label = { Text(tr("Interní / dodavatelský kód")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = manualCodeName.isNotBlank() && manualCode.isNotBlank(),
                    onClick = {
                        val code = manualCode.trim()
                        val name = manualCodeName.trim()
                        addProduct(
                            ConfirmedScan(
                                ean = code,
                                name = name,
                                reference = code,
                                imageUrl = "",
                                price = 0.0,
                                currency = "CZK"
                            )
                        )
                        manualMagnifierOpen = false
                        scanning = true
                        currentTab = MainTab.SCAN
                    }
                ) { Text(tr("Vložit")) }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    manualMagnifierOpen = false
                    manualCodeEntryOpen = true
                }) { Text(tr("Zpět")) }
            }
        )
    }

    selectedCatalogProduct?.let { product ->
        AlertDialog(
            onDismissRequest = { selectedCatalogProduct = null },
            title = { Text(tr(product.name)) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (product.imageUrl.isNotBlank()) {
                        AsyncImage(product.imageUrl, product.name, Modifier.fillMaxWidth().height(230.dp), contentScale = ContentScale.Fit)
                        Spacer(Modifier.height(8.dp))
                    }
                    Text(tr(formatPrice(product.price, product.currency)), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(tr(product.reference))
                    if (product.internalCode.isNotBlank() && product.internalCode != product.reference) Text(tr("Interní kód: ${product.internalCode}"))
                    if (product.ean.isNotBlank()) Text(tr("EAN: ${product.ean}"))
                    Text(tr(if (product.quantity > 0) "Skladem: ${product.quantity} ks" else "Není skladem"))
                }
            },
            confirmButton = {
                Button(onClick = {
                    val found = ConfirmedScan(product.ean.ifBlank { product.reference }, product.name, product.reference, product.imageUrl, product.price, product.currency)
                    addProduct(found)
                    selectedCatalogProduct = null
                }) { Text(tr("Přidat do inventury")) }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (product.productUrl.isNotBlank()) OutlinedButton(onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(product.productUrl))) }
                    }) { Text(tr("Otevřít na ganzo.cz")) }
                    IconButton(onClick = { selectedCatalogProduct = null }) { Icon(Icons.Default.Close, "Zavřít") }
                }
            }
        )
    }

    confirmedScan?.let { item ->
        AlertDialog(
            onDismissRequest = { },
            title = { Text(tr("EAN úspěšně načten")) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (item.imageUrl.isNotBlank()) {
                        val productUrl = catalog.firstOrNull { it.ean == item.ean }?.productUrl.orEmpty()
                        AsyncImage(
                            model = item.imageUrl,
                            contentDescription = item.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                                .then(if (productUrl.isNotBlank()) Modifier.clickable {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(productUrl))) }
                                } else Modifier),
                            contentScale = ContentScale.Fit
                        )
                        if (productUrl.isNotBlank()) Text(tr("Klepnutím na fotografii otevřít produkt"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                    }
                    Text(tr("EAN: ${item.ean}"))
                    Spacer(Modifier.height(8.dp))
                    Text(tr(item.name), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    if (item.reference.isNotBlank()) Text(tr("Kód: ${item.reference}"))
                }
            },
            confirmButton = {
                if (gloveMode) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { stopScanning() },
                            modifier = Modifier.fillMaxWidth().height(68.dp)
                        ) { Icon(Icons.Default.Close, "Ukončit skenování"); Spacer(Modifier.width(8.dp)); Text(tr("Zavřít")) }
                        OutlinedButton(
                            onClick = {
                                confirmedScan = null
                                overlayState = ScannerOverlayState.SEARCHING
                                scanFeedback = null
                                status = "Položka byla ignorována"
                                unlockAfterSingleDelay()
                            },
                            modifier = Modifier.fillMaxWidth().height(68.dp)
                        ) { Text(tr("Ignorovat")) }
                        Button(
                            onClick = {
                                addProduct(item)
                                confirmedScan = null
                                overlayState = ScannerOverlayState.SUCCESS
                                val total = rows.firstOrNull { it.ean == item.ean }?.quantity ?: 1
                                scanFeedback = ScanFeedback(item.name, "Celkem: $total ks", true, item.imageUrl, total)
                                scope.launch {
                                    delay(600)
                                    scanFeedback = null
                                    overlayState = ScannerOverlayState.SEARCHING
                                }
                                unlockAfterSingleDelay()
                            },
                            modifier = Modifier.fillMaxWidth().height(68.dp)
                        ) { Text(tr("Přidat")) }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        IconButton(
                            onClick = { stopScanning() },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.Close, "Ukončit skenování")
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    confirmedScan = null
                                    overlayState = ScannerOverlayState.SEARCHING
                                    scanFeedback = null
                                    status = "Položka byla ignorována"
                                    unlockAfterSingleDelay()
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text(tr("Ignorovat"), maxLines = 1) }
                            Button(
                                onClick = {
                                    addProduct(item)
                                    confirmedScan = null
                                    overlayState = ScannerOverlayState.SUCCESS
                                    val total = rows.firstOrNull { it.ean == item.ean }?.quantity ?: 1
                                    scanFeedback = ScanFeedback(item.name, "Celkem: $total ks", true, item.imageUrl, total)
                                    scope.launch {
                                        delay(600)
                                        scanFeedback = null
                                        overlayState = ScannerOverlayState.SEARCHING
                                    }
                                    unlockAfterSingleDelay()
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text(tr("Přidat"), maxLines = 1) }
                        }
                    }
                }
            },
            dismissButton = { }
        )
    }

    failedScan?.let { failed ->
        var manualEan by remember(failed.detectedEan) { mutableStateOf(failed.detectedEan) }
        var manualBusy by remember(failed.detectedEan) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { },
            title = { Text(tr("EAN nebyl nalezen")) },
            text = {
                Column {
                    Text(tr(failed.error))
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = manualEan,
                        onValueChange = { manualEan = it.filter(Char::isDigit) },
                        label = { Text(tr("Zadat EAN ručně")) },
                        singleLine = true,
                        enabled = !manualBusy,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(enabled = manualEan.isNotBlank() && !manualBusy, onClick = {
                    manualBusy = true
                    scope.launch {
                        val result = ProductApi.lookup(apiUrl, apiToken, manualEan)
                        val product = result.product
                        if (product == null) {
                            manualBusy = false
                            status = result.error ?: "EAN $manualEan nebyl nalezen."
                            Toast.makeText(context, tr(status), Toast.LENGTH_LONG).show()
                        } else {
                            beepSuccess()
                            failedScan = null
                            val found = ConfirmedScan(product.ean, product.name, product.reference, product.imageUrl, product.price, product.currency)
                            if (scanMode == ScanMode.SINGLE) {
                                confirmedScan = found
                                status = "Nalezeno: ${product.name}"
                            } else {
                                addProduct(found)
                                scanLocked = false
                            }
                        }
                    }
                }) { Text(tr(if (manualBusy) "Hledám…" else "Vyhledat")) }
            },
            dismissButton = {
                OutlinedButton(enabled = !manualBusy, onClick = {
                    failedScan = null
                    scanLocked = false
                    overlayState = ScannerOverlayState.SEARCHING
                    scanFeedback = null
                    status = "EAN byl ignorován"
                }) { Text(tr("Ignorovat")) }
            }
        )
    }
}


private class InventoryDatabase(context: Context, brand: BrandProfile) : SQLiteOpenHelper(context, if (brand == BrandProfile.GANZO) "prestastock.db" else "prestastock_${brand.id}.db", null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE catalog(ean TEXT, name TEXT NOT NULL, reference TEXT, internal_code TEXT, image_url TEXT, price REAL, currency TEXT, quantity INTEGER, product_url TEXT)")
        db.execSQL("CREATE INDEX idx_catalog_ean ON catalog(ean)")
        db.execSQL("CREATE INDEX idx_catalog_reference ON catalog(reference)")
        db.execSQL("CREATE TABLE scan_history(id INTEGER PRIMARY KEY AUTOINCREMENT, ean TEXT, name TEXT, reference TEXT, image_url TEXT, scanned_at INTEGER)")
        db.execSQL("CREATE TABLE inventory_draft(ean TEXT PRIMARY KEY, name TEXT NOT NULL, reference TEXT, quantity INTEGER NOT NULL, image_url TEXT, price REAL, currency TEXT)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("CREATE TABLE IF NOT EXISTS inventory_draft(ean TEXT PRIMARY KEY, name TEXT NOT NULL, reference TEXT, quantity INTEGER NOT NULL, image_url TEXT, price REAL, currency TEXT)")
        }
    }
    fun replaceCatalog(products: List<CatalogProduct>) {
        writableDatabase.beginTransaction()
        try {
            writableDatabase.delete("catalog", null, null)
            products.forEach { p ->
                writableDatabase.insert("catalog", null, ContentValues().apply {
                    put("ean", p.ean); put("name", p.name); put("reference", p.reference); put("internal_code", p.internalCode)
                    put("image_url", p.imageUrl); put("price", p.price); put("currency", p.currency); put("quantity", p.quantity); put("product_url", p.productUrl)
                })
            }
            writableDatabase.setTransactionSuccessful()
        } finally { writableDatabase.endTransaction() }
    }
    fun loadCatalog(): List<CatalogProduct> {
        val result = mutableListOf<CatalogProduct>()
        readableDatabase.rawQuery("SELECT ean,name,reference,internal_code,image_url,price,currency,quantity,product_url FROM catalog", null).use { c ->
            while (c.moveToNext()) result += CatalogProduct(c.getString(0).orEmpty(), c.getString(1).orEmpty(), c.getString(2).orEmpty(), c.getString(3).orEmpty(), c.getString(4).orEmpty(), c.getDouble(5), c.getString(6).orEmpty().ifBlank { "CZK" }, c.getInt(7), c.getString(8).orEmpty())
        }
        return result
    }
    fun addHistory(entry: ScanHistoryEntry) {
        writableDatabase.insert("scan_history", null, ContentValues().apply { put("ean", entry.ean); put("name", entry.name); put("reference", entry.reference); put("image_url", entry.imageUrl); put("scanned_at", entry.scannedAt) })
        writableDatabase.execSQL("DELETE FROM scan_history WHERE id NOT IN (SELECT id FROM scan_history ORDER BY id DESC LIMIT 5)")
    }
    fun loadHistory(limit: Int): List<ScanHistoryEntry> {
        val result = mutableListOf<ScanHistoryEntry>()
        readableDatabase.rawQuery("SELECT ean,name,reference,image_url,scanned_at FROM scan_history ORDER BY id DESC LIMIT ?", arrayOf(limit.toString())).use { c ->
            while (c.moveToNext()) result += ScanHistoryEntry(c.getString(0).orEmpty(), c.getString(1).orEmpty(), c.getString(2).orEmpty(), c.getString(3).orEmpty(), c.getLong(4))
        }
        return result
    }
    fun deleteLatestHistory() {
        writableDatabase.execSQL("DELETE FROM scan_history WHERE id = (SELECT id FROM scan_history ORDER BY id DESC LIMIT 1)")
    }
    fun saveDraft(rows: List<InventoryItem>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("inventory_draft", null, null)
            rows.forEach { row ->
                db.insertOrThrow("inventory_draft", null, ContentValues().apply {
                    put("ean", row.ean); put("name", row.name); put("reference", row.reference)
                    put("quantity", row.quantity); put("image_url", row.imageUrl)
                    put("price", row.price); put("currency", row.currency)
                })
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
    fun loadDraft(): List<InventoryItem> {
        val result = mutableListOf<InventoryItem>()
        readableDatabase.rawQuery("SELECT ean,name,reference,quantity,image_url,price,currency FROM inventory_draft", null).use { c ->
            while (c.moveToNext()) result += InventoryItem(
                ean = c.getString(0).orEmpty(), name = c.getString(1).orEmpty(), reference = c.getString(2).orEmpty(),
                quantity = c.getInt(3).coerceAtLeast(1), imageUrl = c.getString(4).orEmpty(),
                price = c.getDouble(5), currency = c.getString(6).orEmpty()
            )
        }
        return result
    }
}

private fun formatHistoryTime(time: Long): String = java.text.SimpleDateFormat("HH:mm:ss", Locale("cs", "CZ")).format(java.util.Date(time))

private fun preloadProductImages(context: Context, products: List<CatalogProduct>) {
    val loader = coil.ImageLoader(context)
    products.asSequence().map { it.imageUrl }.filter { it.isNotBlank() }.distinct().forEach { url ->
        loader.enqueue(
            ImageRequest.Builder(context)
                .data(url)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
        )
    }
}

private fun saveCatalog(products: List<CatalogProduct>): String {
    val array = JSONArray()
    products.forEach { product ->
        array.put(JSONObject().apply {
            put("ean", product.ean); put("name", product.name); put("reference", product.reference); put("internal_code", product.internalCode)
            put("image_url", product.imageUrl); put("price", product.price); put("currency", product.currency)
            put("quantity", product.quantity); put("product_url", product.productUrl)
        })
    }
    return array.toString()
}

private fun loadCatalog(raw: String): List<CatalogProduct> = runCatching {
    val array = JSONArray(raw)
    buildList {
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            add(CatalogProduct(
                item.optString("ean"), item.optString("name"), item.optString("reference"), item.optString("internal_code", item.optString("supplier_reference")),
                item.optString("image_url"), item.optDouble("price", 0.0),
                item.optString("currency", "CZK"), item.optInt("quantity", 0), item.optString("product_url")
            ))
        }
    }
}.getOrDefault(emptyList())

private fun formatPrice(price: Double, currency: String): String =
    java.text.NumberFormat.getCurrencyInstance(Locale("cs", "CZ")).run {
        this.currency = runCatching { java.util.Currency.getInstance(currency) }.getOrNull() ?: java.util.Currency.getInstance("CZK")
        format(price)
    }

private fun formatSyncTime(time: Long): String =
    java.text.SimpleDateFormat("d. M. yyyy HH:mm", Locale("cs", "CZ")).format(java.util.Date(time))

private fun prepareCzechSpeech(text: String): String {
    val pronunciationText = text
        .replace(Regex("Fireberd", RegexOption.IGNORE_CASE), "Fajrberd")
        .replace(Regex("Firebird", RegexOption.IGNORE_CASE), "Fajrbérd")
        .replace(Regex("\\bSRM\\b", RegexOption.IGNORE_CASE), "es er em")
        .replace(Regex("Ruike", RegexOption.IGNORE_CASE), "Rajk")
        .replace(Regex("Sanrenmu", RegexOption.IGNORE_CASE), "San ren mu")
        .replace(Regex("Morakniv", RegexOption.IGNORE_CASE), "Móra kniv")
        .replace(Regex("Adimanti", RegexOption.IGNORE_CASE), "Adymanty")
        .replace(Regex("\\bby\\b", RegexOption.IGNORE_CASE), "baj")
    val letterNames = mapOf(
        'A' to "á", 'B' to "bé", 'C' to "cé", 'D' to "dé", 'E' to "é",
        'F' to "ef", 'G' to "gé", 'H' to "há", 'I' to "í", 'J' to "jé",
        'K' to "ká", 'L' to "el", 'M' to "em", 'N' to "en", 'O' to "ó",
        'P' to "pé", 'Q' to "kvé", 'R' to "er", 'S' to "es", 'T' to "té",
        'U' to "ú", 'V' to "vé", 'W' to "dvojité vé", 'X' to "iks",
        'Y' to "ypsilon", 'Z' to "zet"
    )
    val digitNames = mapOf('0' to "nula", '1' to "jedna", '2' to "dva", '3' to "tři", '4' to "čtyři", '5' to "pět", '6' to "šest", '7' to "sedm", '8' to "osm", '9' to "devět")
    return Regex("[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*").replace(pronunciationText) { match ->
        val token = match.value
        if (token.any(Char::isLetter) && token.any(Char::isDigit)) {
            token.filter { it.isLetterOrDigit() }.toCharArray().joinToString(" ") { ch: Char ->
                when {
                    ch.isLetter() -> letterNames[ch.uppercaseChar()] ?: ch.toString()
                    else -> digitNames[ch] ?: ch.toString()
                }
            }
        } else token
    }.replace(Regex("\\s+"), " ").trim()
}

private fun czechNumberWords(number: Int): String {
    if (number < 0) return "mínus ${czechNumberWords(-number)}"
    if (number == 0) return "nula"
    val units = arrayOf("", "jedna", "dva", "tři", "čtyři", "pět", "šest", "sedm", "osm", "devět")
    val teens = arrayOf("deset", "jedenáct", "dvanáct", "třináct", "čtrnáct", "patnáct", "šestnáct", "sedmnáct", "osmnáct", "devatenáct")
    val tens = arrayOf("", "", "dvacet", "třicet", "čtyřicet", "padesát", "šedesát", "sedmdesát", "osmdesát", "devadesát")
    val hundreds = arrayOf("", "sto", "dvě stě", "tři sta", "čtyři sta", "pět set", "šest set", "sedm set", "osm set", "devět set")

    fun underThousand(n: Int): String {
        val parts = mutableListOf<String>()
        if (n >= 100) parts += hundreds[n / 100]
        val rest = n % 100
        when {
            rest >= 20 -> {
                parts += tens[rest / 10]
                if (rest % 10 != 0) parts += units[rest % 10]
            }
            rest >= 10 -> parts += teens[rest - 10]
            rest > 0 -> parts += units[rest]
        }
        return parts.joinToString(" ")
    }

    if (number < 1000) return underThousand(number)
    if (number < 1_000_000) {
        val thousands = number / 1000
        val remainder = number % 1000
        val thousandWord = when {
            thousands == 1 -> "tisíc"
            thousands in 2..4 -> "${underThousand(thousands)} tisíce"
            else -> "${underThousand(thousands)} tisíc"
        }
        return listOf(thousandWord, underThousand(remainder)).filter { it.isNotBlank() }.joinToString(" ")
    }
    return number.toString()
}

private fun parseConfigurationQr(value: String): Pair<String, String>? = runCatching {
    val raw = value.trim()
    val uri = Uri.parse(raw)
    if (!uri.scheme.equals("prestastockmobile", ignoreCase = true) ||
        !uri.host.equals("configure", ignoreCase = true)) return@runCatching null
    val api = uri.getQueryParameter("api")?.trim()?.trimEnd('/').orEmpty()
    val token = uri.getQueryParameter("token")?.trim().orEmpty()
    if (api.startsWith("https://", ignoreCase = true) && token.isNotBlank()) api to token else null
}.getOrNull()

private fun encodeDraftRows(rows: List<InventoryItem>): String {
    val array = JSONArray()
    rows.forEach { row ->
        array.put(JSONObject().apply {
            put("ean", row.ean)
            put("name", row.name)
            put("reference", row.reference)
            put("quantity", row.quantity)
            put("imageUrl", row.imageUrl)
            put("price", row.price)
            put("currency", row.currency)
        })
    }
    return array.toString()
}

private fun loadDraftRows(json: String): List<InventoryItem> = runCatching {
    val array = JSONArray(json)
    buildList {
        for (i in 0 until array.length()) {
            val row = array.optJSONObject(i) ?: continue
            val ean = row.optString("ean")
            if (ean.isBlank()) continue
            add(InventoryItem(
                ean = ean,
                name = row.optString("name"),
                reference = row.optString("reference"),
                quantity = row.optInt("quantity", 1).coerceAtLeast(1),
                imageUrl = row.optString("imageUrl"),
                price = row.optDouble("price", 0.0),
                currency = row.optString("currency")
            ))
        }
    }
}.getOrDefault(emptyList())

private fun loadDraftScanHistory(json: String): List<String> = runCatching {
    val array = JSONArray(json)
    buildList {
        for (i in 0 until array.length()) {
            array.optString(i).takeIf { it.isNotBlank() }?.let(::add)
        }
    }
}.getOrDefault(emptyList())

private tailrec fun Context.findComponentActivity(): ComponentActivity = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> throw IllegalStateException("Nelze najít aktivitu fotoaparátu")
}

@Composable
private fun MagnifierView(defaultZoom: Float = 3f, heightDp: Float = 420f) {
    val context = LocalContext.current
    var zoom by remember { mutableStateOf(defaultZoom) }
    var torch by remember { mutableStateOf(false) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    LaunchedEffect(Unit) { if (!granted) permissionLauncher.launch(Manifest.permission.CAMERA) }
    DisposableEffect(Unit) {
        onDispose {
            camera?.cameraControl?.enableTorch(false)
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener({ runCatching { future.get().unbindAll() } }, ContextCompat.getMainExecutor(context))
        }
    }
    LaunchedEffect(camera, zoom) {
        val maxZoom = camera?.cameraInfo?.zoomState?.value?.maxZoomRatio ?: 1f
        camera?.cameraControl?.setZoomRatio(zoom.coerceIn(1f, maxZoom))
    }
    LaunchedEffect(camera, torch) { camera?.cameraControl?.enableTorch(torch) }
    if (!granted) { Text(tr("Pro použití lupy povolte přístup k fotoaparátu.")); return }
    Column {
        Box(Modifier.fillMaxWidth().height(heightDp.dp).clip(RoundedCornerShape(14.dp)).background(Color.Black)) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                        post {
                            val future = ProcessCameraProvider.getInstance(ctx)
                            future.addListener({
                                val provider = future.get()
                                val preview = Preview.Builder().build().also { it.setSurfaceProvider(surfaceProvider) }
                                provider.unbindAll()
                                camera = provider.bindToLifecycle(ctx.findComponentActivity(), CameraSelector.DEFAULT_BACK_CAMERA, preview)
                            }, ContextCompat.getMainExecutor(ctx))
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(1f, 2f, 3f, 5f).forEach { value ->
                OutlinedButton(onClick = { zoom = value }, modifier = Modifier.weight(1f)) { Text(tr("${value.toInt()}×")) }
            }
        }
        OutlinedButton(onClick = { torch = !torch }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.FlashlightOn, null)
            Text(tr(if (torch) " Vypnout LED" else " Zapnout LED"))
        }
    }
}

@Composable
private fun BatchPhotoCamera(onCaptured: (Uri) -> Unit, onGallery: () -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    var camera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var torch by remember { mutableStateOf(false) }
    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var readableHits by remember { mutableStateOf<List<PhotoBarcodeHit>>(emptyList()) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }

    LaunchedEffect(Unit) { if (!granted) permissionLauncher.launch(Manifest.permission.CAMERA) }
    LaunchedEffect(camera, torch) { camera?.cameraControl?.enableTorch(torch) }

    // Živá kontrola používá bitmapu skutečně viditelného PreviewView. Díky tomu jsou
    // souřadnice zelených značek přesné a zároveň lze použít víceprůchodové čtení
    // podobné finální analýze fotografie.
    LaunchedEffect(previewView, granted) {
        while (granted && previewView != null) {
            val bitmap = withContext(Dispatchers.Main) { previewView?.bitmap }
            if (bitmap != null && bitmap.width > 80 && bitmap.height > 80) {
                val hits = detectBarcodesLiveBitmap(bitmap)
                readableHits = hits
                bitmap.recycle()
            }
            delay(1200)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            camera?.cameraControl?.enableTorch(false)
            val f = ProcessCameraProvider.getInstance(context)
            f.addListener({ runCatching { f.get().unbindAll() } }, ContextCompat.getMainExecutor(context))
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (granted) {
            AndroidView(factory = { ctx ->
                PreviewView(ctx).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    previewView = this
                    post {
                        val future = ProcessCameraProvider.getInstance(ctx)
                        future.addListener({
                            val provider = future.get()
                            val preview = Preview.Builder().build().also { it.setSurfaceProvider(surfaceProvider) }
                            val capture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY).build()
                            imageCapture = capture
                            provider.unbindAll()
                            camera = provider.bindToLifecycle(ctx.findComponentActivity(), CameraSelector.DEFAULT_BACK_CAMERA, preview, capture)
                        }, ContextCompat.getMainExecutor(ctx))
                    }
                }
            }, modifier = Modifier.fillMaxSize())

            Canvas(Modifier.fillMaxSize()) {
                readableHits.forEach { hit ->
                    val p = Offset(
                        (hit.cx / (previewView?.width?.toFloat()?.coerceAtLeast(1f) ?: size.width)).coerceIn(0f, 1f) * size.width,
                        (hit.cy / (previewView?.height?.toFloat()?.coerceAtLeast(1f) ?: size.height)).coerceIn(0f, 1f) * size.height
                    )
                    drawCircle(color = Color(0xFF34D17A), radius = 10.dp.toPx(), center = p)
                    drawCircle(color = Color.White, radius = 3.dp.toPx(), center = p)
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color.Black.copy(alpha = 0.58f))
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Zavřít", tint = Color.White) }
                Text(tr("Čitelné EAN: ${readableHits.size}"), color = Color.White, fontWeight = FontWeight.Bold)
                IconButton(onClick = { torch = !torch }) {
                    Icon(Icons.Default.FlashlightOn, if (torch) "Vypnout LED" else "Zapnout LED", tint = if (torch) Color(0xFFFFD54F) else Color.White)
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.62f))
                    .navigationBarsPadding()
                    // Some Xiaomi/MIUI devices report a consumed/zero navigation-bar inset
                    // inside a full-screen Dialog. Keep an explicit safe zone as well so the
                    // shutter controls never sit behind the gesture bar.
                    .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 42.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = onGallery, modifier = Modifier.weight(1f).height(56.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) {
                    Text(tr("Galerie"))
                }
                Button(onClick = {
                    val capture = imageCapture ?: return@Button
                    val file = java.io.File(context.cacheDir, "batch_${System.currentTimeMillis()}.jpg")
                    val options = ImageCapture.OutputFileOptions.Builder(file).build()
                    capture.takePicture(options, ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(output: ImageCapture.OutputFileResults) { onCaptured(Uri.fromFile(file)) }
                        override fun onError(exception: ImageCaptureException) { Toast.makeText(context, tr("Fotografování selhalo: ${exception.message}"), Toast.LENGTH_LONG).show() }
                    })
                }, modifier = Modifier.weight(1f).height(56.dp)) {
                    Icon(Icons.Default.PhotoCamera, null); Text(tr(" Vyfotit"))
                }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(tr("Pro fotografování povolte přístup k fotoaparátu."), color = Color.White, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) { Text(tr("Povolit fotoaparát")) }
                OutlinedButton(onClick = onClose) { Text(tr("Zavřít")) }
            }
        }
    }
}

private suspend fun scanBitmapBarcodes(bitmap: Bitmap, offsetX: Int, offsetY: Int): List<PhotoBarcodeHit> = suspendCancellableCoroutine { cont ->
    val options = BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A).build()
    val scanner = BarcodeScanning.getClient(options)
    scanner.process(InputImage.fromBitmap(bitmap, 0))
        .addOnSuccessListener { codes ->
            val hits = codes.mapNotNull { b ->
                val value = b.rawValue?.filter(Char::isDigit)?.takeIf { it.length in listOf(8, 12, 13) } ?: return@mapNotNull null
                val r = b.boundingBox ?: return@mapNotNull null
                PhotoBarcodeHit(value, offsetX + r.centerX().toFloat(), offsetY + r.centerY().toFloat())
            }
            scanner.close(); if (cont.isActive) cont.resume(hits)
        }
        .addOnFailureListener { scanner.close(); if (cont.isActive) cont.resume(emptyList()) }
}

private suspend fun detectBarcodesLiveBitmap(bitmap: Bitmap): List<PhotoBarcodeHit> = withContext(Dispatchers.Default) {
    val all = mutableListOf<PhotoBarcodeHit>()
    all += scanBitmapBarcodes(bitmap, 0, 0)

    // Pro živý náhled použijeme překrývající se výřezy 2×2 a 3×3.
    // Malé EAN tak dostane ML Kit ve větším efektivním rozlišení ještě před vyfocením.
    for (grid in listOf(2, 3)) {
        val tileW = (bitmap.width * 0.62f / (grid - 1).coerceAtLeast(1)).toInt().coerceAtMost(bitmap.width)
        val tileH = (bitmap.height * 0.62f / (grid - 1).coerceAtLeast(1)).toInt().coerceAtMost(bitmap.height)
        for (gy in 0 until grid) for (gx in 0 until grid) {
            val cx = gx * (bitmap.width - 1) / (grid - 1)
            val cy = gy * (bitmap.height - 1) / (grid - 1)
            val left = (cx - tileW / 2).coerceIn(0, (bitmap.width - tileW).coerceAtLeast(0))
            val top = (cy - tileH / 2).coerceIn(0, (bitmap.height - tileH).coerceAtLeast(0))
            if (tileW > 40 && tileH > 40) {
                val crop = Bitmap.createBitmap(bitmap, left, top, tileW, tileH)
                all += scanBitmapBarcodes(crop, left, top)
                crop.recycle()
            }
        }
    }

    val unique = mutableListOf<PhotoBarcodeHit>()
    val thresholdX = bitmap.width * 0.035f
    val thresholdY = bitmap.height * 0.025f
    for (hit in all) {
        if (unique.none { it.ean == hit.ean && kotlin.math.abs(it.cx - hit.cx) < thresholdX && kotlin.math.abs(it.cy - hit.cy) < thresholdY }) {
            unique += hit
        }
    }
    unique.sortedWith(compareBy<PhotoBarcodeHit> { it.cy }.thenBy { it.cx })
}

private suspend fun detectBarcodesMultiPass(context: Context, uri: Uri): List<String> = withContext(Dispatchers.Default) {
    val bitmap = runCatching {
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            ?: if (uri.scheme == "file") BitmapFactory.decodeFile(uri.path) else null
    }.getOrNull() ?: return@withContext emptyList()
    val all = mutableListOf<PhotoBarcodeHit>()
    all += scanBitmapBarcodes(bitmap, 0, 0)
    // Překrývající se výřezy: malé EAN se ML Kitu předloží ve výrazně větším efektivním rozlišení.
    for (grid in listOf(2, 3)) {
        val tileW = (bitmap.width * 0.62f / (grid - 1).coerceAtLeast(1)).toInt().coerceAtMost(bitmap.width)
        val tileH = (bitmap.height * 0.62f / (grid - 1).coerceAtLeast(1)).toInt().coerceAtMost(bitmap.height)
        for (gy in 0 until grid) for (gx in 0 until grid) {
            val cx = if (grid == 1) bitmap.width / 2 else gx * (bitmap.width - 1) / (grid - 1)
            val cy = if (grid == 1) bitmap.height / 2 else gy * (bitmap.height - 1) / (grid - 1)
            val left = (cx - tileW / 2).coerceIn(0, (bitmap.width - tileW).coerceAtLeast(0))
            val top = (cy - tileH / 2).coerceIn(0, (bitmap.height - tileH).coerceAtLeast(0))
            if (tileW > 40 && tileH > 40) {
                val crop = Bitmap.createBitmap(bitmap, left, top, tileW, tileH)
                all += scanBitmapBarcodes(crop, left, top)
                if (crop !== bitmap) crop.recycle()
            }
        }
    }
    val unique = mutableListOf<PhotoBarcodeHit>()
    val thresholdX = bitmap.width * 0.035f
    val thresholdY = bitmap.height * 0.025f
    for (hit in all) {
        if (unique.none { it.ean == hit.ean && kotlin.math.abs(it.cx - hit.cx) < thresholdX && kotlin.math.abs(it.cy - hit.cy) < thresholdY }) unique += hit
    }
    bitmap.recycle()
    unique.sortedWith(compareBy<PhotoBarcodeHit> { it.cy }.thenBy { it.cx }).map { it.ean }
}

@Composable
private fun ScannerView(scanQr: Boolean, enabled: Boolean, duplicateDelayMs: Long, heightDp: Float, allowZoom: Boolean, zoomRatio: Float = 1f, torchEnabled: Boolean = false, overlayState: ScannerOverlayState = ScannerOverlayState.SEARCHING, manualConfirm: Boolean = false, searchColor: Color = Color(0xFF4285F4), onCode: (String) -> Unit) {
    val context = LocalContext.current
    val currentOnCode by rememberUpdatedState(onCode)
    val currentEnabled by rememberUpdatedState(enabled)
    val currentDelay by rememberUpdatedState(duplicateDelayMs)
    val currentAllowZoom by rememberUpdatedState(allowZoom)
    val currentZoomRatio by rememberUpdatedState(zoomRatio)
    val currentManualConfirm by rememberUpdatedState(manualConfirm)
    var tracked by remember { mutableStateOf<TrackedBarcode?>(null) }
    var pendingCode by remember { mutableStateOf<String?>(null) }
    var confirmPulse by remember { mutableStateOf(0) }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            activeCamera?.cameraControl?.enableTorch(false)
            activeCamera = null
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener({ runCatching { future.get().unbindAll() } }, ContextCompat.getMainExecutor(context))
        }
    }
    LaunchedEffect(activeCamera, torchEnabled) {
        activeCamera?.cameraControl?.enableTorch(torchEnabled)
    }
    LaunchedEffect(activeCamera, zoomRatio) {
        val maxZoom = activeCamera?.cameraInfo?.zoomState?.value?.maxZoomRatio ?: 1f
        activeCamera?.cameraControl?.setZoomRatio(zoomRatio.coerceIn(1f, maxZoom))
    }
    LaunchedEffect(activeCamera) {
        while (activeCamera != null) {
            delay(1100)
            val point = androidx.camera.core.SurfaceOrientedMeteringPointFactory(1f, 1f).createPoint(0.5f, 0.5f)
            activeCamera?.cameraControl?.startFocusAndMetering(
                FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
                    .setAutoCancelDuration(800, java.util.concurrent.TimeUnit.MILLISECONDS)
                    .build()
            )
        }
    }
    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    LaunchedEffect(Unit) { if (!granted) permissionLauncher.launch(Manifest.permission.CAMERA) }
    if (!granted) { Text(tr("Pro skenování povolte přístup k fotoaparátu.")); return }

    Box(
        modifier = Modifier.fillMaxWidth().height(heightDp.dp).clip(RoundedCornerShape(14.dp)).background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    setOnTouchListener { _, event ->
                        if (event.action == android.view.MotionEvent.ACTION_UP) {
                            val point = meteringPointFactory.createPoint(event.x, event.y)
                            activeCamera?.cameraControl?.startFocusAndMetering(
                                FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE).setAutoCancelDuration(900, java.util.concurrent.TimeUnit.MILLISECONDS).build()
                            )
                            if (currentManualConfirm) {
                                pendingCode?.let { value ->
                                    confirmPulse++
                                    pendingCode = null
                                    currentOnCode(value)
                                }
                            }
                            performClick()
                        }
                        true
                    }
                    post {
                        bindCamera(
                            context = ctx,
                            previewView = this,
                            scanQr = scanQr,
                            enabled = { currentEnabled },
                            duplicateDelayMs = { currentDelay },
                            allowZoom = { currentAllowZoom },
                            baseZoom = { currentZoomRatio },
                            manualConfirm = { currentManualConfirm },
                            onPendingCode = { pendingCode = it },
                            onTracked = { tracked = it },
                            onCameraReady = { activeCamera = it },
                            onCode = { currentOnCode(it) }
                        )
                    }
                }
            },
            update = { previewView -> previewView.requestLayout() },
            modifier = Modifier.fillMaxSize()
        )
        BarcodeTrackingOverlay(tracked, overlayState, manualConfirm && pendingCode != null, confirmPulse, searchColor)
        if (manualConfirm && pendingCode != null) {
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xDDFFB300),
                contentColor = Color.Black
            ) {
                Text(tr("Klepnutím do okna načíst EAN"), Modifier.padding(horizontal = 18.dp, vertical = 9.dp), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BarcodeTrackingOverlay(tracked: TrackedBarcode?, state: ScannerOverlayState, readyToConfirm: Boolean = false, confirmPulse: Int = 0, searchColor: Color = Color(0xFF4285F4)) {
    val pulse by animateFloatAsState(if (confirmPulse % 2 == 0) 1f else 0.72f, label = "manualConfirmPulse")
    Canvas(Modifier.fillMaxSize()) {
        // Pevná aktivní oblast. Čárové kódy mimo tento rámeček se ignorují.
        val target = ComposeRect(size.width * 0.16f, size.height * 0.34f, size.width * 0.84f, size.height * 0.66f)
        val corner = min(target.width, target.height) * 0.24f
        val stroke = 5.dp.toPx()
        val frameColor = if (readyToConfirm) Color(0xFFFFB300) else when (state) {
            ScannerOverlayState.SEARCHING -> searchColor
            ScannerOverlayState.SUCCESS -> Color(0xFF0B5D1E)
            ScannerOverlayState.ERROR -> Color(0xFFEA4335)
        }
        fun line(start: Offset, end: Offset) = drawLine(frameColor, start, end, stroke, StrokeCap.Round)
        line(Offset(target.left, target.top + corner), Offset(target.left, target.top))
        line(Offset(target.left, target.top), Offset(target.left + corner, target.top))
        line(Offset(target.right - corner, target.top), Offset(target.right, target.top))
        line(Offset(target.right, target.top), Offset(target.right, target.top + corner))
        line(Offset(target.left, target.bottom - corner), Offset(target.left, target.bottom))
        line(Offset(target.left, target.bottom), Offset(target.left + corner, target.bottom))
        line(Offset(target.right - corner, target.bottom), Offset(target.right, target.bottom))
        line(Offset(target.right, target.bottom - corner), Offset(target.right, target.bottom))
        drawRoundRect(
            color = (if (readyToConfirm) Color(0xFFFFB300) else Color.White).copy(alpha = (if (tracked == null) 0.18f else 0.38f) * pulse),
            topLeft = target.topLeft,
            size = target.size,
            style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)))
        )
        tracked?.let { item ->
            val codeRect = mapBarcodeRect(item, size.width, size.height)
            val codeColor = when {
                state == ScannerOverlayState.SUCCESS -> Color(0xFF00C853)
                readyToConfirm -> Color(0xFFFFB300)
                else -> searchColor
            }
            drawRoundRect(
                color = codeColor,
                topLeft = codeRect.topLeft,
                size = codeRect.size,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
                style = Stroke(width = if (state == ScannerOverlayState.SUCCESS) 5.dp.toPx() else 3.dp.toPx())
            )
        }
    }
}

private fun mapBarcodeRect(item: TrackedBarcode, viewWidth: Float, viewHeight: Float): ComposeRect {
    val r = item.box
    val pad = 10f
    return ComposeRect(
        max(4f, r.left - pad),
        max(4f, r.top - pad),
        min(viewWidth - 4f, r.right + pad),
        min(viewHeight - 4f, r.bottom + pad)
    )
}

private fun setDeviceTorch(context: Context, enabled: Boolean): Boolean = runCatching {
    val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    val cameraId = manager.cameraIdList.firstOrNull { id ->
        manager.getCameraCharacteristics(id)
            .get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
    } ?: return false
    manager.setTorchMode(cameraId, enabled)
    true
}.getOrDefault(false)

private fun bindCamera(
    context: Context,
    previewView: PreviewView,
    scanQr: Boolean,
    enabled: () -> Boolean,
    duplicateDelayMs: () -> Long,
    allowZoom: () -> Boolean,
    baseZoom: () -> Float,
    manualConfirm: () -> Boolean,
    onPendingCode: (String?) -> Unit,
    onTracked: (TrackedBarcode?) -> Unit,
    onCameraReady: (Camera) -> Unit,
    onCode: (String) -> Unit
) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
    cameraProviderFuture.addListener({
        val provider = cameraProviderFuture.get()
        val previewBuilder = Preview.Builder()
        Camera2Interop.Extender(previewBuilder).setCaptureRequestOption(
            CaptureRequest.CONTROL_AF_MODE,
            CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_VIDEO
        )
        val preview = previewBuilder.build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
        val options = BarcodeScannerOptions.Builder().setBarcodeFormats(
            if (scanQr) Barcode.FORMAT_QR_CODE else Barcode.FORMAT_EAN_13,
            if (scanQr) Barcode.FORMAT_QR_CODE else Barcode.FORMAT_EAN_8,
            if (scanQr) Barcode.FORMAT_QR_CODE else Barcode.FORMAT_UPC_A,
            if (scanQr) Barcode.FORMAT_QR_CODE else Barcode.FORMAT_CODE_128,
            if (scanQr) Barcode.FORMAT_QR_CODE else Barcode.FORMAT_CODE_39
        ).build()
        val scanner = BarcodeScanning.getClient(options)
        val executor = Executors.newSingleThreadExecutor()
        val lastReadByCode = mutableMapOf<String, Long>()
        var lastAcceptedAt = 0L
        var busy = false
        var camera: Camera? = null
        var lastZoomAt = 0L
        val analysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
        analysis.setAnalyzer(executor) { proxy ->
            val mediaImage = proxy.image
            if (mediaImage == null || busy || !enabled()) { proxy.close(); return@setAnalyzer }
            busy = true
            val rotation = proxy.imageInfo.rotationDegrees
            val image = InputImage.fromMediaImage(mediaImage, rotation)
            scanner.process(image).addOnSuccessListener { codes ->
                val viewWidth = previewView.width.toFloat().coerceAtLeast(1f)
                val viewHeight = previewView.height.toFloat().coerceAtLeast(1f)
                val scanLeft = viewWidth * 0.16f
                val scanTop = viewHeight * 0.34f
                val scanRight = viewWidth * 0.84f
                val scanBottom = viewHeight * 0.66f
                val imageTransform = ImageProxyTransformFactory().apply {
                    isUsingRotationDegrees = true
                    isUsingCropRect = true
                }.getOutputTransform(proxy)
                val previewTransform = previewView.outputTransform
                val coordinateTransform = previewTransform?.let { CoordinateTransform(imageTransform, it) }

                fun mappedRect(code: Barcode): RectF? {
                    val box = code.boundingBox ?: return null
                    val mapped = RectF(box)
                    coordinateTransform?.mapRect(mapped) ?: return null
                    return mapped
                }

                val mappedCodes = codes
                    .filter { it.rawValue != null && it.boundingBox != null }
                    .mapNotNull { code -> mappedRect(code)?.let { code to it } }

                val selectedPair = if (scanQr) {
                    // Konfigurační QR kód z PrestaShop modulu může být kdekoliv v náhledu.
                    // Na rozdíl od EAN jej neomezujeme úzkým skenovacím rámečkem.
                    mappedCodes
                        .filter { (_, mapped) ->
                            mapped.right > 0f && mapped.bottom > 0f &&
                                mapped.left < viewWidth && mapped.top < viewHeight
                        }
                        .maxByOrNull { (_, mapped) -> mapped.width() * mapped.height() }
                } else {
                    mappedCodes
                        .filter { (_, mapped) ->
                            // EAN nadále přijímáme pouze uvnitř pevného skenovacího okna.
                            val intersectionLeft = max(mapped.left, scanLeft)
                            val intersectionTop = max(mapped.top, scanTop)
                            val intersectionRight = min(mapped.right, scanRight)
                            val intersectionBottom = min(mapped.bottom, scanBottom)
                            val intersectionArea = max(0f, intersectionRight - intersectionLeft) * max(0f, intersectionBottom - intersectionTop)
                            val codeArea = max(1f, mapped.width() * mapped.height())
                            val centerX = mapped.centerX()
                            val centerY = mapped.centerY()
                            centerX in scanLeft..scanRight && centerY in scanTop..scanBottom && intersectionArea / codeArea >= 0.35f
                        }
                        .maxByOrNull { (_, mapped) -> mapped.width() * mapped.height() }
                }
                val selected = selectedPair?.first
                if (selected == null || selectedPair == null) {
                    onPendingCode(null)
                    onTracked(null)
                    camera?.cameraControl?.setZoomRatio(baseZoom().coerceAtLeast(1f))
                } else {
                    val box = selected.boundingBox!!
                    onTracked(TrackedBarcode(RectF(selectedPair.second)))
                    val now = SystemClock.elapsedRealtime()
                    val relativeWidth = box.width().toFloat() / max(1, proxy.width)
                    if (allowZoom() && relativeWidth < 0.30f && now - lastZoomAt > 350L) {
                        val maxZoom = camera?.cameraInfo?.zoomState?.value?.maxZoomRatio ?: 1f
                        val target = min(maxZoom, max(baseZoom().coerceAtLeast(1f), 0.32f / max(0.05f, relativeWidth)))
                        camera?.cameraControl?.setZoomRatio(target)
                        lastZoomAt = now
                    }
                    selected.rawValue?.let { rawValue ->
                        val value = rawValue.trim().trim('*').replace(" ", "")
                        if (manualConfirm()) {
                            onPendingCode(value)
                        } else {
                            onPendingCode(null)
                            val delayMs = duplicateDelayMs().coerceAtLeast(0L)
                            val lastReadAt = lastReadByCode[value]
                            val codeReady = lastReadAt == null || now - lastReadAt >= delayMs
                            val globalReady = now - lastAcceptedAt >= delayMs
                            if (codeReady && globalReady) {
                                lastReadByCode[value] = now
                                lastAcceptedAt = now
                                onCode(value)
                            }
                        }
                    }
                }
            }.addOnCompleteListener { busy = false; proxy.close() }
        }
        provider.unbindAll()
        camera = provider.bindToLifecycle(context.findComponentActivity(), CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
        camera?.let(onCameraReady)
    }, ContextCompat.getMainExecutor(context))
}

private object ProductApi {
    private val client = OkHttpClient()

    suspend fun lookup(apiUrl: String, token: String, scannedEan: String): ApiLookupResult = withContext(Dispatchers.IO) {
        val cleanEan = scannedEan.filter(Char::isDigit)
        if (cleanEan.isBlank()) return@withContext ApiLookupResult(error = "EAN není vyplněn.")
        if (token.isBlank()) return@withContext ApiLookupResult(error = "Není nastaven přístupový token.")
        val variants = buildList {
            add(cleanEan)
            if (cleanEan.length == 12) add("0$cleanEan")
            if (cleanEan.length == 13 && cleanEan.startsWith("0")) add(cleanEan.drop(1))
        }.distinct()
        var lastNotFound: String? = null
        for (candidate in variants) {
            val result = lookupExact(apiUrl, token, candidate)
            if (result.product != null) return@withContext result
            if (result.error?.contains("nebyl v PrestaShopu nalezen") != true) return@withContext result
            lastNotFound = result.error
        }
        ApiLookupResult(error = lastNotFound ?: "EAN $cleanEan nebyl v PrestaShopu nalezen.")
    }

    suspend fun lookupCode(apiUrl: String, token: String, code: String): ApiLookupResult = withContext(Dispatchers.IO) {
        if (code.isBlank()) return@withContext ApiLookupResult(error = "Kód není vyplněn.")
        if (token.isBlank()) return@withContext ApiLookupResult(error = "Není nastaven přístupový token.")
        runCatching {
            val separator = if (apiUrl.contains('?')) '&' else '?'
            val url = "$apiUrl${separator}code=${URLEncoder.encode(code, "UTF-8")}&token=${URLEncoder.encode(token, "UTF-8")}"
            client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                if (!response.isSuccessful) return@use ApiLookupResult(error = "Kód se nepodařilo vyhledat: HTTP ${response.code}.")
                val json = JSONObject(response.body?.string().orEmpty())
                if (!json.optBoolean("found")) ApiLookupResult(error = "Kód $code nebyl nalezen.")
                else ApiLookupResult(product = ProductMatch(
                    ean = json.optString("ean").ifBlank { code }, name = json.optString("name"),
                    reference = json.optString("reference").ifBlank { code }, imageUrl = json.optString("image_url"),
                    price = json.optDouble("price", 0.0), currency = json.optString("currency", "CZK")
                ))
            }
        }.getOrElse { ApiLookupResult(error = "Spojení se nezdařilo: ${it.message ?: "neznámá chyba"}") }
    }

    suspend fun lookupPhoto(context: Context, apiUrl: String, token: String, uri: Uri): ApiLookupResult = withContext(Dispatchers.IO) {
        if (token.isBlank()) return@withContext ApiLookupResult(error = "Není nastaven přístupový token.")
        runCatching {
            val original = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                ?: return@runCatching ApiLookupResult(error = "Fotografii se nepodařilo načíst.")
            val maxSide = 1400
            val ratio = min(1f, maxSide.toFloat() / max(original.width, original.height).toFloat())
            val bitmap = if (ratio < 1f) Bitmap.createScaledBitmap(original, (original.width * ratio).toInt(), (original.height * ratio).toInt(), true) else original
            val output = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 84, output)
            val bytes = output.toByteArray()
            if (bitmap !== original) bitmap.recycle()
            original.recycle()

            fun parse(raw: String, code: Int): ApiLookupResult {
                val json = runCatching { JSONObject(raw) }.getOrNull()
                val found = json?.optBoolean("found") == true || json?.optBoolean("success") == true
                val productJson = json?.optJSONObject("product") ?: json
                val name = productJson?.optString("name").orEmpty()
                val ean = productJson?.optString("ean").orEmpty()
                val reference = productJson?.optString("reference").orEmpty()
                    .ifBlank { productJson?.optString("internal_code").orEmpty() }
                if (found && name.isNotBlank() && (ean.isNotBlank() || reference.isNotBlank())) {
                    return ApiLookupResult(product = ProductMatch(
                        ean = ean.ifBlank { reference }, name = name, reference = reference.ifBlank { ean },
                        imageUrl = productJson?.optString("image_url").orEmpty(),
                        price = productJson?.optDouble("price", 0.0) ?: 0.0,
                        currency = productJson?.optString("currency", "CZK").orEmpty().ifBlank { "CZK" }
                    ))
                }
                val message = json?.optString("message").orEmpty().ifBlank { json?.optString("error").orEmpty() }.ifBlank { raw.trim().take(180) }
                return ApiLookupResult(error = if (message == "missing_ean") "Server nepřijal akci photo_search a požaduje EAN." else message.ifBlank { "HTTP $code" })
            }

            val separator = if (apiUrl.contains('?')) '&' else '?'
            val requestId = SystemClock.elapsedRealtime().toString()
            val urlWithAction = "$apiUrl${separator}action=photo_search&token=${URLEncoder.encode(token, "UTF-8")}&allow_missing_ean=1&request_id=$requestId"
            val attempts = listOf(
                Triple(urlWithAction, "photo", true),
                Triple(urlWithAction, "image", true),
                Triple(apiUrl, "photo", false)
            )
            var last = ApiLookupResult(error = "Hledání podle fotografie selhalo.")
            for ((url, field, includeFields) in attempts) {
                val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
                if (includeFields) {
                    builder.addFormDataPart("action", "photo_search")
                    builder.addFormDataPart("token", token)
                    builder.addFormDataPart("allow_missing_ean", "1")
                } else {
                    builder.addFormDataPart("action", "photo_search")
                    builder.addFormDataPart("token", token)
                }
                builder.addFormDataPart("request_id", requestId)
                builder.addFormDataPart(field, "product-$requestId.jpg", bytes.toRequestBody("image/jpeg".toMediaType()))
                client.newCall(
                    Request.Builder()
                        .url(url)
                        .header("Cache-Control", "no-store, no-cache, must-revalidate")
                        .header("Pragma", "no-cache")
                        .post(builder.build())
                        .build()
                ).execute().use { response ->
                    val parsed = parse(response.body?.string().orEmpty(), response.code)
                    if (parsed.product != null) return@runCatching parsed
                    last = parsed
                    if (parsed.error?.contains("missing_ean", true) != true && parsed.error?.contains("požaduje EAN", true) != true && response.code !in listOf(400, 404, 422)) return@runCatching parsed
                }
            }
            ApiLookupResult(error = "Hledání podle fotografie na serveru není správně směrováno na akci photo_search. Modul stále vrací missing_ean; je nutná aktualizace serverového modulu ganzoInventory.")
        }.getOrElse { ApiLookupResult(error = "Hledání podle fotografie se nezdařilo: ${it.message ?: "neznámá chyba"}") }
    }

    suspend fun catalog(apiUrl: String, token: String): CatalogResult = withContext(Dispatchers.IO) {
        if (token.isBlank()) return@withContext CatalogResult(error = "Není nastaven přístupový token.")
        runCatching {
            val separator = if (apiUrl.contains('?')) '&' else '?'
            val url = "$apiUrl${separator}action=catalog&token=${URLEncoder.encode(token, "UTF-8")}"
            client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.code == 401) return@use CatalogResult(error = "PrestaShop odmítl token. Načtěte nový QR kód z modulu.")
                if (!response.isSuccessful) return@use CatalogResult(error = "Synchronizace selhala: HTTP ${response.code}.")
                val json = JSONObject(body)
                if (!json.optBoolean("success")) return@use CatalogResult(error = json.optString("message", "Synchronizace katalogu selhala."))
                val items = json.optJSONArray("products") ?: JSONArray()
                val products = buildList {
                    for (i in 0 until items.length()) {
                        val item = items.optJSONObject(i) ?: continue
                        add(CatalogProduct(
                            ean = item.optString("ean"),
                            name = item.optString("name"),
                            reference = item.optString("reference"),
                            internalCode = item.optString("internal_code", item.optString("supplier_reference", item.optString("supplier_code"))),
                            imageUrl = item.optString("image_url"),
                            price = item.optDouble("price", 0.0),
                            currency = item.optString("currency", "CZK"),
                            quantity = item.optInt("quantity", 0),
                            productUrl = item.optString("product_url")
                        ))
                    }
                }
                CatalogResult(products = products)
            }
        }.getOrElse { CatalogResult(error = "Synchronizace se nezdařila: ${it.message ?: "neznámá chyba"}") }
    }

    private fun lookupExact(apiUrl: String, token: String, ean: String): ApiLookupResult = runCatching {
        val separator = if (apiUrl.contains('?')) '&' else '?'
        val url = "$apiUrl${separator}ean=${URLEncoder.encode(ean, "UTF-8")}&token=${URLEncoder.encode(token, "UTF-8")}" 
        client.newCall(Request.Builder().url(url).build()).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (response.code == 401) return ApiLookupResult(error = "PrestaShop odmítl token. Načtěte nový QR kód z modulu.")
            if (!response.isSuccessful) return ApiLookupResult(error = "Chyba spojení s PrestaShopem: HTTP ${response.code}.")
            val json = JSONObject(body)
            if (!json.optBoolean("found")) ApiLookupResult(error = "EAN $ean nebyl v PrestaShopu nalezen.")
            else ApiLookupResult(product = ProductMatch(
                ean = json.optString("ean").ifBlank { ean },
                name = json.optString("name"),
                reference = json.optString("reference"),
                imageUrl = json.optString("image_url"),
                price = json.optDouble("price", 0.0),
                currency = json.optString("currency", "CZK")
            ))
        }
    }.getOrElse { ApiLookupResult(error = "Spojení se nezdařilo: ${it.message ?: "neznámá chyba"}") }
}

private object SrmColorResolver {
    private val client = OkHttpClient.Builder().build()

    suspend fun resolve(
        rows: List<InventoryItem>,
        catalog: List<CatalogProduct>,
        prefs: android.content.SharedPreferences
    ): Map<String, String> = withContext(Dispatchers.IO) {
        val cache = runCatching { JSONObject(prefs.getString(PREF_SRM_COLOR_CACHE, "{}") ?: "{}") }
            .getOrElse { JSONObject() }
        val resolved = linkedMapOf<String, String>()
        val catalogByEan = catalog.filter { it.ean.isNotBlank() }.associateBy { it.ean }

        rows.distinctBy { it.ean }.forEach { row ->
            if (row.ean.isBlank()) return@forEach
            val cached = cache.optString(row.ean).takeIf { it.isNotBlank() }
            if (cached != null) {
                resolved[row.ean] = cached
                return@forEach
            }

            val product = catalogByEan[row.ean]
            var label = extractColorFromText(row.name)
            if (label == null && product != null) label = extractColorFromText(product.name)

            if (label == null) label = colorFromModelName(row.name)
            if (label == null && product != null) label = colorFromModelName(product.name)

            if (label == null && product != null && product.productUrl.isNotBlank()) {
                label = fetchColorFromProductPage(product.productUrl)
            }

            // Odhad barvy z fotografie je vypnutý: pozadí a čepel způsobovaly
            // falešné výsledky (např. bílá GT2 byla vyhodnocena jako šedá).
            if (label != null) {
                resolved[row.ean] = label
                cache.put(row.ean, label)
            }
        }
        prefs.edit().putString(PREF_SRM_COLOR_CACHE, cache.toString()).apply()
        resolved
    }

    private fun colorFromModelName(name: String): String? {
        val upper = name.uppercase(Locale.US)
        val model = Regex("""\bSRM\s+([A-Z0-9]+(?:-[A-Z0-9]+)?)\b""")
            .find(upper)?.groupValues?.getOrNull(1)
            ?: Regex("""\b([0-9]{3,4}[A-Z]*-[A-Z0-9]+)\b""")
                .find(upper)?.groupValues?.getOrNull(1)
            ?: return null

        val exact = mapOf(
            "105M-GK" to "světle šedá",
            "106M-GK" to "šedá",
            "106M-GW" to "béžová",
            "1411-TZ" to "šedá",
            "251MB-GB" to "carbon",
            "251MB-GX" to "duhová",
            "255L-CB2" to "carbon",
            "255L-FB2" to "carbon",
            "255L-GQ2" to "",
            "259L-AG" to "zelená",
            "259L-AK" to "šedá",
            "408L-GX" to "zeleno-oranžová",
            "408L-KB" to "carbon",
            "411L-MN" to "cihlová",
            "6435-TL" to "duhová",
            "9201" to "černá"
        )
        exact[model]?.let { return it.takeIf(String::isNotBlank) }

        return when {
            Regex("""-GB2?$""").containsMatchIn(model) -> "černá"
            Regex("""-GJ2?$""").containsMatchIn(model) -> "oranžová"
            Regex("""-GR2?$""").containsMatchIn(model) -> "červená"
            Regex("""-GK2$""").containsMatchIn(model) -> "šedá"
            Regex("""-GP2?$""").containsMatchIn(model) -> "zelená"
            Regex("""-GW2?$""").containsMatchIn(model) -> "hnědá"
            Regex("""-GT2?$""").containsMatchIn(model) -> "bílá"
            Regex("""-GY2?$""").containsMatchIn(model) -> "žlutá"
            Regex("""-GN2?$""").containsMatchIn(model) -> "fialová"
            Regex("""-MG[23]?$""").containsMatchIn(model) -> "zelená"
            Regex("""-MN2?$""").containsMatchIn(model) -> "hnědá"
            Regex("""-ME2?$""").containsMatchIn(model) -> "modrá"
            Regex("""-MB[23]?$""").containsMatchIn(model) -> "černá"
            Regex("""-AK2?$""").containsMatchIn(model) -> "šedá"
            Regex("""-AB2?$""").containsMatchIn(model) -> "černá"
            Regex("""-KB2?$""").containsMatchIn(model) -> "carbon"
            Regex("""-PJ2?$""").containsMatchIn(model) -> "oranžová"
            Regex("""-PL2?$""").containsMatchIn(model) -> "modrá"
            else -> null
        }
    }

    private fun fetchColorFromProductPage(url: String): String? = runCatching {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 PrestaStockMobile")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@use null
            val html = response.body?.string().orEmpty()
            extractColorFromText(htmlToText(html))
        }
    }.getOrNull()

    private fun htmlToText(html: String): String = html
        .replace(Regex("<script[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), " ")
        .replace(Regex("<style[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), " ")
        .replace(Regex("<[^>]+>"), " ")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#039;", "'")
        .replace(Regex("\\s+"), " ")

    private fun extractColorFromText(text: String): String? {
        val n = text.lowercase(Locale("cs", "CZ"))
        val ordered = listOf(
            "světle šedá" to listOf("světle šedá", "svetle seda", "light grey", "light gray"),
            "cihlová" to listOf("cihlová", "cihlova", "brick red", "brick"),
            "černá" to listOf("černá", "cerna", "black"),
            "hnědá" to listOf("hnědá", "hneda", "brown"),
            "oranžová" to listOf("oranžová", "oranzova", "orange"),
            "zelená" to listOf("zelená", "zelena", "green"),
            "šedá" to listOf("šedá", "seda", "grey", "gray"),
            "bílá" to listOf("bílá", "bila", "white"),
            "žlutá" to listOf("žlutá", "zluta", "yellow"),
            "modrá" to listOf("modrá", "modra", "blue"),
            "červená" to listOf("červená", "cervena", "red"),
            "fialová" to listOf("fialová", "fialova", "purple"),
            "béžová" to listOf("béžová", "bezova", "beige", "tan")
        )

        val colorContext = Regex("(?:barva|colour|color)\\s*[:\\-]?\\s*([^,.;<]{2,32})", RegexOption.IGNORE_CASE)
            .find(n)?.groupValues?.getOrNull(1).orEmpty()
        ordered.forEach { (label, words) -> if (words.any { it in colorContext }) return label }

        if ("zeleně elox" in n || "zelene elox" in n) return "zelená"
        if ("šedě elox" in n || "sede elox" in n) return "šedá"
        if ("černě elox" in n || "cerne elox" in n) return "černá"

        return null
    }

    private fun inferColorFromImage(url: String): String? = runCatching {
        val request = Request.Builder().url(url).header("User-Agent", "PrestaStockMobile").build()
        val bytes = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@use null
            response.body?.bytes()
        } ?: return@runCatching null
        val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@runCatching null
        val maxSide = max(original.width, original.height).coerceAtLeast(1)
        val scale = min(1f, 220f / maxSide.toFloat())
        val bitmap = if (scale < 1f) Bitmap.createScaledBitmap(
            original,
            max(1, (original.width * scale).toInt()),
            max(1, (original.height * scale).toInt()),
            true
        ) else original

        val w = bitmap.width
        val h = bitmap.height
        if (w < 8 || h < 8) return@runCatching null

        fun regionScore(x0: Int, x1: Int): Double {
            var score = 0.0
            var count = 0
            val hsv = FloatArray(3)
            val step = 2
            for (y in h / 10 until h * 9 / 10 step step) {
                for (x in x0 until x1 step step) {
                    val px = bitmap.getPixel(x, y)
                    val a = android.graphics.Color.alpha(px)
                    if (a < 32) continue
                    val r = android.graphics.Color.red(px)
                    val g = android.graphics.Color.green(px)
                    val b = android.graphics.Color.blue(px)
                    android.graphics.Color.RGBToHSV(r, g, b, hsv)
                    val sat = hsv[1]
                    val v = hsv[2]
                    if (v > 0.97f && sat < 0.07f) continue
                    score += 1.0 + sat * 1.8 + (1.0 - v) * 0.35
                    count++
                }
            }
            return if (count == 0) 0.0 else score / count.toDouble()
        }

        val leftEnd = (w * 0.44f).toInt().coerceAtLeast(1)
        val rightStart = (w * 0.56f).toInt().coerceAtMost(w - 1)
        val useLeft = regionScore(0, leftEnd) >= regionScore(rightStart, w)
        val x0 = if (useLeft) 0 else rightStart
        val x1 = if (useLeft) leftEnd else w

        val buckets = linkedMapOf<String, Double>()
        val hsv = FloatArray(3)
        val step = 2
        for (y in h / 10 until h * 9 / 10 step step) {
            for (x in x0 until x1 step step) {
                val px = bitmap.getPixel(x, y)
                if (android.graphics.Color.alpha(px) < 32) continue
                val r = android.graphics.Color.red(px)
                val g = android.graphics.Color.green(px)
                val b = android.graphics.Color.blue(px)
                android.graphics.Color.RGBToHSV(r, g, b, hsv)
                val hue = hsv[0]
                val sat = hsv[1]
                val v = hsv[2]
                if (v > 0.97f && sat < 0.07f) continue

                val label = when {
                    v < 0.20f -> "černá"
                    sat < 0.11f && v > 0.80f -> "bílá"
                    sat < 0.13f -> "šedá"
                    hue < 14f || hue >= 345f -> "červená"
                    hue < 28f -> if (v > 0.62f && sat > 0.55f) "oranžová" else "hnědá"
                    hue < 48f -> if (v > 0.62f && sat > 0.55f) "oranžová" else "hnědá"
                    hue < 70f -> "žlutá"
                    hue < 170f -> "zelená"
                    hue < 255f -> "modrá"
                    hue < 335f -> "fialová"
                    else -> "červená"
                }
                val weight = 0.6 + sat * 1.6 + (1.0 - v) * 0.25
                buckets[label] = (buckets[label] ?: 0.0) + weight
            }
        }
        buckets.maxByOrNull { it.value }?.key
    }.getOrNull()
}

private enum class GanzoExportGroup { KNIFE, MULTITOOL, OTHER, SHARPENING }

private fun ganzoExportGroup(item: InventoryItem): GanzoExportGroup {
    val text = "${item.name} ${item.reference}".lowercase()

    // GANZO category 10000 – Broušení má prioritu.
    // Díky tomu např. "Multifunkční brousek" neskončí mezi multitooly.
    val sharpeningWords = listOf(
        "brus", "broušení", "brouseni", "kámen", "kamen",
        "ostřič", "ostric", "sharpener", "sharpening",
        "diamant", "zrnitost", "whetstone"
    )
    if (sharpeningWords.any { it in text }) return GanzoExportGroup.SHARPENING

    // GANZO category 73 – Ostatní.
    // Má prioritu před slovem "multifunkční", aby např. multifunkční sekera/rýč
    // nebyly omylem zařazeny mezi multi-tool nástroje.
    val otherWords = listOf(
        "sekera", "axe",
        "mačeta", "maceta", "machete",
        "rýč", "ryc", "shovel",
        "vařič", "varic", "stove",
        "píšťalka", "pistalka", "whistle",
        "křesadlo", "kresadlo", "firestarter",
        "pouzdro na nůž", "pouzdro na nože", "pouzdro na nuz", "pouzdro na noze", "sheath"
    )
    val otherModelPrefixes = listOf(
        "fsa01", "fsa02", "axe-03", "hk001", "hk002", "ad-10", "f804"
    )
    if (otherWords.any { it in text } || otherModelPrefixes.any { it in text }) {
        return GanzoExportGroup.OTHER
    }

    // GANZO category 72 – Multifunkční nástroje.
    val multitoolModels = Regex("""\bg(?:101|103|104|105|106|107|109|112|201|202|203|204|205|301|302|303|304|305)(?:[-\s]?[a-z0-9]+)?\b""")
    if (
        "multitool" in text ||
        "multi-tool" in text ||
        "multifunkční" in text ||
        "multifunkcni" in text ||
        "náhradní břity pro g302" in text ||
        multitoolModels.containsMatchIn(text)
    ) return GanzoExportGroup.MULTITOOL

    return GanzoExportGroup.KNIFE
}

object SimpleXlsx {
    private fun escape(value: String): String = value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;")

    private data class ColorSpec(val label: String, val rgb: String, val textRgb: String = "FF000000")

    private fun srmColorFromProductName(name: String): ColorSpec? {
    val n = name.lowercase()
    return when {
        "black" in n || "čern" in n -> ColorSpec("černá", "FF202124")
        "green" in n || "zelen" in n -> ColorSpec("zelená", "FF5B7F3A")
        "orange" in n || "oranž" in n -> ColorSpec("oranžová", "FFFF8C00")
        "blue" in n || "modr" in n -> ColorSpec("modrá", "FF4F81BD")
        "red" in n || "červen" in n -> ColorSpec("červená", "FFC0504D")
        "brown" in n || "hněd" in n -> ColorSpec("hnědá", "FF8B5A2B")
        "gray" in n || "grey" in n || "šed" in n -> ColorSpec("šedá", "FFA5A5A5")
        "purple" in n || "fial" in n -> ColorSpec("fialová", "FF8064A2")
        "white" in n || "bíl" in n -> ColorSpec("bílá", "FFF2F2F2")
        else -> null
    }
}


    private fun srmColorFromLabel(label: String?): ColorSpec? = when (label?.trim()?.lowercase(Locale("cs", "CZ"))) {
        "černá" -> ColorSpec("černá", "FF000000", "FFFFFFFF")
        "zelená" -> ColorSpec("zelená", "FF70AD47")
        "oranžová" -> ColorSpec("oranžová", "FFFF8C00")
        "modrá" -> ColorSpec("modrá", "FF4472C4", "FFFFFFFF")
        "červená" -> ColorSpec("červená", "FFFF0000", "FFFFFFFF")
        "hnědá" -> ColorSpec("hnědá", "FF8B4513", "FFFFFFFF")
        "šedá" -> ColorSpec("šedá", "FFA5A5A5")
        "světle šedá" -> ColorSpec("světle šedá", "FFD9E1F2")
        "fialová" -> ColorSpec("fialová", "FF7030A0", "FFFFFFFF")
        "bílá" -> ColorSpec("bílá", "FFFFFFFF")
        "žlutá" -> ColorSpec("žlutá", "FFFFC000")
        "cihlová" -> ColorSpec("cihlová", "FFC6594C", "FFFFFFFF")
        "béžová" -> ColorSpec("béžová", "FFD6C39A")
        "carbon" -> ColorSpec("carbon", "FF595959", "FFFFFFFF")
        "duhová" -> ColorSpec("duhová", "FFE4DFEC")
        "zeleno-oranžová" -> ColorSpec("zeleno-oranžová", "FFC6E0B4")
        else -> null
    }

private fun colorFor(reference: String, name: String): ColorSpec? {
        val normalizedReference = reference.uppercase(Locale.ROOT).trim()
            .replace(Regex("(?:[-_ /]?WS)$"), "")
            .trim('-', '_', ' ', '/')
        val normalizedName = name.uppercase(Locale.ROOT).trim()

        // Přímé barevné koncovky mají přednost před obecnými pravidly.
        if (Regex("(?:^|[-_ /])BR(?:$|[-_ /])").containsMatchIn(normalizedReference + "-"))
            return ColorSpec("hnědá", "FF8B4513", "FFFFFFFF")
        if (Regex("(?:^|[-_ /])BL(?:$|[-_ /])").containsMatchIn(normalizedReference + "-"))
            return ColorSpec("modrá", "FF4472C4", "FFFFFFFF")

        // Písmeno B bezprostředně za číslicemi označuje variantu BLACK.
        if (Regex("\\d+B(?:$|[-_ /])").containsMatchIn(normalizedReference) ||
            Regex("\\d+B(?:$|[-_ /])").containsMatchIn(normalizedName)) {
            return ColorSpec("černá", "FF000000", "FFFFFFFF")
        }

        val knownCodes = listOf("BK", "BR", "BL", "GR", "GB", "RD", "CA", "OR", "OD", "GY", "CG", "CF", "PL", "YL", "WH", "PU")
        val tokens = normalizedReference.split(Regex("[-_ /]+"))
        val code = tokens.asReversed().firstOrNull { it in knownCodes }
            ?: knownCodes.firstOrNull { normalizedReference.endsWith(it) }
        return when (code) {
            "BK" -> ColorSpec("černá", "FF000000", "FFFFFFFF")
            "BR" -> ColorSpec("hnědá", "FF8B4513", "FFFFFFFF")
            "BL" -> ColorSpec("modrá", "FF4472C4", "FFFFFFFF")
            "GR", "GB" -> ColorSpec("zelená", "FF70AD47")
            "RD" -> ColorSpec("červená", "FFFF0000", "FFFFFFFF")
            "CA" -> ColorSpec("kamufláž", "FFC6E0B4")
            "OR" -> ColorSpec("oranžová", "FFFF8C00")
            "OD" -> ColorSpec("olivová", "FF808000", "FFFFFFFF")
            "GY" -> ColorSpec("šedomodrá", "FF8497B0")
            "CG" -> ColorSpec("šedá", "FFA5A5A5")
            "CF" -> ColorSpec("carbon", "FF595959", "FFFFFFFF")
            "PL", "PU" -> ColorSpec("fialová", "FF7030A0", "FFFFFFFF")
            "YL" -> ColorSpec("žlutá", "FFFFC000")
            "WH" -> ColorSpec("bílá", "FFFFFFFF")
            else -> null
        }
    }

    private fun excelDisplayName(name: String): String {
        val original = name.trim()

        // Samson a Skimen jsou obchodní názvy, které mají v exportu zůstat.
        if (Regex("\\bSamson\\b", RegexOption.IGNORE_CASE).containsMatchIn(original)) {
            return original
                .replace(Regex("\\s*[-–—]?\\s*Adimanti\\s+by\\s+Ganzo.*$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\s+"), " ")
                .trim(' ', '-', '–', '—')
        }
        if (Regex("\\bSkimen\\b", RegexOption.IGNORE_CASE).containsMatchIn(original)) {
            return original
                .replace(Regex("\\s*[-–—]?\\s*Adimanti\\s+by\\s+Ganzo.*$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\s+"), " ")
                .trim(' ', '-', '–', '—')
        }

        // U běžných modelů odstraníme obchodní/brandové části názvu.
        var cleaned = original
            .replace(Regex("\\bGanzo\\s+Firebird\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\bFirebird\\s+by\\s+Ganzo\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\bAdimanti\\s+by\\s+Ganzo\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\bGanzo\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\bFirebird\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s+"), " ")
            .trim(' ', '-', '–', '—', ':')

        // Pokud před modelem zůstal obecný popis (např. "Nůž"), vezmeme samotný model.
        val model = Regex("\\b(?:FH|FB|G|F|D)[A-Z0-9][A-Z0-9._-]*\\b", RegexOption.IGNORE_CASE)
            .find(cleaned)?.value
        if (!model.isNullOrBlank()) cleaned = model

        return cleaned.ifBlank { original }
    }

    fun write(output: OutputStream, title: String, rows: List<InventoryItem>, brand: BrandProfile, srmColors: Map<String, String> = emptyMap()) {
        val colors = listOf(
            ColorSpec("černá", "FF000000", "FFFFFFFF"),
            ColorSpec("zelená", "FF70AD47"),
            ColorSpec("červená", "FFFF0000", "FFFFFFFF"),
            ColorSpec("kamufláž", "FFC6E0B4"),
            ColorSpec("oranžová", "FFFF8C00"),
            ColorSpec("šedomodrá", "FF8497B0"),
            ColorSpec("carbon", "FF595959", "FFFFFFFF"),
            ColorSpec("fialová", "FF7030A0", "FFFFFFFF"),
            ColorSpec("hnědá", "FF8B4513", "FFFFFFFF"),
            ColorSpec("modrá", "FF4472C4", "FFFFFFFF"),
            ColorSpec("olivová", "FF808000", "FFFFFFFF"),
            ColorSpec("šedá", "FFA5A5A5"),
            ColorSpec("žlutá", "FFFFC000"),
            ColorSpec("bílá", "FFFFFFFF"),
            ColorSpec("světle šedá", "FFD9E1F2"),
            ColorSpec("cihlová", "FFC6594C", "FFFFFFFF"),
            ColorSpec("béžová", "FFD6C39A"),
            ColorSpec("duhová", "FFE4DFEC"),
            ColorSpec("zeleno-oranžová", "FFC6E0B4")
        )
        val styleIndex = colors.withIndex().associate { (i, c) -> (c.rgb + c.textRgb) to (i + 1) }
        ZipOutputStream(output).use { zip ->
            fun entry(name: String, content: String) { zip.putNextEntry(ZipEntry(name)); zip.write(content.toByteArray(Charsets.UTF_8)); zip.closeEntry() }
            entry("[Content_Types].xml", """<?xml version="1.0" encoding="UTF-8"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/><Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/></Types>""")
            entry("_rels/.rels", """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>""")
            entry("xl/workbook.xml", """<?xml version="1.0" encoding="UTF-8"?><workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="Inventura" sheetId="1" r:id="rId1"/></sheets></workbook>""")
            entry("xl/_rels/workbook.xml.rels", """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/><Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/></Relationships>""")
            val fills = buildString {
                append("<fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill>")
                colors.forEach { append("<fill><patternFill patternType=\"solid\"><fgColor rgb=\"${it.rgb}\"/><bgColor indexed=\"64\"/></patternFill></fill>") }
            }
            val sectionStyleIndex = colors.size + 1
            val titleStyleIndex = colors.size + 2
            val xfs = buildString {
                append("<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>")
                colors.forEachIndexed { i, c ->
                    val fontId = if (c.textRgb == "FFFFFFFF") 1 else 0
                    append("<xf numFmtId=\"0\" fontId=\"$fontId\" fillId=\"${i + 2}\" borderId=\"0\" xfId=\"0\" applyFill=\"1\" applyFont=\"1\"/>")
                }
                // Category heading: 20 pt, bold, white on black.
                append("<xf numFmtId=\"0\" fontId=\"2\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFill=\"1\" applyFont=\"1\"/>")
                // Inventory title: 20 pt, bold, black text without fill.
                append("<xf numFmtId=\"0\" fontId=\"3\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/>")
            }
            entry("xl/styles.xml", """<?xml version="1.0" encoding="UTF-8"?><styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><fonts count="4"><font><sz val="14"/><name val="Calibri"/></font><font><sz val="14"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font><font><b/><sz val="20"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font><font><b/><sz val="20"/><name val="Calibri"/></font></fonts><fills count="${colors.size + 2}">$fills</fills><borders count="1"><border/></borders><cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs><cellXfs count="${colors.size + 3}">$xfs</cellXfs><cellStyles count="1"><cellStyle name="Normal" xfId="0" builtinId="0"/></cellStyles><dxfs count="0"/><tableStyles count="0" defaultTableStyle="TableStyleMedium2" defaultPivotStyle="PivotStyleLight16"/></styleSheet>""")
            val dataRows = buildString {
                append("<row r=\"1\" ht=\"28\" customHeight=\"1\"><c r=\"A1\" t=\"inlineStr\" s=\"$titleStyleIndex\"><is><t>${escape(title)}</t></is></c></row>")
                append("<row r=\"2\" ht=\"18\" customHeight=\"1\"></row>")
                append("<row r=\"3\"><c t=\"inlineStr\"><is><t>Název</t></is></c><c t=\"inlineStr\"><is><t>Kód</t></is></c><c t=\"inlineStr\"><is><t>Barva</t></is></c><c t=\"inlineStr\"><is><t>Počet</t></is></c><c t=\"inlineStr\"><is><t>Cena</t></is></c><c t=\"inlineStr\"><is><t>Měna</t></is></c></row>")
                val sortedRows = rows.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) {
                    if (brand == BrandProfile.SRM) it.name.trim() else excelDisplayName(it.name)
                })

                val exportRows: List<Pair<String?, InventoryItem?>> =
                    if (brand == BrandProfile.GANZO) {
                        val knives = sortedRows.filter { ganzoExportGroup(it) == GanzoExportGroup.KNIFE }
                        val multitools = sortedRows.filter { ganzoExportGroup(it) == GanzoExportGroup.MULTITOOL }
                        val others = sortedRows.filter { ganzoExportGroup(it) == GanzoExportGroup.OTHER }
                        val sharpening = sortedRows.filter { ganzoExportGroup(it) == GanzoExportGroup.SHARPENING }
                        buildList {
                            knives.forEach { add(null to it) }
                            if (multitools.isNotEmpty()) {
                                add("MULTI-TOOL NÁSTROJE" to null)
                                multitools.forEach { add(null to it) }
                            }
                            if (others.isNotEmpty()) {
                                add("OSTATNÍ" to null)
                                others.forEach { add(null to it) }
                            }
                            if (sharpening.isNotEmpty()) {
                                add("BROUŠENÍ" to null)
                                sharpening.forEach { add(null to it) }
                            }
                        }
                    } else {
                        sortedRows.map { null to it }
                    }

                exportRows.forEachIndexed { index, entry ->
                    val r = index + 4
                    val sectionTitle = entry.first
                    val row = entry.second
                    if (sectionTitle != null) {
                        append("<row r=\"$r\" ht=\"28\" customHeight=\"1\">")
                        append("<c r=\"A$r\" t=\"inlineStr\" s=\"$sectionStyleIndex\"><is><t>${escape(sectionTitle)}</t></is></c>")
                        append("<c r=\"B$r\" t=\"inlineStr\" s=\"$sectionStyleIndex\"><is><t></t></is></c>")
                        append("<c r=\"C$r\" t=\"inlineStr\" s=\"$sectionStyleIndex\"><is><t></t></is></c>")
                        append("<c r=\"D$r\" t=\"inlineStr\" s=\"$sectionStyleIndex\"><is><t></t></is></c>")
                        append("<c r=\"E$r\" t=\"inlineStr\" s=\"$sectionStyleIndex\"><is><t></t></is></c>")
                        append("<c r=\"F$r\" t=\"inlineStr\" s=\"$sectionStyleIndex\"><is><t></t></is></c>")
                        append("</row>")
                        return@forEachIndexed
                    }
                    row ?: return@forEachIndexed
                    val displayName = if (brand == BrandProfile.SRM) row.name.trim() else excelDisplayName(row.name)
                    val color = if (brand == BrandProfile.SRM) {
                        srmColorFromLabel(srmColors[row.ean]) ?: srmColorFromProductName(displayName)
                    } else colorFor(row.reference, displayName)
                    val style = color?.let { styleIndex[it.rgb + it.textRgb] } ?: 0
                    val label = color?.label.orEmpty()
                    append("<row r=\"$r\"><c t=\"inlineStr\"><is><t>${escape(displayName)}</t></is></c><c t=\"inlineStr\"><is><t>${escape(row.reference)}</t></is></c><c s=\"$style\" t=\"inlineStr\"><is><t>${escape(label)}</t></is></c><c><v>${row.quantity}</v></c><c><v>${row.price}</v></c><c t=\"inlineStr\"><is><t>${escape(row.currency)}</t></is></c></row>")
                }
            }
            entry("xl/worksheets/sheet1.xml", """<?xml version="1.0" encoding="UTF-8"?><worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><cols><col min="1" max="1" width="36" customWidth="1"/><col min="2" max="3" width="18" customWidth="1"/><col min="4" max="6" width="12" customWidth="1"/></cols><sheetData>$dataRows</sheetData></worksheet>""")
        }
    }
}

