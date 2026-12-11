package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberRevision
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanInfo
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMastery
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.VioletAccent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ScienceConceptVisualCard(
    topicId: String,
    topicTitle: String,
    modifier: Modifier = Modifier
) {
    val caption = when (topicId) {
        "mh_9_phy_laws_motion" -> "Diagram: Bus brakes (v drops to 0) while upper body maintains forward inertia (F = m × a)."
        "mh_9_chm_measurement_matter" -> "Diagram: Conservation of Mass (12g C + 32g O₂ = 44g CO₂ = 1 Mole = 6.022×10²³ molecules)."
        "mh_10_sci_gravitation" -> "Diagram: Inverse Square Law — doubling distance (d → 2d) drops gravitational pull to F/4; polar radius < equator."
        "mh_10_chm_chemical_reactions" -> "Diagram: Redox relay — CuO loses oxygen (Reduced to Cu) while H₂ gains oxygen (Oxidized to H₂O)."
        "mh_10_bio_heredity" -> "Diagram: Central Dogma — DNA inside nucleus transcribes mRNA, which translates at ribosome with tRNA."
        "mh_11_phy_motion_plane" -> "Diagram: Projectile arc — horizontal speed (u cos θ) stays constant; vertical speed v_y = 0 at peak H."
        "mh_11_chm_bonding" -> "Diagram: VSEPR — two lone pairs on Oxygen squeeze H–O–H bond angle from 109.5° down to 104.5°."
        "mh_12_phy_emi" -> "Diagram: Lenz's Law — approaching North magnet induces opposing North pole & current in copper coil."
        "mh_12_chm_thermodynamics" -> "Diagram: IUPAC System Bank — heat absorbed (+q) adds internal energy; expansion work (-W) leaves system."
        else -> "Diagram: DNA Replication Fork — continuous 5'→3' leading strand vs Okazaki fragments sealed by Ligase."
    }

    val legendTags = when (topicId) {
        "mh_9_phy_laws_motion" -> listOf("Inertia Vector" to ElectricBlueBright, "Braking Friction" to CoralError)
        "mh_9_chm_measurement_matter" -> listOf("12g C + 32g O₂" to ElectricBlueBright, "44g CO₂ (1 mol)" to EmeraldMastery)
        "mh_10_sci_gravitation" -> listOf("Distance d → F" to ElectricBlueBright, "Distance 2d → F/4" to AmberRevision)
        "mh_10_chm_chemical_reactions" -> listOf("Oxidation (+O₂)" to EmeraldMastery, "Reduction (-O₂)" to VioletAccent)
        "mh_10_bio_heredity" -> listOf("DNA → mRNA" to ElectricBlueBright, "Ribosome → Protein" to EmeraldMastery)
        "mh_11_phy_motion_plane" -> listOf("v_x = u cos θ" to EmeraldMastery, "v_y = 0 at Peak" to AmberRevision)
        "mh_11_chm_bonding" -> listOf("Lone Pairs" to VioletAccent, "104.5° Bent H₂O" to ElectricBlueBright)
        "mh_12_phy_emi" -> listOf("Flux Φ Change" to ElectricBlueBright, "Opposing Force" to CoralError)
        "mh_12_chm_thermodynamics" -> listOf("+q Heat In" to EmeraldMastery, "-W Work Out" to AmberRevision)
        else -> listOf("5'→3' Leading" to EmeraldMastery, "Okazaki + Ligase" to VioletAccent)
    }

    GlassNavyCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = ElectricBlueBright.copy(alpha = 0.45f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Visibility,
                    contentDescription = null,
                    tint = ElectricBlueBright,
                    modifier = Modifier.height(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Visual Concept Diagram • $topicTitle",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
                    .background(NavyMidnight, RoundedCornerShape(14.dp))
            ) {
                when (topicId) {
                    "mh_9_phy_laws_motion" -> drawLawsOfMotion()
                    "mh_9_chm_measurement_matter" -> drawMoleScale()
                    "mh_10_sci_gravitation" -> drawGravitationOrbit()
                    "mh_10_chm_chemical_reactions" -> drawRedoxCycle()
                    "mh_10_bio_heredity" -> drawCentralDogma()
                    "mh_11_phy_motion_plane" -> drawProjectileArc()
                    "mh_11_chm_bonding" -> drawVseprWater()
                    "mh_12_phy_emi" -> drawElectromagneticInduction()
                    "mh_12_chm_thermodynamics" -> drawThermoPiston()
                    else -> drawDnaReplicationFork()
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                legendTags.forEach { (label, color) ->
                    Surface(
                        color = color.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = color,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun DrawScope.drawArrow(start: Offset, end: Offset, color: Color, strokeWidth: Float = 5f) {
    drawLine(color = color, start = start, end = end, strokeWidth = strokeWidth)
    val dx = end.x - start.x
    val dy = end.y - start.y
    val angle = kotlin.math.atan2(dy, dx)
    val headLen = 16f
    val left = Offset(
        end.x - headLen * cos(angle - PI / 6).toFloat(),
        end.y - headLen * sin(angle - PI / 6).toFloat()
    )
    val right = Offset(
        end.x - headLen * cos(angle + PI / 6).toFloat(),
        end.y - headLen * sin(angle + PI / 6).toFloat()
    )
    drawLine(color = color, start = end, end = left, strokeWidth = strokeWidth)
    drawLine(color = color, start = end, end = right, strokeWidth = strokeWidth)
}

private fun DrawScope.drawGravitationOrbit() {
    val earthCenter = Offset(size.width * 0.24f, size.height * 0.52f)
    val earthRadius = size.minDimension * 0.22f
    drawCircle(
        color = ElectricBlue.copy(alpha = 0.25f),
        radius = size.width * 0.30f,
        center = earthCenter,
        style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
    )
    drawCircle(
        color = AmberRevision.copy(alpha = 0.28f),
        radius = size.width * 0.58f,
        center = earthCenter,
        style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
    )
    drawOval(
        color = ElectricBlue,
        topLeft = Offset(earthCenter.x - earthRadius * 1.08f, earthCenter.y - earthRadius * 0.94f),
        size = Size(earthRadius * 2.16f, earthRadius * 1.88f)
    )
    drawCircle(color = EmeraldMastery.copy(alpha = 0.7f), radius = earthRadius * 0.35f, center = earthCenter)
    val sat1 = Offset(earthCenter.x + size.width * 0.30f, earthCenter.y - 16f)
    val sat2 = Offset(earthCenter.x + size.width * 0.58f, earthCenter.y + 18f)
    drawCircle(color = ElectricBlueBright, radius = 14f, center = sat1)
    drawCircle(color = AmberRevision, radius = 14f, center = sat2)
    drawArrow(sat1, Offset(sat1.x - 65f, sat1.y + 8f), ElectricBlueBright, strokeWidth = 6f)
    drawArrow(sat2, Offset(sat2.x - 32f, sat2.y - 6f), AmberRevision, strokeWidth = 4f)
}

private fun DrawScope.drawLawsOfMotion() {
    val roadY = size.height * 0.76f
    drawLine(Color(0xFF334155), Offset(24f, roadY), Offset(size.width - 24f, roadY), strokeWidth = 6f)
    val busLeft = size.width * 0.22f
    val busW = size.width * 0.44f
    val busH = size.height * 0.36f
    val busTop = roadY - busH - 18f
    drawRoundRect(
        color = ElectricBlue,
        topLeft = Offset(busLeft, busTop),
        size = Size(busW, busH),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawCircle(Color.White, radius = 16f, center = Offset(busLeft + 48f, roadY - 16f))
    drawCircle(Color.White, radius = 16f, center = Offset(busLeft + busW - 48f, roadY - 16f))
    drawArrow(Offset(busLeft, busTop + busH * 0.65f), Offset(busLeft - 85f, busTop + busH * 0.65f), CoralError, 6f)
    drawArrow(Offset(busLeft + busW * 0.55f, busTop - 16f), Offset(busLeft + busW + 65f, busTop - 16f), ElectricBlueBright, 7f)
}

private fun DrawScope.drawProjectileArc() {
    val startX = size.width * 0.12f
    val endX = size.width * 0.88f
    val groundY = size.height * 0.80f
    val peakY = size.height * 0.22f
    drawLine(Color(0xFF334155), Offset(startX - 20f, groundY), Offset(endX + 20f, groundY), strokeWidth = 5f)
    val path = Path().apply {
        moveTo(startX, groundY)
        quadraticTo(size.width * 0.5f, peakY - 40f, endX, groundY)
    }
    drawPath(path, color = VioletAccent, style = Stroke(width = 6f))
    val peak = Offset(size.width * 0.5f, (groundY + peakY - 40f) * 0.5f + 16f)
    drawCircle(AmberRevision, radius = 12f, center = peak)
    drawArrow(peak, Offset(peak.x + 85f, peak.y), EmeraldMastery, 6f)
    drawArrow(Offset(startX, groundY), Offset(startX + 68f, groundY - 72f), ElectricBlueBright, 6f)
}

private fun DrawScope.drawElectromagneticInduction() {
    val cx = size.width * 0.62f
    val cy = size.height * 0.50f
    for (i in -2..2) {
        drawOval(
            color = AmberRevision,
            topLeft = Offset(cx + i * 22f - 28f, cy - 54f),
            size = Size(56f, 108f),
            style = Stroke(width = 6f)
        )
    }
    val magLeft = size.width * 0.14f
    val magTop = cy - 26f
    drawRect(ElectricBlue, Offset(magLeft, magTop), Size(70f, 52f))
    drawRect(CoralError, Offset(magLeft + 70f, magTop), Size(70f, 52f))
    drawArrow(Offset(magLeft + 150f, cy), Offset(magLeft + 215f, cy), EmeraldMastery, 6f)
    drawLine(CyanInfo.copy(alpha = 0.6f), Offset(magLeft + 140f, cy - 22f), Offset(cx + 60f, cy - 36f), 3f)
    drawLine(CyanInfo.copy(alpha = 0.6f), Offset(magLeft + 140f, cy + 22f), Offset(cx + 60f, cy + 36f), 3f)
}

private fun DrawScope.drawVseprWater() {
    val ox = size.width * 0.5f
    val oy = size.height * 0.48f
    drawOval(color = VioletAccent.copy(alpha = 0.45f), topLeft = Offset(ox - 68f, oy - 78f), size = Size(52f, 70f))
    drawOval(color = VioletAccent.copy(alpha = 0.45f), topLeft = Offset(ox + 16f, oy - 78f), size = Size(52f, 70f))
    val h1 = Offset(ox - 95f, oy + 62f)
    val h2 = Offset(ox + 95f, oy + 62f)
    drawLine(Color.White, Offset(ox, oy), h1, strokeWidth = 8f)
    drawLine(Color.White, Offset(ox, oy), h2, strokeWidth = 8f)
    drawArc(
        color = EmeraldMastery,
        startAngle = 35f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(ox - 42f, oy - 20f),
        size = Size(84f, 84f),
        style = Stroke(width = 4f)
    )
    drawCircle(CoralError, radius = 26f, center = Offset(ox, oy))
    drawCircle(ElectricBlueBright, radius = 16f, center = h1)
    drawCircle(ElectricBlueBright, radius = 16f, center = h2)
}

private fun DrawScope.drawCentralDogma() {
    val y = size.height * 0.50f
    drawRoundRect(ElectricBlue.copy(alpha = 0.25f), Offset(24f, y - 56f), Size(size.width * 0.24f, 112f), CornerRadius(16f, 16f))
    drawRoundRect(VioletAccent.copy(alpha = 0.25f), Offset(size.width * 0.38f, y - 40f), Size(size.width * 0.24f, 80f), CornerRadius(16f, 16f))
    drawRoundRect(EmeraldMastery.copy(alpha = 0.25f), Offset(size.width * 0.72f, y - 50f), Size(size.width * 0.24f, 100f), CornerRadius(16f, 16f))
    drawArrow(Offset(size.width * 0.29f, y), Offset(size.width * 0.37f, y), ElectricBlueBright, 6f)
    drawArrow(Offset(size.width * 0.63f, y), Offset(size.width * 0.71f, y), EmeraldMastery, 6f)
    for (i in 0..3) {
        drawCircle(AmberRevision, radius = 11f, center = Offset(size.width * 0.76f + i * 24f, y))
    }
}

private fun DrawScope.drawRedoxCycle() {
    val cy = size.height * 0.50f
    val c1 = Offset(size.width * 0.26f, cy)
    val c2 = Offset(size.width * 0.74f, cy)
    drawCircle(VioletAccent, radius = 38f, center = c1)
    drawCircle(EmeraldMastery, radius = 38f, center = c2)
    drawArrow(Offset(c1.x + 42f, cy - 22f), Offset(c2.x - 42f, cy - 22f), EmeraldMastery, 6f)
    drawArrow(Offset(c2.x - 42f, cy + 22f), Offset(c1.x + 42f, cy + 22f), AmberRevision, 6f)
}

private fun DrawScope.drawMoleScale() {
    val cx = size.width * 0.5f
    val beamY = size.height * 0.38f
    drawLine(Color.White, Offset(cx, beamY), Offset(cx, size.height * 0.82f), strokeWidth = 6f)
    drawLine(ElectricBlueBright, Offset(size.width * 0.20f, beamY), Offset(size.width * 0.80f, beamY), strokeWidth = 8f)
    drawCircle(ElectricBlue, radius = 24f, center = Offset(size.width * 0.24f, beamY + 42f))
    drawCircle(AmberRevision, radius = 24f, center = Offset(size.width * 0.36f, beamY + 42f))
    drawCircle(EmeraldMastery, radius = 34f, center = Offset(size.width * 0.74f, beamY + 46f))
}

private fun DrawScope.drawThermoPiston() {
    val boxLeft = size.width * 0.30f
    val boxW = size.width * 0.40f
    drawRoundRect(
        color = ElectricBlueBright,
        topLeft = Offset(boxLeft, size.height * 0.24f),
        size = Size(boxW, size.height * 0.56f),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(width = 5f)
    )
    drawRect(VioletAccent, Offset(boxLeft + 6f, size.height * 0.36f), Size(boxW - 12f, 20f))
    drawArrow(Offset(boxLeft - 70f, size.height * 0.60f), Offset(boxLeft - 8f, size.height * 0.60f), EmeraldMastery, 6f)
    drawArrow(Offset(size.width * 0.5f, size.height * 0.34f), Offset(size.width * 0.5f, size.height * 0.10f), AmberRevision, 6f)
}

private fun DrawScope.drawDnaReplicationFork() {
    val forkX = size.width * 0.45f
    val midY = size.height * 0.50f
    drawLine(ElectricBlueBright, Offset(40f, midY - 6f), Offset(forkX, midY - 6f), 6f)
    drawLine(ElectricBlueBright, Offset(40f, midY + 6f), Offset(forkX, midY + 6f), 6f)
    drawLine(EmeraldMastery, Offset(forkX, midY - 6f), Offset(size.width - 40f, size.height * 0.22f), 7f)
    for (i in 0..2) {
        val sx = forkX + i * 55f
        val sy = midY + i * 24f + 12f
        drawLine(VioletAccent, Offset(sx, sy), Offset(sx + 38f, sy + 14f), 7f)
    }
    drawCircle(AmberRevision, radius = 16f, center = Offset(forkX, midY))
}
