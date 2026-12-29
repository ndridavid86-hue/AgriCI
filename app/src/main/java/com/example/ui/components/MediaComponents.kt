package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import android.util.LruCache
import android.speech.tts.TextToSpeech
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DocumentAttachment
import com.example.data.model.VideoAttachment
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.StarGold
import com.example.ui.theme.TerracottaOrange
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private object DataUriBitmapCache {
  private val cache = object : LruCache<Int, Bitmap>(4 * 1024 * 1024) {
    override fun sizeOf(key: Int, value: Bitmap): Int = value.byteCount
  }

  fun decode(dataUri: String): Bitmap? {
    val key = dataUri.hashCode()
    cache.get(key)?.let { return it }
    return try {
      val commaIdx = dataUri.indexOf(',')
      val base64 = if (commaIdx >= 0) dataUri.substring(commaIdx + 1) else dataUri
      val bytes = Base64.decode(base64, Base64.DEFAULT)
      val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
      cache.put(key, bmp)
      bmp
    } catch (_: Exception) {
      null
    }
  }
}

suspend fun compressImageToDataUri(
  context: Context,
  uri: Uri,
  maxDimension: Int = 480,
  jpegQuality: Int = 60,
): String? = withContext(Dispatchers.IO) {
  try {
    val resolver = context.contentResolver
    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, boundsOpts)
    }
    if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return@withContext null

    var sampleSize = 1
    val largest = max(boundsOpts.outWidth, boundsOpts.outHeight)
    while (largest / sampleSize > maxDimension * 2) {
      sampleSize *= 2
    }

    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    var bitmap = resolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, decodeOpts)
    } ?: return@withContext null

    // Handle EXIF orientation if present
    val rotationDeg = try {
      resolver.openInputStream(uri)?.use { stream ->
        val exif = ExifInterface(stream)
        when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
          ExifInterface.ORIENTATION_ROTATE_90 -> 90f
          ExifInterface.ORIENTATION_ROTATE_180 -> 180f
          ExifInterface.ORIENTATION_ROTATE_270 -> 270f
          else -> 0f
        }
      } ?: 0f
    } catch (_: Exception) {
      0f
    }

    val scale = (maxDimension.toFloat() / max(bitmap.width, bitmap.height).toFloat()).coerceAtMost(1f)
    if (scale < 1f || rotationDeg != 0f) {
      val matrix = Matrix().apply {
        if (scale < 1f) postScale(scale, scale)
        if (rotationDeg != 0f) postRotate(rotationDeg)
      }
      val transformed = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
      if (transformed != bitmap) {
        bitmap.recycle()
        bitmap = transformed
      }
    }

    val out = ByteArrayOutputStream()
    var q = jpegQuality
    bitmap.compress(Bitmap.CompressFormat.JPEG, q, out)
    while (out.size() > 110_000 && q > 30) {
      out.reset()
      q -= 10
      bitmap.compress(Bitmap.CompressFormat.JPEG, q, out)
    }
    bitmap.recycle()
    val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    "data:image/jpeg;base64,$encoded"
  } catch (_: Exception) {
    null
  }
}

fun createLiveMediaUri(
  context: Context,
  isVideo: Boolean,
): Pair<File, Uri>? {
  return try {
    val dir = File(context.filesDir, "live_media").apply {
      if (!exists()) mkdirs()
    }
    val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.FRANCE).format(Date())
    val file = if (isVideo) {
      File(dir, "video_direct_$stamp.mp4")
    } else {
      File(dir, "photo_direct_$stamp.jpg")
    }
    if (!file.exists()) {
      file.createNewFile()
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    file to uri
  } catch (_: Exception) {
    null
  }
}

fun isLiveVideoAttachment(video: VideoAttachment): Boolean =
  video.label.startsWith("Vidéo en direct", ignoreCase = true)

suspend fun extractVideoAttachment(
  context: Context,
  uri: Uri,
  isLive: Boolean = false,
): VideoAttachment = withContext(Dispatchers.IO) {
  try {
    context.contentResolver.takePersistableUriPermission(
      uri,
      Intent.FLAG_GRANT_READ_URI_PERMISSION,
    )
  } catch (_: Exception) {
    // Photo Picker or FileProvider URIs may be temporary without persistable permission
  }

  var displayName = if (isLive) {
    val timeText = SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date())
    "Vidéo en direct • $timeText"
  } else {
    "Vidéo terrain"
  }
  if (!isLive) {
    try {
      context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
          val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
          if (nameIdx >= 0) {
            cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
          }
        }
      }
    } catch (_: Exception) {
    }
  }

  var durationSec = 0L
  val retriever = MediaMetadataRetriever()
  try {
    retriever.setDataSource(context, uri)
    val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
    durationSec = (durationMs / 1000L).coerceAtLeast(1L)
  } catch (_: Exception) {
    durationSec = 0L
  } finally {
    try {
      retriever.release()
    } catch (_: Exception) {
    }
  }

  VideoAttachment(
    label = displayName.take(120),
    durationSec = durationSec,
    localUri = uri.toString(),
  )
}

