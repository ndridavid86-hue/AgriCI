package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ai.AgroAiStatus
import com.example.ai.AgroChatMessage
import com.example.ai.ExpertVideoInput
import com.example.ai.MAX_INLINE_VIDEO_BYTES
import com.example.ui.components.AgroRichTextContent
import com.example.ui.components.createLiveMediaUri
import com.example.ui.components.formatDuration
import com.example.ui.components.hasMarkdownTable
import com.example.data.model.MAX_FREE_AI_DIAGNOSTICS_PER_DAY
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.DavagroGreen
import com.example.ui.theme.DavagroGreenContainer
import com.example.ui.theme.DavagroOrange
import com.example.ui.theme.DavagroOrangeContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaOrange
import com.example.ui.theme.WarmWhiteBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt

private val QUICK_PROMPTS = listOf(
  "Fais-moi un devis détaillé pour 1 hectare de tomate à Bouaké",
  "Prix bord champ, gros et détail du manioc et plantain selon la saison",
  "Prix des engrais NPK, Urée, pulvérisateurs et goutte-à-goutte en CI",
  "Comparer les prix du piment et de la tomate sur les marchés d'Abidjan, Daloa et Korhogo",
  "Comment reconnaître et traiter la pourriture brune du cacao ?",
  "Devis complet pour créer une plantation d'anacarde ou d'hévéa (5 ha)",
)

private fun decodeScaledBitmap(context: Context, uri: Uri, maxDim: Int = 1024): Bitmap? {
  return try {
    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, boundsOpts)
    }
    var sampleSize = 1
    while (boundsOpts.outWidth / sampleSize > maxDim || boundsOpts.outHeight / sampleSize > maxDim) {
      sampleSize *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    context.contentResolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, decodeOpts)
    }
  } catch (_: Exception) {
    null
  }
}

private fun scaleDownBitmap(src: Bitmap, maxDim: Int = 720): Bitmap {
  val largest = max(src.width, src.height)
  if (largest <= maxDim) return src
  val ratio = maxDim.toFloat() / largest.toFloat()
  val w = (src.width * ratio).roundToInt().coerceAtLeast(1)
  val h = (src.height * ratio).roundToInt().coerceAtLeast(1)
  return Bitmap.createScaledBitmap(src, w, h, true)
}

private fun prepareVideoInput(context: Context, uri: Uri, isLive: Boolean = false): ExpertVideoInput? {
  return try {
    var displayName = if (isLive) {
      val timeText = SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date())
      "Vidéo en direct • $timeText"
    } else {
      "Vidéo terrain"
    }
    var fileSize = -1L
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
        if (!isLive && nameIdx >= 0 && !cursor.isNull(nameIdx)) {
          displayName = cursor.getString(nameIdx).orEmpty().ifBlank { displayName }
        }
        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
          fileSize = cursor.getLong(sizeIdx)
        }
      }
    }
    val mimeType = context.contentResolver.getType(uri)?.ifBlank { null } ?: "video/mp4"

    var durationMs = 0L
    val frames = mutableListOf<Bitmap>()
    var preview: Bitmap? = null
    val retriever = MediaMetadataRetriever()
    try {
      retriever.setDataSource(context, uri)
      durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
        ?.toLongOrNull() ?: 0L
      val firstFrame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
      if (firstFrame != null) {
        preview = scaleDownBitmap(firstFrame, maxDim = 360)
      }
      val shouldExtractFrames = fileSize <= 0L || fileSize > MAX_INLINE_VIDEO_BYTES
      if (shouldExtractFrames && durationMs > 0L) {
        val fractions = listOf(0.1, 0.35, 0.6, 0.85)
        fractions.forEach { f ->
          val timeUs = (durationMs * f * 1000.0).toLong()
          retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let { raw ->
            frames.add(scaleDownBitmap(raw, maxDim = 720))
          }
        }
      } else if (shouldExtractFrames && firstFrame != null) {
        frames.add(scaleDownBitmap(firstFrame, maxDim = 720))
      }
    } catch (_: Exception) {
    } finally {
      try {
        retriever.release()
      } catch (_: Exception) {
      }
    }

    val rawBytes: ByteArray? = if (fileSize in 1..MAX_INLINE_VIDEO_BYTES.toLong()) {
      context.contentResolver.openInputStream(uri)?.use { stream ->
        val bytes = stream.readBytes()
        if (bytes.size <= MAX_INLINE_VIDEO_BYTES) bytes else null
      }
    } else {
      null
    }

    ExpertVideoInput(
      label = displayName.take(48),
      durationSec = (durationMs / 1000L).coerceAtLeast(0L),
      mimeType = mimeType,
      bytes = rawBytes,
      keyFrames = frames,
      previewFrame = preview,
    )
  } catch (_: Exception) {
    null
  }
}

