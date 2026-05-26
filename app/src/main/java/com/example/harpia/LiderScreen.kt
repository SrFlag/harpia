package com.example.plataformainovacao

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiderScreen() {
    var orientacaoEstrategica by remember { mutableStateOf("") }
    var roiGlobal by remember { mutableStateOf("Carregando...") }
    var projetosAtivos by remember { mutableStateOf("-") }

    val db = remember { Firebase.firestore }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        db.collection("estrategia").document("diretriz")
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    orientacaoEstrategica = document.getString("texto") ?: ""
                }
            }

        db.collection("dashboard").document("resumo")
            .addSnapshotListener { snapshot, erro ->
                if (erro != null || snapshot == null || !snapshot.exists()) {
                    roiGlobal = "0%"
                    projetosAtivos = "0"
                    return@addSnapshotListener
                }
                roiGlobal = snapshot.getString("roiGlobal") ?: "0%"
                projetosAtivos = snapshot.getLong("projetosAtivos")?.toString() ?: "0"
            }
    }

    val resultadosProjetos = listOf(
        Triple("Redução de uso de papel", "Concluído", "ROI: 120% | Economia: R$ 15.000"),
        Triple("Otimização de Frota", "Concluído", "ROI: 85% | Economia: R$ 45.000")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Painel da Liderança") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(text = "Visão Geral", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("ROI Global", style = MaterialTheme.typography.labelMedium)
                            Text(roiGlobal, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Projetos Ativos", style = MaterialTheme.typography.labelMedium)
                            Text(projetosAtivos, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text(text = "Gestão Estratégica", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = orientacaoEstrategica,
                            onValueChange = { orientacaoEstrategica = it },
                            label = { Text("Diretriz Atual") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val dados = hashMapOf("texto" to orientacaoEstrategica)
                                db.collection("estrategia").document("diretriz")
                                    .set(dados)
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Diretriz salva com sucesso!", Toast.LENGTH_SHORT).show()
                                    }
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Atualizar Diretriz")
                        }
                    }
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text(text = "Resultados por Projeto", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            items(resultadosProjetos) { projeto ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = projeto.first, fontWeight = FontWeight.Bold)
                            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                Text(text = projeto.second, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = projeto.third, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LiderScreenPreview() {
    LiderScreen()
}