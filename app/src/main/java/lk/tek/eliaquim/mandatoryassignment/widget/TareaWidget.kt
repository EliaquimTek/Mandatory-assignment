package lk.tek.eliaquim.mandatoryassignment.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import lk.tek.eliaquim.mandatoryassignment.data.local.TareaLocalDataSource
import lk.tek.eliaquim.mandatoryassignment.ui.QuickNoteActivity

class TareaWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val pendientes = TareaLocalDataSource(context)
            .obtenerTareas()
            .filter { !it.completada }

        val resumen = when {
            pendientes.isEmpty() -> "Toca para escribir una nota rápida"
            pendientes.size == 1 -> pendientes.first().texto
            else -> "${pendientes.first().texto} (+${pendientes.size - 1} más)"
        }

        provideContent {
            val intent = Intent(context, QuickNoteActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(Color.White))
                    .padding(12.dp)
                    .clickable(actionStartActivity(intent)),
                verticalAlignment = Alignment.Vertical.CenterVertically,
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally
            ) {
                Text(
                    text = "📝 Nota rápida",
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        color = ColorProvider(Color.Black)
                    )
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = resumen,
                    style = TextStyle(color = ColorProvider(Color.DarkGray)),
                    maxLines = 2
                )
            }
        }
    }
}