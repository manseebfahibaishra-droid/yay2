package com.example.expensetracker.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.data.EntryEntity
import com.example.expensetracker.data.VaultEntity
import com.example.expensetracker.planner.dayEffect
import com.example.expensetracker.planner.signedMinor
import com.example.expensetracker.util.Fmt
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.max

// ---------------------------------------------------------------- section wrapper & shared panel

@Composable
fun SectionBlock(
    title: String,
    content: @Composable () -> Unit
) {
    val tokens = LocalLedgerTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FixedFontScale(1.0f) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
                color = tokens.inkSecondary,
                maxLines = 1,
                modifier = Modifier.padding(start = 2.dp)
            )
        }
        content()
    }
}

@Composable
fun LedgerPanel(
    modifier: Modifier = Modifier,
    background: Color = LocalLedgerTokens.current.surface,
    borderColor: Color = LocalLedgerTokens.current.border,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = background,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp
    ) {
        content()
    }
}

/**
 * Dynamically shrinks font size until the text fits on a single line without clipping,
 * even for 100,000+ or 1,000,000+ Taka amounts.
 */
@Composable
fun AdaptiveMoneyText(
    text: String,
    color: Color,
    isHero: Boolean = false,
    modifier: Modifier = Modifier
) {
    val startSize: TextUnit = if (isHero) 32.sp else 20.sp
    val minSize: Float = if (isHero) 18f else 12f
    var fontSize by remember(text, isHero) { mutableStateOf(startSize) }

    FixedFontScale(1.0f) {
        Text(
            text = text,
            fontFamily = LedgerMono,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            lineHeight = (fontSize.value + 4f).sp,
            color = color,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            onTextLayout = { result ->
                if (result.didOverflowWidth && fontSize.value > minSize) {
                    fontSize = (fontSize.value * 0.9f).coerceAtLeast(minSize).sp
                }
            },
            modifier = modifier
        )
    }
}

@Composable
fun AutoShrinkInlineAmount(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    var fontSize by remember(text) { mutableStateOf(14.sp) }
    FixedFontScale(1.0f) {
        Text(
            text = text,
            fontFamily = LedgerMono,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            lineHeight = (fontSize.value + 4f).sp,
            color = color,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            onTextLayout = { result ->
                if (result.didOverflowWidth && fontSize.value > 10.5f) {
                    fontSize = (fontSize.value * 0.9f).coerceAtLeast(10.5f).sp
                }
            },
            modifier = modifier
        )
    }
}

@Composable
fun LedgerEntryRow(
    expense: EntryEntity,
    limit: Long,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val tokens = LocalLedgerTokens.current
    val effect = remember(expense.id, expense.amountMinor, expense.type, limit) {
        expense.dayEffect(limit)
    }
    val details = remember(expense.type, effect) {
        listOfNotNull(
            expense.type.label,
            if (effect != 0.0) (if (effect > 0) "+" else "") + Fmt.days(effect) + "d" else null
        ).joinToString(" | ")
    }
    val signedText = remember(expense.signedMinor) { Fmt.signed(expense.signedMinor) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(tokens.surfaceElevated, RoundedCornerShape(4.dp))
            .border(1.dp, tokens.border, RoundedCornerShape(4.dp))
            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = expense.note.ifBlank { expense.type.label },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = tokens.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = details,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.widthIn(max = 110.dp), contentAlignment = Alignment.CenterEnd) {
            AutoShrinkInlineAmount(
                text = signedText,
                color = if (expense.signedMinor < 0) tokens.negative else tokens.positive
            )
        }
        IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
            Icon(Icons.Outlined.Edit, contentDescription = "Edit entry", tint = tokens.ink, modifier = Modifier.size(19.dp))
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
            Icon(Icons.Outlined.Delete, contentDescription = "Delete entry", tint = tokens.negative, modifier = Modifier.size(19.dp))
        }
    }
}

// ---------------------------------------------------------------- today tab summary strip

