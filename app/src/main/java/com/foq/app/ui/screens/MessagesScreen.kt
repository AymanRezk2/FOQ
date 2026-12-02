package com.foq.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.foq.app.R
import com.foq.app.WarningActivity
import com.foq.app.data.*
import com.foq.app.ui.components.*
import com.foq.app.ui.theme.FoqColors
import com.foq.app.ui.theme.FoqDimens

private val editable = listOf(
    MsgCategory.FIRST_WARNING, MsgCategory.SECOND_WARNING, MsgCategory.THIRD_WARNING, MsgCategory.SUCCESS, MsgCategory.DAILY,
)

@Composable
fun MessagesScreen() {
    val ctx = LocalContext.current
    val s by FoqStore.settings.collectAsState()
    var text by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf(MsgCategory.FIRST_WARNING) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = FoqDimens.Gutter, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(FoqDimens.Gap),
    ) {
        ScreenHeader(stringResource(R.string.msgs_title), subtitle = stringResource(R.string.msgs_subtitle))

        FoqCard(color = FoqColors.SunSoft) {
            val shape = RoundedCornerShape(16.dp)
            Box(
                Modifier.fillMaxWidth().clip(shape).background(FoqColors.Paper).border(FoqDimens.Stroke, FoqColors.Ink, shape).padding(14.dp),
            ) {
                if (text.isEmpty()) Text(stringResource(R.string.msgs_hint), style = MaterialTheme.typography.bodyLarge, color = FoqColors.InkFaint)
                BasicTextField(
                    value = text, onValueChange = { text = it.take(120) },
                    textStyle = MaterialTheme.typography.bodyLarge, cursorBrush = SolidColor(FoqColors.Ink),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.msgs_shows_in), style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(6.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                editable.forEach { c -> FoqChip(stringResource(c.labelRes), cat == c, { cat = c }, selectedColor = FoqColors.Lavender) }
            }
            Spacer(Modifier.height(12.dp))
            FoqButton(stringResource(R.string.msgs_add), {
                val t = text.trim()
                if (t.isNotEmpty()) {
                    FoqStore.update { it.copy(customMessages = it.customMessages + CustomMessage(System.currentTimeMillis(), t, cat)) }
                    text = ""
                }
            }, Modifier.fillMaxWidth(), enabled = text.isNotBlank())
        }

        SectionHeader(stringResource(R.string.msgs_mine))
        if (s.customMessages.isEmpty()) {
            MessageCard(stringResource(R.string.msgs_empty), color = FoqColors.Paper, mood = MascotMood.Sleepy)
        } else {
            s.customMessages.reversed().forEach { m ->
                MessageCard(
                    m.text, color = FoqColors.LavenderSoft, tag = stringResource(m.category.labelRes),
                    trailing = {
                        Text(
                            stringResource(R.string.msgs_delete), style = MaterialTheme.typography.labelSmall, color = FoqColors.Coral,
                            modifier = Modifier.clickable { FoqStore.update { st -> st.copy(customMessages = st.customMessages - m) } }.padding(8.dp),
                        )
                    },
                )
            }
        }

        FoqButton(stringResource(R.string.msgs_test), {
            val msg = MessageEngine(ctx).warning(1, formatDuration(ctx, 10 * 60_000L))
            ctx.startActivity(
                Intent(ctx, WarningActivity::class.java).putExtra("preview", true).putExtra("msg", msg)
                    .putExtra("level", 1).putExtra("sessionMs", 10 * 60_000L)
            )
        }, Modifier.fillMaxWidth(), FoqButtonStyle.Secondary)

        SectionHeader(stringResource(R.string.msgs_builtin))
        listOf(
            R.array.msg_first to MascotMood.Happy, R.array.msg_second to MascotMood.Cheeky,
            R.array.msg_third to MascotMood.Worried, R.array.msg_success to MascotMood.Celebrate,
        ).forEach { (arr, mood) ->
            MessageCard(stringArrayResource(arr).first(), color = FoqColors.Paper, mood = mood)
        }
        Spacer(Modifier.height(4.dp))
    }
}
