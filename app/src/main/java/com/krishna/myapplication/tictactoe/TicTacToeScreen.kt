package com.krishna.myapplication.tictactoe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TicTacToeScreen() {
    val game = remember { TicTacToeGame() }
    var gameMode by remember { mutableStateOf(GameMode.HUMAN_VS_HUMAN) }
    var botDifficulty by remember { mutableStateOf(BotDifficulty.EASY) }
    
    val context = LocalContext.current
    val soundManager = remember { SoundManager(context) }
    val botPlayer = remember(botDifficulty) { BotPlayer(botDifficulty) }

    LaunchedEffect(Unit) {
        soundManager.initialize()
    }

    DisposableEffect(Unit) {
        onDispose {
            soundManager.release()
        }
    }

    fun makeMove(row: Int, col: Int) {
        if (game.makeMove(row, col)) {
            soundManager.playMoveSound()
            // Play win or draw sound if game ended
            when (game.gameStatus) {
                GameStatus.X_WON, GameStatus.O_WON -> {
                    soundManager.playWinSound()
                }
                GameStatus.DRAW -> {
                    soundManager.playDrawSound()
                }
                else -> {}
            }
            
            // If playing against bot and it's bot's turn
            if (gameMode == GameMode.HUMAN_VS_BOT && game.currentPlayer == "O" && game.gameStatus == GameStatus.PLAYING) {
                // Let the bot make a move after a short delay
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    val botMove = botPlayer.makeMove(game.board)
                    if (botMove != null) {
                        makeMove(botMove.first, botMove.second)
                    }
                }, 500)
            }
        }
    }

    fun resetGame() {
        game.resetGame()
        soundManager.playMoveSound() // Play sound on reset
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
            text = when (game.gameStatus) {
                GameStatus.PLAYING -> if (gameMode == GameMode.HUMAN_VS_BOT && game.currentPlayer == "O") 
                    "Bot's Turn" else "Player ${game.currentPlayer}'s Turn"
                GameStatus.X_WON -> "Player X Wins!"
                GameStatus.O_WON -> if (gameMode == GameMode.HUMAN_VS_BOT) "Bot Wins!" else "Player O Wins!"
                GameStatus.DRAW -> "It's a Draw!"
            },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = when (game.gameStatus) {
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
                                        (gameMode == GameMode.HUMAN_VS_BOT && game.currentPlayer == "X")) {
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
                            val cellValue = game.board[row][col]
                            val isWinningCell = game.winningCombination?.any { it.first == row && it.second == col } == true

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (isWinningCell) {
                                            if (game.gameStatus == GameStatus.X_WON) Color.Green.copy(alpha = 0.3f)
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

enum class GameMode {
    HUMAN_VS_HUMAN,
    HUMAN_VS_BOT
}