@Composable
fun TodaySummaryStrip(state: UiState) {
    val tokens = LocalLedgerTokens.current
    val p = state.plan
    val over = p.remainingToday < 0

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LedgerPanel(
            modifier = Modifier.weight(1f),
            background = if (over) tokens.warningSurface else tokens.surfaceTint,
            borderColor = if (over) tokens.negative else tokens.accentForest
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 14.dp)) {
                FixedFontScale(1.0f) {
                    Text(
                        text = if (over) "Today over by" else "Today left",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (over) tokens.negative else tokens.accentForest,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                AdaptiveMoneyText(
                    text = Fmt.money(abs(p.remainingToday)),
                    color = if (over) tokens.negative else tokens.ink,
                    isHero = false
                )
            }
        }
        LedgerPanel(
            modifier = Modifier.weight(1f),
            background = if (p.balance < 0) tokens.warningSurface else tokens.surface,
            borderColor = if (p.balance < 0) tokens.negative else tokens.border
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 14.dp)) {
                FixedFontScale(1.0f) {
                    Text(
                        text = "Total balance",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                AdaptiveMoneyText(
                    text = Fmt.money(p.balance),
                    color = if (p.balance < 0) tokens.negative else tokens.ink,
                    isHero = false
                )
            }
        }
    }
}

// ---------------------------------------------------------------- deep dive stats

@Composable
fun StatsCard(state: UiState) {
    val tokens = LocalLedgerTokens.current
    val p = state.plan
    val over = p.remainingToday < 0

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LedgerPanel(
            background = if (over) tokens.warningSurface else tokens.surfaceTint,
            borderColor = if (over) tokens.negative else tokens.accentForest
        ) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                FixedFontScale(1.0f) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (over) "Today over by" else "Today left",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (over) tokens.negative else tokens.accentForest
                        )
                        Text(
                            text = "Day ${p.elapsedDays + 1} of ${Fmt.days(max(p.totalDays, 1.0))}",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.inkSecondary
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                AdaptiveMoneyText(
                    text = Fmt.money(abs(p.remainingToday)),
                    color = if (over) tokens.negative else tokens.ink,
                    isHero = true
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Start of day ${Fmt.money(p.startOfDay)} across ${Fmt.days(max(p.daysLeft, 1.0))} days.",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.inkSecondary
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatTile(
                label = "Total balance",
                value = Fmt.money(p.balance),
                bad = p.balance < 0,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "Today limit",
                value = Fmt.money(p.todayLimit),
                bad = p.todayLimit < state.limit,
                modifier = Modifier.weight(1f)
            )
        }

        // Full-width tile for From tomorrow so 100,000+/d never clips
        StatTile(
            label = "From tomorrow",
            value = p.fromTomorrow?.let { Fmt.money(it) + "/d" } ?: "n/a",
            bad = p.fromTomorrow != null && p.fromTomorrow < state.limit,
            modifier = Modifier.fillMaxWidth()
        )

        // Dedicated 2-column row so "Days left" and "After today" never get cut off
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatTile(
                label = "Days left",
                value = Fmt.days(max(p.daysLeft, 0.0)),
                bad = false,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "After today",
                value = Fmt.days(max(p.daysLeft - 1, 0.0)),
                bad = false,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatTile(
                label = "Elapsed days",
                value = Fmt.days(p.elapsedDays.toDouble()),
                bad = false,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "Planned days",
                value = Fmt.days(max(p.totalDays, 0.0)),
                bad = false,
                modifier = Modifier.weight(1f)
            )
        }

        if (p.daysUsedUp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tokens.warningSurface, RoundedCornerShape(4.dp))
                    .border(1.dp, tokens.negative, RoundedCornerShape(4.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Planned days used up. Add income or adjust the base daily limit.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.negative
                )
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, bad: Boolean, modifier: Modifier) {
    val tokens = LocalLedgerTokens.current
    LedgerPanel(
        modifier = modifier,
        background = if (bad) tokens.warningSurface else tokens.surface,
        borderColor = if (bad) tokens.negative else tokens.border
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 13.dp)) {
            FixedFontScale(1.0f) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(5.dp))
            AdaptiveMoneyText(
                text = value,
                color = if (bad) tokens.negative else tokens.ink,
                isHero = false
            )
        }
    }
}

// ---------------------------------------------------------------- menu

