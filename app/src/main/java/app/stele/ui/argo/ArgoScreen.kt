package app.stele.ui.argo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.stele.container
import app.stele.domain.Argo
import app.stele.ui.Field
import app.stele.ui.Go
import app.stele.ui.T
import app.stele.ui.components.Bar
import app.stele.ui.components.SectionTitle
import app.stele.ui.components.TopBar
import app.stele.ui.components.UCard
import app.stele.ui.components.UTextField
import app.stele.ui.theme.U
import app.stele.ui.theme.UType
import java.time.LocalTime

private fun ru(c: android.content.Context) = T.locale(c).language == "ru"
private fun tr(c: android.content.Context, ru: String, en: String) = if (ru(c)) ru else en

/** The dog's name: his own, or Argo – Odysseus' dog, who waited twenty years and knew him first. */
fun dogName(c: android.content.Context, field: Field) = field.settings.dogName.ifBlank { tr(c, "Арго", "Argo") }

private fun rank(c: android.content.Context, stage: Int) = when (stage) {
    0 -> tr(c, "Щенок", "Puppy")
    1 -> tr(c, "Помощник", "Helper")
    2 -> tr(c, "Нюхач", "Sniffer")
    else -> tr(c, "Хранитель раскопа", "Keeper of the dig")
}

/** The dog on a patch of sand: his stage, or asleep at night. */
@Composable
fun DogPic(cleanings: Int, size: Dp, modifier: Modifier = Modifier, frame: Int? = null) {
    val f = frame ?: if (Argo.asleep(LocalTime.now().hour)) Argo.ASLEEP else Argo.FRAMES[Argo.stage(cleanings)]
    val sand = U.c.surface2
    Box(modifier.size(size).drawBehind {
        drawOval(sand, Offset(this.size.width * .08f, this.size.height * .78f), Size(this.size.width * .84f, this.size.height * .18f))
    }, contentAlignment = Alignment.BottomCenter) {
        Image(painterResource(f), null, Modifier.fillMaxWidth(.9f).padding(bottom = size * .06f))
    }
}

