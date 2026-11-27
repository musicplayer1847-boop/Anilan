package com.example.animestream

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage

// Theme Colors matching your screenshots
val DarkBg = Color(0xFF131318)
val CardDark = Color(0xFF1E1E26)
val CrimsonRed = Color(0xFFE52534)
val TextGray = Color(0xFF9E9EA7)

data class AnimeItem(
    val id: String,
    val title: String,
    val genres: String,
    val posterUrl: String,
    val rating: String = "PG-13",
    val isHd: Boolean = true,
    val streamUrl: String = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
)

val sampleTopHits = listOf(
    AnimeItem("1", "Attack on Titan", "Action, Dark Fantasy", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=500"),
    AnimeItem("2", "Demon Slayer", "Action, Shounen, Martial Arts", "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=500"),
    AnimeItem("3", "Spy x Family", "Action, Comedy", "https://images.unsplash.com/photo-1541562232579-512a21360020?w=500")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = DarkBg, surface = CardDark)) {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        HomeScreen(onOpenPlayer = { navController.navigate("player") })
                    }
                    composable("player") {
                        PlayerScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(onOpenPlayer: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = DarkBg,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF18181F), tonalElevation = 8.dp) {
                val items = listOf(
                    Pair("Home", Icons.Filled.Home),
                    Pair("Release Cal.", Icons.Outlined.DateRange),
                    Pair("My List", Icons.Outlined.BookmarkBorder),
                    Pair("Download", Icons.Outlined.Download),
                    Pair("Profile", Icons.Outlined.Person)
                )
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(item.second, contentDescription = item.first) },
                        label = { Text(item.first, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CrimsonRed,
                            selectedTextColor = CrimsonRed,
                            unselectedIconColor = TextGray,
                            unselectedTextColor = TextGray,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
        ) {
            // 1. Featured Hero Banner
            item {
                FeaturedHeroBanner(onPlayClick = onOpenPlayer)
            }

            // 2. Top Hits Anime (Numbered 1, 2, 3...)
            item {
                SectionHeader(title = "Top Hits Anime")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(sampleTopHits) { index, anime ->
                        RankedAnimeCard(
                            rank = index + 1,
                            anime = anime,
                            onClick = onOpenPlayer
                        )
                    }
                }
            }

            // 3. New Episode Releases
            item {
                Spacer(modifier = Modifier.height(16.dp))
                SectionHeader(title = "New Episode Releases")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sampleTopHits.reversed()) { anime ->
                        NewReleaseCard(anime = anime, onClick = onOpenPlayer)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun FeaturedHeroBanner(onPlayClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp)
    ) {
        AsyncImage(
            model = "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=800",
            contentDescription = "Featured Anime",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Bottom & Top dark gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x66000000), Color.Transparent, DarkBg),
                        startY = 0f,
                        endY = 950f
                    )
                )
        )
        // Top App Bar (Logo + Search + Notification)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(CrimsonRed),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                Icon(Icons.Outlined.Notifications, contentDescription = "Alerts", tint = Color.White)
            }
        }
        // Bottom Title & Buttons
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Text(
                text = "Demon Slayer: Kimetsu...",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Action, Shounen, Martial Arts, Adventure...",
                color = Color.LightGray,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onPlayClick,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Play", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { },
                    border = BorderStroke(1.dp, Color.White),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("My List", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text("See all", color = CrimsonRed, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun RankedAnimeCard(rank: Int, anime: AnimeItem, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(135.dp)
            .height(190.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = anime.posterUrl,
            contentDescription = anime.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Top Badges (PG-13 & HD)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(color = Color(0xAA000000), shape = RoundedCornerShape(4.dp)) {
                Text(anime.rating, color = Color.White, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
            }
            Surface(color = CrimsonRed, shape = RoundedCornerShape(4.dp)) {
                Text("HD", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
            }
        }
        // Bottom Left Rank Number
        Text(
            text = "$rank",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 10.dp, bottom = 4.dp)
        )
    }
}

@Composable
fun NewReleaseCard(anime: AnimeItem, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(150.dp)
            .height(105.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = anime.posterUrl,
            contentDescription = anime.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// ==========================================
// SECOND SCREEN: VIDEO PLAYER & EPISODES
// ==========================================
@Composable
fun PlayerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var selectedAudio by remember { mutableStateOf("Dub") }
    var selectedServer by remember { mutableStateOf("Server D1") }
    var selectedEp by remember { mutableIntStateOf(1) }
    var searchEp by remember { mutableStateOf("") }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4")))
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .statusBarsPadding()
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Episode $selectedEp", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(Icons.Outlined.Subtitles, contentDescription = "CC", tint = Color.White)
                Icon(Icons.Outlined.Cast, contentDescription = "Cast", tint = Color.White)
            }
        }

        // Native Video Player Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(Color.Black)
        ) {
            AndroidView(
                factory = {
                    PlayerView(it).apply {
                        player = exoPlayer
                        useController = true
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // "You are watching Episode X" Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardDark)
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row {
                Text("You are watching ", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Episode $selectedEp", color = CrimsonRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Sub / Dub Tabs
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Sub", "Dub").forEach { mode ->
                val isSelected = selectedAudio == mode
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedAudio = mode }
                        .padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = mode,
                        color = if (isSelected) CrimsonRed else TextGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(if (isSelected) CrimsonRed else Color(0xFF2B2B36))
                    )
                }
            }
        }

        // Server Selection Pills (Server D1, Server D2)
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf("Server D1", "Server D2").forEach { server ->
                val isSelected = selectedServer == server
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) CrimsonRed else CardDark)
                        .border(1.dp, if (isSelected) CrimsonRed else Color(0xFF3A3A48), RoundedCornerShape(50))
                        .clickable { selectedServer = server }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = server,
                        color = if (isSelected) Color.White else TextGray,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // List of Episodes Header + Search Box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("List of episodes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("EPS: 1-4  ⌄", color = CrimsonRed, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
            OutlinedTextField(
                value = searchEp,
                onValueChange = { searchEp = it },
                placeholder = { Text("Number of Ep", color = TextGray, fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextGray, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color(0xFF3A3A48),
                    focusedBorderColor = CrimsonRed,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .width(165.dp)
                    .height(50.dp)
            )
        }

        // Episode Grid (1, 2, 3, 4)
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(4) { index ->
                val epNum = index + 1
                val isSelected = selectedEp == epNum
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) CrimsonRed else CardDark)
                        .clickable { selectedEp = epNum },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$epNum",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        // Bottom Comments Card
        Surface(
            color = CardDark,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Comments 180", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.Gray)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "before this anime starts, I request all of you don't Quarrel here....",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        maxLines = 2
                    )
                }
            }
        }
    }
}