private fun formatRichExpertText(raw: String): AnnotatedString = buildAnnotatedString {
  val lines = raw.lines()
  lines.forEachIndexed { lineIdx, line ->
    val cleanLine = if (line.startsWith("### ")) {
      line.removePrefix("### ").let { "**$it**" }
    } else if (line.startsWith("## ")) {
      line.removePrefix("## ").let { "**$it**" }
    } else if (line.startsWith("# ")) {
      line.removePrefix("# ").let { "**$it**" }
    } else {
      line
    }

    var cursor = 0
    while (cursor < cleanLine.length) {
      val boldStart = cleanLine.indexOf("**", cursor)
      if (boldStart == -1) {
        append(cleanLine.substring(cursor))
        break
      }
      val boldEnd = cleanLine.indexOf("**", boldStart + 2)
      if (boldEnd == -1) {
        append(cleanLine.substring(cursor))
        break
      }
      if (boldStart > cursor) {
        append(cleanLine.substring(cursor, boldStart))
      }
      withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = ForestGreen)) {
        append(cleanLine.substring(boldStart + 2, boldEnd))
      }
      cursor = boldEnd + 2
    }
    if (lineIdx < lines.lastIndex) {
      append('\n')
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AgroAiScreen(
  messages: List<AgroChatMessage>,
  status: AgroAiStatus,
  onSendMessage: (text: String, bitmap: Bitmap?, video: ExpertVideoInput?) -> Unit,
  onRetryImage: (messageId: String) -> Unit,
  onGenerateImage: (messageId: String, question: String, answer: String) -> Unit,
  onClearError: () -> Unit,
  onResetConversation: () -> Unit,
  onBack: () -> Unit,
  isVerifiedUser: Boolean = false,
  remainingDiagnostics: Int = MAX_FREE_AI_DIAGNOSTICS_PER_DAY,
  onRecordDiagnostic: () -> Unit = {},
  onLimitReached: () -> Unit = {},
  exportingPdfMessageId: String? = null,
  onDownloadAnswerPdf: ((AgroChatMessage) -> Unit)? = null,
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val listState = rememberLazyListState()
  var inputText by remember { mutableStateOf("") }
  var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var attachedVideo by remember { mutableStateOf<ExpertVideoInput?>(null) }
  var isPreparingVideo by remember { mutableStateOf(false) }
  var mediaError by remember { mutableStateOf<String?>(null) }
  var pendingLiveUri by remember { mutableStateOf<Uri?>(null) }
  var pendingLiveAction by remember { mutableStateOf<String?>(null) }
  var zoomBitmap by remember { mutableStateOf<Bitmap?>(null) }

  val isBusy = status is AgroAiStatus.Loading || status is AgroAiStatus.Streaming

  val photoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      mediaError = null
      scope.launch {
        val decoded = withContext(Dispatchers.IO) { decodeScaledBitmap(context, uri) }
        if (decoded != null) {
          attachedBitmap = decoded
        }
      }
    }
  }

  val videoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      mediaError = null
      scope.launch {
        isPreparingVideo = true
        try {
          val prepared = withContext(Dispatchers.IO) { prepareVideoInput(context, uri, isLive = false) }
          if (prepared != null) {
            attachedVideo = prepared
          }
        } finally {
          isPreparingVideo = false
        }
      }
    }
  }

  val takePictureLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.TakePicture(),
  ) { success ->
    val uri = pendingLiveUri
    pendingLiveUri = null
    if (!success || uri == null) return@rememberLauncherForActivityResult
    mediaError = null
    scope.launch {
      val decoded = withContext(Dispatchers.IO) { decodeScaledBitmap(context, uri) }
      if (decoded != null) {
        attachedBitmap = decoded
      } else {
        mediaError = context.getString(R.string.media_capture_error)
      }
    }
  }

  val captureVideoLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CaptureVideo(),
  ) { success ->
    val uri = pendingLiveUri
    pendingLiveUri = null
    if (!success || uri == null) return@rememberLauncherForActivityResult
    mediaError = null
    scope.launch {
      isPreparingVideo = true
      try {
        val prepared = withContext(Dispatchers.IO) { prepareVideoInput(context, uri, isLive = true) }
        if (prepared != null) {
          attachedVideo = prepared
        } else {
          mediaError = context.getString(R.string.media_capture_error)
        }
      } finally {
        isPreparingVideo = false
      }
    }
  }

  fun launchLiveCaptureNow(isVideo: Boolean) {
    val pair = createLiveMediaUri(context, isVideo)
    if (pair == null) {
      mediaError = context.getString(R.string.media_capture_error)
      return
    }
    pendingLiveUri = pair.second
    mediaError = null
    try {
      if (isVideo) {
        captureVideoLauncher.launch(pair.second)
      } else {
        takePictureLauncher.launch(pair.second)
      }
    } catch (_: Exception) {
      pendingLiveUri = null
      mediaError = context.getString(R.string.media_capture_error)
    }
  }

  val cameraPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    val wantVideo = pendingLiveAction == "VIDEO"
    pendingLiveAction = null
    if (granted) {
      launchLiveCaptureNow(isVideo = wantVideo)
    } else {
      mediaError = context.getString(R.string.media_camera_permission_denied)
    }
  }

  fun requestOrLaunchLiveCapture(isVideo: Boolean) {
    val hasPermission = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.CAMERA,
    ) == PackageManager.PERMISSION_GRANTED
    if (hasPermission) {
      launchLiveCaptureNow(isVideo = isVideo)
    } else {
      pendingLiveAction = if (isVideo) "VIDEO" else "PHOTO"
      cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }
  }

  LaunchedEffect(messages.size, status) {
    if (messages.isNotEmpty() || status is AgroAiStatus.Streaming) {
      listState.animateScrollToItem((messages.size).coerceAtLeast(0))
    }
  }

  Scaffold(
    containerColor = WarmWhiteBg,
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(ForestGreen),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.SupportAgent,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
            }
            Spacer(Modifier.width(10.dp))
            Column {
              Text(
                text = stringResource(R.string.ai_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = stringResource(R.string.ai_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = ForestGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("ai_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        actions = {
          if (messages.isNotEmpty()) {
            IconButton(
              onClick = onResetConversation,
              modifier = Modifier.testTag("ai_reset_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteSweep,
                contentDescription = stringResource(R.string.ai_reset_cd),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.imePadding(),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
          if (isPreparingVideo) {
            Row(
              modifier = Modifier.padding(bottom = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = ForestGreen,
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.ai_preparing_video),
                style = MaterialTheme.typography.bodySmall,
                color = ForestGreen,
              )
            }
          }

          val previewBmp = attachedBitmap
          val previewVideo = attachedVideo
          if (previewBmp != null || previewVideo != null) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (previewBmp != null) {
                Box(modifier = Modifier.size(72.dp)) {
                  Image(
                    bitmap = previewBmp.asImageBitmap(),
                    contentDescription = "Photo de culture jointe",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                      .fillMaxSize()
                      .clip(RoundedCornerShape(12.dp)),
                  )
                  IconButton(
                    onClick = { attachedBitmap = null },
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .minimumInteractiveComponentSize()
                      .testTag("ai_remove_photo_button"),
                  ) {
                    Box(
                      modifier = Modifier
                        .size(24.dp)
                        .background(Color.Black.copy(alpha = 0.65f), CircleShape),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Retirer la photo",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                      )
                    }
                  }
                }
              }

              if (previewVideo != null) {
                Surface(
                  color = SageContainer,
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
                  modifier = Modifier.weight(1f, fill = false),
                ) {
                  Row(
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 4.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    val thumb = previewVideo.previewFrame
                    if (thumb != null) {
                      Image(
                        bitmap = thumb.asImageBitmap(),
                        contentDescription = "Aperçu vidéo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                          .size(44.dp)
                          .clip(RoundedCornerShape(8.dp)),
                      )
                    } else {
                      Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(24.dp),
                      )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.widthIn(max = 140.dp)) {
                      Text(
                        text = previewVideo.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = ForestGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = if (previewVideo.durationSec > 0L) {
                          formatDuration(previewVideo.durationSec)
                        } else {
                          stringResource(R.string.ai_attach_video)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    IconButton(
                      onClick = { attachedVideo = null },
                      modifier = Modifier.testTag("ai_remove_video_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Retirer la vidéo",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                }
              }
            }
          }

          if (mediaError != null) {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            ) {
              Text(
                text = mediaError.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(10.dp),
              )
            }
          }

          Surface(
            color = SageContainer,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.2f)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 8.dp)
              .testTag("ai_diagnostic_tip_banner"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = ForestGreen,
                modifier = Modifier
                  .padding(top = 1.dp)
                  .size(16.dp),
              )
              Text(
                text = stringResource(R.string.ai_diagnostic_tip),
                style = MaterialTheme.typography.labelSmall,
                color = ForestGreen,
              )
            }
          }

          LazyRow(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            item {
              Surface(
                onClick = { requestOrLaunchLiveCapture(isVideo = false) },
                enabled = !isBusy && !isPreparingVideo,
                color = ForestGreen,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("ai_live_photo_button"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.PhotoCamera,
                    contentDescription = stringResource(R.string.ai_live_photo_cd),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(Modifier.width(6.dp))
                  Text(
                    text = stringResource(R.string.media_live_photo),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                  )
                }
              }
            }
            item {
              Surface(
                onClick = { requestOrLaunchLiveCapture(isVideo = true) },
                enabled = !isBusy && !isPreparingVideo,
                color = AlertRed,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("ai_live_video_button"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.FiberManualRecord,
                    contentDescription = stringResource(R.string.ai_live_video_cd),
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(Modifier.width(6.dp))
                  Text(
                    text = stringResource(R.string.media_live_video),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                  )
                }
              }
            }
            item {
              OutlinedButton(
                onClick = {
                  photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                  )
                },
                enabled = !isBusy && !isPreparingVideo,
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("ai_attach_photo_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AddPhotoAlternate,
                  contentDescription = "Joindre une photo de culture",
                  tint = ForestGreen,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.ai_attach_photo),
                  color = ForestGreen,
                )
              }
            }
            item {
              OutlinedButton(
                onClick = {
                  videoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
                  )
                },
                enabled = !isBusy && !isPreparingVideo,
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("ai_attach_video_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Videocam,
                  contentDescription = "Joindre une vidéo de culture",
                  tint = TerracottaOrange,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.ai_attach_video),
                  color = TerracottaOrange,
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedTextField(
              value = inputText,
              onValueChange = { inputText = it },
              placeholder = { Text(stringResource(R.string.ai_input_hint)) },
              maxLines = 4,
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier
                .weight(1f)
                .testTag("ai_input_field"),
            )

            Spacer(Modifier.width(8.dp))

            val canSend = !isBusy && !isPreparingVideo &&
              (inputText.isNotBlank() || attachedBitmap != null || attachedVideo != null)
            IconButton(
              onClick = {
                if (!isVerifiedUser && remainingDiagnostics <= 0) {
                  onLimitReached()
                  return@IconButton
                }
                val txt = inputText
                val bmp = attachedBitmap
                val vid = attachedVideo
                inputText = ""
                attachedBitmap = null
                attachedVideo = null
                onRecordDiagnostic()
                onSendMessage(txt, bmp, vid)
              },
              enabled = canSend,
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (canSend) TerracottaOrange else MaterialTheme.colorScheme.surfaceVariant)
                .testTag("ai_send_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = stringResource(R.string.ai_send_cd),
                tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Spacer(Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.ai_media_consent_note),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      val quotaExhausted = !isVerifiedUser && remainingDiagnostics <= 0
      val quotaBg = if (quotaExhausted) DavagroOrangeContainer else DavagroGreenContainer
      val quotaAccent = if (quotaExhausted) DavagroOrange else DavagroGreen
      val quotaLabel = if (isVerifiedUser) {
        "Accès illimité — Compte Vérifié"
      } else {
        "Diagnostics restants aujourd'hui : $remainingDiagnostics / $MAX_FREE_AI_DIAGNOSTICS_PER_DAY"
      }
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 720.dp)
          .padding(horizontal = 16.dp, vertical = 8.dp)
          .then(
            if (quotaExhausted) {
              Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { onLimitReached() }
            } else {
              Modifier
            },
          )
          .testTag("ai_quota_banner"),
        color = quotaBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, quotaAccent.copy(alpha = 0.35f)),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = if (isVerifiedUser) Icons.Rounded.VerifiedUser else Icons.Rounded.Info,
            contentDescription = null,
            tint = quotaAccent,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = quotaLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = quotaAccent,
            modifier = Modifier.weight(1f),
          )
          if (quotaExhausted) {
            Text(
              text = "Vérifier",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = DavagroOrange,
            )
          }
        }
      }

      LazyColumn(
        state = listState,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (messages.isEmpty() && status is AgroAiStatus.Idle) {
          item {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              color = SageContainer,
              shape = RoundedCornerShape(20.dp),
              border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
            ) {
              Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Rounded.SupportAgent,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(24.dp),
                  )
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = stringResource(R.string.ai_welcome_heading),
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold,
                  )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                  text = stringResource(R.string.ai_welcome_body),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(14.dp))
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  QUICK_PROMPTS.forEach { prompt ->
                    Surface(
                      modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                          if (!isVerifiedUser && remainingDiagnostics <= 0) {
                            onLimitReached()
                          } else {
                            onRecordDiagnostic()
                            onSendMessage(prompt, null, null)
                          }
                        },
                      color = MaterialTheme.colorScheme.surface,
                      shape = RoundedCornerShape(14.dp),
                      border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.3f)),
                    ) {
                      Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        }

        items(messages, key = { it.id }) { msg ->
          ChatBubble(
            msg = msg,
            onImageClick = { zoomBitmap = it },
            onRetryImage = { onRetryImage(msg.id) },
            onGenerateImage = {
              onGenerateImage(msg.id, msg.questionContext, msg.text)
            },
            canExportPdf = isVerifiedUser && onDownloadAnswerPdf != null,
            isExportingPdf = exportingPdfMessageId == msg.id,
            onDownloadPdf = { onDownloadAnswerPdf?.invoke(msg) },
          )
        }

        when (status) {
          AgroAiStatus.Loading -> {
            item {
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = ForestGreen,
                    strokeWidth = 2.dp,
                  )
                  Spacer(Modifier.width(10.dp))
                  Text(
                    text = stringResource(R.string.ai_thinking),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
          is AgroAiStatus.Streaming -> {
            item {
              ChatBubble(
                msg = AgroChatMessage(
                  id = "streaming",
                  isUser = false,
                  text = status.partialText,
                ),
                onImageClick = {},
                onRetryImage = {},
                onGenerateImage = {},
              )
            }
          }
          is AgroAiStatus.Error -> {
            item {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(16.dp),
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Text(
                    text = status.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                  ) {
                    TextButton(onClick = onClearError) {
                      Text("Fermer")
                    }
                  }
                }
              }
            }
          }
          AgroAiStatus.Idle -> Unit
        }
      }
    }
  }

  val enlarged = zoomBitmap
  if (enlarged != null) {
    Dialog(
      onDismissRequest = { zoomBitmap = null },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.92f))
          .clickable { zoomBitmap = null },
        contentAlignment = Alignment.Center,
      ) {
        Image(
          bitmap = enlarged.asImageBitmap(),
          contentDescription = stringResource(R.string.ai_image_zoom_cd),
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        )
        IconButton(
          onClick = { zoomBitmap = null },
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(16.dp)
            .size(48.dp)
            .background(Color.Black.copy(alpha = 0.6f), CircleShape),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Fermer l'image",
            tint = Color.White,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatBubble(
  msg: AgroChatMessage,
  onImageClick: (Bitmap) -> Unit,
  onRetryImage: () -> Unit,
  onGenerateImage: () -> Unit,
  canExportPdf: Boolean = false,
  isExportingPdf: Boolean = false,
  onDownloadPdf: () -> Unit = {},
) {
  val context = LocalContext.current
  val containsTable = remember(msg.text, msg.isUser) { !msg.isUser && hasMarkdownTable(msg.text) }
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start,
  ) {
    Surface(
      color = if (msg.isUser) ForestGreen else MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = if (msg.isUser) 18.dp else 4.dp,
        bottomEnd = if (msg.isUser) 4.dp else 18.dp,
      ),
      border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = when {
        msg.isUser -> Modifier.widthIn(max = 300.dp)
        containsTable -> Modifier.fillMaxWidth()
        else -> Modifier.widthIn(max = 360.dp)
      },
    ) {
      Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
        // User attachments inside bubble
        if (msg.attachedPhotoPreview != null) {
          Image(
            bitmap = msg.attachedPhotoPreview.asImageBitmap(),
            contentDescription = "Photo jointe",
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(max = 160.dp)
              .padding(bottom = 8.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable { onImageClick(msg.attachedPhotoPreview) },
          )
        } else if (msg.hasImage) {
          Surface(
            color = ApricotContainer,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.padding(bottom = 6.dp),
          ) {
            Text(
              text = "Photo de culture jointe",
              style = MaterialTheme.typography.labelSmall,
              color = TerracottaOrange,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }

        if (msg.hasVideo) {
          Surface(
            color = ApricotContainer,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.padding(bottom = 6.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Videocam,
                contentDescription = null,
                tint = TerracottaOrange,
                modifier = Modifier.size(14.dp),
              )
              Spacer(Modifier.width(4.dp))
              val durText = if (msg.attachedVideoDurationSec > 0L) {
                " (${formatDuration(msg.attachedVideoDurationSec)})"
              } else ""
              Text(
                text = "${msg.attachedVideoLabel ?: "Vidéo jointe"}$durText",
                style = MaterialTheme.typography.labelSmall,
                color = TerracottaOrange,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        if (msg.isUser) {
          Text(
            text = msg.text,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
          )
        } else {
          AgroRichTextContent(raw = msg.text)
        }

        // Verified-member PDF download + color educational illustration block for completed expert answers
        if (!msg.isUser && msg.id != "streaming") {
          Spacer(Modifier.height(10.dp))
          if (canExportPdf) {
            OutlinedButton(
              onClick = onDownloadPdf,
              enabled = !isExportingPdf,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.45f)),
              modifier = Modifier
                .height(48.dp)
                .testTag("ai_download_pdf_button"),
            ) {
              if (isExportingPdf) {
                CircularProgressIndicator(
                  modifier = Modifier.size(16.dp),
                  strokeWidth = 2.dp,
                  color = ForestGreen,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.ai_export_pdf_loading),
                  color = ForestGreen,
                )
              } else {
                Icon(
                  imageVector = Icons.Rounded.PictureAsPdf,
                  contentDescription = stringResource(R.string.ai_export_pdf_cd),
                  tint = ForestGreen,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.ai_export_pdf),
                  color = ForestGreen,
                )
              }
            }
            Spacer(Modifier.height(8.dp))
          }
          when {
            msg.isGeneratingImage -> {
              Surface(
                color = SageContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = ForestGreen,
                  )
                  Spacer(Modifier.width(10.dp))
                  Text(
                    text = stringResource(R.string.ai_image_generating),
                    style = MaterialTheme.typography.bodySmall,
                    color = ForestGreen,
                  )
                }
              }
            }
            msg.generatedBitmap != null -> {
              Column {
                Image(
                  bitmap = msg.generatedBitmap.asImageBitmap(),
                  contentDescription = stringResource(R.string.ai_image_zoom_cd),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onImageClick(msg.generatedBitmap) },
                )
                Spacer(Modifier.height(4.dp))
                Text(
                  text = "Touchez l'image en couleur pour l'agrandir.",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            msg.imageError != null -> {
              Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Text(
                    text = msg.imageError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                  )
                  Spacer(Modifier.height(6.dp))
                  OutlinedButton(
                    onClick = onRetryImage,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                      .height(48.dp)
                      .testTag("ai_retry_image_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Refresh,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.ai_image_retry))
                  }
                }
              }
            }
            else -> {
              OutlinedButton(
                onClick = onGenerateImage,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("ai_generate_image_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Image,
                  contentDescription = null,
                  tint = ForestGreen,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.ai_image_generate_button),
                  color = ForestGreen,
                )
              }
            }
          }
          Spacer(Modifier.height(10.dp))
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(8.dp))
              .clickable {
                openDavagroWhatsapp(context, DavagroLinks.CONSULTING_WHATSAPP_URL)
              }
              .padding(horizontal = 4.dp, vertical = 10.dp)
              .testTag("ai_davagro_link"),
            contentAlignment = Alignment.CenterStart,
          ) {
            Text(
              text = "Un doute sur le dosage ou le suivi ? Parler à un agronome DAVAGRO →",
              style = MaterialTheme.typography.labelSmall,
              color = DavagroGreen,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }
  }
}
