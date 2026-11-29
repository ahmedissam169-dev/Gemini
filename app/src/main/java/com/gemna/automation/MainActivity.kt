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
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(32, 40, 32, 32)
        root.setBackgroundColor(Color.rgb(8, 8, 8))

        val heading = TextView(this)
        heading.text = "GEMNA AUTOMATION"
        heading.textSize = 25f
        heading.setTextColor(Color.rgb(255, 50, 50))
        heading.gravity = Gravity.CENTER
        root.addView(heading)

        val subtitle = TextView(this)
        subtitle.text = "مساعد أتمتة سير العمل على أندرويد"
        subtitle.textSize = 16f
        subtitle.setTextColor(Color.LTGRAY)
        subtitle.gravity = Gravity.CENTER
        subtitle.setPadding(0, 16, 0, 24)
        root.addView(subtitle)

        commandInput = EditText(this)
        commandInput.hint = "اكتب المهمة التي تريد تنفيذها..."
        commandInput.setHintTextColor(Color.GRAY)
        commandInput.setTextColor(Color.WHITE)
        commandInput.setBackgroundColor(Color.rgb(25, 25, 25))
        commandInput.minLines = 4
        commandInput.gravity = Gravity.TOP
        commandInput.textSize = 16f
        root.addView(commandInput, LinearLayout.LayoutParams(-1, -2))

        addButton(root, "فتح Gemini", Color.rgb(255, 50, 50)) { openGemini() }
        addButton(root, "نسخ الأمر", Color.rgb(100, 0, 0)) { copyCommand() }
        addButton(root, "فتح إعدادات إمكانية الوصول", Color.rgb(100, 0, 0)) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        addButton(root, "شرح سير العمل", Color.rgb(45, 45, 45)) { showWorkflow() }

        statusLabel = TextView(this)
        statusLabel.text = "الحالة: جاهز. فعّل خدمة GEMNA من إعدادات إمكانية الوصول."
        statusLabel.setTextColor(Color.LTGRAY)
        statusLabel.textSize = 14f
        statusLabel.setPadding(0, 24, 0, 0)
        root.addView(statusLabel)

        val warning = TextView(this)
        warning.text = "تنبيه: هذا الإصدار لا ينفذ إرسالاً أو رفع ملفات تلقائياً. راجع الخطوات قبل الإرسال."
        warning.setTextColor(Color.rgb(255, 50, 50))
        warning.textSize = 13f
        warning.setPadding(0, 20, 0, 0)
        root.addView(warning)

        setContentView(root)
    }

    private fun addButton(parent: LinearLayout, label: String, bgColor: Int, action: () -> Unit) {
        val button = Button(this)
        button.text = label
        button.setTextColor(Color.WHITE)
        button.setBackgroundColor(bgColor)
        button.textSize = 16f
        button.setOnClickListener { action() }
        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, 14, 0, 0)
        parent.addView(button, params)
    }

    private fun openGemini() {
        val packages = listOf("com.google.android.apps.bard", "com.google.android.googlequicksearchbox")
        for (packageName in packages) {
            val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                startActivity(launchIntent)
                statusLabel.text = "تم فتح التطبيق المتاح. انسخ الأمر والصقه في Gemini."
                return
            }
        }
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://gemini.google.com/app")))
        statusLabel.text = "تم فتح Gemini عبر المتصفح."
    }

    private fun copyCommand() {
        val commandText = commandInput.text.toString().trim()
        if (commandText.isEmpty()) {
            statusLabel.text = "اكتب الأمر أولاً."
            return
        }
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("GEMNA command", commandText))
        statusLabel.text = "تم نسخ الأمر. الصقه في Gemini."
    }

    private fun showWorkflow() {
        AlertDialog.Builder(this)
            .setTitle("سير العمل التجريبي")
            .setMessage("1) اكتب المهمة.\n2) انسخ الأمر.\n3) افتح Gemini.\n4) الصق الأمر وراجع المحتوى.\n5) أنشئ الصور أو الفيديو يدوياً داخل الواجهة.\n\nقد تتطلب أتمتة الواجهة تأكيدات المستخدم.")
            .setPositiveButton("حسناً", null)
            .show()
    }
}
