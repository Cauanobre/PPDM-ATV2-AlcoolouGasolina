package com.mobileufc.alcoolougasolina.view

import android.widget.Toast
import java.util.Locale
import java.util.Date
import java.text.SimpleDateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mobileufc.alcoolougasolina.repository.PostoRepository
import com.mobileufc.alcoolougasolina.model.Coordenadas
import com.mobileufc.alcoolougasolina.model.Posto
import java.util.UUID

@Composable
fun AlcoolouGasolina(navController: NavHostController, idParaEdicao: String? = null) {
    var alcool by remember { mutableStateOf("") }
    var gasolina by remember { mutableStateOf("") }
    var nomeDoPosto by remember { mutableStateOf("") }
    var estadoChecado by remember { mutableStateOf(true) }
    var textoResultado by remember { mutableStateOf("Vamos Calcular?") }
    val context = LocalContext.current
    val repository = remember { PostoRepository(context) }

    LaunchedEffect(idParaEdicao) {
        if (idParaEdicao != null) {
            val posto = repository.buscarPostoPorId(idParaEdicao)
            posto?.let {
                alcool = it.precoAlcool.toString()
                gasolina = it.precoGasolina.toString()
                nomeDoPosto = it.nome
            }
        }
    }
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .wrapContentSize(Alignment.Center)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = alcool,
                onValueChange = { alcool = it },
                label = { Text("Preço do Álcool (R$)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = gasolina,
                onValueChange = { gasolina = it },
                label = { Text("Preço da Gasolina (R$)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = nomeDoPosto,
                onValueChange = { nomeDoPosto = it },
                label = { Text("Nome do Posto (Opcional)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "75%",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Switch(
                    modifier = Modifier.semantics { contentDescription = "Demo with icon" },
                    checked = estadoChecado,
                    onCheckedChange = { estadoChecado = it },
                    thumbContent = {
                        if (estadoChecado) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize)
                            )
                        }
                    }
                )
            }

            Button(
                onClick = {
                    val precoAlcool = alcool.toDoubleOrNull()
                    val precoGasolina = gasolina.toDoubleOrNull()

                    if (precoAlcool != null && precoGasolina != null && precoGasolina > 0) {

                        val rendimento = if (estadoChecado) 0.75 else 0.70
                        val razao = precoAlcool / precoGasolina

                        val melhorOpcao = if (razao <= rendimento) {
                            "Melhor utilizar Álcool"
                        } else {
                            "Melhor utilizar Gasolina"
                        }

                        if (nomeDoPosto.isNotBlank()) {
                            textoResultado = "$melhorOpcao no posto $nomeDoPosto!"
                        } else {
                            textoResultado = melhorOpcao
                        }
                    } else {
                        textoResultado = "Por favor, insira valores numéricos válidos."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Calcular")
            }

            Text(
                text = textoResultado,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                FloatingActionButton(
                    onClick = {
                        val pAlcool = alcool.toDoubleOrNull() ?: 0.0
                        val pGasolina = gasolina.toDoubleOrNull() ?: 0.0

                        if (nomeDoPosto.isNotBlank()) {
                            // Gera a data atual no formato DD/MM/AAAA HH:mm
                            val dataAtual = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

                            val novoPosto = Posto(
                                id = idParaEdicao ?: UUID.randomUUID().toString(),
                                nome = nomeDoPosto,
                                precoAlcool = pAlcool,
                                precoGasolina = pGasolina,
                                coordenadas = Coordenadas(-3.74, -38.57),
                                dataCadastro = dataAtual
                            )

                            val salvoComSucesso = repository.salvarPosto(novoPosto)

                            if (salvoComSucesso) {
                                navController.navigate("ListaDePostos")
                            } else {
                                Toast.makeText(context, "Limite de 10 postos alcançado!", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                ) {
                    Icon(Icons.Filled.Add, "Salvar Posto e Ver Lista")
                }
            }
        }
    }
}