/** The journal's card for him (#2): who he is now and what he'll dig up next. */
@Composable
fun ArgoCard(field: Field, go: Go) {
    val c = LocalContext.current
    val n = field.cleanings
    val next = Argo.next(n)
    UCard(onClick = { go.argo() }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DogPic(n, 96.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(rank(c, Argo.stage(n)).uppercase(), style = UType.Eyebrow)
                Text(dogName(c, field), style = UType.Name)
                Text(
                    if (next == null) tr(c, "Откопал всё снаряжение экспедиции.", "He has dug up all the expedition's kit.")
                    else tr(c, "Ещё ${Argo.cleaningsRu(next.at - n)} – и откопает ${next.acc}", "${next.at - n} more cleanings – and he digs up ${next.en.lowercase()}"),
                    style = UType.Muted, modifier = Modifier.padding(top = 2.dp),
                )
                if (next != null) {
                    val prev = Argo.KIT.lastOrNull { it.at <= n }?.at ?: 0
                    Bar((n - prev).toFloat() / (next.at - prev), Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}

/** The end of a cleaning: what he dug up meanwhile, if anything. */
@Composable
fun ArgoDug(field: Field, done: Int) {
    val c = LocalContext.current
    val after = field.cleanings
    val got = Argo.dugUp(after - done, after)
    val grew = Argo.stage(after) > Argo.stage(after - done)
    if (got.isEmpty() && !grew) return
    UCard(Modifier.padding(top = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DogPic(after, 84.dp, frame = Argo.DIGGING)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                val name = dogName(c, field)
                if (grew) Text(tr(c, "$name теперь – ${rank(c, Argo.stage(after)).lowercase()}!", "$name is now a ${rank(c, Argo.stage(after)).lowercase()}!"), style = UType.Strong)
                for (k in got) Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                    Image(painterResource(k.pic), null, Modifier.size(34.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr(c, "$name откопал ${k.acc}", "$name dug up ${k.en.lowercase()}"), style = UType.Body)
                }
            }
        }
    }
}

@Composable
fun ArgoScreen(field: Field, go: Go) {
    val c = LocalContext.current
    val n = field.cleanings
    val stage = Argo.stage(n)
    var rename by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf<Argo.Kit?>(null) }
    Column(Modifier.fillMaxSize().background(U.c.bg).statusBarsPadding()) {
        TopBar(tr(c, "Пёс экспедиции", "The expedition dog"), { go.back() })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).navigationBarsPadding()) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DogPic(n, 230.dp) }
            Text(rank(c, stage).uppercase(), style = UType.Eyebrow.copy(textAlign = TextAlign.Center), modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
            Text(dogName(c, field), style = UType.Display.copy(textAlign = TextAlign.Center), modifier = Modifier.fillMaxWidth().clickable { rename = true })
            Text(tr(c, "Растёт вместе с твоими расчистками: позади уже $n. На каждом рубеже он откапывает что-нибудь для экспедиции.",
                "He grows with your cleanings: $n behind you already. At every milestone he digs up something for the expedition."),
                style = UType.Sub.copy(textAlign = TextAlign.Center), modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
            Text(tr(c, "Переименовать", "Rename"), style = UType.Strong.copy(color = U.c.clay, textAlign = TextAlign.Center),
                modifier = Modifier.fillMaxWidth().clickable { rename = true }.padding(10.dp))

            SectionTitle(tr(c, "Как он растёт", "How he grows"))
            UCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    for ((i, at) in Argo.STAGES.withIndex()) Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(painterResource(Argo.FRAMES[i]), null, Modifier.size(64.dp).alpha(if (i <= stage) 1f else .35f),
                            colorFilter = if (i <= stage) null else ColorFilter.tint(U.c.stone, BlendMode.SrcIn))
                        Text(rank(c, i), style = UType.Small.copy(color = if (i == stage) U.c.clay else U.c.faint, textAlign = TextAlign.Center), modifier = Modifier.padding(top = 4.dp))
                        Text("$at", style = UType.Small.copy(textAlign = TextAlign.Center))
                    }
                }
            }

            SectionTitle(tr(c, "Что он откопал", "What he dug up") + " · ${Argo.found(n).size}/${Argo.KIT.size}")
            for (row in Argo.KIT.chunked(3)) Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (k in row) {
                    val has = n >= k.at
                    Column(Modifier.weight(1f).clip(U.RMd).background(U.c.surface).clickable(enabled = has) { shown = k }.padding(vertical = 10.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(painterResource(k.pic), null, Modifier.size(56.dp).aspectRatio(1f).alpha(if (has) 1f else .5f),
                            colorFilter = if (has) null else ColorFilter.tint(U.c.stone, BlendMode.SrcIn))
                        Text(if (has) tr(c, k.ru, k.en) else "?", style = UType.Strong.copy(textAlign = TextAlign.Center), modifier = Modifier.padding(top = 6.dp))
                        Text(if (has) tr(c, "найдено", "found") else tr(c, "через ${k.at - n}", "in ${k.at - n}"), style = UType.Small.copy(textAlign = TextAlign.Center))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    shown?.let { k ->
        AlertDialog(onDismissRequest = { shown = null }, confirmButton = { TextButton({ shown = null }) { Text("OK") } },
            icon = { Image(painterResource(k.pic), null, Modifier.size(96.dp)) },
            title = { Text(tr(c, k.ru, k.en), style = UType.Title) },
            text = { Text(tr(c, k.lineRu, k.lineEn), style = UType.Body) },
            containerColor = U.c.surface)
    }
    if (rename) {
        var name by remember { mutableStateOf(dogName(c, field)) }
        AlertDialog(onDismissRequest = { rename = false },
            confirmButton = { TextButton({ val v = name.trim().take(20); c.container.write { settings.update { it.copy(dogName = v) } }; rename = false }) { Text(tr(c, "Сохранить", "Save")) } },
            dismissButton = { TextButton({ rename = false }) { Text(tr(c, "Отмена", "Cancel")) } },
            title = { Text(tr(c, "Как его зовут?", "What's his name?"), style = UType.Title) },
            text = { UTextField(name, { name = it.take(20) }) },
            containerColor = U.c.surface)
    }
}