@Composable
fun <T> ChoiceMenu(label: String, options: List<Pair<T, String>>, onSelect: (T) -> Unit) {
    val tokens = LocalLedgerTokens.current
    var open by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { open = true },
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.dp, tokens.border),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = tokens.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Default.ArrowDropDown,
                contentDescription = "Choose option",
                tint = tokens.ink
            )
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.background(tokens.surfaceElevated)
        ) {
            options.forEach { (value, text) ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = tokens.ink
                        )
                    },
                    onClick = { onSelect(value); open = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------- vault (sweep savings removed)

@Composable
fun VaultCard(
    state: UiState,
    onAddItem: (String, Long, Boolean) -> Unit,
    onRelease: (Long, Long) -> Unit,
    onMarkSpent: (Long) -> Unit
) {
    val tokens = LocalLedgerTokens.current
    var name by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var deduct by rememberSaveable { mutableStateOf(false) }
    var releasing by remember { mutableStateOf<VaultEntity?>(null) }
    var spending by remember { mutableStateOf<VaultEntity?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        LedgerPanel(background = tokens.surface, borderColor = tokens.border) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = tokens.accentForest,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Vault reserves",
                        style = MaterialTheme.typography.titleLarge,
                        color = tokens.ink,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.widthIn(max = 140.dp), contentAlignment = Alignment.CenterEnd) {
                        AdaptiveMoneyText(
                            text = Fmt.money(state.vault.sumOf { it.amountMinor }),
                            color = tokens.accentForest
                        )
                    }
                }

                if (state.vault.isEmpty()) {
                    Text(
                        text = "No ring-fenced budgets yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.inkSecondary
                    )
                } else {
                    state.vault.forEach { v ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(tokens.surfaceElevated, RoundedCornerShape(4.dp))
                                .border(1.dp, tokens.border, RoundedCornerShape(4.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = v.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tokens.ink,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(12.dp))
                                Box(modifier = Modifier.widthIn(max = 120.dp), contentAlignment = Alignment.CenterEnd) {
                                    AutoShrinkInlineAmount(
                                        text = Fmt.money(v.amountMinor),
                                        color = tokens.ink
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { releasing = v },
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(1.dp, tokens.border),
                                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                                ) {
                                    Text("Release", style = MaterialTheme.typography.labelLarge, color = tokens.ink)
                                }
                                TextButton(
                                    onClick = { spending = v },
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                                ) {
                                    Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = tokens.negative)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Mark spent", style = MaterialTheme.typography.labelLarge, color = tokens.negative)
                                }
                            }
                        }
                    }
                }
            }
        }

        LedgerPanel(background = tokens.surface, borderColor = tokens.border) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Create reserve",
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.ink
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                    label = { Text("Item name", style = MaterialTheme.typography.bodyMedium) },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    singleLine = true
                )
                AmountField(amount, null, { if (Fmt.isValidAmountInput(it)) amount = it }, Modifier.fillMaxWidth())
                Row(
                    Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { deduct = !deduct },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = deduct,
                        onCheckedChange = { deduct = it },
                        colors = CheckboxDefaults.colors(checkedColor = tokens.accentForest)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Deduct from main balance",
                        style = MaterialTheme.typography.bodyLarge,
                        color = tokens.ink
                    )
                }
                Text(
                    text = "Leave unticked if this money is already separate from main.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.inkSecondary
                )
                val newAmount = Fmt.parseAmountToMinor(amount)
                Button(
                    onClick = {
                        if (newAmount != null) {
                            onAddItem(name.trim(), newAmount, deduct)
                            name = ""; amount = ""; deduct = false
                        }
                    },
                    enabled = name.isNotBlank() && newAmount != null,
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentForest,
                        contentColor = tokens.accentForestInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Add item", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    releasing?.let { item ->
        var text by remember(item.id) { mutableStateOf(Fmt.minorToInput(item.amountMinor)) }
        val value = Fmt.parseAmountToMinor(text)
        val valid = value != null && value <= item.amountMinor
        AlertDialog(
            onDismissRequest = { releasing = null },
            shape = RoundedCornerShape(8.dp),
            containerColor = tokens.surface,
            title = { Text("Release from ${item.name}", style = MaterialTheme.typography.titleLarge) },
            text = {
                AmountField(
                    text,
                    if (valid) null else "Enter up to ${Fmt.money(item.amountMinor)}",
                    { if (Fmt.isValidAmountInput(it)) text = it },
                    Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { if (value != null) onRelease(item.id, value); releasing = null },
                    enabled = valid,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) { Text("Release", style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(
                    onClick = { releasing = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) { Text("Cancel", style = MaterialTheme.typography.labelLarge) }
            }
        )
    }

    spending?.let { item ->
        AlertDialog(
            onDismissRequest = { spending = null },
            shape = RoundedCornerShape(8.dp),
            containerColor = tokens.surface,
            title = { Text("Mark \"${item.name}\" as spent?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "This clears ${Fmt.money(item.amountMinor)} from the vault. It cannot be undone.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { onMarkSpent(item.id); spending = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) { Text("Mark spent", style = MaterialTheme.typography.labelLarge, color = tokens.negative) }
            },
            dismissButton = {
                TextButton(
                    onClick = { spending = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) { Text("Cancel", style = MaterialTheme.typography.labelLarge) }
            }
        )
    }
}

// ---------------------------------------------------------------- settings & exports

@Composable
fun SettingsAndExportsCard(
    state: UiState,
    onLimit: (Long) -> Unit,
    onExportJson: (Uri) -> Unit,
    onImportJson: (Uri) -> Unit,
    onExportAllPdf: () -> Unit,
    onDeleteAll: () -> Unit
) {
    val tokens = LocalLedgerTokens.current
    var text by remember { mutableStateOf(Fmt.minorToInput(state.limit)) }
    LaunchedEffect(state.limit) { text = Fmt.minorToInput(state.limit) }
    var pendingImport by remember { mutableStateOf<Uri?>(null) }

    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) {
        if (it != null) onExportJson(it)
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        pendingImport = it
    }
    val value = Fmt.parseAmountToMinor(text)

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        LedgerPanel(background = tokens.surface, borderColor = tokens.border) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = null,
                        tint = tokens.accentForest,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Daily limit setting", style = MaterialTheme.typography.titleLarge, color = tokens.ink)
                }
                AmountField(
                    text, if (value == null) "Enter a number greater than 0" else null,
                    { if (Fmt.isValidAmountInput(it)) text = it },
                    Modifier.fillMaxWidth(), label = "Base daily limit"
                )
                Button(
                    onClick = { if (value != null) onLimit(value) },
                    enabled = value != null && value != state.limit,
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentForest,
                        contentColor = tokens.accentForestInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) { Text("Save daily limit", style = MaterialTheme.typography.labelLarge) }
            }
        }

        LedgerPanel(background = tokens.surface, borderColor = tokens.border) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Total export & backup", style = MaterialTheme.typography.titleLarge, color = tokens.ink)
                Text(
                    text = "All ${state.entries.size} entries and ${state.vault.size} vault item(s) stored locally on this device.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = tokens.inkSecondary
                )
                Button(
                    onClick = onExportAllPdf,
                    enabled = (state.entries.isNotEmpty() || state.vault.isNotEmpty()) && !state.busy,
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentForest,
                        contentColor = tokens.accentForestInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    if (state.busy) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = tokens.accentForestInk)
                        Spacer(Modifier.size(8.dp))
                    }
                    Text("Export total PDF report", style = MaterialTheme.typography.labelLarge)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { exporter.launch("taka-backup-${LocalDate.now()}.json") },
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, tokens.border),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Export JSON", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { importer.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, tokens.border),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Import JSON", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
        }

        LedgerPanel(background = tokens.surface, borderColor = tokens.negative) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Danger zone", style = MaterialTheme.typography.titleLarge, color = tokens.negative)
                Text(
                    text = "Permanently wipe all entries, vault reserves, and reset the daily limit.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.inkSecondary
                )
                OutlinedButton(
                    onClick = onDeleteAll,
                    enabled = state.entries.isNotEmpty() || state.vault.isNotEmpty(),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, tokens.negative),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.negative),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Delete everything", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    pendingImport?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            shape = RoundedCornerShape(8.dp),
            containerColor = tokens.surface,
            title = { Text("Replace all data?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Importing replaces your current entries, vault and limit with the backup.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { onImportJson(uri); pendingImport = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = tokens.negative),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) { Text("Replace data", style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingImport = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) { Text("Cancel", style = MaterialTheme.typography.labelLarge) }
            }
        )
    }
}
