package com.example.ui.screens.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.PlanteurPhoto
import com.example.ui.components.compressImageToDataUri
import com.example.ui.theme.ForestGreen
import kotlinx.coroutines.launch

@Composable
fun MemberSupportDialog(
  defaultCrop: String,
  onSubmit: (subject: String, message: String, cropTag: String, photoData: String, onDone: () -> Unit) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var subject by remember { mutableStateOf("") }
  var message by remember { mutableStateOf("") }
  var cropTag by remember { mutableStateOf(defaultCrop) }
  var photoData by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      scope.launch {
        val dataUri = compressImageToDataUri(context, uri)
        if (!dataUri.isNullOrBlank()) photoData = dataUri
      }
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = ForestGreen)
        Spacer(Modifier.width(8.dp))
        Text("Contacter l'assistance", fontWeight = FontWeight.Bold, color = ForestGreen)
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = subject,
          onValueChange = { subject = it.take(140); errorText = null },
          label = { Text("Sujet") },
          placeholder = { Text("Ex. problème de paiement ou question champ") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("support_subject_input"),
        )
        OutlinedTextField(
          value = cropTag,
          onValueChange = { cropTag = it.take(60) },
          label = { Text("Culture (optionnel)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = message,
          onValueChange = { message = it.take(2000); errorText = null },
          label = { Text("Votre message") },
          minLines = 3,
          maxLines = 6,
          modifier = Modifier.fillMaxWidth().testTag("support_message_input"),
        )
        OutlinedButton(
          onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
          Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(if (photoData.isBlank()) "Joindre une photo" else "Remplacer la photo")
        }
        if (photoData.isNotBlank()) {
          PlanteurPhoto(
            source = photoData,
            contentDescription = "Photo jointe",
            modifier = Modifier
              .fillMaxWidth()
              .height(120.dp)
              .clip(RoundedCornerShape(10.dp)),
          )
        }
        if (!errorText.isNullOrBlank()) {
          Text(errorText.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          when {
            subject.trim().length < 2 -> errorText = "Indiquez un sujet."
            message.trim().length < 5 -> errorText = "Décrivez votre question."
            else -> onSubmit(subject.trim(), message.trim(), cropTag.trim(), photoData, onDismiss)
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        modifier = Modifier.heightIn(min = 48.dp).testTag("support_submit_button"),
      ) { Text("Envoyer") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
  )
}
