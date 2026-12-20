package com.prismcalc.app.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcalc.app.domain.model.HistoryEntry
import com.prismcalc.app.presentation.theme.PrismTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorySheet(
    entries: List<HistoryEntry>,
    searchQuery: String,
    pinnedOnly: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onPinnedOnlyChange: (Boolean) -> Unit,
    onRecallExpression: (HistoryEntry) -> Unit,
    onInsertResult: (HistoryEntry) -> Unit,
    onTogglePin: (HistoryEntry) -> Unit,
    onSaveMetadata: (Long, String, String) -> Unit,
    onDeleteEntry: (HistoryEntry) -> Unit,
    onClearUnpinned: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = PrismTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editingEntry by remember { mutableStateOf<HistoryEntry?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.displayCardSurface,
        contentColor = colors.keyNumberContent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 560.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = colors.keyOperatorContent
                    )
                    Text(
                        text = "History",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.keyNumberContent
                    )
                }

                if (entries.any { !it.isPinned }) {
                    TextButton(onClick = onClearUnpinned) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = colors.errorText
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Clear unpinned",
                            color = colors.errorText,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search expressions, notes, labels…") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.subtleText)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !pinnedOnly,
                    onClick = { onPinnedOnlyChange(false) },
                    label = { Text("All") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.activeChipBg,
                        selectedLabelColor = colors.activeChipContent
                    )
                )
                FilterChip(
                    selected = pinnedOnly,
                    onClick = { onPinnedOnlyChange(true) },
                    label = { Text("Pinned") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.activeChipBg,
                        selectedLabelColor = colors.activeChipContent
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (entries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        PrismBrandMark(size = 44.dp, animated = true)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (pinnedOnly) "No pinned calculations yet" else "No calculations saved yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.subtleText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap = to record calculations and pin favorites.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.subtleText.copy(alpha = 0.72f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        HistoryItemCard(
                            entry = entry,
                            onRecallExpression = { onRecallExpression(entry) },
                            onInsertResult = { onInsertResult(entry) },
                            onTogglePin = { onTogglePin(entry) },
                            onEditNote = { editingEntry = entry },
                            onDelete = { onDeleteEntry(entry) }
                        )
                    }
                }
            }
        }
    }

    editingEntry?.let { target ->
        HistoryMetadataDialog(
            entry = target,
            onDismiss = { editingEntry = null },
            onSave = { label, note ->
                onSaveMetadata(target.id, label, note)
                editingEntry = null
            }
        )
    }
}

@Composable
private fun HistoryItemCard(
    entry: HistoryEntry,
    onRecallExpression: () -> Unit,
    onInsertResult: () -> Unit,
    onTogglePin: () -> Unit,
    onEditNote: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = PrismTheme.colors
    val shape = RoundedCornerShape(18.dp)
    val dateLabel = remember(entry.timestamp) {
        SimpleDateFormat("MMM d · HH:mm", Locale.getDefault()).format(Date(entry.timestamp))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.keyNumberBg)
            .border(
                width = if (entry.isPinned) 1.dp else 0.75.dp,
                color = if (entry.isPinned) colors.accentGlow.copy(alpha = 0.55f) else colors.displayBorder,
                shape = shape
            )
            .clickable(onClick = onRecallExpression)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.keyScientificBg)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${entry.mode.displayName} · ${entry.angleUnit.shortLabel}",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = colors.subtleText
                    )
                }
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                    color = colors.subtleText.copy(alpha = 0.75f),
                    maxLines = 1
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onTogglePin, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = if (entry.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                        contentDescription = if (entry.isPinned) "Unpin" else "Pin",
                        tint = if (entry.isPinned) colors.accentGlow else colors.subtleText,
                        modifier = Modifier.size(17.dp)
                    )
                }
                IconButton(onClick = onEditNote, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = "Edit label or note",
                        tint = colors.subtleText,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete",
                        tint = colors.subtleText,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        AnimatedVisibility(visible = entry.label.isNotBlank() || entry.note.isNotBlank()) {
            Column(modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
                if (entry.label.isNotBlank()) {
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.keyOperatorContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (entry.note.isNotBlank()) {
                    Text(
                        text = entry.note,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = colors.subtleText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = entry.expression,
            style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
            color = colors.subtleText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "= ${entry.result}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.keyNumberContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.activeChipBg)
                    .clickable(onClick = onInsertResult)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Insert",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.activeChipContent
                )
            }
        }
    }
}

@Composable
private fun HistoryMetadataDialog(
    entry: HistoryEntry,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var label by remember(entry.id) { mutableStateOf(entry.label) }
    var note by remember(entry.id) { mutableStateOf(entry.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Annotate calculation") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${entry.expression} = ${entry.result}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label (e.g. Trip Budget)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(label, note) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
