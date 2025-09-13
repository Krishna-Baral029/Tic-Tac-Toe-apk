package com.krishna.myapplication.tictactoe

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class TicTacToeGame {
    // Game board: 3x3 grid
    var board by mutableStateOf(Array(3) { Array(3) { "" } })
        private set

    // Current player: "X" or "O"
    var currentPlayer by mutableStateOf("X")
        private set

    // Game status
    var gameStatus by mutableStateOf(GameStatus.PLAYING)
        private set

    // Winning combination
    var winningCombination by mutableStateOf<List<Pair<Int, Int>>?>(null)
        private set

    fun makeMove(row: Int, col: Int): Boolean {
        // Check if the cell is empty and game is still playing
        if (board[row][col].isNotEmpty() || gameStatus != GameStatus.PLAYING) {
            return false
        }

        // Make the move
        val newBoard = board.map { it.copyOf() }.toTypedArray()
        newBoard[row][col] = currentPlayer
        board = newBoard

        // Check for win or draw
        checkGameStatus()

        // Switch player if game is still playing
        if (gameStatus == GameStatus.PLAYING) {
            currentPlayer = if (currentPlayer == "X") "O" else "X"
        }

        return true
    }

    private fun checkGameStatus() {
        // Check rows
        for (i in 0..2) {
            if (board[i][0].isNotEmpty() && 
                board[i][0] == board[i][1] && 
                board[i][1] == board[i][2]) {
                gameStatus = if (board[i][0] == "X") GameStatus.X_WON else GameStatus.O_WON
                winningCombination = listOf(Pair(i, 0), Pair(i, 1), Pair(i, 2))
                return
            }
        }

        // Check columns
        for (j in 0..2) {
            if (board[0][j].isNotEmpty() && 
                board[0][j] == board[1][j] && 
                board[1][j] == board[2][j]) {
                gameStatus = if (board[0][j] == "X") GameStatus.X_WON else GameStatus.O_WON
                winningCombination = listOf(Pair(0, j), Pair(1, j), Pair(2, j))
                return
            }
        }

        // Check diagonals
        if (board[0][0].isNotEmpty() && 
            board[0][0] == board[1][1] && 
            board[1][1] == board[2][2]) {
            gameStatus = if (board[0][0] == "X") GameStatus.X_WON else GameStatus.O_WON
            winningCombination = listOf(Pair(0, 0), Pair(1, 1), Pair(2, 2))
            return
        }

        if (board[0][2].isNotEmpty() && 
            board[0][2] == board[1][1] && 
            board[1][1] == board[2][0]) {
            gameStatus = if (board[0][2] == "X") GameStatus.X_WON else GameStatus.O_WON
            winningCombination = listOf(Pair(0, 2), Pair(1, 1), Pair(2, 0))
            return
        }

        // Check for draw
        var isBoardFull = true
        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j].isEmpty()) {
                    isBoardFull = false
                    break
                }
            }
            if (!isBoardFull) break
        }

        if (isBoardFull) {
            gameStatus = GameStatus.DRAW
        }
    }

    fun resetGame() {
        board = Array(3) { Array(3) { "" } }
        currentPlayer = "X"
        gameStatus = GameStatus.PLAYING
        winningCombination = null
    }
}

enum class GameStatus {
    PLAYING,
    X_WON,
    O_WON,
    DRAW
}