package com.ishan.qizlocker

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var hasUnlocked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // On launch, force the Lock Screen first
        if (!hasUnlocked) {
            val intent = Intent(this, LockScreenActivity::class.java)
            startActivityForResult(intent, REQ_LOCK)
        } else {
            setContentView(R.layout.activity_main)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_LOCK && resultCode == RESULT_OK) {
            hasUnlocked = true
            setContentView(R.layout.activity_main)
        } else {
            // If user closed or cancelled lock, close the app
            finish()
        }
    }

    companion object {
        const val REQ_LOCK = 101
    }
}
