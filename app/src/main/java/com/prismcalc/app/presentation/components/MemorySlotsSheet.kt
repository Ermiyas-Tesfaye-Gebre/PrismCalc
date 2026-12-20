package com.prismcalc.app.presentation.components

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.prismcalc.app.domain.model.MemorySlot
import com.prismcalc.app.presentation.theme.PrismTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemorySlotsSheet(
    slots: List<MemorySlot>,
    currentDisplayValue: String?,
    onSaveNewSlot: (name: String, value: String, description: String) -> Unit,
    onInsertSlotValue: (MemorySlot) -> Unit,
    onAdjustSlot: (MemorySlot, Boolean) -> Unit,
    onRenameSlot: (Long, String, String) -> Unit,
    onDeleteSlot: (MemorySlot) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = PrismTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<MemorySlot?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.displayCardSurface,
        contentColor = colors.keyNumberContent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 280.dp, max = 540.dp)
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
                        imageVector = Icons.Rounded.Bookmarks,
                        contentDescription = null,
                        tint = colors.keyOperatorContent
                    )
                    Text(
                        text = "Memory Vault",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.keyNumberContent
                    )
                }

                Button(
                    onClick = { showCreateDialog = true },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Save slot", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Store named values like Tax, Rate, or Budget and reuse them in any formula.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.subtleText
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (slots.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Your memory vault is empty.\nTap \"Save slot\" to store a memorable number.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.subtleText
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(slots, key = { it.id }) { slot ->
                        MemorySlotCard(
                            slot = slot,
                            canAdjust = !currentDisplayValue.isNullOrEmpty(),
                            onInsert = { onInsertSlotValue(slot) },
                            onAdd = { onAdjustSlot(slot, true) },
                            onSubtract = { onAdjustSlot(slot, false) },
                            onEdit = { editingSlot = slot },
                            onDelete = { onDeleteSlot(slot) }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        SaveMemorySlotDialog(
            initialName = "M${slots.size + 1}",
            initialValue = currentDisplayValue ?: "0",
            initialDescription = "",
            dialogTitle = "Save to Memory Vault",
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, value, desc ->
                onSaveNewSlot(name, value, desc)
                showCreateDialog = false
            }
        )
    }

    editingSlot?.let { target ->
        SaveMemorySlotDialog(
            initialName = target.name,
            initialValue = target.value,
            initialDescription = target.description,
            dialogTitle = "Edit memory slot",
            showValueField = false,
            onDismiss = { editingSlot = null },
            onConfirm = { name, _, desc ->
                onRenameSlot(target.id, name, desc)
                editingSlot = null
            }
        )
    }
}

@Composable
private fun MemorySlotCard(
    slot: MemorySlot,
    canAdjust: Boolean,
    onInsert: () -> Unit,
    onAdd: () -> Unit,
    onSubtract: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = PrismTheme.colors
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.keyNumberBg)
            .border(0.75.dp, colors.displayBorder, shape)
            .clickable(onClick = onInsert)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = slot.name,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = colors.keyOperatorContent,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (slot.description.isNotBlank()) {
                    Text(
                        text = slot.description,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = colors.subtleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Rename", tint = colors.subtleText, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = colors.subtleText, modifier = Modifier.size(17.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = slot.value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.keyNumberContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(colors.keyScientificBg)
                        .clickable(enabled = canAdjust, onClick = onSubtract),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Subtract current value",
                        tint = if (canAdjust) colors.keyScientificContent else colors.subtleText.copy(alpha = 0.35f),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(colors.keyScientificBg)
                        .clickable(enabled = canAdjust, onClick = onAdd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add current value",
                        tint = if (canAdjust) colors.keyScientificContent else colors.subtleText.copy(alpha = 0.35f),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.activeChipBg)
                        .clickable(onClick = onInsert)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Use",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.activeChipContent
                    )
                }
            }
        }
    }
}

@Composable
private fun SaveMemorySlotDialog(
    initialName: String,
    initialValue: String,
    initialDescription: String,
    dialogTitle: String,
    showValueField: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var value by remember { mutableStateOf(initialValue) }
    var description by remember { mutableStateOf(initialDescription) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Slot name (e.g. Tax, Rent)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (showValueField) {
                    OutlinedTextField(
                        value = value,
                        onValueChange = { value = it },
                        label = { Text("Value") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Optional note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, value, description) }) {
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
