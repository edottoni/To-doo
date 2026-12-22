package com.familia.core.ui

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.TextUnit
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import kotlinx.coroutines.delay
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat

/** Movimento: curvas e tempos compartilhados com o site. Com a animação do sistema desligada, o Compose conclui tudo na hora. */
val EaseOut = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
private val PressSpring = spring<Float>(dampingRatio = 0.6f, stiffness = 900f)

/** Estado de "toque suave": a escala vai a 0,97 enquanto o dedo está sobre o elemento. */
class PressState(val source: MutableInteractionSource, val scale: State<Float>)

@Composable
fun rememberPressState(enabled: Boolean = true): PressState {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s = animateFloatAsState(if (pressed && enabled) 0.97f else 1f, PressSpring, label = "press")
    return PressState(src, s)
}
fun Modifier.pressScale(ps: PressState): Modifier = graphicsLayer { val k = ps.scale.value; scaleX = k; scaleY = k }

/** Entrada escalonada: o item sobe e aparece com um pequeno atraso proporcional à posição. */
fun Modifier.staggerIn(index: Int): Modifier = composed {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay((index.coerceIn(0, 10) * 45).toLong()); shown = true }
    val a by animateFloatAsState(if (shown) 1f else 0f, tween(300, easing = EaseOut), label = "enter")
    graphicsLayer { alpha = a; translationY = (1f - a) * 28f }
}

/** Paleta "Casa editorial suave" (claro e escuro). */
data class Pal(
    val background: Color, val surface: Color, val surfaceRaised: Color, val text: Color, val muted: Color, val faint: Color, val border: Color,
    val brand: Color, val brandSoft: Color, val mint: Color, val mintSoft: Color, val blueSoft: Color, val lavenderSoft: Color,
    val amber: Color, val amberSoft: Color, val danger: Color, val dangerSoft: Color, val blueFg: Color, val lavenderFg: Color, val dark: Boolean,
    /** Coral para preenchimentos com texto por cima (botões, destaque) e para textos. Valores com contraste mínimo 4,5:1. */
    val brandFill: Color = Color(0xFFC2503D), val brandInk: Color = Color(0xFFB4442F), val onBrand: Color = Color.White, val heroBg: Color = Color(0xFFC2503D),
)

val LightPal = Pal(Color(0xFFF7F6F2), Color(0xFFFFFFFF), Color(0xFFFFFDFC), Color(0xFF292725), Color(0xFF6F6B66), Color(0xFF8F8B85), Color(0xFFEAE5DE),
    Color(0xFFD96552), Color(0xFFFCE9E4), Color(0xFF1F7357), Color(0xFFE5F4EE), Color(0xFFE9F0FB), Color(0xFFF1E9F7),
    Color(0xFF85600F), Color(0xFFFBF1D9), Color(0xFFA33F3F), Color(0xFFFCE6E6), Color(0xFF3F5E9B), Color(0xFF76508F), false)
val DarkPal = Pal(Color(0xFF171817), Color(0xFF222322), Color(0xFF292A29), Color(0xFFF7F3EE), Color(0xFFADA8A1), Color(0xFF89847E), Color(0xFF383936),
    Color(0xFFEA806C), Color(0xFF472A25), Color(0xFF69C4A3), Color(0xFF1E382F), Color(0xFF27354A), Color(0xFF382F40),
    Color(0xFFE1B454), Color(0xFF3B311B), Color(0xFFED8E8E), Color(0xFF452727), Color(0xFF8FB0E8), Color(0xFFC7A2DD), true,
    brandFill = Color(0xFFEA806C), brandInk = Color(0xFFF09A88), onBrand = Color(0xFF1A1210), heroBg = Color(0xFF5A2B24))

val LocalPal = staticCompositionLocalOf { LightPal }

