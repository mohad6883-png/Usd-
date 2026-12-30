package com.tadawulhalal.app

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import java.text.DecimalFormat

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("demo_wallet", MODE_PRIVATE) }
    private val money = DecimalFormat("#,##0.00")
    private val qty = DecimalFormat("0.000000")
    private lateinit var balanceView: TextView
    private lateinit var btcHoldingView: TextView
    private lateinit var ethHoldingView: TextView
    private lateinit var historyView: TextView
    private lateinit var statusView: TextView
    // Prices are deliberately illustrative, not live quotes.
    private val btcPrice = 68_000.0
    private val ethPrice = 2_400.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        balanceView = findViewById(R.id.balance)
        btcHoldingView = findViewById(R.id.btcHolding)
        ethHoldingView = findViewById(R.id.ethHolding)
        historyView = findViewById(R.id.history)
        statusView = findViewById(R.id.status)

        findViewById<Button>(R.id.depositButton).setOnClickListener {
            AlertDialog.Builder(this).setTitle("الإيداع غير متاح")
                .setMessage("هذه نسخة محاكاة. لا ترسل أموالاً إلى أي رقم أو محفظة من خلال هذا التطبيق. سيتم تفعيل الإيداع بعد اعتماد مزود دفع مرخص.")
                .setPositiveButton("حسناً", null).show()
        }
        findViewById<Button>(R.id.withdrawButton).setOnClickListener {
            AlertDialog.Builder(this).setTitle("السحب غير متاح")
                .setMessage("الرصيد الحالي تجريبي ولا يمثل أموالاً حقيقية أو مبلغاً قابلاً للسحب.")
                .setPositiveButton("حسناً", null).show()
        }
        findViewById<Button>(R.id.btcBuy).setOnClickListener { trade("BTC", true) }
        findViewById<Button>(R.id.btcSell).setOnClickListener { trade("BTC", false) }
        findViewById<Button>(R.id.ethBuy).setOnClickListener { trade("ETH", true) }
        findViewById<Button>(R.id.ethSell).setOnClickListener { trade("ETH", false) }
        refresh()
    }

    private fun trade(asset: String, isBuy: Boolean) {
        val input = EditText(this).apply {
            hint = "أدخل المبلغ بالدينار الأردني"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine(true)
        }
        val price = if (asset == "BTC") btcPrice else ethPrice
        AlertDialog.Builder(this)
            .setTitle(if (isBuy) "شراء $asset تجريبي" else "بيع $asset تجريبي")
            .setMessage("السعر التوضيحي: ${money.format(price)} USD لكل $asset\nأدخل قيمة العملية بالدينار الأردني (JOD).")
            .setView(input)
            .setNegativeButton("إلغاء", null)
            .setPositiveButton(if (isBuy) "شراء تجريبي" else "بيع تجريبي") { _, _ ->
                val amount = input.text.toString().trim().replace(',', '.').toDoubleOrNull()
                if (amount == null || amount <= 0.0) toast("أدخل مبلغاً صحيحاً أكبر من صفر")
                else executeDemoTrade(asset, isBuy, amount, price)
            }.show()
    }

    private fun executeDemoTrade(asset: String, isBuy: Boolean, amountJod: Double, priceUsd: Double) {
        val balance = prefs.getFloat("balance", 10_000f).toDouble()
        val tokenAmount = amountJod / 0.709 / priceUsd // Fixed illustrative conversion for demo only.
        val key = if (asset == "BTC") "btc" else "eth"
        val holding = prefs.getFloat(key, 0f).toDouble()
        if (isBuy && amountJod > balance) { toast("الرصيد التجريبي غير كافٍ"); return }
        if (!isBuy && tokenAmount > holding) { toast("كمية $asset التجريبية غير كافية للبيع"); return }

        val newBalance = if (isBuy) balance - amountJod else balance + amountJod
        val newHolding = if (isBuy) holding + tokenAmount else holding - tokenAmount
        prefs.edit().putFloat("balance", newBalance.toFloat()).putFloat(key, newHolding.toFloat())
            .putString("last_trade", "${if (isBuy) "شراء" else "بيع"} $asset — ${money.format(amountJod)} JOD")
            .apply()
        refresh()
        toast("تم تسجيل العملية التجريبية فقط")
    }

    private fun refresh() {
        val balance = prefs.getFloat("balance", 10_000f).toDouble()
        val btc = prefs.getFloat("btc", 0f).toDouble()
        val eth = prefs.getFloat("eth", 0f).toDouble()
        balanceView.text = "${money.format(balance)} JOD"
        btcHoldingView.text = "${qty.format(btc)} BTC"
        ethHoldingView.text = "${qty.format(eth)} ETH"
        historyView.text = prefs.getString("last_trade", "لا توجد عمليات بعد")
        statusView.text = "وضع المحاكاة مفعّل • لا توجد أسعار مباشرة أو أموال حقيقية أو أوامر إلى سوق خارجي."
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}
