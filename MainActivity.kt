package com.gemna.automation

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.*
import android.graphics.Color
import android.view.View
import android.view.Gravity

class MainActivity : Activity() {
    private lateinit var command: EditText
    private lateinit var status: TextView
    private val red = Color.rgb(255, 50, 50)
    private val black = Color.rgb(8, 8, 8)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(32,40,32,32); setBackgroundColor(black) }
        val title = TextView(this).apply { text="GEMNA AUTOMATION"; textSize=25f; setTextColor(red); gravity=Gravity.CENTER }
        root.addView(title, LinearLayout.LayoutParams(-1,-2))
        val subtitle = TextView(this).apply { text="مساعد أتمتة سير العمل على أندرويد"; textSize=16f; setTextColor(Color.LTGRAY); gravity=Gravity.CENTER; setPadding(0,16,0,24) }
        root.addView(subtitle)
        command = EditText(this).apply { hint="اكتب المهمة التي تريد تنفيذها..."; setHintTextColor(Color.GRAY); setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(25,25,25)); minLines=4; gravity=Gravity.TOP; textSize=16f }
        root.addView(command, LinearLayout.LayoutParams(-1,-2))
        button(root,"فتح Gemini",red) { openGemini() }
        button(root,"نسخ الأمر",Color.rgb(100,0,0)) { copyCommand() }
        button(root,"فتح إعدادات إمكانية الوصول",Color.rgb(100,0,0)) { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        button(root,"شرح سير العمل",Color.rgb(45,45,45)) { showWorkflow() }
        status = TextView(this).apply { text="الحالة: جاهز. فعّل خدمة GEMNA من إعدادات إمكانية الوصول."; setTextColor(Color.LTGRAY); textSize=14f; setPadding(0,24,0,0) }
        root.addView(status)
        val warning = TextView(this).apply { text="تنبيه: التطبيق لا يتجاوز قيود Gemini، ولا ينفذ إرسالاً أو رفع ملفات تلقائياً في هذا الإصدار. راجع الخطوات قبل الإرسال."; setTextColor(red); textSize=13f; setPadding(0,20,0,0) }
        root.addView(warning)
        setContentView(root)
    }
    private fun button(root: LinearLayout, text: String, color: Int, action: () -> Unit) {
        val b=Button(this).apply { text=text; setTextColor(Color.WHITE); setBackgroundColor(color); textSize=16f; setOnClickListener { action() } }
        val lp=LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,14,0,0); root.addView(b,lp)
    }
    private fun openGemini() {
        val candidates=listOf("com.google.android.apps.bard","com.google.android.googlequicksearchbox")
        for (pkg in candidates) {
            val intent=packageManager.getLaunchIntentForPackage(pkg)
            if(intent!=null){ startActivity(intent); status.text="الحالة: تم فتح تطبيق Google/Gemini المتاح. انسخ الأمر والصقه في Gemini."; return }
        }
        startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://gemini.google.com/app")))
        status.text="الحالة: فتح Gemini عبر المتصفح."
    }
    private fun copyCommand() {
        val text=command.text.toString().trim()
        if(text.isEmpty()){ status.text="الحالة: اكتب الأمر أولاً."; return }
        val cm=getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("GEMNA command",text))
        status.text="الحالة: تم نسخ الأمر. الصقه في Gemini."
    }
    private fun showWorkflow() {
        AlertDialogBuilder(this).show("سير العمل التجريبي","1) اكتب المهمة.\n2) انسخ الأمر.\n3) افتح Gemini.\n4) الصق الأمر وراجع المحتوى.\n5) أنشئ الصور أو الفيديو يدوياً داخل الواجهة.\n\nالأتمتة الكاملة لرفع الملفات وتوليد الفيديو تختلف حسب الواجهة وقد تتطلب تأكيدات المستخدم.")
    }
}

private object AlertDialogBuilder {
    fun show(activity: Activity, title: String, message: String) {
        android.app.AlertDialog.Builder(activity).setTitle(title).setMessage(message).setPositiveButton("حسناً",null).show()
    }
}
