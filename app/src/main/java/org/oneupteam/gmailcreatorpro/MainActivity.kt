package org.oneupteam.gmailcreatorpro

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("gmail_accounts", MODE_PRIVATE) }
    private lateinit var status: TextView
    private lateinit var emailInput: EditText
    private lateinit var accountList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        refreshAccounts()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            setBackgroundColor(Color.rgb(10, 20, 38))
        }
        scroll.addView(root)
        setContentView(scroll)

        val title = TextView(this).apply {
            text = "GMAIL CREATOR PRO"
            textSize = 25f
            setTextColor(Color.rgb(80, 190, 255))
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(8))
        }
        root.addView(title, matchWrap())
        addText(root, "আপনার Gmail ঠিকানা নিরাপদে ফোনে সংরক্ষণ করুন", 16f, Color.WHITE)

        addText(root, "দেশ নির্বাচন (শুধু পছন্দ সংরক্ষণের জন্য)", 14f, Color.LTGRAY)
        val countries = arrayOf("Bangladesh", "United States", "United Kingdom", "India", "Canada", "Australia")
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, countries)
        root.addView(spinner, matchWrap())

        val signup = Button(this).apply {
            text = "Google-এর অফিসিয়াল Signup খুলুন"
            setOnClickListener {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://accounts.google.com/signup")))
                    status.text = "Google Signup পেজ খোলা হয়েছে"
                } catch (_: Exception) {
                    status.text = "ব্রাউজার খোলা যায়নি"
                }
            }
        }
        root.addView(signup, buttonParams())

        addText(root, "আপনার Gmail ঠিকানা", 15f, Color.WHITE)
        emailInput = EditText(this).apply {
            hint = "example@gmail.com"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(dp(12), 0, dp(12), 0)
            setBackgroundColor(Color.rgb(35, 48, 68))
        }
        root.addView(emailInput, matchHeight(dp(52)))

        val save = Button(this).apply {
            text = "ইমেইল সংরক্ষণ করুন"
            setOnClickListener { saveAccount() }
        }
        root.addView(save, buttonParams())

        status = TextView(this).apply {
            text = "প্রস্তুত"
            textSize = 14f
            setTextColor(Color.rgb(90, 220, 150))
            setPadding(0, dp(10), 0, dp(10))
        }
        root.addView(status, matchWrap())

        addText(root, "সংরক্ষিত অ্যাকাউন্ট", 18f, Color.WHITE)
        accountList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(accountList, matchWrap())
        val note = TextView(this).apply {
            text = "নোট: এই অ্যাপ Google অ্যাকাউন্ট স্বয়ংক্রিয়ভাবে তৈরি করে না। Signup Google-এর অফিসিয়াল পেজে সম্পন্ন করতে হবে।"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(18), 0, 0)
        }
        root.addView(note, matchWrap())
    }

    private fun saveAccount() {
        val email = emailInput.text.toString().trim().lowercase()
        val valid = Regex("^[A-Za-z0-9._%+-]+@gmail\\.com$").matches(email)
        if (!valid) {
            status.text = "সঠিক Gmail ঠিকানা লিখুন"
            return
        }
        val accounts = prefs.getStringSet("items", emptySet())?.toMutableSet() ?: mutableSetOf()
        if (!accounts.add(email)) {
            status.text = "এই ঠিকানাটি আগে থেকেই সংরক্ষিত"
            return
        }
        prefs.edit().putStringSet("items", accounts).apply()
        emailInput.text.clear()
        status.text = "Gmail ঠিকানা সংরক্ষিত হয়েছে"
        refreshAccounts()
    }

    private fun refreshAccounts() {
        if (!::accountList.isInitialized) return
        accountList.removeAllViews()
        val accounts = prefs.getStringSet("items", emptySet())?.toList()?.sorted().orEmpty()
        if (accounts.isEmpty()) {
            addText(accountList, "এখনো কোনো ঠিকানা সংরক্ষণ করা হয়নি", 14f, Color.LTGRAY)
            return
        }
        accounts.forEach { address ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(4), 0, dp(4))
            }
            val label = TextView(this).apply {
                text = address
                textSize = 14f
                setTextColor(Color.WHITE)
            }
            row.addView(label, LinearLayout.LayoutParams(0, dp(48), 1f))
            val delete = Button(this).apply {
                text = "মুছুন"
                setOnClickListener {
                    val updated = prefs.getStringSet("items", emptySet())?.toMutableSet() ?: mutableSetOf()
                    updated.remove(address)
                    prefs.edit().putStringSet("items", updated).apply()
                    status.text = "ঠিকানাটি মুছে ফেলা হয়েছে"
                    refreshAccounts()
                }
            }
            row.addView(delete, LinearLayout.LayoutParams(dp(88), dp(48)))
            accountList.addView(row, matchWrap())
        }
    }

    private fun addText(parent: LinearLayout, value: String, size: Float, color: Int) {
        parent.addView(TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            setPadding(0, dp(10), 0, dp(8))
        }, matchWrap())
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )
    private fun matchHeight(height: Int) = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, height
    )
    private fun buttonParams() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, dp(52)
    ).apply { topMargin = dp(10); bottomMargin = dp(8) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
