package com.ishan.qizlocker

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private var step1Verified = false
    private var holdProgress = 0
    private var isHolding = false
    private lateinit var progressHold: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var tvHint: TextView
    private lateinit var btnHold: FrameLayout

    private val holdRunnable = object : Runnable {
        override fun run() {
            if (!isHolding) return
            holdProgress += 5
            progressHold.progress = holdProgress
            if (holdProgress >= 100) {
                isHolding = false
                Toast.makeText(this@MainActivity, "Qiz Locker Unlocked", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this@MainActivity, LockScreenActivity::class.java))
                finish()
            } else {
                progressHold.postDelayed(this, 40)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_lock)
        } catch (e: Exception) {
            Toast.makeText(this, "Layout error: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        tvStatus = findViewById(R.id.tvStatus)
        tvHint = findViewById(R.id.tvHint)
        progressHold = findViewById(R.id.progressHold)
        btnHold = findViewById(R.id.btnHoldFingerprint)
        val btnVerify = findViewById<Button>(R.id.btnVerifyStep1)

        btnVerify.setOnClickListener { startStep1Auth() }

        btnHold.setOnTouchListener { _, event ->
            if (!step1Verified) return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    isHolding = true
                    holdProgress = 0
                    progressHold.progress = 0
                    progressHold.post(holdRunnable)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    isHolding = false
                    progressHold.removeCallbacks(holdRunnable)
                    holdProgress = 0
                    progressHold.progress = 0
                    true
                }
                else -> false
            }
        }
    }

    private fun startStep1Auth() {
        val biometricManager = BiometricManager.from(this)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL

        val canAuth = biometricManager.canAuthenticate(authenticators)
        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
            // Device lock set කරලා නැත්නම් හෝ unsupported නම් crash නොවී fallback
            step1Verified = true
            enableHoldButton()
            Toast.makeText(this, "Device lock not found; hold enabled", Toast.LENGTH_SHORT).show()
            return
        }

        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    step1Verified = true
                    enableHoldButton()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    Toast.makeText(this@MainActivity, errString, Toast.LENGTH_SHORT).show()
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Qiz Locker — Step 1")
            .setSubtitle("Verify Face, PIN or Pattern")
            .setAllowedAuthenticators(authenticators)
            .build()

        prompt.authenticate(promptInfo)
    }

    private fun enableHoldButton() {
        tvStatus.text = "Step 2: Press & Hold Fingerprint"
        tvHint.text = "Hold the neon red button to unlock"
        btnHold.alpha = 1.0f
        btnHold.isClickable = true
        btnHold.isFocusable = true
    }

    override fun onDestroy() {
        isHolding = false
        if (::progressHold.isInitialized) {
            progressHold.removeCallbacks(holdRunnable)
        }
        super.onDestroy()
    }
}