@Suppress("DEPRECATION")
@Composable
fun CasaTheme(dark: Boolean, content: @Composable () -> Unit) {
    val p = if (dark) DarkPal else LightPal
    val scheme = if (dark) darkColorScheme(primary = p.brand, background = p.background, surface = p.surface, onSurface = p.text, onBackground = p.text, error = p.danger)
    else lightColorScheme(primary = p.brand, background = p.background, surface = p.surface, onSurface = p.text, onBackground = p.text, error = p.danger)
    val view = LocalView.current
    if (!view.isInEditMode) SideEffect {
        val w = (view.context as? Activity)?.window
        if (w != null) {
            w.statusBarColor = p.background.toArgb2(); w.navigationBarColor = p.surface.toArgb2()
            val c = WindowCompat.getInsetsController(w, view); c.isAppearanceLightStatusBars = !dark; c.isAppearanceLightNavigationBars = !dark
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalPal provides p) { MaterialTheme(colorScheme = scheme, content = content) }
}
private fun Color.toArgb2(): Int = android.graphics.Color.argb((alpha * 255).toInt(), (red * 255).toInt(), (green * 255).toInt(), (blue * 255).toInt())

@Composable
fun AppMark(size: Dp = 46.dp) {
    val p = LocalPal.current
    Box(Modifier.size(size).clip(RoundedCornerShape(size * 0.33f)).background(p.brandSoft), contentAlignment = Alignment.Center) {
        Text("⌂", fontSize = (size.value * 0.52f).sp, color = p.brand)
        Box(Modifier.align(Alignment.BottomEnd).size(size * 0.4f).clip(CircleShape).background(p.brand).border(2.dp, p.surface, CircleShape), contentAlignment = Alignment.Center) {
            Text("✓", color = Color.White, fontSize = (size.value * 0.21f).sp, fontWeight = FontWeight.W800)
        }
    }
}

@Composable
fun ScreenTitle(title: String, eyebrow: String? = null, subtitle: String? = null, right: (@Composable () -> Unit)? = null) {
    val p = LocalPal.current
    Row(Modifier.fillMaxWidth().padding(bottom = 20.dp), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            if (eyebrow != null) Text(eyebrow.uppercase(), color = p.brandInk, fontSize = 11.sp, fontWeight = FontWeight.W800, letterSpacing = 1.2.sp, modifier = Modifier.padding(bottom = 5.dp))
            Text(title, color = p.text, fontSize = 28.sp, fontWeight = FontWeight.W800, letterSpacing = (-0.6).sp)
            if (subtitle != null) Text(subtitle, color = p.muted, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 5.dp))
        }
        right?.invoke()
    }
}

@Composable
fun CCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, background: Color? = null, padding: Dp = 17.dp, border: Boolean = true, enter: Int = -1, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPal.current; val shape = RoundedCornerShape(22.dp)
    val ps = rememberPressState(onClick != null)
    Column(
        modifier.fillMaxWidth().then(if (enter >= 0) Modifier.staggerIn(enter) else Modifier).pressScale(ps)
            .shadow(1.dp, shape, clip = false).clip(shape).background(background ?: p.surface)
            .then(if (border) Modifier.border(1.dp, p.border, shape) else Modifier)
            .then(if (onClick != null) Modifier.clickable(interactionSource = ps.source, indication = LocalIndication.current, onClick = onClick) else Modifier).padding(padding),
        content = content,
    )
}

enum class BtnVariant { Filled, Soft, Outline }

@Composable
fun PButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: String? = null, variant: BtnVariant = BtnVariant.Filled, loading: Boolean = false, enabled: Boolean = true) {
    val p = LocalPal.current
    val bg = when (variant) { BtnVariant.Filled -> p.brandFill; BtnVariant.Soft -> p.brandSoft; BtnVariant.Outline -> Color.Transparent }
    val fg = if (variant == BtnVariant.Filled) p.onBrand else p.brandInk
    val shape = RoundedCornerShape(16.dp)
    val ps = rememberPressState(enabled && !loading)
    // O rótulo some e o botão vira um indicador de progresso; a largura continua a mesma.
    val labelAlpha by animateFloatAsState(if (loading) 0f else 1f, tween(160), label = "btnlabel")
    Box(
        modifier.pressScale(ps).heightIn(min = 52.dp).clip(shape).background(if (enabled) bg else p.border).then(if (variant == BtnVariant.Outline) Modifier.border(1.dp, p.border, shape) else Modifier)
            .clickable(interactionSource = ps.source, indication = LocalIndication.current, enabled = enabled && !loading, onClick = onClick).padding(horizontal = 19.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(Modifier.graphicsLayer { alpha = labelAlpha }, horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) Text(icon, color = if (enabled) fg else p.faint, fontSize = 18.sp, fontWeight = FontWeight.W700)
            Text(label, color = if (enabled) fg else p.faint, fontSize = 15.sp, fontWeight = FontWeight.W800, textAlign = TextAlign.Center)
        }
        if (loading) CircularProgressIndicator(Modifier.size(22.dp), color = fg, strokeWidth = 2.5.dp)
    }
}

