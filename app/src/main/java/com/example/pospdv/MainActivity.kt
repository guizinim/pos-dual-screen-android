package com.example.pospdv

import android.app.Presentation
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.Display
import androidx.appcompat.app.AppCompatActivity
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding
import com.example.pospdv.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

	private lateinit var binding: ActivityMainBinding
	private var mPresentation: ViceScreenPresentation? = null
    private val attendantItems: MutableMap<String, Int> = mutableMapOf()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		binding = ActivityMainBinding.inflate(layoutInflater)
		setContentView(binding.root)

		binding.btnShow.setOnClickListener {
			multiInit(this)
		}

        renderOrders()
	}

	private fun multiInit(context: Context) {
		try {
			val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
			val displays: Array<Display> = dm.displays
			for (display in displays) {
				val metrics = DisplayMetrics()
				display.getMetrics(metrics)
				if (display.displayId != 0) {
					mPresentation = ViceScreenPresentation(this, context, display)
					mPresentation?.show()
					binding.txtStatus.text = "Status: showing on screen ${display.displayId}"
					break
				}
			}
		} catch (e: Exception) {
			binding.txtStatus.text = "Error: ${e.message}"
			e.printStackTrace()
		}
	}

    fun onCustomerItemClicked(itemName: String) {
        val current = attendantItems[itemName] ?: 0
        attendantItems[itemName] = current + 1
        renderOrders()
    }

    private fun renderOrders() {
        val container: LinearLayout = binding.ordersContainer
        container.removeAllViews()
        if (attendantItems.isEmpty()) {
            val empty = TextView(this)
            empty.text = "(none)"
            empty.textSize = 16f
            container.addView(empty)
            pushCountsToPresentation()
            return
        }
        attendantItems.forEach { (name, qty) ->
            container.addView(createOrderRow(name, qty))
        }
        pushCountsToPresentation()
    }

    private fun createOrderRow(name: String, qty: Int): View {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(8)

        val txt = TextView(this)
        txt.text = "${qty}x ${name}"
        txt.textSize = 16f
        val paramsTxt = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        row.addView(txt, paramsTxt)

        val btnMinus = Button(this)
        btnMinus.text = "−"
        btnMinus.setOnClickListener {
            val current = attendantItems[name] ?: 0
            val next = (current - 1).coerceAtLeast(0)
            if (next == 0) attendantItems.remove(name) else attendantItems[name] = next
            renderOrders()
        }
        row.addView(btnMinus)

        val btnPlus = Button(this)
        btnPlus.text = "+"
        btnPlus.setOnClickListener {
            attendantItems[name] = (attendantItems[name] ?: 0) + 1
            renderOrders()
        }
        row.addView(btnPlus)

        val btnRemove = Button(this)
        btnRemove.text = "remove"
        btnRemove.setOnClickListener {
            attendantItems.remove(name)
            renderOrders()
        }
        row.addView(btnRemove)

        return row
    }

    private fun pushCountsToPresentation() {
        mPresentation?.updateFromAttendant(attendantItems)
    }
}