fun formatDuration(seconds: Long): String {
  if (seconds <= 0L) return "Vidéo"
  val m = seconds / 60
  val s = seconds % 60
  return "%d:%02d".format(m, s)
}

@Composable
fun PlanteurPhoto(
  source: String,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
) {
  if (source.startsWith("data:image", ignoreCase = true)) {
    val bitmap = remember(source) { DataUriBitmapCache.decode(source) }
    if (bitmap != null) {
      Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
      )
      return
    }
  }
  if (source.startsWith("http://", ignoreCase = true) ||
    source.startsWith("https://", ignoreCase = true) ||
    source.startsWith("content://", ignoreCase = true)
  ) {
    AsyncImage(
      model = source,
      contentDescription = contentDescription,
      contentScale = contentScale,
      modifier = modifier,
    )
    return
  }
  PlanteurImage(
    imageKey = source,
    contentDescription = contentDescription.orEmpty(),
    modifier = modifier,
    contentScale = contentScale,
  )
}

@Composable
fun PlanteurAvatar(
  name: String,
  photoUrl: String = "",
  size: Dp = 44.dp,
  useAccentColor: Boolean = false,
) {
  val initials = remember(name) {
    name.trim()
      .split(" ")
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercaseChar().toString() }
      .ifBlank { "PC" }
  }
  if (photoUrl.isNotBlank()) {
    PlanteurPhoto(
      source = photoUrl,
      contentDescription = "Photo de $name",
      modifier = Modifier
        .size(size)
        .clip(CircleShape)
        .background(if (useAccentColor) ApricotContainer else SageContainer),
      contentScale = ContentScale.Crop,
    )
  } else {
    Box(
      modifier = Modifier
        .size(size)
        .clip(CircleShape)
        .background(if (useAccentColor) ApricotContainer else SageContainer),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = initials,
        style = if (size >= 56.dp) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = if (useAccentColor) TerracottaOrange else ForestGreen,
      )
    }
  }
}

@Composable
fun ActivityStarsRow(
  stars: Int,
  modifier: Modifier = Modifier,
  showLabel: Boolean = false,
  compact: Boolean = false,
) {
  if (stars <= 0 && !showLabel) return
  val clamped = stars.coerceIn(0, 5)
  val iconSize = if (compact) 14.dp else 18.dp
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    repeat(clamped.coerceAtLeast(if (showLabel) 0 else 1)) {
      Icon(
        imageVector = Icons.Rounded.Star,
        contentDescription = null,
        tint = StarGold,
        modifier = Modifier.size(iconSize),
      )
    }
    if (showLabel) {
      Spacer(Modifier.width(4.dp))
      Text(
        text = if (clamped > 0) "$clamped/5 étoile${if (clamped > 1) "s" else ""}" else "Nouveau membre",
        style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun VideoAttachmentChipCard(
  video: VideoAttachment,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
    color = Color(0xFF1F2A23),
    shape = RoundedCornerShape(14.dp),
  ) {
    Box(
      modifier = Modifier
        .width(176.dp)
        .height(116.dp)
        .padding(10.dp),
    ) {
      Surface(
        modifier = Modifier.align(Alignment.Center).size(44.dp),
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.9f),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = "Lire la vidéo ${video.label}",
            tint = ForestGreen,
            modifier = Modifier.size(28.dp),
          )
        }
      }
      val isLive = isLiveVideoAttachment(video)
      Row(
        modifier = Modifier.align(Alignment.TopStart),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        if (isLive) {
          Surface(
            color = AlertRed,
            shape = RoundedCornerShape(6.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.FiberManualRecord,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(8.dp),
              )
              Text(
                text = stringResource(R.string.media_live_badge),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        } else {
          Icon(
            imageVector = Icons.Rounded.Videocam,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(14.dp),
          )
        }
        Text(
          text = formatDuration(video.durationSec),
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
        )
      }
      Text(
        text = video.label.ifBlank { "Vidéo terrain" },
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.9f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth(),
      )
    }
  }
}

@Composable
fun FullScreenPhotoDialog(
  source: String,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.95f))
        .clickable(onClick = onDismiss),
    ) {
      PlanteurPhoto(
        source = source,
        contentDescription = "Photo agrandie",
        contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxSize().padding(16.dp),
      )
      IconButton(
        onClick = onDismiss,
        modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = "Fermer",
          tint = Color.White,
        )
      }
    }
  }
}

