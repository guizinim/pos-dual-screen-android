package com.example.pospdv

import android.app.Presentation
import android.content.Context
import android.os.Bundle
import android.view.Display
import com.example.pospdv.databinding.PresentationMainBinding

class ViceScreenPresentation(
	private val activity: MainActivity,
	outerContext: Context,
	display: Display
) : Presentation(outerContext, display) {

	private lateinit var viewBinding: PresentationMainBinding
    private val clientCounters: MutableMap<String, Int> = mutableMapOf(
        "Burger" to 0,
        "French fries" to 0,
        "Soda" to 0
    )

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		viewBinding = PresentationMainBinding.inflate(layoutInflater)
		setContentView(viewBinding.root)
			setupMenuToggle()
			initMenuHandlers()
	}

	private fun setupMenuToggle() {
		viewBinding.menuContainer.visibility = android.view.View.GONE
		viewBinding.btnShowMenu.visibility = android.view.View.VISIBLE
		viewBinding.btnShowMenu.setOnClickListener {
			viewBinding.btnShowMenu.visibility = android.view.View.GONE
			viewBinding.menuContainer.visibility = android.view.View.VISIBLE
		}
	}

    private fun initMenuHandlers() {
        viewBinding.btnBurger.setOnClickListener { onClientClick("Burger") }
        viewBinding.btnFries.setOnClickListener { onClientClick("French fries") }
        viewBinding.btnSoda.setOnClickListener { onClientClick("Soda") }
    }

    private fun onClientClick(name: String) {
        activity.onCustomerItemClicked(name)
    }

    private fun renderCounters() {
        val nonZero = clientCounters.filter { it.value > 0 }
        if (nonZero.isEmpty()) {
            viewBinding.txtCounters.text = "(no items selected)"
            return
        }
        val text = nonZero.entries.joinToString("\n") { (n, q) -> "${q}x ${n}" }
        viewBinding.txtCounters.text = text
    }

    fun updateFromAttendant(counts: Map<String, Int>) {
        val sanitized = mutableMapOf<String, Int>()
        listOf("Burger", "French fries", "Soda").forEach { key ->
            val v = counts[key] ?: 0
            if (v > 0) sanitized[key] = v
        }
        clientCounters.clear()
        clientCounters.putAll(sanitized)
        renderCounters()
    }
}
