package com.example.frutasapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.frutasapp.data.Fruta
import com.example.frutasapp.viewmodel.FrutaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioFrutaScreen(
    frutaId: Int?,
    viewModel: FrutaViewModel,
    onNavigateBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var previewUrl by remember { mutableStateOf("") }

    var nombreError by remember { mutableStateOf<String?>(null) }
    var descripcionError by remember { mutableStateOf<String?>(null) }
    var urlError by remember { mutableStateOf<String?>(null) }

    val esEdicion = frutaId != null
    val titulo = if (esEdicion) "Editar Fruta" else "Agregar Fruta"

    // Cargar datos si es edición
    LaunchedEffect(frutaId) {
        if (frutaId != null) {
            val fruta = viewModel.getFrutaById(frutaId)
            fruta?.let {
                nombre = it.nombre
                descripcion = it.descripcion
                imageUrl = it.imageUrl
                previewUrl = it.imageUrl
            }
        }
    }

    fun validar(): Boolean {
        var valido = true
        nombreError = if (nombre.isBlank()) { valido = false; "El nombre es obligatorio" } else null
        descripcionError = if (descripcion.isBlank()) { valido = false; "La descripción es obligatoria" } else null
        urlError = if (imageUrl.isBlank()) {
            valido = false; "La URL de imagen es obligatoria"
        } else if (!imageUrl.startsWith("http")) {
            valido = false; "Ingresa una URL válida (http/https)"
        } else null
        return valido
    }

    fun guardar() {
        if (!validar()) return
        coroutineScope.launch {
            val fruta = Fruta(
                id = frutaId ?: 0,
                nombre = nombre.trim(),
                descripcion = descripcion.trim(),
                imageUrl = imageUrl.trim()
            )
            if (esEdicion) viewModel.updateFruta(fruta) else viewModel.insertFruta(fruta)
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { guardar() },
                icon = { Icon(Icons.Default.Check, contentDescription = null) },
                text = { Text(if (esEdicion) "Actualizar" else "Guardar") },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Preview de imagen
            if (previewUrl.isNotBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    AsyncImage(
                        model = previewUrl,
                        contentDescription = "Vista previa",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.BrokenImage,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                "Vista previa de imagen",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }

            // Campo Nombre
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it; nombreError = null },
                label = { Text("Nombre de la fruta") },
                modifier = Modifier.fillMaxWidth(),
                isError = nombreError != null,
                supportingText = { nombreError?.let { Text(it) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Campo Descripción
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it; descripcionError = null },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                isError = descripcionError != null,
                supportingText = { descripcionError?.let { Text(it) } },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp)
            )

            // Campo URL de imagen
            OutlinedTextField(
                value = imageUrl,
                onValueChange = {
                    imageUrl = it
                    urlError = null
                    // Actualizar preview solo cuando la URL cambia y es válida
                    if (it.startsWith("http")) previewUrl = it else previewUrl = ""
                },
                label = { Text("URL de la fotografía") },
                placeholder = { Text("https://ejemplo.com/imagen.jpg") },
                modifier = Modifier.fillMaxWidth(),
                isError = urlError != null,
                supportingText = { urlError?.let { Text(it) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
