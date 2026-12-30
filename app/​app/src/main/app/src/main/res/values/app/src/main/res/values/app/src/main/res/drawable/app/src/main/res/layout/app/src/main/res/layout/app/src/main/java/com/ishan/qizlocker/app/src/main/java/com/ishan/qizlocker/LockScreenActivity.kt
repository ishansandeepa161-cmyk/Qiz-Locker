package com.ishan.qizlocker

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat

class LockScreenActivity : AppCompatActivity() {

    private var step1Verified = false
    private val holdHandler = Handler(Looper.getMainLooper())
    private var holdProgress = 0

    private lateinit var tvStatus: TextView
    private lateinit var tvHint: TextView
    private lateinit var btnVerifyStep1: Button
    private lateinit var btnHoldFingerprint: FrameLayout
    private lateinit var progressHold: ProgressBar

    private val holdRunnable = object : Runnable {
        override fun run() {
            if (holdProgress < 100) {
                holdProgress += 5
                progressHold.progress = holdProgress
                holdHandler.postDelayed(this, 35) // Takes ~700ms to fill
            } else {
                onUnlockSuccess()
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lock)

        tvStatus = findViewById(R.id.tvStatus)
        tvHint = findViewById(R.id.tvHint)
        btnVerifyStep1 = findViewById(R.id.btnVerifyStep1)
        btnHoldFingerprint = findViewById(R.id.btnHoldFingerprint)
        progressHold = findViewById(R.id.progressHold)

        btnVerifyStep1.setOnClickListener { triggerBiometricPrompt() }

        btnHoldFingerprint.setOnTouchListener { _, event ->
            if (!step1Verified) return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    holdHandler.post(holdRunnable)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    holdHandler.removeCallbacks(holdRunnable)
                    holdProgress = 0
                    progressHold.progress = 0
                    true
                }
                else -> false
            }
        }

        // Auto trigger Step 1 immediately on launch
        holdHandler.postDelayed({ triggerBiometricPrompt() }, 500)
    }

    private fun triggerBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                step1Verified = true
                tvStatus.text = "Step 2: Press & Hold Fingerprint"
                tvHint.text = "Hold down the red button below to unlock"
                btnVerifyStep1.isEnabled = false
                btnVerifyStep1.alpha = 0.5f
                btnHoldFingerprint.isEnabled = true
                btnHoldFingerprint.alpha = 1.0f
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                tvHint.text = "Verification failed. Tap 'VERIFY LOCK'."
            }
        })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Qiz Locker")
            .setSubtitle("Verify Face, Pattern, or PIN to Unlock")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        prompt.authenticate(promptInfo)
    }

    private fun onUnlockSuccess() {
        Toast.makeText(this, "Unlocked Successfully!", Toast.LENGTH_SHORT).show()
        setResult(RESULT_OK)
        finish()
    }

    override fun onBackPressed() {
        // Prevent skipping lock screen by pressing back button
        super.onBackPressed()
        finishAffinity()
    }
}
