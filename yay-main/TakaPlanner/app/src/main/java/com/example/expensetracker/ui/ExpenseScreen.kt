@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.expensetracker.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.expensetracker.data.EntryEntity
import com.example.expensetracker.data.localDate
import com.example.expensetracker.planner.Planner
import com.example.expensetracker.util.Fmt
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import kotlin.math.abs

@Composable
fun ExpenseApp(vm: ExpenseViewModel = viewModel()) {
    val tokens = LocalLedgerTokens.current
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    var editing by remember { mutableStateOf<EntryEntity?>(null) }
    var monthToDelete by remember { mutableStateOf<MonthGroup?>(null) }
    var confirmDeleteAll by remember { mutableStateOf(false) }
    var dayToMove by remember { mutableStateOf<LocalDate?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is UiEvent.Deleted -> {
                    val result = snackbar.showSnackbar(
                        message = "Entry deleted",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) vm.undoDelete(event.entry)
                }
                is UiEvent.Message -> snackbar.showSnackbar(event.text)
            }
        }
    }

    Scaffold(
        containerColor = tokens.canvas,
        topBar = {
            FixedFontScale(1.0f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tokens.canvas)
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Taka planner",
                            style = MaterialTheme.typography.headlineMedium,
                            color = tokens.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = state.today.format(Fmt.dateField),
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.inkSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = tokens.border)
                }
            }
        },
        bottomBar = {
            BottomMenuBar(
                currentTab = state.currentTab,
                onSelectTab = vm::selectTab
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { inner ->
        Box(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (state.currentTab) {
                AppTab.TODAY -> TodayMenuScreen(
                    state = state,
                    onChoice = vm::onChoice,
                    onAmount = vm::onAmountChange,
                    onDateSelected = vm::onDateSelected,
                    onAdd = vm::addEntry,
                    onEdit = { editing = it },
                    onDelete = vm::deleteEntry
                )
                AppTab.DEEP_DIVE -> DeepDiveMenuScreen(state = state)
                AppTab.VAULT -> VaultMenuScreen(
                    state = state,
                    onAddItem = vm::addVaultItem,
                    onRelease = vm::release,
                    onMarkSpent = vm::markSpent
                )
                AppTab.HISTORY -> HistoryMenuScreen(
                    state = state,
                    onToggleMonth = vm::toggleMonth,
                    onToggleDay = vm::toggleDay,
                    onMoveDay = { dayToMove = it },
                    onEdit = { editing = it },
                    onDelete = vm::deleteEntry,
                    onExportMonth = vm::exportMonth,
                    onDeleteMonth = { monthToDelete = it }
                )
                AppTab.SETTINGS -> SettingsMenuScreen(
                    state = state,
                    onLimit = vm::setLimit,
                    onExportJson = vm::exportBackup,
                    onImportJson = vm::importBackup,
                    onExportAllPdf = vm::exportAll,
                    onDeleteAll = { confirmDeleteAll = true }
                )
            }
        }
    }

    editing?.let { expense ->
        EditDialog(
            expense = expense,
            onDismiss = { editing = null },
            onSave = { vm.updateEntry(it); editing = null }
        )
    }

    dayToMove?.let { from ->
        DatePickerHost(
            initial = state.today,
            onPick = { vm.moveDay(from, it) },
            onDismiss = { dayToMove = null },
            confirmLabel = "Move day"
        )
    }

    monthToDelete?.let { month ->
        AlertDialog(
            onDismissRequest = { monthToDelete = null },
            shape = RoundedCornerShape(8.dp),
            containerColor = tokens.surface,
            title = { Text("Delete ${month.month.format(Fmt.monthYear)}?", style = MaterialTheme.typography.titleLarge) },
            text = {
                val remaining = state.entries.filter { YearMonth.from(it.localDate()) != month.month }
                val after = Planner.calculate(remaining, state.limit, state.today.toEpochDay()).balance
                Text(
                    "This permanently deletes ${month.items.size} entries. Main balance changes from " +
                        "${Fmt.money(state.plan.balance)} to ${Fmt.money(after)}. The vault stays as it is.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { vm.deleteMonth(month.month); monthToDelete = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = tokens.negative),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) { Text("Delete", style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(
                    onClick = { monthToDelete = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) { Text("Cancel", style = MaterialTheme.typography.labelLarge) }
            }
        )
    }

    if (confirmDeleteAll) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAll = false },
            shape = RoundedCornerShape(8.dp),
            containerColor = tokens.surface,
            title = { Text("Delete everything?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "This permanently deletes all ${state.entries.size} entries and ${state.vault.size} vault " +
                        "item(s), and resets the base limit.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { vm.reset(); confirmDeleteAll = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = tokens.negative),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) { Text("Delete everything", style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmDeleteAll = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) { Text("Cancel", style = MaterialTheme.typography.labelLarge) }
            }
        )
    }

    state.savedPdf?.let { uri ->
        AlertDialog(
            onDismissRequest = vm::dismissSavedPdf,
            shape = RoundedCornerShape(8.dp),
            containerColor = tokens.surface,
            title = { Text("PDF saved", style = MaterialTheme.typography.titleLarge) },
            text = { Text("The report was saved to your Downloads folder.", style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(
                    onClick = { openPdf(context, uri); vm.dismissSavedPdf() },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) { Text("Open", style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(
                    onClick = { sharePdf(context, uri); vm.dismissSavedPdf() },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) { Text("Share", style = MaterialTheme.typography.labelLarge) }
            }
        )
    }
}

@Composable
private fun BottomMenuBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val tokens = LocalLedgerTokens.current
    val items = remember {
        listOf(
            Triple(AppTab.TODAY, Icons.Outlined.Today, "Today"),
            Triple(AppTab.DEEP_DIVE, Icons.Outlined.Analytics, "Deep dive"),
            Triple(AppTab.VAULT, Icons.Outlined.Lock, "Vault"),
            Triple(AppTab.HISTORY, Icons.AutoMirrored.Outlined.ReceiptLong, "History"),
            Triple(AppTab.SETTINGS, Icons.Outlined.Settings, "Settings")
        )
    }
    FixedFontScale(1.0f) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(tokens.canvas)
                .navigationBarsPadding()
        ) {
            HorizontalDivider(thickness = 1.dp, color = tokens.border)
            NavigationBar(
                containerColor = tokens.canvas,
                tonalElevation = 0.dp
            ) {
                items.forEach { (tab, icon, label) ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectTab(tab) },
                        icon = { Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(22.dp)) },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Clip
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = tokens.accentForest,
                            selectedTextColor = tokens.accentForest,
                            indicatorColor = tokens.surfaceTint,
                            unselectedIconColor = tokens.inkSecondary,
                            unselectedTextColor = tokens.inkSecondary
                        )
                    )
                }
            }
            Text(
                text = "Taka planner by Ishti",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = tokens.inkSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tokens.canvas)
                    .padding(bottom = 6.dp)
            )
        }
    }
}

