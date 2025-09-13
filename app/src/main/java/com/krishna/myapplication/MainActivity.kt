package com.krishna.myapplication

import android.media.ToneGenerator
import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.krishna.myapplication.tictactoe.BotDifficulty
import com.krishna.myapplication.tictactoe.BotPlayer
import com.krishna.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TicTacToeGame()
                }
            }
        }
    }
}

@Composable
fun TicTacToeGame() {
    var board by remember { mutableStateOf(Array(3) { Array(3) { "" } }) }
    var currentPlayer by remember { mutableStateOf("X") }
    var gameStatus by remember { mutableStateOf(GameStatus.PLAYING) }
    var winningCombination by remember { mutableStateOf<List<Pair<Int, Int>>?>(null) }
    var gameMode by remember { mutableStateOf(GameMode.HUMAN_VS_HUMAN) }
    var botDifficulty by remember { mutableStateOf(BotDifficulty.EASY) }
    
    val context = LocalContext.current
    val toneGenerator = remember { 
        ToneGenerator(AudioManager.STREAM_MUSIC, ToneGenerator.MAX_VOLUME) 
    }
    val botPlayer = remember(botDifficulty) { BotPlayer(botDifficulty) }

    DisposableEffect(Unit) {
        onDispose {
            toneGenerator.release()
        }
    }

    fun checkGameStatus(currentBoard: Array<Array<String>>) {
        // Check rows
        for (i in 0..2) {
            if (currentBoard[i][0].isNotEmpty() && 
                currentBoard[i][0] == currentBoard[i][1] && 
                currentBoard[i][1] == currentBoard[i][2]) {
                gameStatus = if (currentBoard[i][0] == "X") GameStatus.X_WON else GameStatus.O_WON
                winningCombination = listOf(Pair(i, 0), Pair(i, 1), Pair(i, 2))
                // Play win sound
                toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 300)
                return
            }
        }

        // Check columns
        for (j in 0..2) {
            if (currentBoard[0][j].isNotEmpty() && 
                currentBoard[0][j] == currentBoard[1][j] && 
                currentBoard[1][j] == currentBoard[2][j]) {
                gameStatus = if (currentBoard[0][j] == "X") GameStatus.X_WON else GameStatus.O_WON
                winningCombination = listOf(Pair(0, j), Pair(1, j), Pair(2, j))
                // Play win sound
                toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 300)
                return
            }
        }

        // Check diagonals
        if (currentBoard[0][0].isNotEmpty() && 
            currentBoard[0][0] == currentBoard[1][1] && 
            currentBoard[1][1] == currentBoard[2][2]) {
            gameStatus = if (currentBoard[0][0] == "X") GameStatus.X_WON else GameStatus.O_WON
            winningCombination = listOf(Pair(0, 0), Pair(1, 1), Pair(2, 2))
            // Play win sound
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 300)
            return
        }

        if (currentBoard[0][2].isNotEmpty() && 
            currentBoard[0][2] == currentBoard[1][1] && 
            currentBoard[1][1] == currentBoard[2][0]) {
            gameStatus = if (currentBoard[0][2] == "X") GameStatus.X_WON else GameStatus.O_WON
            winningCombination = listOf(Pair(0, 2), Pair(1, 1), Pair(2, 0))
            // Play win sound
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 300)
            return
        }

        // Check for draw
        var isBoardFull = true
        for (i in 0..2) {
            for (j in 0..2) {
                if (currentBoard[i][j].isEmpty()) {
                    isBoardFull = false
                    break
                }
            }
            if (!isBoardFull) break
        }

        if (isBoardFull) {
            gameStatus = GameStatus.DRAW
            // Play draw sound
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_NETWORK_LITE, 300)
        }
    }

    fun makeMove(row: Int, col: Int): Boolean {
        // Check if the cell is empty and game is still playing
        if (board[row][col].isNotEmpty() || gameStatus != GameStatus.PLAYING) {
            return false
        }

        // Play move sound
        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 100)

        // Make the move
        val newBoard = board.map { it.copyOf() }.toTypedArray()
        newBoard[row][col] = currentPlayer
        board = newBoard

        // Check for win or draw
        checkGameStatus(newBoard)

        // Switch player if game is still playing
        if (gameStatus == GameStatus.PLAYING) {
            currentPlayer = if (currentPlayer == "X") "O" else "X"
            
            // If playing against bot and it's bot's turn
            if (gameMode == GameMode.HUMAN_VS_BOT && currentPlayer == "O" && gameStatus == GameStatus.PLAYING) {
                // Let the bot make a move after a short delay
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    val botMove = botPlayer.makeMove(board)
                    if (botMove != null) {
                        makeMove(botMove.first, botMove.second)
                    }
                }, 500)
            }
        }

        return true
    }

    fun resetGame() {
        board = Array(3) { Array(3) { "" } }
        currentPlayer = "X"
        gameStatus = GameStatus.PLAYING
        winningCombination = null
        // Play reset sound
        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Title
        Text(
            text = "Tic Tac Toe",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Game mode selection
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = {
                    gameMode = GameMode.HUMAN_VS_HUMAN
                    resetGame()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (gameMode == GameMode.HUMAN_VS_HUMAN) 
                        MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Text("2 Players")
            }
            
            Button(
                onClick = {
                    gameMode = GameMode.HUMAN_VS_BOT
                    resetGame()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (gameMode == GameMode.HUMAN_VS_BOT) 
                        MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Text("vs Bot")
            }
        }

        // Bot difficulty selection (only visible in bot mode)
        if (gameMode == GameMode.HUMAN_VS_BOT) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { 
                        botDifficulty = BotDifficulty.EASY
                        resetGame()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (botDifficulty == BotDifficulty.EASY) 
                            MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Text("Easy")
                }
                
                Button(
                    onClick = { 
                        botDifficulty = BotDifficulty.MEDIUM
                        resetGame()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (botDifficulty == BotDifficulty.MEDIUM) 
                            MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Text("Medium")
                }
                
                Button(
                    onClick = { 
                        botDifficulty = BotDifficulty.INSANE
                        resetGame()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (botDifficulty == BotDifficulty.INSANE) 
                            MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Text("Insane")
                }
            }
        }

        // Status text
        Text(
            text = when (gameStatus) {
                GameStatus.PLAYING -> if (gameMode == GameMode.HUMAN_VS_BOT && currentPlayer == "O") 
                    "Bot's Turn" else "Player ${currentPlayer}'s Turn"
                GameStatus.X_WON -> "Player X Wins!"
                GameStatus.O_WON -> if (gameMode == GameMode.HUMAN_VS_BOT) "Bot Wins!" else "Player O Wins!"
                GameStatus.DRAW -> "It's a Draw!"
            },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = when (gameStatus) {
                GameStatus.X_WON -> Color.Green
                GameStatus.O_WON -> Color.Green
                GameStatus.DRAW -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.onBackground
            },
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Game board
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    RoundedCornerShape(16.dp)
                )
        ) {
            for (row in 0..2) {
                Row(
                    modifier = Modifier.weight(1f)
                ) {
                    for (col in 0..2) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clickable {
                                    // Only allow human player to make moves
                                    if (gameMode == GameMode.HUMAN_VS_HUMAN || 
                                        (gameMode == GameMode.HUMAN_VS_BOT && currentPlayer == "X")) {
                                        makeMove(row, col)
                                    }
                                }
                                .border(
                                    BorderStroke(
                                        if (col < 2) 1.dp else 0.dp,
                                        MaterialTheme.colorScheme.outlineVariant
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            // Draw X or O
                            val cellValue = board[row][col]
                            val isWinningCell = winningCombination?.any { it.first == row && it.second == col } == true

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (isWinningCell) {
                                            if (gameStatus == GameStatus.X_WON) Color.Green.copy(alpha = 0.3f)
                                            else Color.Green.copy(alpha = 0.3f)
                                        } else Color.Transparent
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cellValue,
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (cellValue) {
                                        "X" -> MaterialTheme.colorScheme.primary
                                        "O" -> MaterialTheme.colorScheme.secondary
                                        else -> Color.Transparent
                                    }
                                )
                            }
                        }

                        // Vertical divider (except for last column)
                        if (col < 2) {
                            Spacer(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                        }
                    }
                }

                // Horizontal divider (except for last row)
                if (row < 2) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )
                }
            }
        }

        // Reset button
        Button(
            onClick = {
                resetGame()
            },
            modifier = Modifier
                .padding(top = 24.dp)
                .height(50.dp)
                .fillMaxWidth(0.5f),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Reset Game",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

enum class GameStatus {
    PLAYING,
    X_WON,
    O_WON,
    DRAW
}

enum class GameMode {
    HUMAN_VS_HUMAN,
    HUMAN_VS_BOT
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyApplicationTheme {
        TicTacToeGame()
    }
}