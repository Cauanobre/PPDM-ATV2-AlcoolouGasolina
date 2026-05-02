package com.mobileufc.alcoolougasolina.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mobileufc.alcoolougasolina.repository.PostoRepository

@Composable
fun List(navController: NavHostController) {
    val context = LocalContext.current
    val repository = remember { PostoRepository(context) }
    var postos by remember { mutableStateOf(repository.listarPostos()) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Meus Postos Salvos (${postos.size}/10)",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (postos.isEmpty()) {
                Text("Nenhum posto salvo ainda.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(postos, key = { it.id }) { posto ->
                        // Variável para controlar se o card está aberto ou fechadof
                        var expandido by remember { mutableStateOf(false) }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandido = !expandido }, // Clicar expande ou contrai
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                // Informações Principais
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = posto.nome,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(text = "A: R$ ${posto.precoAlcool} | G: R$ ${posto.precoGasolina}")
                                    }
                                    Text(
                                        text = if (expandido) "▲" else "▼",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                // Informações Adicionais
                                AnimatedVisibility(visible = expandido) {
                                    Column(modifier = Modifier.padding(top = 16.dp)) {
                                        HorizontalDivider()
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Cadastrado em: ${posto.dataCadastro}",
                                            style = MaterialTheme.typography.bodySmall
                                        )

                                        posto.coordenadas?.let {
                                            Text(
                                                text = "Localização: Lat ${it.latitude}, Lng ${it.longitude}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    navController.navigate("Principal?postoId=${posto.id}")
                                                },
                                                modifier = Modifier.padding(end = 8.dp)
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = "Editar", modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Editar")
                                            }

                                            Button(
                                                onClick = {
                                                    repository.excluirPosto(posto.id)
                                                    postos = repository.listarPostos()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                            ) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Excluir", modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Excluir")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}