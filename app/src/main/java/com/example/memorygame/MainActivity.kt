package com.example.memorygame

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.unit.IntOffset
import kotlin.random.Random

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MemoryGame(maxMoves = 20)
        }
    }
}

@Composable
fun MemoryGame(maxMoves: Int = 20) {

    val images = listOf(
        R.drawable.img1,
        R.drawable.img2,
        R.drawable.img3,
        R.drawable.img4,
        R.drawable.img5,
        R.drawable.img6,
        R.drawable.img7,
        R.drawable.img8
    )

    var moves by remember { mutableStateOf(0) }

    var cards by remember {
        mutableStateOf(
            (images + images).shuffled().mapIndexed { index, img ->
                CardModel(index, img)
            }
        )
    }

    var firstCardIndex by remember { mutableStateOf<Int?>(null) }
    var gameOver by remember { mutableStateOf(false) }

    var winPlayed by remember { mutableStateOf(false) }
    var losePlayed by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val correctSound = remember { MediaPlayer.create(context, R.raw.correct) }
    val wrongSound = remember { MediaPlayer.create(context, R.raw.wrong) }
    val flipSound = remember { MediaPlayer.create(context, R.raw.flip) }
    val winSound = remember { MediaPlayer.create(context, R.raw.win) }
    val loseSound = remember { MediaPlayer.create(context, R.raw.lose) }

    fun playSound(player: MediaPlayer) {
        player.seekTo(0)
        player.start()
    }

    val hasWon = cards.all { it.isMatched }

    LaunchedEffect(hasWon) {
        if (hasWon && !winPlayed) {
            playSound(winSound)
            winPlayed = true
        }
    }

    LaunchedEffect(gameOver) {
        if (gameOver && !hasWon && !losePlayed) {
            playSound(loseSound)
            losePlayed = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Moves: $moves / $maxMoves",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.height(420.dp)
        ) {

            itemsIndexed(cards) { index, card ->

                MemoryCard(card) {

                    if (gameOver || hasWon) return@MemoryCard

                    if (!card.isFlipped && !card.isMatched) {

                        playSound(flipSound)

                        cards = cards.toMutableList().also {
                            it[index] = it[index].copy(isFlipped = true)
                        }

                        if (firstCardIndex == null) {

                            firstCardIndex = index

                        } else {

                            moves++

                            val first = firstCardIndex!!
                            val second = index

                            if (cards[first].image == card.image) {

                                cards = cards.toMutableList().also {
                                    it[first] = it[first].copy(isMatched = true)
                                    it[second] = it[second].copy(isMatched = true)
                                }

                                playSound(correctSound)

                            } else {

                                playSound(wrongSound)

                                scope.launch {

                                    delay(800)

                                    cards = cards.toMutableList().also {
                                        it[first] = it[first].copy(isFlipped = false)
                                        it[second] = it[second].copy(isFlipped = false)
                                    }
                                }
                            }

                            firstCardIndex = null
                        }

                        if (moves >= maxMoves && !hasWon) {
                            gameOver = true
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {

            moves = 0
            firstCardIndex = null
            gameOver = false
            winPlayed = false
            losePlayed = false

            cards = (images + images)
                .shuffled()
                .mapIndexed { index, img ->
                    CardModel(index, img)
                }

        }) {

            Text("Restart Game")
        }

        Spacer(modifier = Modifier.height(20.dp))

        when {

            hasWon -> {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    ConfettiAnimation()

                    Text(
                        text = "🎉 You Win!",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }

            gameOver -> {

                Text(
                    text = "❌ Game Over! Max moves reached",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }
    }
}

@Composable
fun MemoryCard(card: CardModel, onClick: () -> Unit) {

    val rotation by animateFloatAsState(
        targetValue = if (card.isFlipped || card.isMatched) 180f else 0f,
        label = ""
    )

    Card(
        modifier = Modifier
            .padding(6.dp)
            .size(80.dp)
            .graphicsLayer {

                rotationY = rotation
                cameraDistance = 8 * density
            }
            .clickable { onClick() }
    ) {

        if (rotation <= 90f) {

            Image(
                painter = painterResource(R.drawable.back_card),
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )

        } else {

            Image(
                painter = painterResource(card.image),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            )
        }
    }
}

@Composable
fun ConfettiAnimation() {

    val particles = remember { List(40) { Animatable(0f) } }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {

        particles.forEach { anim ->

            scope.launch {

                anim.animateTo(
                    targetValue = 800f,
                    animationSpec = tween(
                        durationMillis = Random.nextInt(1200, 2000)
                    )
                )
            }
        }
    }

    Box(
        Modifier.fillMaxSize()
    ) {

        particles.forEachIndexed { index, anim ->

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = Random.nextInt(0, 900),
                            y = anim.value.toInt()
                        )
                    }
                    .size(10.dp)
                    .background(
                        listOf(
                            Color.Red,
                            Color.Yellow,
                            Color.Green,
                            Color.Blue,
                            Color.Magenta
                        ).random()
                    )
            )
        }
    }
}