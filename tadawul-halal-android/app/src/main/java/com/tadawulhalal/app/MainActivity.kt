package com.tadawulhalal.app

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val status = findViewById<TextView>(R.id.status)
        findViewById<Button>(R.id.depositButton).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("طلب إيداع")
                .setMessage("هذه وظيفة تجريبية فقط. لم يتم تحصيل أي مبلغ أو إرسال طلب دفع حقيقي.")
                .setPositiveButton("حسناً", null).show()
        }
        findViewById<Button>(R.id.tradeButton).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("التداول التجريبي")
                .setMessage("سيتم تفعيل محاكاة الشراء والبيع في المرحلة التالية. لا يتم تنفيذ صفقات حقيقية في هذه النسخة.")
                .setPositiveButton("حسناً", null).show()
        }
        status.text = "نسخة أولية — يلزم ربط خدمات موثوقة قبل الإيداع أو التداول الحقيقي."
    }
}