@Composable
fun VideoPlayerDialog(
  video: VideoAttachment,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = video.label.ifBlank { "Vidéo terrain" },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Fermer")
          }
        }
        Spacer(Modifier.height(8.dp))
        if (video.localUri.isNotBlank()) {
          AndroidView(
            factory = { ctx ->
              VideoView(ctx).apply {
                val controller = MediaController(ctx)
                controller.setAnchorView(this)
                setMediaController(controller)
                try {
                  setVideoURI(Uri.parse(video.localUri))
                  setOnPreparedListener { mp ->
                    mp.isLooping = false
                    start()
                  }
                } catch (_: Exception) {
                }
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(260.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black),
          )
        } else {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(180.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Color(0xFF1F2A23)),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "Vidéo enregistrée localement sur l'appareil de l'auteur.",
              color = Color.White,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
        Spacer(Modifier.height(10.dp))
        Text(
          text = "Note : la lecture vidéo directe est disponible sur l'appareil d'origine. Le streaming cloud multi-appareils nécessite Firebase Storage.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

fun extractDocumentAttachment(context: Context, uri: Uri): DocumentAttachment? {
  return try {
    try {
      context.contentResolver.takePersistableUriPermission(
        uri,
        Intent.FLAG_GRANT_READ_URI_PERMISSION,
      )
    } catch (_: SecurityException) {
    } catch (_: Exception) {
    }
    var displayName = ""
    var sizeBytes = 0L
    context.contentResolver.query(
      uri,
      arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
      null,
      null,
      null,
    )?.use { cursor ->
      if (cursor.moveToFirst()) {
        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
        if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
          displayName = cursor.getString(nameIdx).orEmpty()
        }
        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
          sizeBytes = cursor.getLong(sizeIdx).coerceAtLeast(0L)
        }
      }
    }
    val mimeType = context.contentResolver.getType(uri).orEmpty().ifBlank { "application/octet-stream" }
    val safeLabel = displayName.ifBlank {
      uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "Document agricole" } ?: "Document agricole"
    }.take(140)
    DocumentAttachment(
      label = safeLabel,
      mimeType = mimeType.take(120),
      sizeBytes = sizeBytes,
      localUri = uri.toString(),
    )
  } catch (_: Exception) {
    null
  }
}

fun formatFileSizeFr(bytes: Long): String {
  if (bytes <= 0L) return "Document"
  return when {
    bytes < 1024L -> "$bytes o"
    bytes < 1024L * 1024L -> String.format(Locale.FRENCH, "%.0f Ko", bytes / 1024.0)
    else -> String.format(Locale.FRENCH, "%.1f Mo", bytes / (1024.0 * 1024.0))
  }
}

fun openDocumentAttachment(context: Context, doc: DocumentAttachment): Boolean {
  val uriString = doc.localUri.trim()
  if (uriString.isEmpty()) return false
  return try {
    val uri = Uri.parse(uriString)
    val intent = Intent(Intent.ACTION_VIEW).apply {
      setDataAndType(uri, doc.mimeType.ifBlank { "*/*" })
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
    true
  } catch (_: ActivityNotFoundException) {
    false
  } catch (_: SecurityException) {
    false
  } catch (_: Exception) {
    false
  }
}

@Composable
fun DocumentAttachmentCard(
  doc: DocumentAttachment,
  onClick: () -> Unit,
  onRemove: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val lowerMime = doc.mimeType.lowercase(Locale.ROOT)
  val lowerName = doc.label.lowercase(Locale.ROOT)
  val (icon, tint, badgeLabel) = when {
    lowerMime.contains("pdf") || lowerName.endsWith(".pdf") ->
      Triple(Icons.Rounded.PictureAsPdf, AlertRed, "PDF")
    lowerMime.contains("word") || lowerMime.contains("msword") || lowerName.endsWith(".doc") || lowerName.endsWith(".docx") ->
      Triple(Icons.Rounded.Description, ForestGreen, "Word")
    lowerMime.contains("spreadsheet") || lowerMime.contains("excel") || lowerName.endsWith(".xls") || lowerName.endsWith(".xlsx") ->
      Triple(Icons.Rounded.TableChart, ForestGreen, "Excel")
    lowerMime.contains("presentation") || lowerMime.contains("powerpoint") || lowerName.endsWith(".ppt") || lowerName.endsWith(".pptx") ->
      Triple(Icons.Rounded.Slideshow, TerracottaOrange, "Diapo")
    else ->
      Triple(Icons.Rounded.InsertDriveFile, ForestGreen, "Doc")
  }
  val subtitle = buildString {
    append(badgeLabel)
    if (doc.sizeBytes > 0L) {
      append(" • ")
      append(formatFileSizeFr(doc.sizeBytes))
    }
  }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
    color = Color.White,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = badgeLabel,
          tint = tint,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = doc.label.ifBlank { "Document agricole" },
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (onRemove != null) {
        IconButton(
          onClick = onRemove,
          modifier = Modifier.size(48.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Retirer le document",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

