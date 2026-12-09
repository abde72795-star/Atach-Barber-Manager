package com.atach.barbermanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection

private val Ink = Color(0xFF101114)
private val Panel = Color(0xFF1B1D22)
private val Panel2 = Color(0xFF24272E)
private val Gold = Color(0xFFFF7A1A)
private val Muted = Color(0xFF9A9DA5)
private val Green = Color(0xFF56C596)
private val Red = Color(0xFFE47777)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Gold, background = Ink, surface = Panel,
                onPrimary = Ink, onBackground = Color.White, onSurface = Color.White
            )) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(Modifier.fillMaxSize(), color = Ink) { AtachApp() }
                }
            }
        }
    }
}

private data class QueuePerson(val number: Int, val name: String, val phone: String)

@Composable
private fun AtachApp() {
    var signedIn by rememberSaveable { mutableStateOf(false) }
    var account by rememberSaveable { mutableStateOf("1") }
    var password by rememberSaveable { mutableStateOf("") }
    var loginMessage by rememberSaveable { mutableStateOf("") }
    var barberName by rememberSaveable { mutableStateOf("عطاش") }
    var isWorking by rememberSaveable { mutableStateOf(true) }
    var atShop by rememberSaveable { mutableStateOf(true) }
    var selectedTab by rememberSaveable { mutableStateOf(0) }
    val queue = remember { mutableStateListOf(
        QueuePerson(1, "زبون تجريبي 01", "—"),
        QueuePerson(2, "زبون تجريبي 02", "—"),
        QueuePerson(3, "زبون تجريبي 03", "—")
    ) }
    var notice by rememberSaveable { mutableStateOf("") }

    if (!signedIn) {
        LoginScreen(account, { account = it.filter(Char::isDigit).take(1) }, password, { password = it }, loginMessage) {
            if (account in listOf("1", "2", "3", "4") && password.isNotBlank()) {
                signedIn = true
                barberName = if (account == "1") "عطاش" else "الحلاق " + account
                loginMessage = ""
            } else loginMessage = "أدخل رقم حساب من 1 إلى 4 وكلمة مرور."
        }
    } else {
        Dashboard(
            account, barberName, isWorking, atShop, selectedTab, queue, notice,
            { selectedTab = it }, { isWorking = it }, { atShop = it },
            {
                if (queue.isNotEmpty()) {
                    val person = queue.removeAt(0)
                    notice = "تم استدعاء " + person.name + " — رقم " + person.number
                } else notice = "لا يوجد زبائن في الطابور حاليًا."
            },
            { person -> queue.remove(person); notice = "تم حذف الحجز رقم " + person.number + " من القائمة التجريبية." },
            { signedIn = false; password = ""; selectedTab = 0; notice = "" }
        )
    }
}

