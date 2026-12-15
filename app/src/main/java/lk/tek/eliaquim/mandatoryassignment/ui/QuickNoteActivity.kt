package lk.tek.eliaquim.mandatoryassignment.ui

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import lk.tek.eliaquim.mandatoryassignment.data.local.TareaLocalDataSource
import lk.tek.eliaquim.mandatoryassignment.data.model.Tarea
import lk.tek.eliaquim.mandatoryassignment.notification.NotificationHelper
import lk.tek.eliaquim.mandatoryassignment.ui.theme.MandatoryAssignmentTheme
import lk.tek.eliaquim.mandatoryassignment.widget.TareaWidget
import java.util.UUID

class QuickNoteActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.9).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        setContent {
            MandatoryAssignmentTheme {
                var texto by remember { mutableStateOf("") }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    tonalElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Nota rápida",
                            style = MaterialTheme.typography.titleMedium
                        )

                        OutlinedTextField(
                            value = texto,
                            onValueChange = { texto = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Escribe tu tarea...") },
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { finish() }) {
                                Text("Cancelar")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { guardarTarea(texto) },
                                enabled = texto.isNotBlank()
                            ) {
                                Text("Guardar")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun guardarTarea(texto: String) {
        val limpio = texto.trim()
        if (limpio.isEmpty()) return

        val local = TareaLocalDataSource(applicationContext)
        val lista = local.obtenerTareas() + Tarea(
            id = UUID.randomUUID().toString(),
            texto = limpio
        )
        local.guardarTareas(lista)

        val pendientes = lista.filter { !it.completada }
        NotificationHelper.actualizarNotificacionTareas(
            context = applicationContext,
            tareasPendientes = pendientes,
            alertar = true
        )

        lifecycleScope.launch {
            TareaWidget().updateAll(applicationContext)
        }

        finish()
    }
}