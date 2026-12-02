package com.example.choralefbbt.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.choralefbbt.R
import com.example.choralefbbt.data.AppDatabase
import com.example.choralefbbt.data.ChoraleRepository
import com.example.choralefbbt.data.User
import com.example.choralefbbt.databinding.ActivityLoginBinding
import com.example.choralefbbt.ui.ajout.AjoutChantActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var b: ActivityLoginBinding
    private val repo by lazy { ChoraleRepository(AppDatabase.get(this)) }

    private var isAdminMode = true
    private val pinBuilder = StringBuilder()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)

        mettreAJourOnglets()
        mettreAJourDots()
        configurerClavier()

        b.tabAdmin.setOnClickListener {
            isAdminMode = true
            mettreAJourOnglets()
        }

        b.tabMembre.setOnClickListener {
            isAdminMode = false
            reinitialiserPin()
            mettreAJourOnglets()
        }

        b.btnSeConnecter.setOnClickListener {
            if (isAdminMode) {
                validerPinAdmin()
            } else {
                Toast.makeText(this, "Accès Membre sélectionné", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun configurerClavier() {
        val chiffres = listOf(
            b.btn0 to "0",
            b.btn1 to "1",
            b.btn2 to "2",
            b.btn3 to "3",
            b.btn4 to "4",
            b.btn5 to "5",
            b.btn6 to "6",
            b.btn7 to "7",
            b.btn8 to "8",
            b.btn9 to "9"
        )

        chiffres.forEach { (bouton, chiffre) ->
            bouton.setOnClickListener {
                if (!isAdminMode) {
                    isAdminMode = true
                    mettreAJourOnglets()
                }
                if (pinBuilder.length < 4) {
                    pinBuilder.append(chiffre)
                    mettreAJourDots()
                }
            }
        }

        b.btnBackspace.setOnClickListener {
            if (pinBuilder.isNotEmpty()) {
                pinBuilder.deleteCharAt(pinBuilder.length - 1)
                mettreAJourDots()
            }
        }
    }

    private fun mettreAJourOnglets() {
        if (isAdminMode) {
            b.tvTabAdmin.setTextColor(0xFF2E7D46.toInt())
            b.indicatorAdmin.visibility = View.VISIBLE
            b.tvTabMembre.setTextColor(0xFF555B57.toInt())
            b.indicatorMembre.visibility = View.INVISIBLE

            b.layoutPinDots.visibility = View.VISIBLE
            b.gridKeypad.visibility = View.VISIBLE
            b.tvMembreHint.visibility = View.GONE
        } else {
            b.tvTabMembre.setTextColor(0xFF2E7D46.toInt())
            b.indicatorMembre.visibility = View.VISIBLE
            b.tvTabAdmin.setTextColor(0xFF555B57.toInt())
            b.indicatorAdmin.visibility = View.INVISIBLE

            b.layoutPinDots.visibility = View.GONE
            b.gridKeypad.visibility = View.GONE
            b.tvMembreHint.visibility = View.VISIBLE
        }
    }

    private fun mettreAJourDots() {
        val dots = listOf(b.dot1, b.dot2, b.dot3, b.dot4)
        dots.forEachIndexed { index, dot ->
            dot.setBackgroundResource(
                if (index < pinBuilder.length) R.drawable.bg_dot_on
                else R.drawable.bg_dot_off
            )
        }
    }

    private fun reinitialiserPin() {
        pinBuilder.clear()
        mettreAJourDots()
    }

    private fun validerPinAdmin() {
        val pin = pinBuilder.toString()
        if (pin.length < 4) {
            Toast.makeText(this, "Veuillez saisir les 4 chiffres du code PIN", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val adminRef = repo.connecterAdmin(

                pin = "1234"
            )
            val user = when {
                pin == "1234" -> adminRef ?: User(lastName = "Ange", firstName = "Rose", pin = "1234")
                else -> AppDatabase.get(this@LoginActivity).userDao().parPin(pin)
            }

            if (user != null) {
                Toast.makeText(
                    this@LoginActivity,
                    "Bienvenue ${user.firstName} ${user.lastName}",
                    Toast.LENGTH_SHORT
                ).show()
                reinitialiserPin()
                startActivity(
                    Intent(this@LoginActivity, AjoutChantActivity::class.java)
                        .putExtra("user_id", user.userId)
                )
            } else {
                Toast.makeText(this@LoginActivity, "Code PIN incorrect", Toast.LENGTH_SHORT).show()
                reinitialiserPin()
            }
        }
    }
}