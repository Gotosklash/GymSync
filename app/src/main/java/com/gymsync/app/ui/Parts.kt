package com.gymsync.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

fun Int.grouped(): String = NumberFormat.getIntegerInstance().format(this)
fun Double.kg(): String = if (this % 1.0 == 0.0) toInt().toString() else String.format(Locale.getDefault(), "%.1f", this)
fun Double.lifted(): String = if (this >= 1000) String.format(Locale.getDefault(), "%.1f t", this / 1000) else "${kg()} kg"
fun count(n: Int, word: String): String = "$n $word${if (n == 1) "" else "s"}"

@Composable
fun Quiet(text: String, modifier: Modifier = Modifier, color: Color = Tone.quiet) =
    Text(text, modifier, color, style = MaterialTheme.typography.bodySmall)

@Composable
fun Title(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)

/** The date or label over a page's name, with room for one button on the right. */
@Composable
fun PageHeader(over: String, title: String, action: @Composable () -> Unit = {}) =
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Quiet(over)
            Text(title, Modifier.padding(top = Space.half).semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        }
        action()
    }

@Composable
fun RoundButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, fill: Color = Tone.card, ink: Color = Tone.ink) =
    Box(modifier.size(Space.touch).clip(CircleShape).background(fill).clickable(onClickLabel = label, role = Role.Button, onClick = onClick), Alignment.Center) {
        Icon(icon, label, tint = ink)
    }

@Composable
fun MainButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) =
    Button(onClick, modifier.fillMaxWidth().heightIn(min = 56.dp), enabled, Corner.pill) { Text(text, style = MaterialTheme.typography.labelLarge) }

@Composable
fun SecondButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, ink: Color = Tone.ink) =
    Button(onClick, modifier.fillMaxWidth().heightIn(min = 56.dp), shape = Corner.pill, colors = ButtonDefaults.buttonColors(Tone.raised, ink)) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }

@Composable
fun Card(modifier: Modifier = Modifier, padding: Dp = Space.two, content: @Composable ColumnScope.() -> Unit) =
    Column(modifier.clip(Corner.medium).background(Tone.card).padding(padding), content = content)

@Composable
fun Ring(progress: Float, size: Dp, stroke: Dp, content: @Composable BoxScope.() -> Unit = {}) {
    val shown by animateFloatAsState(progress.coerceIn(0f, 1f), tween(500), label = "ring")
    Box(Modifier.size(size), Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val box = Size(this.size.width - w, this.size.height - w)
            drawArc(Tone.raised, 0f, 360f, false, Offset(w / 2, w / 2), box, style = Stroke(w))
            if (shown > 0f) drawArc(Tone.green, -90f, 360f * shown, false, Offset(w / 2, w / 2), box, style = Stroke(w, cap = StrokeCap.Round))
        }
        content()
    }
}

@Composable
fun Bar(progress: Float, color: Color) {
    val shown by animateFloatAsState(progress.coerceIn(0f, 1f), tween(500), label = "bar")
    Box(Modifier.fillMaxWidth().height(Space.one).clip(Corner.pill).background(Tone.raised)) {
        Box(Modifier.fillMaxWidth(shown).fillMaxHeight().clip(Corner.pill).background(color))
    }
}

/** An icon, two lines of text and something at the end. */
@Composable
fun ListRow(icon: ImageVector, title: String, about: String, onClick: () -> Unit, modifier: Modifier = Modifier, end: @Composable () -> Unit = {}) =
    Row(
        modifier.fillMaxWidth().clip(Corner.small).clickable(role = Role.Button, onClick = onClick).padding(vertical = Space.one),
        Arrangement.spacedBy(Space.two), Alignment.CenterVertically,
    ) {
        Box(Modifier.size(Space.touch).clip(Corner.small).background(Tone.raised), Alignment.Center) { Icon(icon, null, tint = Tone.green) }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Quiet(about)
        }
        end()
    }

@Composable
fun Stepper(label: String, value: String, less: () -> Unit, more: () -> Unit, modifier: Modifier = Modifier) =
    Row(modifier.fillMaxWidth().heightIn(min = 64.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        RoundButton(Icons.minus, "Less: $label", less, fill = Tone.raised)
        Text(value, Modifier.widthIn(min = 96.dp).padding(horizontal = Space.one), textAlign = androidx.compose.ui.text.style.TextAlign.Center, style = MaterialTheme.typography.titleLarge)
        RoundButton(Icons.plus, "More: $label", more, fill = Tone.raised)
    }

@Composable
fun Field(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, number: Boolean = false, icon: ImageVector? = null) =
    OutlinedTextField(
        value = value,
        onValueChange = { text -> onChange(if (number) text.filter(Char::isDigit).take(4) else text.take(40)) },
        modifier = modifier,
        label = { Text(label) },
        leadingIcon = icon?.let { { Icon(it, null) } },
        singleLine = true,
        shape = Corner.small,
        textStyle = MaterialTheme.typography.bodyLarge,
        keyboardOptions = if (number) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions(KeyboardCapitalization.Sentences),
        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Tone.line, unfocusedLabelColor = Tone.quiet),
    )

@Composable
fun Choice(text: String, selected: Boolean, onClick: () -> Unit) =
    FilterChip(
        selected, onClick, { Text(text, Modifier.padding(vertical = Space.one), style = MaterialTheme.typography.titleSmall) }, shape = Corner.pill,
        colors = FilterChipDefaults.filterChipColors(containerColor = Tone.raised, labelColor = Tone.ink, selectedContainerColor = Tone.green, selectedLabelColor = Tone.onGreen),
        border = null,
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sheet(onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) =
    ModalBottomSheet(onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp), containerColor = Tone.card) {
        Column(Modifier.scrollableColumn().padding(start = Space.three, end = Space.three, bottom = Space.three), content = content)
    }

@Composable
fun Modifier.scrollableColumn(): Modifier = verticalScroll(rememberScrollState())
