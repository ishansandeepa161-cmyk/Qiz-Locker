package com.ishan.qizlocker

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LockScreenActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply {
            text = "Qiz Locker Active"
            setTextColor(0xFFFF1E2D.toInt())
            textSize = 22f
            setBackgroundColor(0xFF0A0A0C.toInt())
        }
        setContentView(tv)
    }
}
