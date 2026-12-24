package com.qiwang.pubgdata

import android.content.Context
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

@Composable
private fun ExpectApp() {
    val tabs = listOf(
        Tab("首页", Icons.Default.Home), Tab("数据", Icons.Default.Analytics),
        Tab("数据库", Icons.Default.Storage), Tab("资讯", Icons.Default.Feed), Tab("我的", Icons.Default.Person)
    )
    var selected by remember { mutableIntStateOf(0) }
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
                        kd, winRate, damage) { selected = it }
                    1 -> StatsScreen(kd, winRate, damage) { k, w, d ->
                        kd = k; winRate = w; damage = d
                        prefs.edit().putString("kd", k).putString("win_rate", w)
                            .putString("damage", d).apply()
                    }
                    2 -> DatabaseScreen()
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
    winRate: String, damage: String, onNavigate: (Int) -> Unit) {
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
            Triple("枪械数据库", Icons.Default.GpsFixed, 2), Triple("地图攻略", Icons.Default.Map, 2),
            Triple("灵敏度管理", Icons.Default.Tune, 1), Triple("载具资料", Icons.Default.DirectionsCar, 2),
            Triple("装备百科", Icons.Default.Shield, 2), Triple("赛季档案", Icons.Default.EmojiEvents, 1))
        tools.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { (name, icon, tab) -> ToolCard(name, icon, Modifier.weight(1f)) { onNavigate(tab) } }
                if (row.size < 3) repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(10.dp))
        }
        InfoCard("全球版本支持", "国际服 · KR · VN · TW · BGMI · 和平精英", "版本资料分区管理，避免不同地区参数混用。")
        Spacer(Modifier.height(20.dp))
        Text("提示：当前为可交互 MVP，战绩与参数使用演示数据。", color = Muted, fontSize = 11.sp)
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
private fun StatsScreen(kd: String, winRate: String, damage: String,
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
    Spacer(Modifier.height(16.dp))
    InfoCard("我的灵敏度", "iQOO 15 · 四指 · 开镜陀螺仪",
        "红点 330 · 2倍 300 · 3倍 260 · 4倍 230 · 6倍 150 · 8倍 90（开镜与不开镜同组，镜头灵敏度不变）")
    Spacer(Modifier.height(12.dp))
    Text("后续可扩展：战绩导入、趋势图、赛季对比与队友数据。", color = Muted, fontSize = 12.sp)
}

@Composable
private fun DatabaseScreen() = Page("游戏资料库", "WEAPONS · MAPS · VEHICLES") {
    listOf("枪械数据库" to "突击步枪、冲锋枪、狙击枪、霰弹枪", "地图中心" to "Erangel、Miramar、Sanhok、Livik", "载具资料" to "速度、耐久、乘员与适用场景", "装备百科" to "头盔、防弹衣、背包与投掷物", "灵敏度管理" to "多套配置保存、备注与分享").forEach { (a,b) ->
        InfoCard(a,b,"资料结构已规划；正式参数需按地区与版本核验。")
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun NewsScreen() = Page("资讯与版本", "GLOBAL GAME UPDATES") {
    InfoCard("版本动态", "版本公告与更新内容", "在线资讯接口尚未接入，当前不展示未经核实的实时消息。")
    Spacer(Modifier.height(10.dp))
    InfoCard("活动日历", "活动时间与奖励记录", "后续接入官方公告来源，并标注来源及更新时间。")
}

@Composable
private fun ProfileScreen() = Page("我的工作台", "PERSONAL WORKSPACE") {
    InfoCard("期望 PUBG DATA", "版本 0.2.0", "全球多地区资料管理工具")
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
