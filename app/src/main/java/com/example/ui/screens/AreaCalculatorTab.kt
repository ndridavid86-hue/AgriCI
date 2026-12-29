package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.calculators.AgroCalcMath
import com.example.calculators.AreaResult
import com.example.calculators.FieldShape
import com.example.calculators.GpsCorner
import com.example.calculators.Point2D
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.ApricotContainer
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.TerracottaOrange
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.math.max

private data class EditableVertex(
  val id: Int,
  val xText: String,
  val yText: String,
)

@Composable
fun AreaCalculatorTab(
  onUseArea: (Double) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var selectedShape by remember { mutableStateOf(FieldShape.RECTANGLE) }

  // Dimensions (meters)
  var rectLength by remember { mutableStateOf("") }
  var rectWidth by remember { mutableStateOf("") }
  var triBase by remember { mutableStateOf("") }
  var triHeight by remember { mutableStateOf("") }
  var triA by remember { mutableStateOf("") }
  var triB by remember { mutableStateOf("") }
  var triC by remember { mutableStateOf("") }
  var trapBig by remember { mutableStateOf("") }
  var trapSmall by remember { mutableStateOf("") }
  var trapHeight by remember { mutableStateOf("") }
  var circleRadius by remember { mutableStateOf("") }
  var paraBase by remember { mutableStateOf("") }
  var paraHeight by remember { mutableStateOf("") }
  var paraSide by remember { mutableStateOf("") }
  var quadA by remember { mutableStateOf("") }
  var quadB by remember { mutableStateOf("") }
  var quadC by remember { mutableStateOf("") }
  var quadD by remember { mutableStateOf("") }
  var quadDiag by remember { mutableStateOf("") }

  // GPS polygon state
  val gpsCorners = remember { mutableStateListOf<GpsCorner>() }
  var isFetchingGps by remember { mutableStateOf(false) }
  var gpsMessage by remember { mutableStateOf<String?>(null) }
  var gpsError by remember { mutableStateOf<String?>(null) }

  // Free X/Y vertices state
  var nextVertexId by remember { mutableStateOf(4) }
  val xyVertices = remember {
    mutableStateListOf(
      EditableVertex(1, "", ""),
      EditableVertex(2, "", ""),
      EditableVertex(3, "", ""),
    )
  }

  fun hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  fun isLocationEnabled(): Boolean {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
    return lm.isProviderEnabled(LocationManager.GPS_PROVIDER) || lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
  }

  fun captureGpsCorner() {
    if (!hasLocationPermission()) {
      gpsError = "Autorisez la localisation GPS pour enregistrer les coins de votre parcelle."
      return
    }
    if (!isLocationEnabled()) {
      gpsError = "Activez le GPS dans les paramètres du téléphone."
      return
    }
    isFetchingGps = true
    gpsError = null
    gpsMessage = null
    scope.launch {
      val loc = fetchCurrentGpsLocation(context)
      isFetchingGps = false
      if (loc == null) {
        gpsError = "Position GPS introuvable. Placez-vous à ciel ouvert puis réessayez."
      } else {
        gpsCorners.add(GpsCorner(loc.latitude, loc.longitude))
        gpsMessage = "Coin #${gpsCorners.size} enregistré (précision ~${loc.accuracy.toInt()} m)."
      }
    }
  }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions(),
  ) { result ->
    val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
      result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    if (granted) {
      captureGpsCorner()
    } else {
      gpsError = "Permission GPS refusée. Vous pouvez utiliser un autre mode (côtés, triangle, X/Y)."
    }
  }

  val areaResult: AreaResult = when (selectedShape) {
    FieldShape.RECTANGLE -> {
      val l = AgroCalcMath.parseDouble(rectLength)
      val w = AgroCalcMath.parseDouble(rectWidth)
      if (l == null || w == null) AreaResult(0.0) else AgroCalcMath.rectangle(l, w)
    }
    FieldShape.TRIANGLE_BH -> {
      val b = AgroCalcMath.parseDouble(triBase)
      val h = AgroCalcMath.parseDouble(triHeight)
      if (b == null || h == null) AreaResult(0.0) else AgroCalcMath.triangleBaseHeight(b, h)
    }
    FieldShape.TRIANGLE_3_SIDES -> {
      val a = AgroCalcMath.parseDouble(triA)
      val b = AgroCalcMath.parseDouble(triB)
      val c = AgroCalcMath.parseDouble(triC)
      if (a == null || b == null || c == null) AreaResult(0.0) else AgroCalcMath.triangleThreeSides(a, b, c)
    }
    FieldShape.TRAPEZOID -> {
      val big = AgroCalcMath.parseDouble(trapBig)
      val small = AgroCalcMath.parseDouble(trapSmall)
      val h = AgroCalcMath.parseDouble(trapHeight)
      if (big == null || small == null || h == null) AreaResult(0.0) else AgroCalcMath.trapezoid(big, small, h)
    }
    FieldShape.CIRCLE -> {
      val r = AgroCalcMath.parseDouble(circleRadius)
      if (r == null) AreaResult(0.0) else AgroCalcMath.circle(r)
    }
    FieldShape.PARALLELOGRAM -> {
      val b = AgroCalcMath.parseDouble(paraBase)
      val h = AgroCalcMath.parseDouble(paraHeight)
      val s = AgroCalcMath.parseDouble(paraSide)
      if (b == null || h == null) AreaResult(0.0) else AgroCalcMath.parallelogram(b, h, s)
    }
    FieldShape.QUAD_DIAGONAL -> {
      val a = AgroCalcMath.parseDouble(quadA)
      val b = AgroCalcMath.parseDouble(quadB)
      val c = AgroCalcMath.parseDouble(quadC)
      val d = AgroCalcMath.parseDouble(quadD)
      val diag = AgroCalcMath.parseDouble(quadDiag)
      if (a == null || b == null || c == null || d == null || diag == null) {
        AreaResult(0.0)
      } else {
        AgroCalcMath.quadWithDiagonal(a, b, c, d, diag)
      }
    }
    FieldShape.IRREGULAR_GPS -> {
      if (gpsCorners.size < 3) AreaResult(0.0) else AgroCalcMath.polygonGps(gpsCorners)
    }
    FieldShape.IRREGULAR_XY -> {
      val validPts = xyVertices.mapNotNull { v ->
        val x = AgroCalcMath.parseDouble(v.xText)
        val y = AgroCalcMath.parseDouble(v.yText)
        if (x != null && y != null) Point2D(x, y) else null
      }
      if (validPts.size < 3) AreaResult(0.0, localPoints = validPts) else AgroCalcMath.polygonXY(validPts)
    }
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Text(
          text = "Choisissez la forme de votre parcelle",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(6.dp))
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(FieldShape.entries) { shape ->
            val selected = selectedShape == shape
            FilterChip(
              selected = selected,
              onClick = { selectedShape = shape },
              label = { Text(shape.label, maxLines = 1) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = ForestGreen,
                selectedLabelColor = Color.White,
              ),
              modifier = Modifier.testTag("area_shape_${shape.name.lowercase()}"),
            )
          }
        }
      }

      // Live shape preview card
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, HairlineBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.SquareFoot,
                contentDescription = null,
                tint = ForestGreen,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = "Aperçu : ${selectedShape.label}",
                style = MaterialTheme.typography.labelLarge,
                color = ForestGreen,
                fontWeight = FontWeight.Bold,
              )
            }
            Spacer(Modifier.height(8.dp))
            FieldPolygonPreview(
              points = areaResult.localPoints,
              isClosed = selectedShape != FieldShape.IRREGULAR_GPS || gpsCorners.size >= 3,
              modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SoftCreamSurface),
            )
          }
        }
      }

      // Form inputs for the chosen shape
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, HairlineBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            when (selectedShape) {
              FieldShape.RECTANGLE -> {
                Text(
                  "Mesurez la longueur et la largeur en mètres (pour un carré, entrez deux fois la même valeur).",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  CalcTextField(
                    value = rectLength,
                    onValueChange = { rectLength = it },
                    label = "Longueur (m)",
                    modifier = Modifier.weight(1f).testTag("area_rect_length"),
                  )
                  CalcTextField(
                    value = rectWidth,
                    onValueChange = { rectWidth = it },
                    label = "Largeur (m)",
                    modifier = Modifier.weight(1f).testTag("area_rect_width"),
                  )
                }
              }
              FieldShape.TRIANGLE_BH -> {
                Text(
                  "Entrez la base et la hauteur perpendiculaire en mètres.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  CalcTextField(
                    value = triBase,
                    onValueChange = { triBase = it },
                    label = "Base (m)",
                    modifier = Modifier.weight(1f).testTag("area_tri_base"),
                  )
                  CalcTextField(
                    value = triHeight,
                    onValueChange = { triHeight = it },
                    label = "Hauteur (m)",
                    modifier = Modifier.weight(1f).testTag("area_tri_height"),
                  )
                }
              }
              FieldShape.TRIANGLE_3_SIDES -> {
                Text(
                  "Formule de Héron : idéal quand vous mesurez les 3 côtés au mètre-ruban.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  CalcTextField(triA, { triA = it }, "Côté A (m)", Modifier.weight(1f).testTag("area_tri_a"))
                  CalcTextField(triB, { triB = it }, "Côté B (m)", Modifier.weight(1f).testTag("area_tri_b"))
                  CalcTextField(triC, { triC = it }, "Côté C (m)", Modifier.weight(1f).testTag("area_tri_c"))
                }
              }
              FieldShape.TRAPEZOID -> {
                Text(
                  "Entrez les deux bases parallèles et la hauteur qui les sépare (en mètres).",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  CalcTextField(trapBig, { trapBig = it }, "Grande base (m)", Modifier.weight(1f).testTag("area_trap_big"))
                  CalcTextField(trapSmall, { trapSmall = it }, "Petite base (m)", Modifier.weight(1f).testTag("area_trap_small"))
                }
                CalcTextField(trapHeight, { trapHeight = it }, "Hauteur (m)", Modifier.fillMaxWidth().testTag("area_trap_height"))
              }
              FieldShape.CIRCLE -> {
                Text(
                  "Utile pour une parcelle circulaire, un périmètre d'irrigation ou une retenue d'eau.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                CalcTextField(circleRadius, { circleRadius = it }, "Rayon (m)", Modifier.fillMaxWidth().testTag("area_circle_radius"))
              }
              FieldShape.PARALLELOGRAM -> {
                Text(
                  "La base et la hauteur perpendiculaire donnent la surface. Le côté oblique sert au périmètre.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  CalcTextField(paraBase, { paraBase = it }, "Base (m)", Modifier.weight(1f).testTag("area_para_base"))
                  CalcTextField(paraHeight, { paraHeight = it }, "Hauteur (m)", Modifier.weight(1f).testTag("area_para_height"))
                }
                CalcTextField(paraSide, { paraSide = it }, "Côté oblique (m, optionnel)", Modifier.fillMaxWidth().testTag("area_para_side"))
              }
              FieldShape.QUAD_DIAGONAL -> {
                Text(
                  "Pour un terrain à 4 côtés irréguliers : mesurez le tour (A, B, C, D) et une diagonale reliant le coin entre A/D au coin entre B/C.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  CalcTextField(quadA, { quadA = it }, "Côté A (m)", Modifier.weight(1f).testTag("area_quad_a"))
                  CalcTextField(quadB, { quadB = it }, "Côté B (m)", Modifier.weight(1f).testTag("area_quad_b"))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  CalcTextField(quadC, { quadC = it }, "Côté C (m)", Modifier.weight(1f).testTag("area_quad_c"))
                  CalcTextField(quadD, { quadD = it }, "Côté D (m)", Modifier.weight(1f).testTag("area_quad_d"))
                }
                CalcTextField(
                  quadDiag,
                  { quadDiag = it },
                  "Diagonale (m)",
                  Modifier.fillMaxWidth().testTag("area_quad_diag"),
                  leadingIcon = { Icon(Icons.Rounded.Straighten, contentDescription = null) },
                )
              }
              FieldShape.IRREGULAR_GPS -> {
                Text(
                  "Marchez autour de votre parcelle (toute forme, même très irrégulière) et appuyez sur le bouton à chaque coin. Minimum 3 coins.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                  onClick = {
                    if (hasLocationPermission()) {
                      captureGpsCorner()
                    } else {
                      permissionLauncher.launch(
                        arrayOf(
                          Manifest.permission.ACCESS_FINE_LOCATION,
                          Manifest.permission.ACCESS_COARSE_LOCATION,
                        ),
                      )
                    }
                  },
                  enabled = !isFetchingGps,
                  colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("area_gps_add_corner"),
                ) {
                  if (isFetchingGps) {
                    CircularProgressIndicator(
                      color = Color.White,
                      strokeWidth = 2.dp,
                      modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Acquisition GPS…")
                  } else {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Ajouter ce coin (GPS)")
                  }
                }
                if (gpsError != null) {
                  Surface(
                    color = AlertRedContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.padding(10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AlertRed, modifier = Modifier.size(18.dp))
                      Spacer(Modifier.width(8.dp))
                      Text(gpsError!!, style = MaterialTheme.typography.bodySmall, color = AlertRed)
                    }
                  }
                }
                if (gpsMessage != null) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(gpsMessage!!, style = MaterialTheme.typography.bodySmall, color = ForestGreen)
                  }
                }
                if (gpsCorners.isNotEmpty()) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      "${gpsCorners.size} coin(s) enregistré(s)",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                    )
                    Row {
                      TextButton(
                        onClick = { gpsCorners.removeAt(gpsCorners.lastIndex) },
                        modifier = Modifier.testTag("area_gps_undo"),
                      ) {
                        Icon(Icons.Rounded.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Retirer")
                      }
                      TextButton(
                        onClick = {
                          gpsCorners.clear()
                          gpsMessage = null
                        },
                        modifier = Modifier.testTag("area_gps_clear"),
                      ) {
                        Text("Vider", color = AlertRed)
                      }
                    }
                  }
                  HorizontalDivider(color = HairlineBorder)
                  gpsCorners.forEachIndexed { idx, c ->
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text("Coin #${idx + 1}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                      Text(
                        "Lat ${AgroCalcMath.formatFr(c.latitude, 6)} • Lon ${AgroCalcMath.formatFr(c.longitude, 6)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
              FieldShape.IRREGULAR_XY -> {
                Text(
                  "Entrez les coordonnées (X, Y) en mètres de chaque sommet dans l'ordre du tour de la parcelle (minimum 3 sommets).",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                xyVertices.forEachIndexed { index, vertex ->
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Box(
                      modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(SageContainer),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForestGreen,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                    CalcTextField(
                      value = vertex.xText,
                      onValueChange = { xyVertices[index] = vertex.copy(xText = it) },
                      label = "X (m)",
                      allowSigned = true,
                      modifier = Modifier.weight(1f).testTag("area_xy_x_$index"),
                    )
                    CalcTextField(
                      value = vertex.yText,
                      onValueChange = { xyVertices[index] = vertex.copy(yText = it) },
                      label = "Y (m)",
                      allowSigned = true,
                      modifier = Modifier.weight(1f).testTag("area_xy_y_$index"),
                    )
                    IconButton(
                      onClick = { if (xyVertices.size > 3) xyVertices.removeAt(index) },
                      enabled = xyVertices.size > 3,
                      modifier = Modifier.testTag("area_xy_remove_$index"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Supprimer le sommet ${index + 1}",
                        tint = if (xyVertices.size > 3) AlertRed else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                      )
                    }
                  }
                }
                OutlinedButton(
                  onClick = {
                    xyVertices.add(EditableVertex(nextVertexId++, "", ""))
                  },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("area_xy_add_vertex"),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = null)
                  Spacer(Modifier.width(6.dp))
                  Text("Ajouter un sommet")
                }
              }
            }
          }
        }
      }

      // Error message if geometry is invalid
      if (areaResult.error != null) {
        item {
          Surface(
            color = AlertRedContainer,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AlertRed)
              Spacer(Modifier.width(8.dp))
              Text(
                text = areaResult.error,
                style = MaterialTheme.typography.bodySmall,
                color = AlertRed,
              )
            }
          }
        }
      }

      // Result summary card
      if (areaResult.areaM2 > 0.0 && areaResult.error == null) {
        item {
          ResultSummaryCard(
            title = "Surface calculée",
            headline = "${AgroCalcMath.formatFr(areaResult.areaM2 / 10_000.0, 4)} ha",
            subheadline = AgroCalcMath.formatAreaSummary(areaResult.areaM2),
            rows = buildList {
              add("Mètres carrés" to "${AgroCalcMath.formatFr(areaResult.areaM2, if (areaResult.areaM2 >= 100) 1 else 2)} m²")
              add("Ares" to "${AgroCalcMath.formatFr(areaResult.areaM2 / 100.0, 2)} a")
              add("Hectares" to "${AgroCalcMath.formatFr(areaResult.areaM2 / 10_000.0, 4)} ha")
              areaResult.perimeterM?.let { p ->
                add("Périmètre estimé" to "${AgroCalcMath.formatFr(p, 1)} m")
              }
            },
          )
        }
        item {
          Button(
            onClick = { onUseArea(areaResult.areaM2) },
            colors = ButtonDefaults.buttonColors(containerColor = TerracottaOrange),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("area_use_in_calculators"),
          ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.calc_use_area_button),
              fontWeight = FontWeight.Bold,
            )
          }
        }
      } else if (areaResult.error == null) {
        item {
          Surface(
            color = ApricotContainer,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Renseignez les dimensions de la parcelle (ou enregistrez au moins 3 coins GPS) pour afficher la surface exacte en m², ares et hectares.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(14.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FieldPolygonPreview(
  points: List<Point2D>,
  isClosed: Boolean,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val gridColor = Color(0xFFDAD7CC)
    val step = 28.dp.toPx()
    var x = step
    while (x < size.width) {
      drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
      x += step
    }
    var y = step
    while (y < size.height) {
      drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
      y += step
    }

    if (points.isEmpty()) return@Canvas

    val minX = points.minOf { it.x }
    val maxX = points.maxOf { it.x }
    val minY = points.minOf { it.y }
    val maxY = points.maxOf { it.y }
    val spanX = max(maxX - minX, 1e-6)
    val spanY = max(maxY - minY, 1e-6)
    val pad = 22.dp.toPx()
    val availW = (size.width - 2 * pad).coerceAtLeast(10f)
    val availH = (size.height - 2 * pad).coerceAtLeast(10f)
    val scale = minOf(availW / spanX.toFloat(), availH / spanY.toFloat())
    val offsetX = pad + (availW - spanX.toFloat() * scale) / 2f
    val offsetY = pad + (availH - spanY.toFloat() * scale) / 2f

    fun mapPoint(p: Point2D): Offset = Offset(
      x = offsetX + ((p.x - minX).toFloat() * scale),
      y = size.height - (offsetY + ((p.y - minY).toFloat() * scale)),
    )

    val mapped = points.map { mapPoint(it) }
    if (mapped.size >= 3 && isClosed) {
      val path = Path().apply {
        moveTo(mapped.first().x, mapped.first().y)
        for (i in 1 until mapped.size) lineTo(mapped[i].x, mapped[i].y)
        close()
      }
      drawPath(path, color = ForestGreen.copy(alpha = 0.22f))
      drawPath(path, color = ForestGreen, style = Stroke(width = 3.dp.toPx()))
    } else if (mapped.size >= 2) {
      val path = Path().apply {
        moveTo(mapped.first().x, mapped.first().y)
        for (i in 1 until mapped.size) lineTo(mapped[i].x, mapped[i].y)
      }
      drawPath(
        path,
        color = ForestGreen,
        style = Stroke(
          width = 2.5.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
        ),
      )
    }

    if (mapped.size <= 36) {
      mapped.forEachIndexed { i, offset ->
        drawCircle(color = if (i == 0) TerracottaOrange else ForestGreen, radius = 5.dp.toPx(), center = offset)
        drawCircle(color = Color.White, radius = 2.dp.toPx(), center = offset)
      }
    }
  }
}

@SuppressLint("MissingPermission")
private suspend fun fetchCurrentGpsLocation(context: Context): Location? {
  val client = LocationServices.getFusedLocationProviderClient(context)
  return runCatching {
    val cts = CancellationTokenSource()
    client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token).await()
  }.getOrNull() ?: runCatching {
    client.lastLocation.await()
  }.getOrNull()
}