@Composable
fun TButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: String? = null, color: Color? = null) {
    val p = LocalPal.current
    val ps = rememberPressState()
    Row(modifier.pressScale(ps).heightIn(min = 44.dp).clip(RoundedCornerShape(12.dp)).clickable(interactionSource = ps.source, indication = LocalIndication.current, onClick = onClick).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        if (icon != null) Text(icon, color = color ?: p.brandInk, fontSize = 17.sp, modifier = Modifier.padding(end = 5.dp))
        Text(label, color = color ?: p.brandInk, fontWeight = FontWeight.W800, fontSize = 14.sp)
    }
}

@Composable
fun Avatar(name: String?, colorHex: String?, size: Dp = 36.dp, showDot: Boolean = false) {
    val p = LocalPal.current; val c = if (name == null) p.muted else parseColor(colorHex)
    Box(Modifier.size(size)) {
        Box(Modifier.size(size).clip(CircleShape).background(c.copy(alpha = 0.14f)).border(1.5.dp, c.copy(alpha = 0.33f), CircleShape), contentAlignment = Alignment.Center) {
            Text((name?.take(1) ?: "?").uppercase(), color = c, fontWeight = FontWeight.W800, fontSize = (size.value * 0.36f).sp)
        }
        if (showDot) Box(Modifier.align(Alignment.BottomEnd).size(10.dp).clip(CircleShape).background(p.mint).border(2.dp, p.surface, CircleShape))
    }
}

@Composable
fun MemberStack(items: List<Pair<String, String?>>, max: Int = 3) {
    val shown = items.take(max)
    if (shown.isEmpty()) return
    Box(Modifier.width((19 * (shown.size - 1) + 28).dp).height(28.dp)) {
        shown.forEachIndexed { i, (n, c) -> Box(Modifier.offset(x = (i * 19).dp)) { Avatar(n, c, 28.dp) } }
    }
}

enum class TagTone { Neutral, Brand, Success, Warning, Blue, Lavender, Danger }

@Composable
fun Tag(label: String, tone: TagTone = TagTone.Neutral, icon: String? = null) {
    val p = LocalPal.current
    val (bg, fg) = when (tone) {
        TagTone.Neutral -> p.background to p.muted; TagTone.Brand -> p.brandSoft to p.brandInk; TagTone.Success -> p.mintSoft to p.mint
        TagTone.Warning -> p.amberSoft to p.amber; TagTone.Blue -> p.blueSoft to p.blueFg; TagTone.Lavender -> p.lavenderSoft to p.lavenderFg; TagTone.Danger -> p.dangerSoft to p.danger
    }
    Row(Modifier.heightIn(min = 25.dp).clip(RoundedCornerShape(9.dp)).background(bg).padding(horizontal = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        if (icon != null) Text(icon, fontSize = 12.sp, color = fg, modifier = Modifier.padding(end = 4.dp))
        Text(label, color = fg, fontSize = 11.sp, fontWeight = FontWeight.W800)
    }
}

@Composable
fun ProgressBar2(value: Float, modifier: Modifier = Modifier, color: Color? = null, track: Color? = null, height: Dp = 7.dp) {
    val p = LocalPal.current
    var target by remember { mutableStateOf(0f) }
    LaunchedEffect(value) { target = value.coerceIn(0f, 1f) }
    val v by animateFloatAsState(target, tween(700, easing = EaseOut), label = "bar")
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(10.dp)).background(track ?: p.border)) {
        Box(Modifier.fillMaxWidth(v).height(height).clip(RoundedCornerShape(10.dp)).background(color ?: p.brandFill))
    }
}

