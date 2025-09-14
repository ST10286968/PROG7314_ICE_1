package com.example.prog7314_ice_1

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var  firestore: FirebaseFirestore


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        if(auth.currentUser == null){
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun gameOver(score: Int){
        val user = auth.currentUser ?: return
        val data = hashMapOf(
            "username" to user.email,
            "score" to score,
            "timestamp" to System.currentTimeMillis()
        )

        firestore.collection("scores").add(data)

        runOnUiThread{
            AlertDialog.Builder(this)
                .setTitle("Game Over")
                .setMessage("Your Score: $score")
                .setPositiveButton("Play Again"){ _, _ ->
                    recreate()
                }
                .setNegativeButton("Leaderboard"){ _, _ ->
                    startActivity(Intent(this, LeaderboardActivity::class.java))
                }
                .show()
        }
    }
}