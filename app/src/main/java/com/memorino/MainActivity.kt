package com.memorino

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.gridlayout.widget.GridLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val NUM_PAIRS = 8

class MainActivity : AppCompatActivity() {

    private lateinit var cardContainer: GridLayout
    private val cardImages = mutableListOf<Int>()
    private val cards = mutableListOf<ImageView>()
    private var flippedCard: ImageView? = null
    private var isChecking = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cardContainer = findViewById(R.id.card_container)

        val imageResources = listOf(
            R.drawable.six_piki,
            R.drawable.ten_boobi,
            R.drawable.nine_tref,
            R.drawable.eight_piki,
            R.drawable.tuz_heart,
            R.drawable.tuz_piki,
            R.drawable.tuz_boobi,
            R.drawable.tuz_tref,
        )

        for (i in 0 until NUM_PAIRS) {
            cardImages.add(imageResources[i])
            cardImages.add(imageResources[i])
        }
        cardImages.shuffle()

        val density = resources.displayMetrics.density
        val cardWidth = (80 * density).toInt()
        val cardHeight = (120 * density).toInt()
        val cardMargin = (4 * density).toInt()

        for (i in 0 until cardImages.size) {
            val card = ImageView(this)
            val params = GridLayout.LayoutParams().apply {
                width = cardWidth
                height = cardHeight
                setMargins(cardMargin, cardMargin, cardMargin, cardMargin)
            }
            card.layoutParams = params
            card.scaleType = ImageView.ScaleType.CENTER_CROP

            card.setImageResource(R.drawable.card_back) // Shirt
            card.tag = cardImages[i]
            card.setOnClickListener { flipCard(it as ImageView) }
            cards.add(card)
            cardContainer.addView(card)
        }
    }

    private fun flipCard(card: ImageView) {
        if (isChecking || card == flippedCard) {
            return
        }

        card.setImageResource(card.tag as Int)

        if (flippedCard == null) {
            // Первая карта перевернута
            flippedCard = card
        } else {
            // Вторая карта перевернута
            isChecking = true
            if (flippedCard?.tag == card.tag) {
                // Совпали
                GlobalScope.launch(Dispatchers.Main) {
                    delay(1000)
                    flippedCard?.visibility = View.INVISIBLE
                    card.visibility = View.INVISIBLE
                    flippedCard = null
                    isChecking = false
                    checkWinCondition()
                }
            } else {
                // Не совпали
                GlobalScope.launch(Dispatchers.Main) {
                    delay(1000)
                    flippedCard?.setImageResource(R.drawable.card_back)
                    card.setImageResource(R.drawable.card_back)
                    flippedCard = null
                    isChecking = false
                }
            }
        }
    }

    private fun checkWinCondition() {
        if (cards.all { it.visibility == View.INVISIBLE }) {
            Toast.makeText(this, R.string.win, Toast.LENGTH_LONG).show()
        }
    }
}
