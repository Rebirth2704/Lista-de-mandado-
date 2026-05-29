package com.example.listmandado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.listmandado.ui.theme.ListMandadoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ListMandadoTheme {
                ShoppingApp()
            }
        }
    }
}

@Composable
fun ShoppingApp(viewModel: ShoppingViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "catalog") {
        composable("catalog") {
            CatalogScreen(
                viewModel = viewModel,
                onNavigateToFilter = { navController.navigate("filter") }
            )
        }
        composable("filter") {
            FilterScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(viewModel: ShoppingViewModel, onNavigateToFilter: () -> Unit) {
    var newItemName by remember { mutableStateOf("") }
    var newItemQuantity by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Catálogo de Artículos") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newItemName,
                    onValueChange = { newItemName = it },
                    label = { Text("Artículo") },
                    modifier = Modifier.weight(1.5f)
                )
                OutlinedTextField(
                    value = newItemQuantity,
                    onValueChange = { newItemQuantity = it },
                    label = { Text("Cant.") },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                )
                Button(onClick = {
                    viewModel.addItem(newItemName, newItemQuantity)
                    newItemName = ""
                    newItemQuantity = ""
                }) {
                    Text("Agregar")
                }
            }

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(viewModel.items) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isSelectedForPurchase,
                            onCheckedChange = { viewModel.toggleSelection(item) }
                        )
                        Text(
                            text = if (item.quantity.isNotBlank()) "${item.name} (${item.quantity})" else item.name,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { viewModel.removeItem(item) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        }
                    }
                }
            }
            
            Button(
                onClick = onNavigateToFilter,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Ir a lista de compra (Filtrar)")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(viewModel: ShoppingViewModel, onBack: () -> Unit) {
    var showOnlyMissing by remember { mutableStateOf(false) }
    val selectedItems = viewModel.getSelectedItems()
    val filteredItems = if (showOnlyMissing) {
        selectedItems.filter { !it.isBought }
    } else {
        selectedItems
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Lista de Compra") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Ver solo faltantes")
                Switch(
                    checked = showOnlyMissing,
                    onCheckedChange = { showOnlyMissing = it }
                )
            }

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(filteredItems) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isBought,
                            onCheckedChange = { viewModel.toggleBought(item) }
                        )
                        Text(
                            text = if (item.quantity.isNotBlank()) "${item.name} (${item.quantity})" else item.name,
                            modifier = Modifier.weight(1f),
                            style = if (item.isBought) {
                                MaterialTheme.typography.bodyLarge.copy(
                                    textDecoration = TextDecoration.LineThrough,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            } else {
                                MaterialTheme.typography.bodyLarge
                            }
                        )
                    }
                }
            }

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Volver al Catálogo")
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun CatalogPreview() {
    ListMandadoTheme {
        CatalogScreen(viewModel = ShoppingViewModel(), onNavigateToFilter = {})
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun FilterPreview() {
    ListMandadoTheme {
        FilterScreen(viewModel = ShoppingViewModel(), onBack = {})
    }
}
