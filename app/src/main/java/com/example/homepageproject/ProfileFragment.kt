package com.example.homepageproject

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.homepageproject.auth.LoginActivity

class ProfileFragment : Fragment() {

    private lateinit var tvProfileGreeting: TextView
    private lateinit var tvProfileInitials: TextView
    private lateinit var tvProfileName: TextView
    private lateinit var tvUsernameValue: TextView
    private lateinit var tvPhoneValue: TextView
    private lateinit var tvFooterBrand: TextView
    private lateinit var btnRentalHistory: LinearLayout
    private lateinit var btnStoreLocation: LinearLayout
    private lateinit var btnLogout: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvProfileGreeting = view.findViewById(R.id.tvProfileGreeting)
        tvProfileInitials = view.findViewById(R.id.tvProfileInitials)
        tvProfileName = view.findViewById(R.id.tvProfileName)
        tvUsernameValue = view.findViewById(R.id.tvUsernameValue)
        tvPhoneValue = view.findViewById(R.id.tvPhoneValue)
        tvFooterBrand = view.findViewById(R.id.tvFooterBrand)
        btnRentalHistory = view.findViewById(R.id.btnRentalHistory)
        btnStoreLocation = view.findViewById(R.id.btnStoreLocation)
        btnLogout = view.findViewById(R.id.btnLogout)

        val brandText = SpannableString("KarFlex.")
        val dotStart = brandText.indexOf('.')
        if (dotStart >= 0) {
            brandText.setSpan(
                ForegroundColorSpan(Color.parseColor("#781D32")),
                dotStart,
                dotStart + 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        tvFooterBrand.text = brandText

        bindUserProfile()

        btnRentalHistory.setOnClickListener {
            startActivity(Intent(requireContext(), RentalHistoryActivity::class.java))
        }

        btnStoreLocation.setOnClickListener {
            startActivity(Intent(requireContext(), LocationActivity::class.java))
        }

        btnLogout.setOnClickListener {
            val prefs = requireContext().getSharedPreferences("karflex_prefs", Context.MODE_PRIVATE)
            prefs.edit().clear().apply()
            val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        val currentView = view
        if (currentView != null) {
            bindUserProfile()
            BottomNavHelper.setup(
                requireActivity(),
                currentView,
                BottomNavHelper.Tab.PROFILE
            )
        }
    }

    private fun bindUserProfile() {
        val prefs = requireContext().getSharedPreferences("karflex_prefs", Context.MODE_PRIVATE)
        val userId = prefs.getInt("user_id", -1)
        val dbUser = if (userId > 0) KarflexDatabaseHelper(requireContext()).getUserById(userId) else null

        val (_, dbUsername, _, dbPhone) = dbUser ?: return fallbackBind(prefs)

        val username = dbUsername.trim().ifEmpty {
            prefs.getString("username", "").orEmpty().trim().ifEmpty { "User" }
        }
        val phone = dbPhone.trim().ifEmpty {
            prefs.getString("phone", prefs.getString("phone_number", "")).orEmpty().trim().ifEmpty { "-" }
        }

        applyUserToViews(username, phone)
    }

    private fun fallbackBind(prefs: android.content.SharedPreferences) {
        val username = prefs.getString("username", "").orEmpty().trim().ifEmpty { "User" }
        val phone = prefs.getString("phone", prefs.getString("phone_number", "")).orEmpty().trim().ifEmpty { "-" }
        applyUserToViews(username, phone)
    }

    private fun applyUserToViews(username: String, phone: String) {
        val firstName = username.trim().split(" ").firstOrNull().orEmpty().ifEmpty { username }
        val initials = username.trim()
            .split(" ")
            .filter { it.isNotEmpty() }
            .map { it.first().uppercaseChar() }
            .take(2)
            .joinToString("")
            .ifEmpty { "U" }

        tvProfileGreeting.text = "Hey, $firstName."
        tvProfileInitials.text = initials
        tvProfileName.text = username
        tvUsernameValue.text = username
        tvPhoneValue.text = phone
    }
}