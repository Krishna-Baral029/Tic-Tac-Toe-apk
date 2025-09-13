package com.krishna.myapplication.tictactoe

import kotlin.random.Random

class BotPlayer(private val difficulty: BotDifficulty) {
    
    fun makeMove(board: Array<Array<String>>): Pair<Int, Int>? {
        return when (difficulty) {
            BotDifficulty.EASY -> makeVeryEasyMove(board)
            BotDifficulty.MEDIUM -> {
                // 50% chance of making a smart move, 50% chance of making a random move
                if (Random.nextBoolean()) {
                    makeSmartMove(board)
                } else {
                    makeRandomMove(board)
                }
            }
            BotDifficulty.INSANE -> makeBestMove(board)
        }
    }
    
    private fun makeVeryEasyMove(board: Array<Array<String>>): Pair<Int, Int>? {
        // For very easy mode, make it child-friendly:
        // 1. 40% chance to make a completely random move (ignoring any strategy)
        // 2. 60% chance to make a somewhat smart move (but still with mistakes)
        
        if (Random.nextInt(100) < 40) {
            // Make a completely random move
            return makeRandomMove(board)
        } else {
            // Make a somewhat smart move but with mistakes
            // Sometimes even miss obvious winning moves or blocking opportunities
            if (Random.nextInt(100) < 50) {
                // 50% chance to make a random move even when there's a better option
                return makeRandomMove(board)
            } else {
                // 50% chance to make a somewhat smart move
                return makeChildFriendlySmartMove(board)
            }
        }
    }
    
    private fun makeChildFriendlySmartMove(board: Array<Array<String>>): Pair<Int, Int>? {
        // Even in "smart" mode for easy bot, make mistakes:
        
        // Sometimes try to win
        if (Random.nextInt(100) < 60) { // 60% chance to look for winning move
            for (i in 0..2) {
                for (j in 0..2) {
                    if (board[i][j].isEmpty()) {
                        val newBoard = copyBoard(board)
                        newBoard[i][j] = "O"
                        if (checkWin(newBoard, "O")) {
                            // 50% chance to actually take the winning move
                            if (Random.nextInt(100) < 50) {
                                return Pair(i, j)
                            }
                        }
                    }
                }
            }
        }
        
        // Sometimes try to block
        if (Random.nextInt(100) < 70) { // 70% chance to look for blocking move
            for (i in 0..2) {
                for (j in 0..2) {
                    if (board[i][j].isEmpty()) {
                        val newBoard = copyBoard(board)
                        newBoard[i][j] = "X"
                        if (checkWin(newBoard, "X")) {
                            // 60% chance to actually block
                            if (Random.nextInt(100) < 60) {
                                return Pair(i, j)
                            }
                        }
                    }
                }
            }
        }
        
        // Otherwise make a random move
        return makeRandomMove(board)
    }
    