/** Anel de progresso: o arco cresce até o valor real. */
@Composable
fun ProgressRing(value: Float, modifier: Modifier = Modifier, diameter: Dp = 76.dp, stroke: Dp = 8.dp, trackColor: Color, color: Color, content: @Composable BoxScope.() -> Unit = {}) {
    var target by remember { mutableStateOf(0f) }
    LaunchedEffect(value) { target = value.coerceIn(0f, 1f) }
    val a by animateFloatAsState(target, tween(900, easing = EaseOut), label = "ring")
    Box(modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx(); val inset = sw / 2f
            val box = Size(this.size.width - sw, this.size.height - sw)
            drawArc(trackColor, 0f, 360f, false, Offset(inset, inset), box, style = Stroke(sw, cap = StrokeCap.Round))
            if (a > 0.001f) drawArc(color, -90f, 360f * a, false, Offset(inset, inset), box, style = Stroke(sw, cap = StrokeCap.Round))
        }
        content()
    }
}

/** Número que sobe até o valor real. */
@Composable
fun AnimatedCount(value: Int, color: Color, fontSize: TextUnit, modifier: Modifier = Modifier, fontWeight: FontWeight = FontWeight.W900, prefix: String = "", suffix: String = "") {
    var target by remember { mutableStateOf(0) }
    LaunchedEffect(value) { target = value }
    val v by animateIntAsState(target, tween(700, easing = EaseOut), label = "count")
    Text(prefix + v.toString() + suffix, color = color, fontSize = fontSize, fontWeight = fontWeight, modifier = modifier)
}

