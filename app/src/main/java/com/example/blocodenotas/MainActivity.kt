package com.example.blocodenotas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.blocodenotas.ui.theme.BlocoDeNotasTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.room.Room
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BlocoDeNotasTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    var anotacao by remember { mutableStateOf("") }
    var titulo by remember { mutableStateOf("") }
    val notas = remember { mutableStateListOf<String>() }
    val notasDoBanco = remember { mutableStateListOf<Nota>() }
    var indiceEdicao by remember { mutableStateOf<Int?>(null) }
    var idEdicao by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    val context = LocalContext.current

    val banco = remember {
        Room.databaseBuilder(
            context.applicationContext,
            NotaDatabase::class.java,
            "bloco_de_notas"
        ).build()
    }
    val notaDao = remember(banco) { banco.notaDao() }

    suspend fun atualizarLista() {
        val notasSalvas = notaDao.listarTodas()

        notas.clear()
        notasDoBanco.clear()
        notasDoBanco.addAll(notasSalvas)

        notas.addAll(
            notasSalvas.map { nota ->
                nota.titulo + " - " + nota.conteudo + " - " +
                        if (nota.concluida) "Feito" else "Pendente"
            }
        )
    }

    LaunchedEffect(notaDao) {
        atualizarLista()
    }

    Column(modifier = modifier) {
        Text(
            text = "Bem-vindo ao Bloco de Notas"
        )
        Text(
            text = "Titulo"
        )
        BasicTextField(
            value = titulo,
            onValueChange = { titulo = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.LightGray)

        )
        Spacer(modifier = Modifier.height(16.dp))

        BasicTextField(
            value = anotacao,
            onValueChange = { anotacao = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(Color.LightGray)
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val tituloParaSalvar = titulo
                val anotacaoParaSalvar = anotacao

                if (indiceEdicao == null) {
                    scope.launch {
                        notaDao.inserir(
                            Nota(
                                titulo = tituloParaSalvar,
                                conteudo = anotacaoParaSalvar,
                                concluida = false
                            )
                        )
                        atualizarLista()
                    }
                } else {
                    val indice = indiceEdicao!!
                    val status = notas[indice].substringAfterLast(" - ")

                    val id = idEdicao
                    if (id != null) {
                        scope.launch {
                            notaDao.atualizar(
                                Nota(
                                    id = id,
                                    titulo = tituloParaSalvar,
                                    conteudo = anotacaoParaSalvar,
                                    concluida = status == "Feito"
                                )
                            )
                            atualizarLista()
                        }
                    }
                    indiceEdicao = null
                    idEdicao = null
                }


                titulo = ""
                anotacao = ""
            }
        ) {
            Text("Salvar Nota")
        }
        notas.forEachIndexed { indice, nota ->
            Text(text = nota.replace("-", "\n"))

            Button(onClick = {
                val notaAtual = notasDoBanco.getOrNull(indice)

                if (notaAtual != null) {
                    scope.launch {
                        notaDao.atualizar(
                            notaAtual.copy(
                                concluida = !notaAtual.concluida
                            )
                        )
                        atualizarLista()
                    }
                }
            }) {
                Text(
                    if (nota.endsWith("- Pendente"))
                        "Marcar como feito"
                    else
                        "Voltar para pendente"
                )

            }
            Button(onClick = {
                indiceEdicao = indice
                idEdicao = notasDoBanco.getOrNull(indice)?.id

                val notaSelecionada = notasDoBanco.getOrNull(indice)

                if (notaSelecionada != null) {
                    titulo = notaSelecionada.titulo
                    anotacao = notaSelecionada.conteudo
                }
            }) {
                Text("Editar")
            }


            IconButton(onClick = {
                val notaParaExcluir = notasDoBanco.getOrNull(indice)

                if (notaParaExcluir != null) {
                    scope.launch {
                        notaDao.excluir(notaParaExcluir)
                        atualizarLista()
                    }
                }
            }) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Excluir nota"
                )

            }

        }
    }

}
@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BlocoDeNotasTheme {
        Greeting("Android")
    }
}
