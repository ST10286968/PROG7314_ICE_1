package com.example.prog7314_ice_1

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class LeaderboardActivity : AppCompatActivity() {
    private lateinit var firestore: FirebaseFirestore
    private lateinit var listView: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)

        firestore = FirebaseFirestore.getInstance()
        listView = findViewById(R.id.listView)

        firestore.collection("scores")
            .orderBy("score", Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .addOnSuccessListener { result ->
                val scores = result.map {
                    "${it.getString("username")}: ${it.getLong("score")}"
                }
                listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, scores)
            }
    }
}