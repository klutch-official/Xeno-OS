package com.xeno.os

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Background = Color(0xFF090A14)
private val Panel = Color(0xFF17182A)
private val Accent = Color(0xFF8175FF)
private val TextPrimary = Color(0xFFF4F2FF)
private val TextSecondary = Color(0xFFAAA8C4)

data class XenoApp(
    val name: String,
    val icon: String
)

private val xenoApps = listOf(
    XenoApp("Settings", "⚙️"),
    XenoApp("Files", "📁"),
    XenoApp("Gallery", "🖼️"),
    XenoApp("Store", "🛍️"),
    XenoApp("Virtual", "📱"),
    XenoApp("Terminal", "⌨️"),
    XenoApp("Browser", "🌐"),
    XenoApp("Monitor", "📊")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            XenoAppUI()
        }
    }
}

@Composable
fun XenoAppUI() {
    var drawerOpen by remember { mutableStateOf(false) }
    var selectedApp by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = drawerOpen || selectedApp != null) {
        if (selectedApp != null) {
            selectedApp = null
        } else {
            drawerOpen = false
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            background = Background,
            surface = Panel
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF222044),
                            Color(0xFF101222),
                            Background
                        )
                    )
                )
                .padding(22.dp)
        ) {
            when {
                selectedApp != null -> {
                    AppPage(
                        name = selectedApp!!,
                        onBack = { selectedApp = null }
                    )
                }

                drawerOpen -> {
                    AppDrawer(
                        onBack = { drawerOpen = false },
                        onSelect = {
                            selectedApp = it
                            drawerOpen = false
                        }
                    )
                }

                else -> {
                    HomeScreen(
                        onOpenDrawer = { drawerOpen = true },
                        onOpenApp = { selectedApp = it }
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    onOpenDrawer: () -> Unit,
    onOpenApp: (String) -> Unit
) {
    var currentTime by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            val now = Date()
            currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
            currentDate = SimpleDateFormat(
                "EEEE, d MMMM",
                Locale.getDefault()
            ).format(now)
            delay(1000)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "XENO",
                    color = TextPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp
                )

                Text(
                    "0.1",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(65.dp))

            Text(
                currentTime,
                color = TextPrimary,
                fontSize = 68.sp,
                fontWeight = FontWeight.Light
            )

            Text(
                currentDate,
                color = TextSecondary,
                fontSize = 15.sp
            )

            Spacer(Modifier.height(35.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(25.dp),
                color = Color(0x663B376D)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        "WELCOME TO XENO",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Dream. Explore. Experience.",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(35.dp))

            Text(
                "FAVOURITES",
                color = TextSecondary,
                fontSize = 12.sp,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(15.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                xenoApps.take(4).forEach { app ->
                    AppIcon(app) { onOpenApp(app.name) }
                }
            }
        }

        Column {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDrawer() },
                shape = CircleShape,
                color = Color(0xFF292746)
            ) {
                Row(
                    modifier = Modifier.padding(17.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⌕", color = TextPrimary, fontSize = 23.sp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Search or open applications",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(15.dp))

            Text(
                "XENO OS",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = TextSecondary,
                fontSize = 10.sp,
                letterSpacing = 3.sp
            )
        }
    }
}

@Composable
fun AppIcon(
    app: XenoApp,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(57.dp)
                .clip(RoundedCornerShape(19.dp))
                .background(Color(0xFF292746)),
            contentAlignment = Alignment.Center
        ) {
            Text(app.icon, fontSize = 25.sp)
        }

        Spacer(Modifier.height(7.dp))

        Text(
            app.name,
            color = TextPrimary,
            fontSize = 11.sp
        )
    }
}

@Composable
fun AppDrawer(
    onBack: () -> Unit,
    onSelect: (String) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Applications",
                color = TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            TextButton(onClick = onBack) {
                Text("Close", color = Accent)
            }
        }

        Spacer(Modifier.height(22.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(15.dp),
            verticalArrangement = Arrangement.spacedBy(25.dp)
        ) {
            items(xenoApps) { app ->
                AppIcon(app) { onSelect(app.name) }
            }
        }
    }
}

@Composable
fun AppPage(
    name: String,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = onBack) {
            Text("← Back", color = Accent)
        }

        Spacer(Modifier.height(35.dp))

        Text(
            name,
            color = TextPrimary,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "This Xeno application is under development.",
            color = TextSecondary,
            fontSize = 15.sp
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "XENO OS 0.1",
            color = Accent,
            fontSize = 12.sp,
            letterSpacing = 2.sp
        )
    }
}
