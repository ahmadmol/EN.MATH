package com.ahmadmol.enmath

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ahmadmol.enmath.core.design.CompanionJankProbe
import com.ahmadmol.enmath.core.navigation.ENMathApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val qaRoute = intent?.getStringExtra("enmath_qa_route")?.takeIf {
            (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0 &&
                (it == "g9/algebra-race" || it == "g9/fraction-ship")
        }
        setContent { ENMathApp(qaRoute = qaRoute) }
        window.decorView.post {
            fun android.view.View.hideScrollBars() {
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                if (this is android.view.ViewGroup) {
                    for (index in 0 until childCount) getChildAt(index).hideScrollBars()
                }
            }
            window.decorView.hideScrollBars()
            CompanionJankProbe.attach(this)
        }
    }
}