// ---------------------------------------------------------------- 1. today menu

private enum class QuickDateOption { TODAY, YESTERDAY, TWO_DAYS_AGO, PICK_CUSTOM }

@Composable
private fun TodayMenuScreen(
    state: UiState,
    onChoice: (EntryChoice) -> Unit,
    onAmount: (String) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onAdd: (String) -> Unit,
    onEdit: (EntryEntity) -> Unit,
    onDelete: (EntryEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item(key = "todayStrip", contentType = "strip") {
            SectionBlock(title = "OVERVIEW") {
                TodaySummaryStrip(state = state)
            }
        }
        item(key = "todayAdd", contentType = "input") {
            SectionBlock(title = "ADD ENTRY") {
                TodayAddCard(
                    state = state,
                    onChoice = onChoice,
                    onAmount = onAmount,
                    onDateSelected = onDateSelected,
                    onAdd = onAdd
                )
            }
        }
        item(key = "todayDetail", contentType = "dayDetail") {
            SectionBlock(title = "DAY LEDGER") {
                TodayDetailCard(
                    state = state,
                    onEdit = onEdit,
                    onDelete = onDelete
                )
            }
        }
    }
}

@Composable
private fun TodayAddCard(
    state: UiState,
    onChoice: (EntryChoice) -> Unit,
    onAmount: (String) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onAdd: (String) -> Unit
) {
    val tokens = LocalLedgerTokens.current
    // Local state prevents async StateFlow cursor jumping (fixes first-char-to-end bug)
    var localNote by rememberSaveable { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(state.formResetTick) {
        if (state.formResetTick > 0) {
            localNote = ""
        }
    }

    val dateLabel = when (state.selectedDate) {
        state.today -> "Date: Today (${state.today.format(Fmt.dateField)})"
        state.today.minusDays(1) -> "Date: Yesterday (${state.selectedDate.format(Fmt.dateField)})"
        else -> "Date: ${state.selectedDate.format(Fmt.dateField)}"
    }

    LedgerPanel(background = tokens.surface, borderColor = tokens.border) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ChoiceMenu(
                label = "Type: ${state.choice.label}",
                options = EntryChoice.entries.map { it to it.label },
                onSelect = onChoice
            )

            ChoiceMenu(
                label = dateLabel,
                options = listOf(
                    QuickDateOption.TODAY to "Today (${state.today.format(Fmt.dateField)})",
                    QuickDateOption.YESTERDAY to "Yesterday (${state.today.minusDays(1).format(Fmt.dateField)})",
                    QuickDateOption.TWO_DAYS_AGO to "2 days ago (${state.today.minusDays(2).format(Fmt.dateField)})",
                    QuickDateOption.PICK_CUSTOM to "Pick another date..."
                ),
                onSelect = { opt ->
                    when (opt) {
                        QuickDateOption.TODAY -> onDateSelected(state.today)
                        QuickDateOption.YESTERDAY -> onDateSelected(state.today.minusDays(1))
                        QuickDateOption.TWO_DAYS_AGO -> onDateSelected(state.today.minusDays(2))
                        QuickDateOption.PICK_CUSTOM -> showDatePicker = true
                    }
                }
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AmountField(state.amountText, state.amountError, onAmount, Modifier.fillMaxWidth())
                    if (state.selectedDate != state.today) {
                        Text(
                            text = "Logging for ${state.selectedDate.format(Fmt.dateField)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.accentForest
                        )
                    }
                }
                Column(Modifier.width(116.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Quick spin",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.inkSecondary,
                        maxLines = 1
                    )
                    Spacer(Modifier.size(4.dp))
                    AmountWheel(onPick = { onAmount(it.toString()) })
                }
            }

            OutlinedTextField(
                value = localNote,
                onValueChange = { localNote = it.take(100) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(4.dp),
                label = { Text("Note", style = MaterialTheme.typography.bodyMedium) },
                textStyle = MaterialTheme.typography.bodyLarge,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onAdd(localNote) })
            )

            Button(
                onClick = { onAdd(localNote) },
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.accentForest,
                    contentColor = tokens.accentForestInk
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(8.dp))
                Text(
                    text = if (state.selectedDate == state.today) "Add entry" else "Add for ${state.selectedDate.format(Fmt.dateField)}",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    if (showDatePicker) {
        DatePickerHost(
            initial = state.selectedDate,
            onPick = { onDateSelected(it) },
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
private fun TodayDetailCard(
    state: UiState,
    onEdit: (EntryEntity) -> Unit,
    onDelete: (EntryEntity) -> Unit
) {
    val tokens = LocalLedgerTokens.current
    val isToday = state.selectedDate == state.today
    val shownEntries = if (isToday) state.todayEntries else state.dayEntries
    val shownSpent = if (isToday) state.todaySpent else state.daySpent

    LedgerPanel(
        background = tokens.surfaceTint,
        borderColor = tokens.accentForest
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (isToday) "Today's expenses" else state.selectedDate.format(Fmt.dateField),
                        style = MaterialTheme.typography.titleLarge,
                        color = tokens.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${shownEntries.size} item(s)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.inkSecondary
                    )
                }
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.widthIn(max = 150.dp), contentAlignment = Alignment.CenterEnd) {
                    AdaptiveMoneyText(
                        text = Fmt.money(shownSpent),
                        color = tokens.ink,
                        isHero = false
                    )
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = tokens.border)

            if (shownEntries.isEmpty()) {
                Text(
                    text = if (isToday) "No entries recorded for today yet." else "No entries recorded for this date.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = tokens.inkSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    textAlign = TextAlign.Start
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    shownEntries.forEach { e ->
                        LedgerEntryRow(
                            expense = e,
                            limit = state.limit,
                            onEdit = { onEdit(e) },
                            onDelete = { onDelete(e) }
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- 2. deep dive menu

@Composable
private fun DeepDiveMenuScreen(state: UiState) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item(key = "deepStats", contentType = "stats") {
            StatsCard(state = state)
        }
    }
}

// ---------------------------------------------------------------- 3. vault menu

@Composable
private fun VaultMenuScreen(
    state: UiState,
    onAddItem: (String, Long, Boolean) -> Unit,
    onRelease: (Long, Long) -> Unit,
    onMarkSpent: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item(key = "vaultCard", contentType = "vault") {
            VaultCard(
                state = state,
                onAddItem = onAddItem,
                onRelease = onRelease,
                onMarkSpent = onMarkSpent
            )
        }
    }
}

// ---------------------------------------------------------------- 4. history menu

@Composable
private fun HistoryMenuScreen(
    state: UiState,
    onToggleMonth: (YearMonth) -> Unit,
    onToggleDay: (LocalDate) -> Unit,
    onMoveDay: (LocalDate) -> Unit,
    onEdit: (EntryEntity) -> Unit,
    onDelete: (EntryEntity) -> Unit,
    onExportMonth: (YearMonth) -> Unit,
    onDeleteMonth: (MonthGroup) -> Unit
) {
    val tokens = LocalLedgerTokens.current

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "historyHeader", contentType = "header") {
            Column {
                Text(
                    text = "Daily ledger & monthly records",
                    style = MaterialTheme.typography.headlineMedium,
                    color = tokens.ink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "All-time spent: ${Fmt.money(state.totalSpent)}  |  ${state.entries.size} entries",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.inkSecondary
                )
            }
        }
        if (state.months.isEmpty()) {
            item(key = "historyEmpty", contentType = "empty") {
                LedgerPanel(background = tokens.surfaceElevated, borderColor = tokens.border) {
                    Text(
                        text = "No historical entries recorded yet.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = tokens.inkSecondary,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        }
        items(
            items = state.months,
            key = { it.month.toString() },
            contentType = { "month" }
        ) { month ->
            MonthCard(
                month = month,
                limit = state.limit,
                today = state.today,
                expandedMonth = month.month in state.expandedMonths,
                expandedDays = state.expandedDays,
                exporting = state.busy,
                onToggleMonth = { onToggleMonth(month.month) },
                onToggleDay = onToggleDay,
                onMoveDay = onMoveDay,
                onEdit = onEdit,
                onDelete = onDelete,
                onExport = { onExportMonth(month.month) },
                onDeleteMonth = { onDeleteMonth(month) }
            )
        }
    }
}

// ---------------------------------------------------------------- 5. settings & exports menu

@Composable
private fun SettingsMenuScreen(
    state: UiState,
    onLimit: (Long) -> Unit,
    onExportJson: (Uri) -> Unit,
    onImportJson: (Uri) -> Unit,
    onExportAllPdf: () -> Unit,
    onDeleteAll: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item(key = "settingsAndExports", contentType = "settings") {
            SettingsAndExportsCard(
                state = state,
                onLimit = onLimit,
                onExportJson = onExportJson,
                onImportJson = onImportJson,
                onExportAllPdf = onExportAllPdf,
                onDeleteAll = onDeleteAll
            )
        }
    }
}

// ---------------------------------------------------------------- reusable inputs, dialogs & month drill-down

@Composable
fun AmountField(
    value: String,
    error: String?,
    onChange: (String) -> Unit,
    modifier: Modifier,
    label: String = "Amount"
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = LedgerMono),
        prefix = { Text(Fmt.CURRENCY, style = MaterialTheme.typography.titleMedium) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it, style = MaterialTheme.typography.bodySmall) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next)
    )
}

@Composable
private fun DateField(date: LocalDate, onClick: () -> Unit, modifier: Modifier) {
    Box(modifier) {
        OutlinedTextField(
            value = date.format(Fmt.dateField),
            onValueChange = {},
            readOnly = true,
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Date", style = MaterialTheme.typography.bodyMedium) },
            textStyle = MaterialTheme.typography.bodyLarge,
            singleLine = true,
            trailingIcon = { Icon(Icons.Outlined.DateRange, contentDescription = "Pick date") }
        )
        Box(
            Modifier
                .matchParentSize()
                .clickable(role = Role.Button, onClickLabel = "Pick date", onClick = onClick)
        )
    }
}

@Composable
private fun DatePickerHost(
    initial: LocalDate,
    onPick: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    confirmLabel: String = "Set date"
) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initial.toUtcMillis())
    DatePickerDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(8.dp),
        confirmButton = {
            TextButton(
                onClick = {
                    pickerState.selectedDateMillis?.let { onPick(it.toUtcDate()) }
                    onDismiss()
                },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) { Text(confirmLabel, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) { Text("Cancel", style = MaterialTheme.typography.labelLarge) }
        }
    ) {
        DatePicker(state = pickerState)
    }
}

