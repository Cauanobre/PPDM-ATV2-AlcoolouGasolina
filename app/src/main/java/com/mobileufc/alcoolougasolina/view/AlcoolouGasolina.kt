package com.mobileufc.alcoolougasolina.view

import android.Manifest
import com.mobileufc.alcoolougasolina.R
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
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
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.res.stringResource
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

    val context = LocalContext.current
    val repository = remember { PostoRepository(context) }
    var alcool by remember { mutableStateOf("") }
    var gasolina by remember { mutableStateOf("") }
    var nomeDoPosto by remember { mutableStateOf("") }
    var estadoChecado by remember { mutableStateOf(true) }
    var textoResultado by remember { mutableStateOf(context.getString(R.string.vamos_calcular))}
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val permissaoConcedida = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (permissaoConcedida) {
            // Se o usuário permitiu, tentamos pegar a última localização conhecida
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        latitude = location.latitude
                        longitude = location.longitude
                    }
                }
            } catch (e: SecurityException) {

            }
        }
    }

    LaunchedEffect(Unit) {
        val temPermissao = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (temPermissao) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude
                }
            }
        } else {
            // Se não tem, pede a permissão
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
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
                label = { Text(stringResource(R.string.preco_alcool)) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = gasolina,
                onValueChange = { gasolina = it },
                label = { Text(stringResource(id = R.string.preco_gasolina)) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = nomeDoPosto,
                onValueChange = { nomeDoPosto = it },
                label = { Text(stringResource(id = R.string.nome_posto)) },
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
                    modifier = Modifier.semantics { contentDescription = "Rendimento" },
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
                        val msgAlcool = context.getString(R.string.melhor_alcool)
                        val msgGasolina = context.getString(R.string.melhor_gasolina)
                        val msgNoPosto = context.getString(R.string.no_posto)

                        val melhorOpcao = if (razao <= rendimento) msgAlcool else msgGasolina

                        if (nomeDoPosto.isNotBlank()) {
                            textoResultado = "$melhorOpcao $msgNoPosto $nomeDoPosto!"
                        } else {
                            textoResultado = melhorOpcao
                        }
                    } else {
                        textoResultado = context.getString(R.string.valores_invalidos)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(id = R.string.calcular))
            }

            Button(
                onClick = { navController.navigate("ListaDePostos") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text(stringResource(id = R.string.ver_postos))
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

                            val coord = if (latitude != null && longitude != null) {
                                Coordenadas(latitude!!, longitude!!)
                            } else {
                                null // Salva nulo se não conseguiu pegar a localização
                            }

                            val novoPosto = Posto(
                                id = idParaEdicao ?: UUID.randomUUID().toString(),
                                nome = nomeDoPosto,
                                precoAlcool = pAlcool,
                                precoGasolina = pGasolina,
                                coordenadas = coord,
                                dataCadastro = dataAtual
                            )

                            val salvoComSucesso = repository.salvarPosto(novoPosto)

                            if (salvoComSucesso) {
                                navController.navigate("ListaDePostos")
                            } else {
                                Toast.makeText(context, context.getString(R.string.limite_alcancado), Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                ) {
                    Icon(Icons.Filled.Add, stringResource(id = R.string.salvar_posto))
                }
            }
        }
    }
}