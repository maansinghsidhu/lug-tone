package com.northfield.lugtone.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.lugtone.MainActivity
import com.northfield.lugtone.R
import com.northfield.lugtone.data.local.LugToneDatabase
import com.northfield.lugtone.data.repository.KitRepository
import java.util.Locale
import kotlinx.coroutines.flow.first

class LugToneGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = LugToneDatabase.getInstance(context)
        val repo = KitRepository(db.lugToneDao())
        repo.ensureDefaultKitSeeded()
        val kits = repo.kitsFlow.first()
        val activeKit = kits.firstOrNull()

        provideContent {
            GlanceTheme {
                WidgetContent(
                    context = context,
                    kitName = activeKit?.name ?: "Studio Maple 5-Piece",
                    venue = activeKit?.venue ?: "Room A",
                    shellSummaries = activeKit?.shells?.take(3)?.map { s ->
                        "${s.name}: ${String.format(Locale.US, "%.0f", s.batterTargetHz)}Hz"
                    } ?: listOf("14\" Snare: 215Hz", "12\" Tom: 148Hz", "22\" Kick: 62Hz"),
                )
            }
        }
    }

    @Composable
    private fun WidgetContent(
        context: Context,
        kitName: String,
        venue: String,
        shellSummaries: List<String>,
    ) {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .padding(12.dp)
                .clickable(actionStartActivity(launchIntent)),
            verticalAlignment = Alignment.Top,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = context.getString(R.string.widget_title_format, kitName, venue),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            shellSummaries.forEach { summary ->
                Text(
                    text = summary,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 12.sp,
                    ),
                    maxLines = 1,
                )
            }
            Spacer(modifier = GlanceModifier.height(8.dp))
            Text(
                text = context.getString(R.string.widget_open_tuner),
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}
