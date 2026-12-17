package com.picxy.gallery

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Size
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.picxy.gallery.ui.theme.PicxyColors
import com.picxy.gallery.ui.theme.PicxyGalleryTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MediaItem(
    val id: Long,
    val uri: Uri,
    val name: String,
    val isVideo: Boolean,
    val dateAdded: Long
)

private fun loadMedia(context: Context): List<MediaItem> {
    val items = mutableListOf<MediaItem>()
    val projection = arrayOf(
        MediaStore.MediaColumns._ID,
        MediaStore.MediaColumns.DISPLAY_NAME,
        MediaStore.MediaColumns.DATE_ADDED
    )
    val sources = listOf(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI to false,
        MediaStore.Video.Media.EXTERNAL_CONTENT_URI to true
    )
    for ((base, isVideo) in sources) {
        context.contentResolver.query(
            base, projection, null, null,
            "${MediaStore.MediaColumns.DATE_ADDED} DESC"
        )?.use { c ->
            val idIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val dateIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
            while (c.moveToNext()) {
                val id = c.getLong(idIdx)
                items += MediaItem(
                    id = id,
                    uri = ContentUris.withAppendedId(base, id),
                    name = c.getString(nameIdx) ?: "Untitled",
                    isVideo = isVideo,
                    dateAdded = c.getLong(dateIdx)
                )
            }
        }
    }
    return items.sortedByDescending { it.dateAdded }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            PicxyGalleryTheme {
                GalleryApp()
            }
        }
    }
}

@Composable
fun GalleryApp() {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= 33) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED
            } else {
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
            }
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results -> granted = results.values.any { it } }

    LaunchedEffect(Unit) {
        if (!granted) {
            if (Build.VERSION.SDK_INT >= 33) {
                permissionLauncher.launch(arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO))
            } else {
                permissionLauncher.launch(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE))
            }
        }
    }

    if (!granted) {
        PermissionGate(onRequest = {
            if (Build.VERSION.SDK_INT >= 33) {
                permissionLauncher.launch(arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO))
            } else {
                permissionLauncher.launch(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE))
            }
        })
    } else {
        GalleryGrid()
    }
}

@Composable
private fun PermissionGate(onRequest: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(PicxyColors.PureBlack), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Text("PICXY GALLERY", style = MaterialTheme.typography.labelMedium, color = PicxyColors.TextSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Media Access", style = MaterialTheme.typography.headlineMedium, color = PicxyColors.PureWhite)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Allow access to photos and videos so PICXY Gallery can list your media library.",
                style = MaterialTheme.typography.bodyMedium,
                color = PicxyColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PicxyColors.PureWhite)
                    .clickable { onRequest() }
                    .padding(horizontal = 28.dp, vertical = 12.dp)
            ) {
                Text("Allow Access", style = MaterialTheme.typography.labelLarge, color = PicxyColors.PureBlack)
            }
        }
    }
}

@Composable
private fun GalleryGrid() {
    val context = LocalContext.current
    var items by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var selected by remember { mutableStateOf<MediaItem?>(null) }
    var version by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    fun refresh() {
        items = loadMedia(context)
    }

    LaunchedEffect(version) { refresh() }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh() }

    Box(modifier = Modifier.fillMaxSize().background(PicxyColors.PureBlack)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("PICXY GALLERY", style = MaterialTheme.typography.labelMedium, color = PicxyColors.TextSecondary)
                    Text("Library (${items.size})", style = MaterialTheme.typography.headlineMedium, color = PicxyColors.PureWhite)
                }
            }
            if (items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No media found", style = MaterialTheme.typography.bodyLarge, color = PicxyColors.TextMuted)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(112.dp),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(items, key = { it.id }) { item ->
                        ThumbGridCell(item = item, onClick = { selected = item })
                    }
                }
            }
        }

        selected?.let { item ->
            Viewer(
                item = item,
                onClose = { selected = null },
                onDelete = {
                    runCatching { context.contentResolver.delete(item.uri, null, null) }
                    selected = null
                    version++
                },
                onShare = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = if (item.isVideo) "video/*" else "image/*"
                        putExtra(Intent.EXTRA_STREAM, item.uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share"))
                }
            )
        }
    }
}

@Composable
private fun ThumbGridCell(item: MediaItem, onClick: () -> Unit) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(item.id) {
        bitmap = withContext(Dispatchers.IO) {
            val bmp: Bitmap? = try {
                if (Build.VERSION.SDK_INT >= 29) {
                    context.contentResolver.loadThumbnail(item.uri, Size(320, 320), null)
                } else if (item.isVideo) {
                    @Suppress("DEPRECATION")
                    MediaStore.Video.Thumbnails.getThumbnail(
                        context.contentResolver, item.id, MediaStore.Video.Thumbnails.MINI_KIND, null
                    )
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Thumbnails.getThumbnail(
                        context.contentResolver, item.id, MediaStore.Images.Thumbnails.MINI_KIND, null
                    )
                }
            } catch (e: Exception) {
                null
            }
            bmp?.asImageBitmap()
        }
    }
    Box(
        modifier = Modifier
            .size(112.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(PicxyColors.SurfaceDark)
            .clickable { onClick() }
    ) {
        bitmap?.let {
            Image(bitmap = it, contentDescription = item.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        if (item.isVideo) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(PicxyColors.PureWhite)
            )
        }
    }
}

@Composable
private fun Viewer(item: MediaItem, onClose: () -> Unit, onDelete: () -> Unit, onShare: () -> Unit) {
    val context = LocalContext.current
    var chrome by remember { mutableStateOf(true) }
    var bitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var full by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(item.id) {
        full = withContext(Dispatchers.IO) {
            try {
                if (Build.VERSION.SDK_INT >= 29) {
                    context.contentResolver.loadThumbnail(item.uri, Size(1600, 1600), null)
                } else if (item.isVideo) {
                    @Suppress("DEPRECATION")
                    MediaStore.Video.Thumbnails.getThumbnail(context.contentResolver, item.id, MediaStore.Video.Thumbnails.MINI_KIND, null)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Thumbnails.getThumbnail(context.contentResolver, item.id, MediaStore.Images.Thumbnails.MINI_KIND, null)
                }
            } catch (e: Exception) {
                null
            }
        }
        bitmap = full?.asImageBitmap()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black).clickable { chrome = !chrome }) {
        bitmap?.let {
            Image(bitmap = it, contentDescription = item.name, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
        }
        if (chrome) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleAction(label = "✕", onClick = onClose)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircleAction(label = "↗", onClick = onShare)
                    CircleAction(label = "🗑", onClick = onDelete)
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                Text(item.name, style = MaterialTheme.typography.labelLarge, color = PicxyColors.PureWhite, maxLines = 1)
                val fmt = remember(item.dateAdded) {
                    SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US).format(Date(item.dateAdded * 1000))
                }
                Text(fmt, style = MaterialTheme.typography.labelSmall, color = PicxyColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun CircleAction(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(PicxyColors.SurfaceElevated.copy(alpha = 0.85f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = PicxyColors.PureWhite)
    }
}