@Composable
fun EmptyState(emoji: String, title: String, text: String) {
    val p = LocalPal.current; val shape = RoundedCornerShape(22.dp)
    Column(Modifier.fillMaxWidth().heightIn(min = 150.dp).clip(shape).background(p.surface).border(1.dp, p.border, shape).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(emoji, fontSize = 38.sp, modifier = Modifier.padding(bottom = 9.dp))
        Text(title, color = p.text, fontWeight = FontWeight.W800, fontSize = 16.sp, modifier = Modifier.padding(bottom = 5.dp))
        Text(text, color = p.muted, fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun SectionHeader(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    val p = LocalPal.current
    Row(Modifier.fillMaxWidth().padding(top = 7.dp, bottom = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, color = p.text, fontSize = 18.sp, fontWeight = FontWeight.W800, letterSpacing = (-0.25).sp)
        if (action != null) Text(action, color = p.brandInk, fontSize = 13.sp, fontWeight = FontWeight.W800, modifier = Modifier.then(if (onAction != null) Modifier.clickable(onClick = onAction) else Modifier))
    }
}

/** Interruptor com "squash": o botão se alonga ao toque e volta com mola ao soltar. */
@Composable
fun ToggleX(on: Boolean, onToggle: () -> Unit) {
    val p = LocalPal.current
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val pos by animateFloatAsState(if (on) 1f else 0f, spring(dampingRatio = 0.55f, stiffness = 500f), label = "tgl")
    val thumbW by animateDpAsState(if (pressed) 29.dp else 22.dp, spring(dampingRatio = 0.5f, stiffness = 700f), label = "tglw")
    val trackColor by animateColorAsState(if (on) p.brandFill else p.border, tween(180), label = "tglc")
    Box(
        Modifier.size(width = 52.dp, height = 30.dp).clip(RoundedCornerShape(15.dp)).background(trackColor)
            .toggleable(value = on, interactionSource = src, indication = null, role = Role.Switch, onValueChange = { onToggle() }).padding(4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.offset(x = (44.dp - thumbW) * pos).width(thumbW).height(22.dp).clip(CircleShape).background(if (on) p.onBrand else p.surface))
    }
}

@Composable
fun InputField(label: String, value: String, placeholder: String, onChange: (String) -> Unit, secure: Boolean = false, keyboard: KeyboardType = KeyboardType.Text, singleLine: Boolean = true) {
    val p = LocalPal.current
    Column(Modifier.fillMaxWidth().padding(bottom = 15.dp)) {
        Text(label, color = p.text, fontSize = 13.sp, fontWeight = FontWeight.W800, modifier = Modifier.padding(bottom = 7.dp))
        OutlinedTextField(
            value = value, onValueChange = onChange, modifier = Modifier.fillMaxWidth(), singleLine = singleLine, shape = RoundedCornerShape(15.dp),
            placeholder = { Text(placeholder, color = p.faint, fontSize = 15.sp) },
            visualTransformation = if (secure) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.brand, unfocusedBorderColor = p.border, focusedContainerColor = p.surface, unfocusedContainerColor = p.surface, focusedTextColor = p.text, unfocusedTextColor = p.text, cursorColor = p.brand),
        )
    }
}

@Composable fun Rule() { val p = LocalPal.current; Box(Modifier.fillMaxWidth().padding(vertical = 15.dp).height(1.dp).background(p.border)) }

@Composable
fun Feedback(text: String, success: Boolean = false, modifier: Modifier = Modifier) {
    val p = LocalPal.current
    Row(modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(14.dp)).background(if (success) p.mintSoft else p.dangerSoft).padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(if (success) "✓" else "!", fontSize = 16.sp, color = if (success) p.mint else p.danger, fontWeight = FontWeight.W800)
        Text(text, color = if (success) p.mint else p.danger, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
fun HintBox(text: String, emoji: String = "🔒") {
    val p = LocalPal.current
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(p.blueSoft).padding(13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(emoji, fontSize = 16.sp); Text(text, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
fun Segmented(items: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    val p = LocalPal.current; val shape = RoundedCornerShape(14.dp)
    BoxWithConstraints(Modifier.fillMaxWidth().padding(bottom = 23.dp).height(45.dp).clip(shape).background(p.surface).border(1.dp, p.border, shape).padding(4.dp)) {
        val itemW = maxWidth / items.size
        val idx = items.indexOfFirst { it.first == selected }.coerceAtLeast(0)
        val x by animateDpAsState(itemW * idx, spring(dampingRatio = 0.8f, stiffness = 500f), label = "seg")
        Box(Modifier.offset(x = x).width(itemW).fillMaxHeight().clip(RoundedCornerShape(10.dp)).background(p.brandFill))
        Row(Modifier.fillMaxSize()) {
            items.forEach { (id, label) ->
                val tint by animateColorAsState(if (selected == id) p.onBrand else p.muted, tween(160), label = "segc")
                Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(10.dp)).clickable { onSelect(id) }, contentAlignment = Alignment.Center) {
                    Text(label, color = tint, fontSize = 12.sp, fontWeight = FontWeight.W800)
                }
            }
        }
    }
}

/** Folha inferior (sem API experimental): o fundo escurece, o painel sobe com mola e o conteúdo aparece. Fecha com animação ao tocar fora. */
@Composable
fun BottomSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPal.current; val none = remember { MutableInteractionSource() }
    var shown by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { shown = true }
    val scrim by animateFloatAsState(if (shown) 1f else 0f, tween(220), label = "scrim")
    val lift by animateFloatAsState(if (shown) 0f else 1f, spring(dampingRatio = 0.85f, stiffness = 380f), label = "lift")
    fun close() { shown = false; scope.launch { delay(190); onDismiss() } }
    Dialog(onDismissRequest = { close() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xFF19160F).copy(alpha = 0.46f * scrim)).clickable(interactionSource = none, indication = null, onClick = { close() }), contentAlignment = Alignment.BottomCenter) {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 640.dp).graphicsLayer { translationY = lift * 900f; alpha = 1f - lift * 0.4f }
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(p.surface)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                    .verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
            ) {
                Box(Modifier.align(Alignment.CenterHorizontally).padding(bottom = 18.dp).size(width = 38.dp, height = 4.dp).clip(RoundedCornerShape(4.dp)).background(p.border))
                content()
            }
        }
    }
}

@Composable
fun SheetHeader(title: String, onClose: () -> Unit, kicker: String? = null, subtitle: String? = null) {
    val p = LocalPal.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            if (kicker != null) Text(kicker.uppercase(), color = p.brandInk, fontSize = 10.sp, fontWeight = FontWeight.W900, letterSpacing = 1.1.sp, modifier = Modifier.padding(bottom = 6.dp))
            Text(title, color = p.text, fontSize = 21.sp, fontWeight = FontWeight.W900, letterSpacing = (-0.4).sp)
            if (subtitle != null) Text(subtitle, color = p.muted, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 6.dp))
        }
        Text("×", color = p.muted, fontSize = 28.sp, modifier = Modifier.clip(CircleShape).clickable(onClick = onClose).padding(horizontal = 10.dp))
    }
}

