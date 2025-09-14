package com.example.prog7314_ice_1

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.*
import kotlin.random.Random

class GameView(context: Context, attrs: AttributeSet? = null) : SurfaceView(context, attrs), Runnable {

    private var playing = false
    private val paint = Paint()
    private var thread: Thread? = null

    private val snake = mutableListOf<Pair<Int, Int>>()
    private var direction = "RIGHT"
    private var food = Pair(5, 5)
    private val blockSize = 50
    private var score = 0

    init {
        holder.addCallback(object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder){
                resetGame()
                playing = true
                thread = Thread(this@GameView)
                thread?.start()
            }
            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int){}
            override fun surfaceDestroyed(holder: SurfaceHolder) { playing = false }
        })

        // Swipe detection
        setOnTouchListener(object : OnSwipeTouchListener(context) {
            override fun onSwipeTop() { if (direction != "DOWN") direction = "UP" }
            override fun onSwipeBottom() { if (direction != "UP") direction = "DOWN" }
            override fun onSwipeLeft() { if (direction != "RIGHT") direction = "LEFT" }
            override fun onSwipeRight() { if (direction != "LEFT") direction = "RIGHT" }
        })
    }

    private fun spawnFood() {
        food = Pair(Random.nextInt(1, width / blockSize), Random.nextInt(1, height / blockSize))
    }

    override fun run() {
        while (playing) {
            update()
            drawGame()
            Thread.sleep(150)
        }
    }

    private fun update() {
        val head = snake.first()
        val newHead = when (direction) {
            "UP" -> Pair(head.first, head.second - 1)
            "DOWN" -> Pair(head.first, head.second + 1)
            "LEFT" -> Pair(head.first - 1, head.second)
            else -> Pair(head.first + 1, head.second)
        }

        // Collision check
        if (newHead.first < 0 || newHead.second < 0 ||
            newHead.first >= width / blockSize || newHead.second >= height / blockSize ||
            snake.contains(newHead)) {
            playing = false
            (context as MainActivity).gameOver(score)
            return
        }

        snake.add(0, newHead)

        if (newHead == food) {
            score++
            spawnFood()
        } else {
            snake.removeAt(snake.size - 1)
        }
    }

    fun resetGame() {
        snake.clear()
        snake.add(Pair(5, 5)) // starting point
        direction = "RIGHT"
        score = 0
        spawnFood()
    }

    private fun drawGame() {
        if (!holder.surface.isValid) return
        val canvas = holder.lockCanvas()
        canvas.drawColor(Color.BLACK)

        // Snake
        paint.color = Color.GREEN
        snake.forEach {
            canvas.drawRect(
                (it.first * blockSize).toFloat(),
                (it.second * blockSize).toFloat(),
                ((it.first + 1) * blockSize).toFloat(),
                ((it.second + 1) * blockSize).toFloat(),
                paint
            )
        }

        // Food
        paint.color = Color.RED
        canvas.drawRect(
            (food.first * blockSize).toFloat(),
            (food.second * blockSize).toFloat(),
            ((food.first + 1) * blockSize).toFloat(),
            ((food.second + 1) * blockSize).toFloat(),
            paint
        )

        // Score
        paint.color = Color.WHITE
        paint.textSize = 50f
        canvas.drawText("Score: $score", 50f, 100f, paint)

        holder.unlockCanvasAndPost(canvas)
    }
}