    private fun makeRandomMove(board: Array<Array<String>>): Pair<Int, Int>? {
        val emptyCells = mutableListOf<Pair<Int, Int>>()
        
        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j].isEmpty()) {
                    emptyCells.add(Pair(i, j))
                }
            }
        }
        
        return if (emptyCells.isNotEmpty()) {
            emptyCells[Random.nextInt(emptyCells.size)]
        } else {
            null
        }
    }
    
    private fun makeSmartMove(board: Array<Array<String>>): Pair<Int, Int>? {
        // Try to win if possible (70% chance to look for winning move)
        if (Random.nextInt(100) < 70) {
            for (i in 0..2) {
                for (j in 0..2) {
                    if (board[i][j].isEmpty()) {
                        val newBoard = copyBoard(board)
                        newBoard[i][j] = "O"
                        if (checkWin(newBoard, "O")) {
                            return Pair(i, j)
                        }
                    }
                }
            }
        }
        
        // Block player from winning (80% chance to look for blocking move)
        if (Random.nextInt(100) < 80) {
            for (i in 0..2) {
                for (j in 0..2) {
                    if (board[i][j].isEmpty()) {
                        val newBoard = copyBoard(board)
                        newBoard[i][j] = "X"
                        if (checkWin(newBoard, "X")) {
                            return Pair(i, j)
                        }
                    }
                }
            }
        }
        
        // Take center if available (60% chance)
        if (board[1][1].isEmpty() && Random.nextInt(100) < 60) {
            return Pair(1, 1)
        }
        
        // Take a corner if available (50% chance)
        val corners = listOf(Pair(0, 0), Pair(0, 2), Pair(2, 0), Pair(2, 2))
        val availableCorners = corners.filter { board[it.first][it.second].isEmpty() }
        if (availableCorners.isNotEmpty() && Random.nextInt(100) < 50) {
            return availableCorners[Random.nextInt(availableCorners.size)]
        }
        
        // Make a random move if no smart move is available
        return makeRandomMove(board)
    }
    
    private fun makeBestMove(board: Array<Array<String>>): Pair<Int, Int>? {
        // For the insane bot, we want to make the best possible move
        // This should be truly unbeatable
        
        // First, check if we can win immediately
        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j].isEmpty()) {
                    val newBoard = copyBoard(board)
                    newBoard[i][j] = "O"
                    if (checkWin(newBoard, "O")) {
                        return Pair(i, j)
                    }
                }
            }
        }
        
        // Second, check if we need to block the opponent from winning
        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j].isEmpty()) {
                    val newBoard = copyBoard(board)
                    newBoard[i][j] = "X"
                    if (checkWin(newBoard, "X")) {
                        return Pair(i, j)
                    }
                }
            }
        }
        
        // If we can't win immediately and don't need to block, 
        // check if this is the first move and take center if available
        if (isBoardEmpty(board) && board[1][1].isEmpty()) {
            return Pair(1, 1)
        }
        
        // Otherwise, use the minimax algorithm to find the best move
        val (_, move) = minimax(copyBoard(board), "O")
        return move
    }
    
    private fun minimax(board: Array<Array<String>>, player: String): Pair<Int, Pair<Int, Int>?> {
        // Check for terminal states
        if (checkWin(board, "O")) return Pair(10, null)   // O wins
        if (checkWin(board, "X")) return Pair(-10, null)  // X wins
        if (isBoardFull(board)) return Pair(0, null)      // Draw
        
        val opponent = if (player == "O") "X" else "O"
        var bestScore = if (player == "O") Int.MIN_VALUE else Int.MAX_VALUE
        var bestMove: Pair<Int, Int>? = null
        
        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j].isEmpty()) {
                    // Make the move on a copy of the board
                    val newBoard = copyBoard(board)
                    newBoard[i][j] = player
                    
                    // Recursively call minimax with the copied board
                    val (score, _) = minimax(newBoard, opponent)
                    
                    if (player == "O") {
                        // Maximizing player (O)
                        if (score > bestScore) {
                            bestScore = score
                            bestMove = Pair(i, j)
                        }
                    } else {
                        // Minimizing player (X)
                        if (score < bestScore) {
                            bestScore = score
                            bestMove = Pair(i, j)
                        }
                    }
                }
            }
        }
        
        return Pair(bestScore, bestMove)
    }
    
    private fun checkWin(board: Array<Array<String>>, player: String): Boolean {
        // Check rows
        for (i in 0..2) {
            if (board[i][0] == player && board[i][1] == player && board[i][2] == player) {
                return true
            }
        }
        
        // Check columns
        for (j in 0..2) {
            if (board[0][j] == player && board[1][j] == player && board[2][j] == player) {
                return true
            }
        }
        
        // Check diagonals
        if (board[0][0] == player && board[1][1] == player && board[2][2] == player) {
            return true
        }
        if (board[0][2] == player && board[1][1] == player && board[2][0] == player) {
            return true
        }
        
        return false
    }
    
    private fun isBoardFull(board: Array<Array<String>>): Boolean {
        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j].isEmpty()) {
                    return false
                }
            }
        }
        return true
    }
    
    private fun isBoardEmpty(board: Array<Array<String>>): Boolean {
        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j].isNotEmpty()) {
                    return false
                }
            }
        }
        return true
    }
    
    private fun copyBoard(board: Array<Array<String>>): Array<Array<String>> {
        return Array(3) { i -> Array(3) { j -> board[i][j] } }
    }
}

enum class BotDifficulty {
    EASY,
    MEDIUM,
    INSANE
}