@Composable
private fun LoginScreen(
    account: String, onAccount: (String) -> Unit,
    password: String, onPassword: (String) -> Unit,
    message: String, onLogin: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(Ink).padding(24.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("ATACH", color = Gold, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
            Spacer(Modifier.height(8.dp))
            Text("Barber Manager", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
            Text("إدارة المحل والطوابير", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(28.dp))
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.padding(22.dp)) {
                    Text("تسجيل دخول الحلاق", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(account, onAccount, Modifier.fillMaxWidth(), label = { Text("رقم الحساب (1 إلى 4)") }, singleLine = true)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(password, onPassword, Modifier.fillMaxWidth(), label = { Text("كلمة المرور") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = onLogin, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("دخول") }
                    if (message.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(message, color = Red, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("4 حسابات مستقلة  •  الحساب 1 للمسؤول", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text("نسخة واجهة تجريبية — لم يتم ربط تسجيل الدخول بعد", color = Gold, fontSize = 11.sp)
        }
    }
}

@Composable
private fun Dashboard(
    account: String, barberName: String, isWorking: Boolean, atShop: Boolean,
    selectedTab: Int, queue: SnapshotStateList<QueuePerson>, notice: String,
    onTab: (Int) -> Unit, onWorking: (Boolean) -> Unit, onAtShop: (Boolean) -> Unit,
    onCallNext: () -> Unit, onCancel: (QueuePerson) -> Unit, onLogout: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Ink)) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("ATACH", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("مرحبًا، " + barberName, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("حساب الحلاق رقم " + account, color = Muted, fontSize = 12.sp)
                }
                Surface(shape = CircleShape, color = Panel2, modifier = Modifier.size(46.dp).clickable { onLogout() }) {
                    Box(contentAlignment = Alignment.Center) { Text("↪", color = Gold, fontSize = 22.sp) }
                }
            }
            Spacer(Modifier.height(20.dp))
            when (selectedTab) {
                0 -> HomeContent(isWorking, atShop, queue, notice, onWorking, onAtShop, onCallNext, onCancel)
                1 -> QueueContent(queue, notice, onCallNext, onCancel)
                2 -> ScheduleContent(isWorking, atShop, onWorking, onAtShop)
                else -> AccountContent(account, barberName, onLogout)
            }
        }
        NavigationBar(containerColor = Panel, contentColor = Color.White) {
            val labels = listOf("الرئيسية", "الطابور", "الدوام", "الحساب")
            val symbols = listOf("⌂", "≡", "◷", "●")
            labels.forEachIndexed { index, label ->
                NavigationBarItem(
                    selected = selectedTab == index, onClick = { onTab(index) },
                    icon = { Text(symbols[index], fontSize = 19.sp) },
                    label = { Text(label, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, selectedTextColor = Gold, indicatorColor = Panel2, unselectedTextColor = Muted)
                )
            }
        }
    }
}

@Composable
private fun HomeContent(
    isWorking: Boolean, atShop: Boolean, queue: SnapshotStateList<QueuePerson>, notice: String,
    onWorking: (Boolean) -> Unit, onAtShop: (Boolean) -> Unit,
    onCallNext: () -> Unit, onCancel: (QueuePerson) -> Unit
) {
    Text("ملخص اليوم", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatCard("في الطابور", queue.size.toString(), Modifier.weight(1f))
        StatCard("الحالة", if (isWorking && atShop) "متاح" else "غير متاح", Modifier.weight(1f))
    }
    Spacer(Modifier.height(16.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("حالة العمل", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))
            StatusSwitch("أعمل اليوم", isWorking, onWorking)
            Divider(color = Panel2)
            StatusSwitch("أنا في المحل الآن", atShop, onAtShop)
            Spacer(Modifier.height(8.dp))
            Text(if (isWorking && atShop) "يمكن للزبائن رؤية أنك تستقبل الحجوزات." else "لن يظهر أنك متاح للحجز للزبائن.", color = if (isWorking && atShop) Green else Red, fontSize = 12.sp)
        }
    }
    Spacer(Modifier.height(16.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("الطابور الحالي", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(queue.size.toString() + " زبائن", color = Gold, fontSize = 12.sp)
    }
    Spacer(Modifier.height(10.dp))
    if (queue.isEmpty()) EmptyQueue() else queue.take(3).forEach { QueueRow(it, onCancel) }
    Spacer(Modifier.height(12.dp))
    Button(onClick = onCallNext, modifier = Modifier.fillMaxWidth().height(52.dp), enabled = queue.isNotEmpty(), shape = RoundedCornerShape(15.dp)) {
        Text("استدعاء الزبون التالي", fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
    NoticeText(notice)
    DemoWarning()
}

@Composable
private fun QueueContent(queue: SnapshotStateList<QueuePerson>, notice: String, onCallNext: () -> Unit, onCancel: (QueuePerson) -> Unit) {
    Text("إدارة الطابور", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text("هذه قائمة تجريبية محلية لعرض شكل الإدارة.", color = Muted, fontSize = 12.sp)
    Spacer(Modifier.height(14.dp))
    if (queue.isEmpty()) EmptyQueue()
    queue.forEach { QueueRow(it, onCancel) }
    Spacer(Modifier.height(14.dp))
    Button(onClick = onCallNext, modifier = Modifier.fillMaxWidth().height(52.dp), enabled = queue.isNotEmpty(), shape = RoundedCornerShape(15.dp)) { Text("استدعاء التالي") }
    NoticeText(notice)
    DemoWarning()
}

@Composable
private fun ScheduleContent(isWorking: Boolean, atShop: Boolean, onWorking: (Boolean) -> Unit, onAtShop: (Boolean) -> Unit) {
    Text("الدوام والتوفر", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(14.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("حالة اليوم", color = Gold, fontWeight = FontWeight.Bold)
            StatusSwitch("أعمل اليوم", isWorking, onWorking)
            StatusSwitch("أنا في المحل الآن", atShop, onAtShop)
            Spacer(Modifier.height(10.dp))
            Text("أيام وساعات العمل التفصيلية ستُضاف في مرحلة إعداد Firebase.", color = Muted, fontSize = 12.sp)
        }
    }
    DemoWarning()
}

@Composable
private fun AccountContent(account: String, barberName: String, onLogout: () -> Unit) {
    Text("الحساب", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(14.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text("رقم الحساب: " + account, color = Gold, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("اسم الملف: " + barberName, color = Color.White, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            Text(if (account == "1") "صلاحية المسؤول: نعم (ستُفرض من Firebase لاحقًا)." else "صلاحية المسؤول: لا", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(16.dp))
            OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("تسجيل الخروج") }
        }
    }
    DemoWarning()
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(15.dp)) {
            Text(title, color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Text(value, color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StatusSwitch(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, fontSize = 14.sp)
        Switch(checked = checked, onCheckedChange = onChecked, colors = SwitchDefaults.colors(checkedThumbColor = Ink, checkedTrackColor = Gold))
    }
}

@Composable
private fun QueueRow(person: QueuePerson, onCancel: (QueuePerson) -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(15.dp)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = Panel2, modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) { Text(person.number.toString(), color = Gold, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(person.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("الهاتف: " + person.phone, color = Muted, fontSize = 11.sp)
            }
            TextButton(onClick = { onCancel(person) }) { Text("إلغاء", color = Red, fontSize = 12.sp) }
        }
    }
}

@Composable
private fun EmptyQueue() {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("✓", color = Green, fontSize = 28.sp)
            Text("الطابور فارغ", color = Color.White, fontWeight = FontWeight.Bold)
            Text("لا توجد حجوزات بانتظارك الآن.", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun NoticeText(notice: String) {
    if (notice.isNotBlank()) {
        Spacer(Modifier.height(10.dp))
        Text(notice, color = Gold, fontSize = 12.sp)
    }
}

@Composable
private fun DemoWarning() {
    Spacer(Modifier.height(14.dp))
    Text("تنبيه: البيانات والأزرار هنا تجريبية ومحلية، ولا تُرسل إلى Firebase أو إلى الزبائن بعد.", color = Muted, fontSize = 11.sp)
}
