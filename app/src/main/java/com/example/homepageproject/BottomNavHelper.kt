package com.example.homepageproject

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.core.widget.ImageViewCompat

object BottomNavHelper {

    enum class Tab {
        BROWSE,
        MY_RENTAL,
        PROFILE
    }

    fun setup(activity: Activity, rootView: View, activeTab: Tab) {
        val navBrowse = rootView.findViewById(R.id.navBrowse) as? LinearLayout
        val navMyRental = rootView.findViewById(R.id.navMyRental) as? LinearLayout
        val navProfile = rootView.findViewById(R.id.navProfile) as? LinearLayout

        val pillBrowse = rootView.findViewById(R.id.pillBrowse) as? FrameLayout
        val pillMyRental = rootView.findViewById(R.id.pillMyRental) as? FrameLayout
        val pillProfile = rootView.findViewById(R.id.pillProfile) as? FrameLayout

        val ivBrowse = rootView.findViewById(R.id.ivNavBrowse) as? ImageView
        val tvBrowse = rootView.findViewById(R.id.tvNavBrowse) as? TextView

        val ivMyRental = rootView.findViewById(R.id.ivNavMyRental) as? ImageView
        val tvMyRental = rootView.findViewById(R.id.tvNavMyRental) as? TextView

        val ivProfile = rootView.findViewById(R.id.ivNavProfile) as? ImageView
        val tvProfile = rootView.findViewById(R.id.tvNavProfile) as? TextView

        val activeColor = "#781D32".toColorInt()
        val inactiveColor = "#6E656C".toColorInt()
        val pillColor = "#F3E7E7".toColorInt()

        resetTab(pillBrowse, ivBrowse, tvBrowse, inactiveColor)
        resetTab(pillMyRental, ivMyRental, tvMyRental, inactiveColor)
        resetTab(pillProfile, ivProfile, tvProfile, inactiveColor)

        when (activeTab) {
            Tab.BROWSE -> highlightTab(pillBrowse, ivBrowse, tvBrowse, activeColor, pillColor)
            Tab.MY_RENTAL -> highlightTab(pillMyRental, ivMyRental, tvMyRental, activeColor, pillColor)
            Tab.PROFILE -> highlightTab(pillProfile, ivProfile, tvProfile, activeColor, pillColor)
        }

        navBrowse?.setOnClickListener {
            if (activeTab == Tab.BROWSE) {
                if (activity is MainActivity) {
                    activity.switchTab(Tab.BROWSE)
                }
                return@setOnClickListener
            }
            if (activity is MainActivity) {
                activity.switchTab(Tab.BROWSE)
            } else {
                val intent = Intent(activity, MainActivity::class.java).apply {
                    putExtra("open_tab", "BROWSE")
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                activity.startActivity(intent)
            }
        }

        navMyRental?.setOnClickListener {
            if (activeTab == Tab.MY_RENTAL) return@setOnClickListener
            if (activity is MainActivity) {
                activity.switchTab(Tab.MY_RENTAL)
            } else {
                val intent = Intent(activity, MainActivity::class.java).apply {
                    putExtra("open_tab", "MY_RENTAL")
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                activity.startActivity(intent)
            }
        }

        navProfile?.setOnClickListener {
            if (activeTab == Tab.PROFILE) return@setOnClickListener
            if (activity is MainActivity) {
                activity.switchTab(Tab.PROFILE)
            } else {
                val intent = Intent(activity, MainActivity::class.java).apply {
                    putExtra("open_tab", "PROFILE")
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                activity.startActivity(intent)
            }
        }
    }

    private fun resetTab(
        pill: FrameLayout?,
        icon: ImageView?,
        label: TextView?,
        color: Int
    ) {
        pill?.background = null
        icon?.clearColorFilter()
        if (icon != null) {
            ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(color))
        }
        label?.setTextColor(color)
    }

    private fun highlightTab(
        pill: FrameLayout?,
        icon: ImageView?,
        label: TextView?,
        color: Int,
        pillColor: Int
    ) {
        val activePillDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 28f
            setColor(pillColor)
        }
        pill?.background = activePillDrawable
        icon?.clearColorFilter()
        if (icon != null) {
            ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(color))
        }
        label?.setTextColor(color)
    }
}