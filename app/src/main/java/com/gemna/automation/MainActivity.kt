package com.gemna.automation

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var commandInput: EditText
    private lateinit var statusLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 40, 32, 32)
            setBackgroundColor(Color.rgb(8, 8, 8))
        }

        val heading = TextView(this).apply {
            text = "GEMNA AUTOMATION"
            textSize = 25f
            setTextColor(Color.rgb(255, 50, 50))
            gravity = Gravity.CENTER
        }
        root.addView(heading)

        val subtitle = TextView(this).apply {
            text = "مساعد أتمتة سير العمل على أندرويد"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 24)
        }
        root.addView(subtitle)

        commandInput = EditText(this).apply {
            hint = "اكتب المهمة التي تريد تنفيذها..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(25, 25, 25))
            minLines = 4
            gravity = Gravity.TOP
            textSize = 16f
        }
        root.addView(commandInput, LinearLayout.LayoutParams(-1, -2))

        addButton(root, "ابدأ المهمة: فتح Gemini وإدخال الأمر", Color.rgb(190, 30, 30)) { startTask() }
        addButton(root, "نسخ الأمر", Color.rgb(100, 0, 0)) { copyCommand() }
        addButton(root, "فتح إعدادات إمكانية الوصول", Color.rgb(100, 0, 0)) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        addButton(root, "شرح سير العمل", Color.rgb(45, 45, 45)) { showWorkflow() }

        statusLabel = TextView(this).apply {
            text = "الحالة: جاهز. فعّل خدمة GEMNA من إعدادات إمكانية الوصول."
            setTextColor(Color.LTGRAY)
            textSize = 14f
            setPadding(0, 24, 0, 0)
        }
        root.addView(statusLabel)

        val warning = TextView(this).apply {
            text = "سيُدخل الأمر في خانة الكتابة فقط، ولن يضغط إرسال أو يرفع ملفات."
            setTextColor(Color.rgb(255, 50, 50))
            textSize = 13f
            setPadding(0, 20, 0, 0)
        }
        root.addView(warning)
        setContentView(root)
    }

    private fun addButton(parent: LinearLayout, label: String, bgColor: Int, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setBackgroundColor(bgColor)
            textSize = 16f
            setOnClickListener { action() }
        }
        parent.addView(button, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 14, 0, 0) })
    }

    private fun startTask() {
        val text = commandInput.text.toString().trim()
        if (text.isEmpty()) {
            statusLabel.text = "اكتب المهمة أولاً."
            return
        }
        val prefs = getSharedPreferences(GemnaAccessibilityService.PREFS, MODE_PRIVATE)
        prefs.edit().putString(GemnaAccessibilityService.KEY_PENDING, text)
            .putBoolean(GemnaAccessibilityService.KEY_FILLED, false).apply()
        openGemini()
        statusLabel.text = "تم حفظ الأمر. افتح واجهة Gemini؛ سيُدخل النص تلقائياً إذا كانت الخدمة مفعّلة."
    }

    private fun openGemini() {
        for (packageName in GemnaAccessibilityService.SUPPORTED_PACKAGES) {
            val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                startActivity(launchIntent)
                return
            }
        }
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://gemini.google.com/app")))
        statusLabel.text = "فتح Gemini في المتصفح؛ الإدخال التلقائي مدعوم في تطبيق Gemini فقط."
    }

    private fun copyCommand() {
        val commandText = commandInput.text.toString().trim()
        if (commandText.isEmpty()) {
            statusLabel.text = "اكتب الأمر أولاً."
            return
        }
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("GEMNA command", commandText))
        statusLabel.text = "تم نسخ الأمر."
    }

    private fun showWorkflow() {
        AlertDialog.Builder(this)
            .setTitle("سير العمل")
            .setMessage("1) اكتب المهمة.\n2) اضغط بدء المهمة.\n3) يفتح تطبيق Gemini.\n4) تحاول خدمة إمكانية الوصول إدخال النص في خانة قابلة للتحرير.\n5) راجع النص واضغط إرسال بنفسك.\n\nلا يتم الضغط على إرسال أو رفع الملفات تلقائياً.")
            .setPositiveButton("حسناً", null).show()
    }
}
