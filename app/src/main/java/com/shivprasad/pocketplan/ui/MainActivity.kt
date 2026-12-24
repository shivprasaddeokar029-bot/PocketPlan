
package com.shivprasad.pocketplan.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.shivprasad.pocketplan.R

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        // Keep content clear of the status bar,
        // navigation bar and keyboard
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.root)
        ) { v, insets ->

            val b = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.ime()
            )

            v.updatePadding(
                b.left, b.top, b.right, b.bottom
            )

            insets
        }
    }
}
