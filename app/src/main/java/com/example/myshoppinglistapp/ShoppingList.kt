package com.example.myshoppinglistapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


data class ShoppingItem(
    val id: Int,
    var name: String,
    var quantity: Int,
    var isEditing: Boolean = false
)

@Composable
fun ShoppingList(modifier: Modifier = Modifier) {
    var shoppingItems by remember { mutableStateOf(listOf<ShoppingItem>()) }
    var showDialog by remember { mutableStateOf(false) }
    var itemName by remember { mutableStateOf("") }
    var itemQuantity by remember { mutableStateOf("1") }

    val onDismissRequest = { showDialog = false }
    val onConfirmation = {
        if (itemName.isNotBlank() && itemQuantity.isNotBlank()) {
            val newItem = ShoppingItem(
                id = shoppingItems.size + 1,
                name = itemName,
                quantity = itemQuantity.toIntOrNull() ?: 1
            )
            shoppingItems = shoppingItems + newItem
            showDialog = false
            itemName = ""
            itemQuantity = "1"
        }
    }
    val onEditClick: (Int) -> Unit = { id ->
        shoppingItems = shoppingItems.map { item ->
            if (item.id == id) item.copy(isEditing = true) else item
        }
    }
    val onDeleteClick: (Int) -> Unit = { id ->
        shoppingItems = shoppingItems.filterNot { item ->
            item.id == id
        }
    }
    val onSave: (ShoppingItem) -> Unit = { editedItem ->
        shoppingItems = shoppingItems.map { item ->
            if (item.id == editedItem.id) editedItem else item
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = {
                showDialog = true
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Add item")
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(shoppingItems) {
                if (it.isEditing) {
                    ShoppingItemEditor(
                        item = it,
                        onSave = onSave
                    )
                } else {
                    ShoppingListItem(
                        item = it,
                        onEditClick = onEditClick,
                        onDeleteClick = onDeleteClick
                    )
                }
            }
        }
    }

    when {
        showDialog -> {
            AlertDialog(
                title = {
                    Text("Add Shopping Item")
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedTextField(
                            value = itemName,
                            onValueChange = { itemName = it },
                            singleLine = true,
                            placeholder = { Text("Item Name") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = itemQuantity,
                            onValueChange = { itemQuantity = it },
                            singleLine = true,
                            placeholder = { Text("Quantity") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
                onDismissRequest = {
                    onDismissRequest()
                },
                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(onClick = {
                            onConfirmation()
                        }, modifier = Modifier.width(100.dp)) {
                            Text("Add")
                        }
                        Button(onClick = {
                            onDismissRequest()
                        }, modifier = Modifier.width(100.dp)) {
                            Text("Cancel")
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun ShoppingListItem(
    item: ShoppingItem,
    onEditClick: (Int) -> Unit,
    onDeleteClick: (Int) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                border = BorderStroke(2.dp, Color.LightGray),
                shape = RoundedCornerShape(20)
            )
    ) {
        Row {
            Text(item.name, modifier = Modifier.padding(8.dp))
            Text("Qty: ${item.quantity}", modifier = Modifier.padding(8.dp))
        }
        Row {
            IconButton(
                onClick = { onEditClick(item.id) }
            ) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit")
            }
            IconButton(
                onClick = { onDeleteClick(item.id) }
            ) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}

@Composable
fun ShoppingItemEditor(item: ShoppingItem, onSave: (ShoppingItem) -> Unit) {
    var itemName by remember { mutableStateOf(item.name) }
    var itemQuantity by remember { mutableStateOf(item.quantity.toString()) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Absolute.SpaceBetween
    ) {
        OutlinedTextField(
            value = itemName,
            onValueChange = { itemName = it },
            singleLine = true,
            modifier = Modifier.width(180.dp),
        )
        OutlinedTextField(
            value = itemQuantity,
            onValueChange = { itemQuantity = it },
            singleLine = true,
            modifier = Modifier.width(80.dp),
        )
        Button(onClick = {
            onSave(
                item.copy(
                    name = itemName,
                    quantity = itemQuantity.toIntOrNull() ?: 1,
                    isEditing = false
                )
            )
        }) {
            Text("Save")
        }
    }
}