package com.example.applock

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LockActivity : AppCompatActivity() {

    private var securityManager: SecurityManager? = null
    private lateinit var tvStatus: TextView
    private lateinit var etSecret: EditText
    private lateinit var btnUnlock: Button
    private lateinit var btnFingerprint: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lock)

        tvStatus = findViewById(R.id.tvStatus)
        etSecret = findViewById(R.id.etSecret)
        btnUnlock = findViewById(R.id.btnUnlock)
        btnFingerprint = findViewById(R.id.btnFingerprint)

        try {
            securityManager = SecurityManager(this)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "SecurityManager error: ${e.message}", Toast.LENGTH_LONG).show()
        }

        setupInputModeByLockType()

        btnUnlock.setOnClickListener {
            val entered = etSecret.text.toString()
            if (entered.isBlank()) {
                Toast.makeText(
                    this,
                    "කරුණාකර ඔබේ PIN / Pattern / Password ඇතුළත් කරන්න",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val manager = securityManager
            if (manager != null && manager.verifyCredential(entered)) {
                unlockSuccess()
            } else {
                etSecret.text.clear()
                tvStatus.text = "වැරදියි! නැවත උත්සාහ කරන්න"
                Toast.makeText(this, "Incorrect credential", Toast.LENGTH_SHORT).show()
            }
        }

        val manager = securityManager
        if (manager != null && manager.isBiometricEnabled() && BiometricHelper.canUseBiometric(this)) {
            btnFingerprint.visibility = View.VISIBLE
            btnFingerprint.setOnClickListener { triggerFingerprint() }
            triggerFingerprint()
        } else {
            btnFingerprint.visibility = View.GONE
        }
    }

    private fun setupInputModeByLockType() {
        val lockType = securityManager?.getLockType() ?: SecurityManager.TYPE_PIN
        when (lockType) {
            SecurityManager.TYPE_PIN -> {
                etSecret.hint = "PIN අංකය ගහන්න"
                etSecret.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
                tvStatus.text = "Unlock කරන්න PIN එක ඇතුළත් කරන්න"
            }
            SecurityManager.TYPE_PATTERN -> {
                etSecret.hint = "Pattern (උදා: 0-1-2-5-8)"
                etSecret.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                tvStatus.text = "Unlock කරන්න Pattern එක ඇතුළත් කරන්න"
            }
            else -> {
                etSecret.hint = "Password එක ගහන්න"
                etSecret.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                tvStatus.text = "Unlock කරන්න Password එක ඇතුළත් කරන්න"
            }
        }
    }

    private fun triggerFingerprint() {
        BiometricHelper.showFingerprintPrompt(
            activity = this,
            negativeButtonText = "PIN / Password",
            onSuccess = {
                runOnUiThread { unlockSuccess() }
            },
            onFallback = {
                runOnUiThread {
                    etSecret.requestFocus()
                }
            }
        )
    }

    private fun unlockSuccess() {
        setResult(Activity.RESULT_OK)
        finish()
    }

    @Deprecated("Use OnBackPressedDispatcher")
    override fun onBackPressed() {
        moveTaskToBack(true)
    }
}
