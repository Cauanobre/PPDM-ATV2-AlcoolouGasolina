package com.mobileufc.alcoolougasolina.view

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mobileufc.alcoolougasolina.R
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
                text = stringResource(id = R.string.titulo_lista, postos.size),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (postos.isEmpty()) {
                Text(stringResource(id = R.string.nenhum_posto))
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(postos, key = { it.id }) { posto ->
                        var expandido by remember { mutableStateOf(false) }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandido = !expandido },
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                // Parte visível do Card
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
                                        Text(
                                            text = stringResource(
                                                id = R.string.lista_precos,
                                                posto.precoAlcool.toString(),
                                                posto.precoGasolina.toString()
                                            )
                                        )
                                    }
                                    Text(
                                        text = if (expandido) "▲" else "▼",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                // Detalhes e Ações (Mostra quando clicado)
                                AnimatedVisibility(visible = expandido) {
                                    Column(modifier = Modifier.padding(top = 16.dp)) {
                                        HorizontalDivider()
                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = stringResource(id = R.string.cadastrado_em, posto.dataCadastro),
                                            style = MaterialTheme.typography.bodySmall
                                        )

                                        posto.coordenadas?.let { coord ->
                                            Text(
                                                text = stringResource(id = R.string.localizacao_lat_lng, coord.latitude.toString(), coord.longitude.toString()),
                                                style = MaterialTheme.typography.bodySmall
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))
                                            OutlinedButton(
                                                onClick = {
                                                    val gmmIntentUri = Uri.parse("geo:${coord.latitude},${coord.longitude}?q=${coord.latitude},${coord.longitude}(${posto.nome})")
                                                    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                                    context.startActivity(mapIntent)
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(stringResource(id = R.string.ver_mapa))
                                            }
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
                                                Icon(Icons.Filled.Edit, contentDescription = stringResource(id = R.string.editar), modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(stringResource(id = R.string.editar))
                                            }

                                            Button(
                                                onClick = {
                                                    repository.excluirPosto(posto.id)
                                                    postos = repository.listarPostos()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                            ) {
                                                Icon(Icons.Filled.Delete, contentDescription = stringResource(id = R.string.excluir), modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(stringResource(id = R.string.excluir))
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