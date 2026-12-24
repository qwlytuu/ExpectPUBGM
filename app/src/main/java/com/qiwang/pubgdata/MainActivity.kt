package com.qiwang.pubgdata

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.ceil

private val Bg = Color(0xFF090711)
private val Panel = Color(0xFF171326)
private val Purple = Color(0xFFB45CFF)
private val Cyan = Color(0xFF66D9FF)
private val Muted = Color(0xFFAAA2BD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ExpectApp() }
    }
}

private data class Tab(val title: String, val icon: ImageVector)

private data class ToolEntry(val name: String, val icon: ImageVector, val tab: Int, val section: Int)

@Composable
private fun ExpectApp() {
    val tabs = listOf(
        Tab("首页", Icons.Default.Home), Tab("数据", Icons.Default.Analytics),
        Tab("数据库", Icons.Default.Storage), Tab("资讯", Icons.Default.Feed), Tab("我的", Icons.Default.Person)
    )
    var selected by remember { mutableIntStateOf(0) }
    var dbSection by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("expect_data", Context.MODE_PRIVATE) }
    var region by remember { mutableStateOf(prefs.getString("region", "KR / JP") ?: "KR / JP") }
    var kd by remember { mutableStateOf(prefs.getString("kd", "3.72") ?: "3.72") }
    var winRate by remember { mutableStateOf(prefs.getString("win_rate", "56.8") ?: "56.8") }
    var damage by remember { mutableStateOf(prefs.getString("damage", "892") ?: "892") }
    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, background = Bg, surface = Panel)) {
      CompositionLocalProvider(LocalTextStyle provides TextStyle(fontFamily = FontFamily.SansSerif)) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Color(0xFF100D1B), contentColor = Purple) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(selected = selected == index, onClick = { selected = index },
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, selectedTextColor = Purple,
                            indicatorColor = Color(0xFF302044), unselectedIconColor = Muted, unselectedTextColor = Muted))
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).background(Bg)) {
                when (selected) {
                    0 -> HomeScreen(region, { region = it; prefs.edit().putString("region", it).apply() },
                        kd, winRate, damage) { tab, section -> selected = tab; dbSection = section }
                    1 -> StatsScreen(prefs, kd, winRate, damage) { k, w, d ->
                        kd = k; winRate = w; damage = d
                        prefs.edit().putString("kd", k).putString("win_rate", w)
                            .putString("damage", d).apply()
                    }
                    2 -> DatabaseScreen(dbSection) { dbSection = it }
                    3 -> NewsScreen()
                    else -> ProfileScreen()
                }
            }
        }
      }
    }
}