private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
private fun Long.toUtcDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@Composable
private fun EditDialog(
    expense: EntryEntity,
    onDismiss: () -> Unit,
    onSave: (EntryEntity) -> Unit
) {
    val tokens = LocalLedgerTokens.current
    var amount by remember(expense.id) { mutableStateOf(Fmt.minorToInput(abs(expense.amountMinor))) }
    var note by remember(expense.id) { mutableStateOf(expense.note) }
    var date by remember(expense.id) { mutableStateOf(expense.localDate()) }
    var error by remember(expense.id) { mutableStateOf<String?>(null) }
    var showPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(8.dp),
        containerColor = tokens.surface,
        title = { Text("Edit: ${expense.type.label}", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (expense.type.movesVault) {
                    Text(
                        "Amount ${Fmt.money(expense.amountMinor)} is tied to the vault. " +
                            "To change it, delete this entry and make the move again.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    AmountField(
                        value = amount,
                        error = error,
                        onChange = {
                            if (Fmt.isValidAmountInput(it)) {
                                amount = it
                                error = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(100) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                    label = { Text("Note", style = MaterialTheme.typography.bodyMedium) },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    singleLine = true
                )
                DateField(date, { showPicker = true }, Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val minor = if (expense.type.movesVault) abs(expense.amountMinor)
                    else Fmt.parseAmountToMinor(amount)
                    if (amount.isBlank()) {
                        error = "Enter an amount"
                    } else if (minor == null) {
                        error = "Enter a number greater than 0"
                    } else {
                        onSave(
                            expense.copy(
                                amountMinor = if (expense.amountMinor < 0) -minor else minor,
                                note = note.trim(),
                                dateEpochDay = date.toEpochDay()
                            )
                        )
                    }
                },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) { Text("Save", style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) { Text("Cancel", style = MaterialTheme.typography.labelLarge) }
        }
    )

    if (showPicker) {
        DatePickerHost(initial = date, onPick = { date = it }, onDismiss = { showPicker = false })
    }
}

@Composable
private fun MonthCard(
    month: MonthGroup,
    limit: Long,
    today: LocalDate,
    expandedMonth: Boolean,
    expandedDays: Set<LocalDate>,
    exporting: Boolean,
    onToggleMonth: () -> Unit,
    onToggleDay: (LocalDate) -> Unit,
    onMoveDay: (LocalDate) -> Unit,
    onEdit: (EntryEntity) -> Unit,
    onDelete: (EntryEntity) -> Unit,
    onExport: () -> Unit,
    onDeleteMonth: () -> Unit
) {
    val tokens = LocalLedgerTokens.current
    val monthTitle = remember(month.month) { month.month.format(Fmt.monthYear) }
    val monthSpentText = remember(month.spent) { Fmt.money(month.spent) }

    LedgerPanel(
        background = tokens.surface,
        borderColor = if (expandedMonth) tokens.borderStrong else tokens.border
    ) {
        Column {
            DrillHeader(
                title = monthTitle,
                subtitle = "${month.days.size} day(s) | total spent",
                totalText = monthSpentText,
                expanded = expandedMonth,
                titleStyle = MaterialTheme.typography.titleLarge,
                onClick = onToggleMonth
            )
            if (expandedMonth) {
                Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onExport,
                            enabled = !exporting,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, tokens.border),
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                        ) {
                            Text("Export PDF", style = MaterialTheme.typography.labelLarge, color = tokens.ink)
                        }
                        OutlinedButton(
                            onClick = onDeleteMonth,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, tokens.negative),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.negative),
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                        ) {
                            Text("Delete month", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    month.days.forEach { day ->
                        val dayExpanded = day.date in expandedDays
                        val dayTitle = remember(day.date, today) {
                            day.date.format(Fmt.dayRow) + if (day.date == today) " (today)" else ""
                        }
                        val dayTotalText = remember(day.spent) { Fmt.money(day.spent) }

                        HorizontalDivider(Modifier.padding(top = 10.dp), color = tokens.border)
                        DrillHeader(
                            title = dayTitle,
                            subtitle = "${day.items.size} item(s) | spent",
                            totalText = dayTotalText,
                            expanded = dayExpanded,
                            titleStyle = MaterialTheme.typography.titleMedium,
                            onClick = { onToggleDay(day.date) }
                        )
                        if (dayExpanded) {
                            Column(
                                Modifier.padding(start = 6.dp, bottom = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onMoveDay(day.date) },
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(1.dp, tokens.border),
                                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                                ) {
                                    Text("Change date", style = MaterialTheme.typography.labelLarge, color = tokens.ink)
                                }
                                day.items.forEach { e ->
                                    LedgerEntryRow(
                                        expense = e,
                                        limit = limit,
                                        onEdit = { onEdit(e) },
                                        onDelete = { onDelete(e) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrillHeader(
    title: String,
    subtitle: String,
    totalText: String,
    expanded: Boolean,
    titleStyle: TextStyle,
    onClick: () -> Unit
) {
    val tokens = LocalLedgerTokens.current
    val angle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "chevron"
    )
    Row(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = titleStyle,
                color = tokens.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.widthIn(max = 130.dp), contentAlignment = Alignment.CenterEnd) {
            AutoShrinkInlineAmount(
                text = totalText,
                color = tokens.ink
            )
        }
        Spacer(Modifier.width(4.dp))
        Icon(
            Icons.Default.ArrowDropDown,
            contentDescription = if (expanded) "Collapse" else "Expand",
            tint = tokens.ink,
            modifier = Modifier.rotate(angle)
        )
    }
}

private fun openPdf(context: Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, "application/pdf")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No PDF viewer installed. Find the file in Downloads.", Toast.LENGTH_LONG).show()
    }
}

private fun sharePdf(context: Context, uri: Uri) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("application/pdf")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(send, "Share expense report"))
}
