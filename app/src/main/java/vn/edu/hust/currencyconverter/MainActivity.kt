package vn.edu.hust.currencyconverter

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner
    private lateinit var etFromAmount: EditText
    private lateinit var etToAmount: EditText
    private lateinit var btnSwap: ImageButton
    private lateinit var tvExchangeRate: TextView

    // Danh sách các loại tiền tệ
    private val currencies = listOf(
        "USD - US Dollar",
        "EUR - Euro",
        "GBP - British Pound",
        "JPY - Japanese Yen",
        "CNY - Chinese Yuan",
        "VND - Vietnamese Dong",
        "KRW - South Korean Won",
        "THB - Thai Baht",
        "SGD - Singapore Dollar",
        "MYR - Malaysian Ringgit",
        "AUD - Australian Dollar",
        "CAD - Canadian Dollar"
    )

    // Tỷ giá so với USD (1 USD = X currency)
    private val exchangeRates = mapOf(
        "USD" to 1.0,
        "EUR" to 0.92,
        "GBP" to 0.79,
        "JPY" to 149.50,
        "CNY" to 7.24,
        "VND" to 24500.0,
        "KRW" to 1320.0,
        "THB" to 35.50,
        "SGD" to 1.34,
        "MYR" to 4.65,
        "AUD" to 1.53,
        "CAD" to 1.37
    )

    private var isUpdating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupSpinners()
        setupListeners()
    }

    private fun initViews() {
        spinnerFrom = findViewById(R.id.spinnerFrom)
        spinnerTo = findViewById(R.id.spinnerTo)
        etFromAmount = findViewById(R.id.etFromAmount)
        etToAmount = findViewById(R.id.etToAmount)
        btnSwap = findViewById(R.id.btnSwap)
        tvExchangeRate = findViewById(R.id.tvExchangeRate)
    }

    private fun setupSpinners() {
        // Tạo adapter cho spinner
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            currencies
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        // Thiết lập adapter cho cả 2 spinner
        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        // Mặc định: USD -> VND
        spinnerFrom.setSelection(0) // USD
        spinnerTo.setSelection(5)   // VND
    }

    private fun setupListeners() {
        // Listener cho EditText From
        etFromAmount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!isUpdating && s.toString().isNotEmpty()) {
                    convertFromToTo()
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Listener cho EditText To
        etToAmount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!isUpdating && s.toString().isNotEmpty()) {
                    convertToToFrom()
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Listener cho Spinner From
        spinnerFrom.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateExchangeRate()
                if (etFromAmount.text.toString().isNotEmpty()) {
                    convertFromToTo()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Listener cho Spinner To
        spinnerTo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateExchangeRate()
                if (etFromAmount.text.toString().isNotEmpty()) {
                    convertFromToTo()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Listener cho nút Swap
        btnSwap.setOnClickListener {
            swapCurrencies()
        }
    }

    private fun convertFromToTo() {
        isUpdating = true

        val fromCurrency = getCurrencyCode(spinnerFrom.selectedItem.toString())
        val toCurrency = getCurrencyCode(spinnerTo.selectedItem.toString())
        val amount = etFromAmount.text.toString().toDoubleOrNull() ?: 0.0

        val result = convertCurrency(amount, fromCurrency, toCurrency)
        etToAmount.setText(String.format("%.2f", result))

        isUpdating = false
    }

    private fun convertToToFrom() {
        isUpdating = true

        val fromCurrency = getCurrencyCode(spinnerFrom.selectedItem.toString())
        val toCurrency = getCurrencyCode(spinnerTo.selectedItem.toString())
        val amount = etToAmount.text.toString().toDoubleOrNull() ?: 0.0

        val result = convertCurrency(amount, toCurrency, fromCurrency)
        etFromAmount.setText(String.format("%.2f", result))

        isUpdating = false
    }

    private fun convertCurrency(amount: Double, from: String, to: String): Double {
        val fromRate = exchangeRates[from] ?: 1.0
        val toRate = exchangeRates[to] ?: 1.0

        // Chuyển về USD trước, sau đó chuyển sang đồng tiền đích
        val amountInUSD = amount / fromRate
        return amountInUSD * toRate
    }

    private fun getCurrencyCode(fullText: String): String {
        // "USD - US Dollar" -> "USD"
        return fullText.split(" - ")[0]
    }

    private fun swapCurrencies() {
        val fromPosition = spinnerFrom.selectedItemPosition
        val toPosition = spinnerTo.selectedItemPosition

        spinnerFrom.setSelection(toPosition)
        spinnerTo.setSelection(fromPosition)

        // Swap số tiền
        val fromAmount = etFromAmount.text.toString()
        val toAmount = etToAmount.text.toString()

        isUpdating = true
        etFromAmount.setText(toAmount)
        etToAmount.setText(fromAmount)
        isUpdating = false

        updateExchangeRate()
    }

    private fun updateExchangeRate() {
        val fromCurrency = getCurrencyCode(spinnerFrom.selectedItem.toString())
        val toCurrency = getCurrencyCode(spinnerTo.selectedItem.toString())

        val rate = convertCurrency(1.0, fromCurrency, toCurrency)
        tvExchangeRate.text = String.format("1 %s = %.4f %s", fromCurrency, rate, toCurrency)
    }
}