@Composable
private fun Header(subtitle: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("期望", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Text("PUBG DATA  /  $subtitle", color = Purple, fontSize = 10.sp, letterSpacing = 2.sp)
        }
        Icon(Icons.Default.Public, contentDescription = null, tint = Cyan, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun HomeScreen(region: String, onRegion: (String) -> Unit, kd: String,
    winRate: String, damage: String, onNavigate: (Int, Int) -> Unit) {
    Header("GLOBAL INTELLIGENCE")
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF38205A), Color(0xFF171326), Color(0xFF102A3B))), RoundedCornerShape(22.dp)).padding(16.dp)) {
            Column {
                Text("BATTLEGROUND INTELLIGENCE", color = Cyan, fontSize = 10.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Text("掌控战场数据", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                Text("让每一次战斗，都有数据依据。", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                RegionPicker(region, onRegion)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("数据驾驶舱", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("KD", kd, "本赛季", Modifier.weight(1f))
            MetricCard("胜率", "$winRate%", "个人记录", Modifier.weight(1f))
            MetricCard("场均伤害", damage, "手动记录", Modifier.weight(1f))
        }
        Spacer(Modifier.height(18.dp))
        Text("战术工具箱", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        val tools = listOf(
            ToolEntry("枪械数据库", Icons.Default.GpsFixed, 2, 0), ToolEntry("地图攻略", Icons.Default.Map, 2, 1),
            ToolEntry("灵敏度管理", Icons.Default.Tune, 1, 0), ToolEntry("载具资料", Icons.Default.DirectionsCar, 2, 2),
            ToolEntry("装备百科", Icons.Default.Shield, 2, 3), ToolEntry("赛季档案", Icons.Default.EmojiEvents, 1, 0))
        tools.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { tool -> ToolCard(tool.name, tool.icon, Modifier.weight(1f)) { onNavigate(tool.tab, tool.section) } }
                if (row.size < 3) repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(10.dp))
        }
        InfoCard("全球版本支持", "国际服 · KR · VN · TW · BGMI · 和平精英", "版本资料分区管理，避免不同地区参数混用。")
        Spacer(Modifier.height(20.dp))
        Text("提示：枪械数值与装备参数为参考值，以游戏内为准；战绩在数据页录入保存。", color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun RegionPicker(region: String, onPick: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) {
            Icon(Icons.Default.Language, null, tint = Cyan, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp)); Text(region)
            Icon(Icons.Default.ExpandMore, null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf("全球版本", "国际服 Global", "KR / JP", "越南服 VN", "台服 TW", "印度服 BGMI", "和平精英 CN").forEach {
                DropdownMenuItem(text = { Text(it) }, onClick = { onPick(it); expanded = false })
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, hint: String, modifier: Modifier = Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(16.dp)).padding(12.dp)) {
        Text(label, color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(6.dp)); Text(value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(hint, color = Purple, fontSize = 9.sp)
    }
}

@Composable
private fun ToolCard(title: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.height(94.dp).background(Panel, RoundedCornerShape(16.dp)).clickable { onClick() }.padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(icon, null, tint = Purple, modifier = Modifier.size(26.dp)); Spacer(Modifier.height(8.dp))
        Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun InfoCard(title: String, line: String, desc: String) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(16.dp)) {
        Text(title, color = Cyan, fontSize = 12.sp); Spacer(Modifier.height(6.dp))
        Text(line, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(desc, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun Page(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Header(subtitle)
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(rememberScrollState())) {
        Text(title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp)); Text(subtitle, color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp)); content(); Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun StatsScreen(prefs: SharedPreferences, kd: String, winRate: String, damage: String,
    onSave: (String, String, String) -> Unit) = Page("玩家数据中心", "PLAYER ANALYTICS") {
    var kdInput by remember(kd) { mutableStateOf(kd) }
    var winInput by remember(winRate) { mutableStateOf(winRate) }
    var damageInput by remember(damage) { mutableStateOf(damage) }
    var saved by remember { mutableStateOf(false) }
    InfoCard("赛季概览", "KD $kd     胜率 $winRate%", "在下方录入你的真实战绩，保存后同步到首页驾驶舱。")
    Spacer(Modifier.height(14.dp))
    OutlinedTextField(kdInput, { kdInput = it; saved = false }, label = { Text("KD") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(10.dp))
    OutlinedTextField(winInput, { winInput = it; saved = false }, label = { Text("胜率 %") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(10.dp))
    OutlinedTextField(damageInput, { damageInput = it; saved = false }, label = { Text("场均伤害") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(12.dp))
    Button(onClick = {
        onSave(kdInput.ifBlank { kd }, winInput.ifBlank { winRate }, damageInput.ifBlank { damage })
        saved = true
    }, modifier = Modifier.fillMaxWidth()) { Text(if (saved) "已保存到首页" else "保存战绩") }

    Spacer(Modifier.height(22.dp))
    SectionTitle("灵敏度管理")
    Text("iQOO 15 · 四指 · 开镜陀螺仪（开镜与不开镜同组，镜头灵敏度不变）", color = Muted, fontSize = 11.sp)
    Spacer(Modifier.height(10.dp))
    val sensLabels = listOf("红点", "2倍", "3倍", "4倍", "6倍", "8倍")
    val sensKeys = listOf("sens_red", "sens_2x", "sens_3x", "sens_4x", "sens_6x", "sens_8x")
    val sensDefaults = listOf("330", "300", "260", "230", "150", "90")
    val sensValues = remember {
        mutableStateListOf<String>().apply {
            sensKeys.forEachIndexed { i, key -> add(prefs.getString(key, sensDefaults[i]) ?: sensDefaults[i]) }
        }
    }
    var sensSaved by remember { mutableStateOf(false) }
    listOf(0, 3).forEach { start ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (i in start until start + 3) {
                OutlinedTextField(sensValues[i], { sensValues[i] = it; sensSaved = false },
                    label = { Text(sensLabels[i]) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(10.dp))
    }
    Button(onClick = {
        val editor = prefs.edit()
        sensKeys.forEachIndexed { i, key ->
            editor.putString(key, sensValues[i].ifBlank { sensDefaults[i] })
        }
        editor.apply(); sensSaved = true
    }, modifier = Modifier.fillMaxWidth()) { Text(if (sensSaved) "灵敏度已保存" else "保存灵敏度") }

    Spacer(Modifier.height(22.dp))
    SectionTitle("成就进度")
    var achDone by remember { mutableStateOf(prefs.getString("ach_done", "325") ?: "325") }
    var achPoints by remember { mutableStateOf(prefs.getString("ach_points", "6710") ?: "6710") }
    var achSaved by remember { mutableStateOf(false) }
    val pointsNow = achPoints.toIntOrNull() ?: 0
    val doneNow = achDone.toIntOrNull() ?: 0
    val toNext = (7500 - pointsNow).coerceAtLeast(0)
    InfoCard("成就 ${doneNow}/490", "$pointsNow 点",
        if (toNext > 0) "距 7500 点奖励档还差 $toNext 点" else "已达到 7500 点奖励档")
    Spacer(Modifier.height(10.dp))
    LinearProgressIndicator(progress = { (pointsNow / 7500f).coerceIn(0f, 1f) },
        color = Purple, trackColor = Panel, modifier = Modifier.fillMaxWidth().height(8.dp))
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(achDone, { achDone = it; achSaved = false }, label = { Text("已完成成就数") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true, modifier = Modifier.weight(1f))
        OutlinedTextField(achPoints, { achPoints = it; achSaved = false }, label = { Text("成就点数") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true, modifier = Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    Button(onClick = {
        prefs.edit().putString("ach_done", achDone.ifBlank { "325" })
            .putString("ach_points", achPoints.ifBlank { "6710" }).apply()
        achSaved = true
    }, modifier = Modifier.fillMaxWidth()) { Text(if (achSaved) "成就进度已保存" else "保存成就进度") }

    Spacer(Modifier.height(22.dp))
    SectionTitle("抽奖计算器")
    var fragments by remember { mutableStateOf(prefs.getString("calc_fragments", "") ?: "") }
    val fragNow = fragments.toIntOrNull() ?: 0
    OutlinedTextField(fragments, {
        fragments = it; prefs.edit().putString("calc_fragments", it).apply()
    }, label = { Text("现有碎片") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    Text("50 碎片 = 1 宝石：可换 ${fragNow / 50} 个宝石，剩 ${fragNow % 50} 碎片" +
        (if (fragNow % 50 == 0) "" else "，再凑 ${50 - fragNow % 50} 碎片多换 1 个"),
        color = Cyan, fontSize = 13.sp)
    Spacer(Modifier.height(14.dp))
    var haveCoins by remember { mutableStateOf(prefs.getString("calc_have", "") ?: "") }
    var targetCoins by remember { mutableStateOf(prefs.getString("calc_target", "400") ?: "400") }
    var perTen by remember { mutableStateOf(prefs.getString("calc_per_ten", "") ?: "") }
    var tenPrice by remember { mutableStateOf(prefs.getString("calc_ten_price", "540") ?: "540") }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(haveCoins, {
            haveCoins = it; prefs.edit().putString("calc_have", it).apply()
        }, label = { Text("现有兑换币") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true, modifier = Modifier.weight(1f))
        OutlinedTextField(targetCoins, {
            targetCoins = it; prefs.edit().putString("calc_target", it).apply()
        }, label = { Text("目标兑换币") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true, modifier = Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(perTen, {
            perTen = it; prefs.edit().putString("calc_per_ten", it).apply()
        }, label = { Text("每十连平均出币") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true, modifier = Modifier.weight(1f))
        OutlinedTextField(tenPrice, {
            tenPrice = it; prefs.edit().putString("calc_ten_price", it).apply()
        }, label = { Text("十连 UC 价格") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true, modifier = Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    val needCoins = ((targetCoins.toIntOrNull() ?: 0) - (haveCoins.toIntOrNull() ?: 0)).coerceAtLeast(0)
    val perTenNow = perTen.toDoubleOrNull() ?: 0.0
    val priceNow = tenPrice.toIntOrNull() ?: 0
    if (needCoins == 0) {
        Text("兑换币已够目标，不用再抽。", color = Cyan, fontSize = 13.sp)
    } else if (perTenNow <= 0.0) {
        Text("还差 $needCoins 币。填上你每十连平均出币数，就能估算还要抽多少。", color = Cyan, fontSize = 13.sp)
    } else {
        val tens = ceil(needCoins / perTenNow).toInt()
        Text("还差 $needCoins 币，约需 $tens 个十连（${tens * 10} 抽），约 ${tens * priceNow} UC。",
            color = Cyan, fontSize = 13.sp)
    }
    Spacer(Modifier.height(6.dp))
    Text("期望估算，实际出币波动很大；重复物品折币、保底和活动赠送都会改变结果，抽之前先定好上限。",
        color = Muted, fontSize = 11.sp)
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
}

private data class Weapon(val name: String, val category: String, val ammo: String,
    val mode: String, val damage: String, val role: String, val attachments: String)

private val weapons = listOf(
    Weapon("M416", "步枪", "5.56mm", "单发/全自动", "41", "最均衡的主力步枪，后坐力好控，中近距离压枪稳。", "补偿器+垂直握把+战术枪托，红点/3倍"),
    Weapon("AKM", "步枪", "7.62mm", "单发/全自动", "49", "单发伤害高，近战爆发强，但垂直后坐力大。", "补偿器+垂直握把，红点贴脸或单点中远"),
    Weapon("SCAR-L", "步枪", "5.56mm", "单发/全自动", "43", "后坐力小、上手快，适合中距离稳定输出。", "补偿器+轻型握把，3倍/4倍"),
    Weapon("M762", "步枪", "7.62mm", "单发/全自动", "47", "射速与伤害兼备，近中距离压制力强，抖动偏大。", "补偿器+垂直握把，红点/2倍"),
    Weapon("Groza", "步枪", "7.62mm", "单发/全自动", "49", "空投步枪，射速快伤害高，近战天花板之一。", "消音器+垂直握把，红点"),
    Weapon("AUG", "步枪", "5.56mm", "单发/全自动", "44", "空投步枪，稳定性出色，中距离扫射很稳。", "补偿器+垂直握把，3倍/6倍"),
    Weapon("ACE32", "步枪", "7.62mm", "单发/全自动", "43", "7.62 口径里相对好控，适合当主力步枪。", "补偿器+垂直握把，红点/3倍"),
    Weapon("QBZ", "步枪", "5.56mm", "单发/全自动", "43", "Sanhok 常见，后坐力柔和，新手友好。", "补偿器+垂直握把，红点/3倍"),
    Weapon("UZI", "冲锋枪", "9mm", "单发/全自动", "26", "射速极快，贴脸秒人，荣耀 UZI 皮肤对应枪型。", "消音器+红点，扩容弹匣必备"),
    Weapon("Vector", "冲锋枪", "9mm", "单发/全自动", "31", "射速快、后坐力小，近距离激光枪。", "补偿器+垂直握把+枪托，扩容弹匣"),
    Weapon("UMP45", "冲锋枪", "0.45 ACP", "单发/全自动", "39", "单发伤害高、容错好，近中距离都能打。", "补偿器+垂直握把，红点/2倍"),
    Weapon("野牛 Bizon", "冲锋枪", "9mm", "单发/全自动", "35", "53 发大弹鼓，持续火力强，适合攻楼扫射。", "消音器+红点"),
    Weapon("汤姆逊", "冲锋枪", "0.45 ACP", "单发/全自动", "38", "近战伤害高，腰射手感好，配件槽少。", "消音器+垂直握把，扩容弹匣"),
    Weapon("Kar98K", "狙击枪", "7.62mm", "栓动", "79", "经典栓狙，一枪爆二级头，拉栓节奏要练。", "消音器+托腮板，8倍镜"),
    Weapon("M24", "狙击枪", "7.62mm", "栓动", "75", "空投栓狙，伤害略低于 98K，弹道更平。", "消音器+托腮板，8倍镜"),
    Weapon("AWM", "狙击枪", "马格南", "栓动", "105", "空投最强栓狙，一枪爆三级头，子弹稀缺。", "消音器+托腮板，8倍镜"),
    Weapon("Mini14", "射手步枪", "5.56mm", "半自动", "46", "射速快、后坐力小，中远距离连点压制。", "补偿器，6倍/8倍"),
    Weapon("SKS", "射手步枪", "7.62mm", "半自动", "53", "单发伤害高，后坐力大，适合有节奏地点射。", "补偿器+垂直握把+托腮板，6倍"),
    Weapon("MK14", "射手步枪", "7.62mm", "半自动/全自动", "61", "空投射手步枪，伤害顶级，还能全自动近战。", "补偿器+垂直握把，6倍/8倍"),
    Weapon("SLR", "射手步枪", "7.62mm", "半自动", "58", "伤害高于 SKS，抖动也更大，点射节奏更重要。", "补偿器+垂直握把+托腮板，6倍"),
    Weapon("S686", "霰弹枪", "12 号霰弹", "双管", "24×9", "两连喷爆发极高，攻楼守门一枪一个。", "收束器，贴脸腰射"),
    Weapon("DBS", "霰弹枪", "12 号霰弹", "泵动连发", "26×9", "双管泵动，容错比 S686 高，近战压制强。", "红点，贴脸喷"),
    Weapon("S12K", "霰弹枪", "12 号霰弹", "半自动", "22×8", "半自动连喷，还能装步枪配件和倍镜。", "补偿器+扩容弹匣，红点"),
    Weapon("DP-28", "机枪", "7.62mm", "全自动", "51", "47 发弹盘，趴下架枪火力猛，换弹慢。", "6倍镜当连狙点射，或红点架点"),
    Weapon("MG3", "机枪", "7.62mm", "全自动", "40", "空投机枪，射速可调，扫车和架点压制力强。", "红点/3倍，备足子弹"),
    Weapon("M249", "机枪", "5.56mm", "全自动", "45", "100 发大弹箱，持续火力，适合扫车封烟。", "红点/3倍，趴下更稳")
)

private data class GameMap(val name: String, val size: String, val terrain: String,
    val hotspots: String, val tips: String)

private val gameMaps = listOf(
    GameMap("Erangel 海岛", "8×8 km", "草原、山地、城镇均衡，经典大图", "P城、学校、军事基地、G港", "前期发育后靠圈边推进，桥头和房区是决赛圈关键。"),
    GameMap("Miramar 沙漠", "8×8 km", "沙漠戈壁，掩体少，视野开阔", "Pecado、圣马丁、监狱、电厂", "长枪和倍镜价值高，转移优先找车，注意高点架枪。"),
    GameMap("Sanhok 雨林", "4×4 km", "雨林茂密，节奏快，物资丰富", "自闭城、训练基地、度假村", "落地先找枪，听声辨位，草丛和反斜坡很多。"),
    GameMap("Livik 雪地小图", "2×2 km", "雪地与城镇混合，节奏极快", "Midstein、Blomster、发电厂", "开局抢物资点，圈小转移快，近战枪优先。"),
    GameMap("Vikendi 雪地图", "6×6 km", "雪原、城堡、恐龙乐园，脚印可追踪", "城堡、恐龙乐园、煤矿", "雪地脚印会暴露位置，转移注意绕行和载具。"),
    GameMap("Karakin 沙漠小图", "2×2 km", "岩石山地，有可破坏墙体和地下通道", "巴格达、地下掩体", "投掷物价值高，注意墙后和地道埋伏。"),
    GameMap("Nusa 度假岛", "1×1 km", "极小海岛，复活机制，节奏最快", "天堂度假村、博物馆", "落地就是团战，死了能复活，前期别怕打。"),
    GameMap("Rondo 乐都", "8×8 km", "东方城市与山水结合，新图点位多", "乐都城区、竹林、山顶", "新图先熟悉跳点和转移路线，城区巷战多备投掷物。")
)

private data class Vehicle(val name: String, val seats: String, val feature: String, val scene: String)

private val vehicles = listOf(
    Vehicle("Dacia 轿车", "4 座", "速度快、操控稳，公路转移首选", "长距离进圈、抢点"),
    Vehicle("UAZ 吉普", "4 座", "耐久高、越野强，能当掩体", "山地转移、决赛圈封烟架车"),
    Vehicle("Buggy 越野车", "2 座", "灵活爬坡强，但乘员暴露", "双人转移、翻山抄近路"),
    Vehicle("摩托车", "2 座", "速度最快，能玩特技，容错低", "单人抢点、快速探点"),
    Vehicle("Mirado 跑车", "4 座", "沙漠图常见，速度快耐久低", "Miramar 公路转移"),
    Vehicle("Rony 皮卡", "4 座", "沙漠图越野皮卡，耐久不错", "Miramar 山地转移"),
    Vehicle("BRDM-2 装甲车", "4 座", "信号枪召唤，装甲厚还能下水", "强行进圈、决赛圈掩体"),
    Vehicle("滑翔机", "2 座", "能飞，起飞需要跑道和燃料", "跨图转移、高点侦察"),
    Vehicle("雪地摩托", "2 座", "雪地图专用，雪面速度快", "Vikendi 雪原转移")
)

private data class GearItem(val title: String, val line: String, val desc: String)

private val gearGroups: List<Pair<String, List<GearItem>>> = listOf(
    "防护" to listOf(
        GearItem("头盔", "1级减伤30% · 2级40% · 3级55%", "三级头能扛 Kar98K 一枪爆头，是空投必抢装备。"),
        GearItem("防弹衣", "1级减伤30% · 2级40% · 3级55%", "三级甲耐久和减伤都最高，决赛圈差距明显。")
    ),
    "背包" to listOf(
        GearItem("背包容量", "1级约170 · 2级约220 · 3级约250", "容量为参考值；三级包能多带投掷物和药品。")
    ),
    "倍镜" to listOf(
        GearItem("红点/全息", "近距离瞄具", "开镜快，适合冲锋枪和步枪贴脸。"),
        GearItem("2倍/3倍", "中距离瞄具", "3倍是步枪万金油，压枪视野和放大均衡。"),
        GearItem("4倍/6倍", "中远距离瞄具", "6倍可调 3 倍模式，步枪和连狙都适用。"),
        GearItem("8倍", "远距离瞄具", "栓狙标配，只能装在狙击/射手步枪上。")
    ),
    "枪口配件" to listOf(
        GearItem("补偿器", "降低垂直与水平后坐力", "步枪压枪首选，代价是枪声和火光明显。"),
        GearItem("消音器", "消除枪声与火光", "适合栓狙和绕后偷人，压枪收益小。"),
        GearItem("消焰器", "消除火光，略降后坐力", "夜战和草丛伏击时不容易暴露。")
    ),
    "握把与枪托" to listOf(
        GearItem("垂直握把", "降低垂直后坐力", "压枪最直接，M416/AKM 常用。"),
        GearItem("直角握把", "加快开镜，降水平抖动", "适合近战频繁开镜的打法。"),
        GearItem("轻型握把", "大幅降水平抖动，略增垂直", "SCAR-L 等水平抖动大的枪适用。"),
        GearItem("半截握把", "均衡降后坐，略慢开镜", "中距离扫射的折中选择。"),
        GearItem("战术枪托", "降低整体抖动", "M416、Vector 等可装，稳定性提升明显。"),
        GearItem("托腮板", "降低狙击枪抖动与回复时间", "栓狙和连狙标配。")
    ),
    "弹匣" to listOf(
        GearItem("扩容弹匣", "增加弹容量", "冲锋枪和步枪近战容错关键。"),
        GearItem("快速弹匣", "加快换弹", "适合频繁换弹的节奏。"),
        GearItem("快速扩容", "容量与换弹兼备", "最优解，看到就换上。")
    ),
    "投掷物" to listOf(
        GearItem("破片手榴弹", "范围伤害，可捏秒", "攻楼、清房区、逼走位核心道具。"),
        GearItem("烟雾弹", "制造烟墙", "封路、救人、决赛圈转移必备，多带。"),
        GearItem("燃烧瓶", "持续火焰区域", "封楼梯口和门口，逼敌人走位。"),
        GearItem("闪光弹", "致盲范围内敌人", "攻楼前先闪，配合队友突入。"),
        GearItem("震爆弹", "致盲加耳鸣", "效果类似闪光，范围更大。")
    )
)

@Composable
private fun DatabaseScreen(section: Int, onSection: (Int) -> Unit) =
    Page("游戏资料库", "WEAPONS · MAPS · VEHICLES · GEAR") {
        val sections = listOf("枪械", "地图", "载具", "装备")
        Row(Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            sections.forEachIndexed { index, name ->
                FilterChip(selected = section == index, onClick = { onSection(index) },
                    label = { Text(name) })
            }
        }
        Spacer(Modifier.height(14.dp))
        when (section) {
            0 -> WeaponsSection()
            1 -> MapsSection()
            2 -> VehiclesSection()
            else -> GearSection()
        }
    }

@Composable
private fun WeaponsSection() {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("全部") }
    var expanded by remember { mutableStateOf<String?>(null) }
    val categories = listOf("全部", "步枪", "冲锋枪", "狙击枪", "射手步枪", "霰弹枪", "机枪")
    OutlinedTextField(query, { query = it }, label = { Text("搜索枪械，如 M416 / UZI / 狙击") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(10.dp))
    Row(Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.forEach { name ->
            FilterChip(selected = category == name, onClick = { category = name },
                label = { Text(name) })
        }
    }
    Spacer(Modifier.height(12.dp))
    val filtered = weapons.filter { w ->
        (category == "全部" || w.category == category) &&
            (query.isBlank() || w.name.contains(query, ignoreCase = true) ||
                w.category.contains(query) || w.ammo.contains(query, ignoreCase = true))
    }
    if (filtered.isEmpty()) {
        Text("没有找到符合条件的枪械，换个关键词试试。", color = Muted, fontSize = 13.sp)
    }
    filtered.forEach { w ->
        ExpandableCard(
            title = w.name,
            badge = "伤害 ${w.damage}",
            subtitle = "${w.category} · ${w.ammo} · ${w.mode}",
            expanded = expanded == w.name,
            onToggle = { expanded = if (expanded == w.name) null else w.name }
        ) {
            Text(w.role, color = Color.White, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            Text("推荐配件：${w.attachments}", color = Cyan, fontSize = 12.sp)
        }
        Spacer(Modifier.height(10.dp))
    }
    Text("单发伤害为参考值（无防护时），不同版本与地区可能调整，以游戏内为准。",
        color = Muted, fontSize = 11.sp)
}

@Composable
private fun MapsSection() {
    var expanded by remember { mutableStateOf<String?>(null) }
    gameMaps.forEach { m ->
        ExpandableCard(
            title = m.name,
            badge = m.size,
            subtitle = m.terrain,
            expanded = expanded == m.name,
            onToggle = { expanded = if (expanded == m.name) null else m.name }
        ) {
            Text("热门跳点：${m.hotspots}", color = Cyan, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Text(m.tips, color = Color.White, fontSize = 13.sp)
        }
        Spacer(Modifier.height(10.dp))
    }
    Text("地图轮换与开放情况以游戏内为准（日韩服可能与全球服不同）。",
        color = Muted, fontSize = 11.sp)
}

@Composable
private fun VehiclesSection() {
    var expanded by remember { mutableStateOf<String?>(null) }
    vehicles.forEach { v ->
        ExpandableCard(
            title = v.name,
            badge = v.seats,
            subtitle = v.feature,
            expanded = expanded == v.name,
            onToggle = { expanded = if (expanded == v.name) null else v.name }
        ) {
            Text("适用场景：${v.scene}", color = Color.White, fontSize = 13.sp)
        }
        Spacer(Modifier.height(10.dp))
    }
    Text("载具刷新位置随机，热门点附近更容易找到；决赛圈提前藏车或卸胎防偷。",
        color = Muted, fontSize = 11.sp)
}

@Composable
private fun GearSection() {
    gearGroups.forEach { (group, items) ->
        SectionTitle(group)
        items.forEach { item ->
            InfoCard(item.title, item.line, item.desc)
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(8.dp))
    }
    Text("减伤与容量为参考值，以游戏内为准。", color = Muted, fontSize = 11.sp)
}

@Composable
private fun ExpandableCard(title: String, badge: String, subtitle: String,
    expanded: Boolean, onToggle: () -> Unit, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp))
        .clickable { onToggle() }.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold,
                fontSize = 15.sp, modifier = Modifier.weight(1f))
            Text(badge, color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(6.dp))
            Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null, tint = Muted, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = Muted, fontSize = 12.sp)
        if (expanded) {
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun NewsScreen() = Page("资讯与版本", "GLOBAL GAME UPDATES") {
    val context = LocalContext.current
    Text("实时公告请看官方渠道，这里放直达入口，不展示未经核实的消息。",
        color = Muted, fontSize = 12.sp)
    Spacer(Modifier.height(14.dp))
    val links = listOf(
        Triple("PUBG Mobile 官网", "版本公告与活动信息", "https://www.pubgmobile.com/"),
        Triple("官方 YouTube", "版本预告与活动视频", "https://www.youtube.com/@PUBGMOBILE"),
        Triple("官方 X", "更新与维护通知", "https://x.com/PUBGMOBILE")
    )
    links.forEach { (title, desc, url) ->
        OutlinedButton(onClick = {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (e: Exception) {
                // 没有可用浏览器时不崩溃
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("$title · $desc")
        }
        Spacer(Modifier.height(10.dp))
    }
    Spacer(Modifier.height(6.dp))
    InfoCard("版本提醒", "日韩服更新节奏与全球服可能不同", "活动与皮肤上线时间以游戏内公告为准，爆料先看来源可信度再决定要不要留 UC。")
}

@Composable
private fun ProfileScreen() = Page("我的工作台", "PERSONAL WORKSPACE") {
    InfoCard("期望 PUBG DATA", "版本 0.3.0", "全球多地区资料管理工具")
    Spacer(Modifier.height(10.dp))
    InfoCard("0.3.0 更新", "资料库补齐真实内容",
        "枪械 26 把可搜索筛选展开详情；地图 8 张、载具 9 种、装备百科结构化条目；首页工具直达对应板块；灵敏度六个陀螺仪数值可编辑保存；成就进度卡自动算距 7500 还差多少；抽奖计算器算碎片换宝石和兑换币预算；资讯页放官方入口。")
    Spacer(Modifier.height(10.dp))
    InfoCard("0.2.0 更新", "工具可跳转 · 战绩可录入保存", "默认版本改为 KR / JP 并记住选择；首页驾驶舱显示你保存的战绩；数据页加入你的陀螺仪灵敏度。")
    Spacer(Modifier.height(10.dp))
    listOf("语言设置" to "简体中文（多语言框架待接入）", "数据备份" to "本地优先 · 云同步待配置", "关于我们" to "独立第三方工具，非官方应用").forEach { (a,b) -> DataRow(a,b) }
}

@Composable
private fun DataRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Muted, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
    HorizontalDivider(color = Color(0xFF30283E))
}