data class NavTab(val id: String, val label: String, val icon: String, val badge: Int = 0)

/** Ícones desenhados em vetor (mesmo traço do site). */
private val ICON_PATHS = mapOf(
    "grid" to "M4 4h7v9H4zM13 4h7v5h-7zM13 11h7v9h-7zM4 15h7v5H4z",
    "check" to "M9 6h11M9 12h11M9 18h11M3.5 6l1.5 1.5L7 5M3.5 12l1.5 1.5L7 11M3.5 18l1.5 1.5L7 17",
    "swap" to "M4 8h13l-3-3M20 16H7l3 3",
    "scale" to "M12 3v17M7 20h10M4 8h16M4 8l-2.5 6a3 3 0 0 0 5 0L4 8zM20 8l-2.5 6a3 3 0 0 0 5 0L20 8z",
    "approve" to "M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0M8.5 12.5l2.5 2.5 4.5 -5",
    "calendar" to "M6.5 5h11a3 3 0 0 1 3 3v9a3 3 0 0 1 -3 3h-11a3 3 0 0 1 -3 -3v-9a3 3 0 0 1 3 -3zM3.5 10h17M8 3v4M16 3v4",
    "clock" to "M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0M12 7v5l3.5 2",
)

@Composable
fun NavIcon(name: String, tint: Color, size: Dp = 24.dp) {
    val path = remember(name) { PathParser().parsePathString(ICON_PATHS[name] ?: ICON_PATHS.getValue("grid")).toPath() }
    Canvas(Modifier.size(size)) {
        val k = this.size.width / 24f
        scale(k, k, pivot = Offset.Zero) { drawPath(path, tint, style = Stroke(1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
    }
}

/** Barra de navegação flutuante: margens, cantos grandes, fundo translúcido e um indicador que desliza entre as opções. */
@Composable
fun BottomNavBar(tabs: List<NavTab>, active: String, onChange: (String) -> Unit) {
    val p = LocalPal.current
    val idx = tabs.indexOfFirst { it.id == active }.coerceAtLeast(0)
    BoxWithConstraints(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
        val itemW = (maxWidth - 12.dp) / tabs.size
        val x by animateDpAsState(itemW * idx, spring(dampingRatio = 0.72f, stiffness = 420f), label = "navx")
        val barShape = RoundedCornerShape(28.dp)
        Box(Modifier.fillMaxWidth().shadow(10.dp, barShape, clip = false).clip(barShape).background(p.surface.copy(alpha = 0.94f)).border(1.dp, p.border, barShape).padding(6.dp)) {
            Box(Modifier.offset(x = x).width(itemW).height(60.dp).clip(RoundedCornerShape(22.dp)).background(p.brandSoft))
            Row(Modifier.fillMaxWidth()) {
                tabs.forEach { t ->
                    val sel = t.id == active
                    val ps = rememberPressState()
                    val tint by animateColorAsState(if (sel) p.brandInk else p.muted, tween(180), label = "navc")
                    val lift by animateFloatAsState(if (sel) 1.12f else 1f, spring(dampingRatio = 0.5f, stiffness = 500f), label = "navs")
                    Column(
                        Modifier.weight(1f).height(60.dp).pressScale(ps).clip(RoundedCornerShape(22.dp)).clickable(interactionSource = ps.source, indication = null) { onChange(t.id) },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                    ) {
                        Box(Modifier.graphicsLayer { scaleX = lift; scaleY = lift }, contentAlignment = Alignment.Center) {
                            NavIcon(t.icon, tint)
                            if (t.badge > 0) Box(Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-4).dp).size(16.dp).clip(CircleShape).background(p.brandFill), contentAlignment = Alignment.Center) { Text("${t.badge}", color = p.onBrand, fontSize = 9.sp, fontWeight = FontWeight.W800) }
                        }
                        Text(t.label, color = tint, fontSize = 11.sp, fontWeight = if (sel) FontWeight.W800 else FontWeight.W600, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
        }
    }
}

/** Cartão de tarefa/ocorrência: o emoji vira ✓ (com mola) quando a tarefa é concluída; o botão de ação fica separado do cartão. */
@Composable
fun TaskCard(
    name: String, emoji: String, colorHex: String, meta: String, memberName: String?, memberColor: String?, mine: Boolean, statusLabel: String, statusTone: TagTone,
    done: Boolean = false, extraTags: List<Pair<String, TagTone>> = emptyList(), onClick: (() -> Unit)? = null, compact: Boolean = false,
    actionLabel: String? = null, onAction: (() -> Unit)? = null, enter: Int = -1,
) {
    val p = LocalPal.current
    val nameColor by animateColorAsState(if (done) p.muted else p.text, tween(240), label = "taskname")
    CCard(Modifier.padding(bottom = 10.dp), onClick = onClick, padding = if (compact) 14.dp else 15.dp, enter = enter) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedContent(
                targetState = done, label = "tile",
                transitionSpec = { (fadeIn(tween(180)) + scaleIn(spring(dampingRatio = 0.5f, stiffness = 500f), initialScale = 0.5f)) togetherWith fadeOut(tween(100)) },
            ) { d ->
                if (d) Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(p.mintSoft), contentAlignment = Alignment.Center) { Text("✓", color = p.mint, fontSize = 24.sp, fontWeight = FontWeight.W900) }
                else Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(parseColor(colorHex).copy(alpha = 0.10f)), contentAlignment = Alignment.Center) { Text(emoji.ifBlank { "📌" }, fontSize = if (compact) 22.sp else 25.sp) }
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(name, color = nameColor, fontSize = 16.sp, fontWeight = FontWeight.W800, textDecoration = if (done) TextDecoration.LineThrough else null)
                if (meta.isNotBlank()) Text(meta, color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                if (memberName != null) { Avatar(memberName, memberColor, 23.dp); Text(if (mine) "É comigo" else memberName, color = p.muted, fontSize = 12.sp, fontWeight = FontWeight.W700) }
                else Tag("Livre — qualquer um", TagTone.Lavender)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                extraTags.forEach { (l, t) -> Tag(l, t) }
                Tag(statusLabel, statusTone)
            }
        }
        if (actionLabel != null && onAction != null) PButton(actionLabel, onAction, Modifier.fillMaxWidth().padding(top = 13.dp), variant = BtnVariant.Soft)
    }
}

// ---------- avisos flutuantes ----------
data class ToastMsg(val id: Int, val text: String, val bad: Boolean)

/** Avisos rápidos. Os textos descrevem o que realmente aconteceu (ex.: "salvo neste aparelho"), nunca um sucesso ainda não confirmado. */
object Toaster {
    var current by mutableStateOf<ToastMsg?>(null)
    private var seq = 0
    fun show(text: String, bad: Boolean = false) { current = ToastMsg(++seq, text, bad) }
}

@Composable
fun ToastHost(modifier: Modifier = Modifier) {
    val p = LocalPal.current
    val m = Toaster.current
    val last = remember { arrayOfNulls<ToastMsg>(1) }
    if (m != null) last[0] = m
    LaunchedEffect(m?.id) { if (m != null) { delay(3000); if (Toaster.current?.id == m.id) Toaster.current = null } }
    AnimatedVisibility(
        visible = m != null, modifier = modifier,
        enter = fadeIn(tween(200)) + slideInVertically(spring(dampingRatio = 0.7f, stiffness = 500f)) { it / 2 },
        exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { it / 2 },
    ) {
        val t = last[0]
        if (t != null) Row(
            Modifier.padding(horizontal = 24.dp, vertical = 8.dp).shadow(8.dp, RoundedCornerShape(18.dp), clip = false).clip(RoundedCornerShape(18.dp)).background(if (t.bad) p.dangerSoft else p.text).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(if (t.bad) "!" else "✓", color = if (t.bad) p.danger else Color(0xFF8FE0BF), fontWeight = FontWeight.W900, fontSize = 16.sp)
            Text(t.text, color = if (t.bad) p.danger else p.background, fontSize = 13.sp, fontWeight = FontWeight.W600, lineHeight = 18.sp)
        }
    }
}

