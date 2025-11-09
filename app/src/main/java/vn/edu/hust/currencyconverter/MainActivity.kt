package vn.edu.hust.currencyconverter

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat

import vn.edu.hust.currencyconverter.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    // Khai báo biến
    private lateinit var binding: ActivityMainBinding
    private var isUpdating = false
    private val exchangeRates = mapOf(
        "VND" to 25454.50,
        "USD" to 1.0,
        "EUR" to 0.92,
        "JPY" to 157.50,
        "GBP" to 0.79,
        "AUD" to 1.50,
        "CAD" to 1.37,
        "CHF" to 0.89,
        "CNY" to 7.25,
        "HKD" to 7.81,
        "KRW" to 1380.00
    )
    private val decimalFormat = DecimalFormat("#.##")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Khởi tạo View Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Gọi các hàm thiết lập logic
        setupSpinners()
        setupListeners()

        // Đặt giá trị mặc định ban đầu
        val currencies = exchangeRates.keys.toList()
        binding.spinnerFrom.setSelection(currencies.indexOf("USD"))
        binding.spinnerTo.setSelection(currencies.indexOf("VND"))
        binding.editTextFrom.setText("1") // Tự động kích hoạt chuyển đổi
    }

    private fun setupSpinners() {
        val currencies = exchangeRates.keys.toList()

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.spinnerFrom.adapter = adapter
        binding.spinnerTo.adapter = adapter
    }

    private fun setupListeners() {
        // Lắng nghe EditText "From"
        binding.editTextFrom.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!isUpdating && binding.editTextFrom.isFocused) {
                    performConversion(true)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Lắng nghe EditText "To"
        binding.editTextTo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!isUpdating && binding.editTextTo.isFocused) {
                    performConversion(false)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Lắng nghe 2 Spinner
        val spinnerListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Luôn tính lại dựa trên ô "From" khi đổi Spinner
                performConversion(true)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.spinnerFrom.onItemSelectedListener = spinnerListener
        binding.spinnerTo.onItemSelectedListener = spinnerListener
    }

    private fun performConversion(fromIsSource: Boolean) {
        isUpdating = true // Đặt cờ

        try {
            val fromCurrency = binding.spinnerFrom.selectedItem.toString()
            val toCurrency = binding.spinnerTo.selectedItem.toString()

            val rateFrom = exchangeRates[fromCurrency]!!
            val rateTo = exchangeRates[toCurrency]!!

            val sourceEditText = if (fromIsSource) binding.editTextFrom else binding.editTextTo
            val targetEditText = if (fromIsSource) binding.editTextTo else binding.editTextFrom

            val amountStr = sourceEditText.text.toString()

            if (amountStr.isEmpty() || amountStr == ".") {
                targetEditText.text.clear()
                isUpdating = false
                return
            }

            val amount = amountStr.toDouble()

            val result = if (fromIsSource) {
                (amount / rateFrom) * rateTo
            } else {
                (amount / rateTo) * rateFrom
            }

            targetEditText.setText(decimalFormat.format(result))

        } catch (e: Exception) {
            val target = if (fromIsSource) binding.editTextTo else binding.editTextFrom
            target.text.clear()
        }

        isUpdating = false // Hạ cờ
    }
}