
package com.deepak.callshield

import android.app.Activity
import android.app.role.RoleManager
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var content: LinearLayout
    private lateinit var statusText: TextView

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::content.isInitialized) render()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(26), dp(20), dp(30))
        }

        scroll.addView(content)
        setContentView(scroll)
    }

    private fun text(
        value: String,
        size: Float,
        bold: Boolean = false
    ): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(7), 0, dp(7))
        }

    private fun button(
        label: String,
        action: () -> Unit
    ): Button =
        Button(this).apply {
            text = label
            setOnClickListener { action() }
        }

    private fun render() {
        content.removeAllViews()

        content.addView(text("Call Shield", 28f, true))
        content.addView(text("Smart Prefix Call Blocker", 14f))

        statusText = text("", 16f, true)
        content.addView(statusText)

        val enabled = PrefixStore.isGloballyEnabled(this)

        statusText.text =
            if (enabled) "Blocking: ON" else "Blocking: OFF"

        content.addView(
            button(
                if (enabled) "Turn OFF all blocking"
                else "Turn ON all blocking"
            ) {
                PrefixStore.setGloballyEnabled(
                    this,
                    !PrefixStore.isGloballyEnabled(this)
                )
                render()
            }
        )

        content.addView(text("Blocked prefixes", 20f, true))
        content.addView(
            text(
                "Add a prefix such as 9791, +91 9791, or 919791.",
                13f
            )
        )

        val input = EditText(this).apply {
            hint = "Enter prefix (e.g. +91 9791)"
            setSingleLine(true)
            setText("+91 ")
        }

        content.addView(input)

        content.addView(button("Add prefix") {
            val raw = input.text?.toString().orEmpty().trim()

            if (PrefixStore.addPrefix(this, raw)) {
                Toast.makeText(
                    this,
                    "Prefix added",
                    Toast.LENGTH_SHORT
                ).show()
                render()
            } else {
                Toast.makeText(
                    this,
                    "Invalid or duplicate prefix. Use 4–15 digits.",
                    Toast.LENGTH_LONG
                ).show()
            }
        })

        val rules = PrefixStore.getRules(this)

        if (rules.isEmpty()) {
            content.addView(text("No prefixes added yet.", 14f))
        }

        rules.forEach { rule ->

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(5), 0, dp(5))
            }

            val display =
                if (rule.digits.startsWith("91") &&
                    rule.digits.length > 2
                ) "+${rule.digits}"
                else rule.digits

            val check = CheckBox(this).apply {
                text = display
                textSize = 16f
                isChecked = rule.enabled

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    dp(52),
                    1f
                )

                setOnCheckedChangeListener { _, checked ->
                    PrefixStore.setRuleEnabled(
                        this@MainActivity,
                        rule.digits,
                        checked
                    )

                    statusText.text =
                        if (PrefixStore.isGloballyEnabled(
                                this@MainActivity
                            )
                        ) "Blocking: ON"
                        else "Blocking: OFF"
                }
            }

            val remove = Button(this).apply {
                text = "Remove"

                setOnClickListener {
                    PrefixStore.removePrefix(
                        this@MainActivity,
                        rule.digits
                    )
                    render()
                }
            }

            row.addView(check)
            row.addView(remove)
            content.addView(row)
        }

        content.addView(
            text("Call screening permission", 20f, true)
        )

        val roleManager =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                getSystemService(RoleManager::class.java)
            else null

        val roleHeld =
            roleManager?.isRoleAvailable(
                RoleManager.ROLE_CALL_SCREENING
            ) == true &&
            roleManager.isRoleHeld(
                RoleManager.ROLE_CALL_SCREENING
            )

        content.addView(
            text(
                if (roleHeld) "System role: Enabled"
                else "System role: Not enabled",
                14f
            )
        )

        content.addView(
            button("Enable / set as call screening app") {

                if (
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                    roleManager != null &&
                    roleManager.isRoleAvailable(
                        RoleManager.ROLE_CALL_SCREENING
                    )
                ) {

                    if (
                        !roleManager.isRoleHeld(
                            RoleManager.ROLE_CALL_SCREENING
                        )
                    ) {
                        startActivityForResult(
                            roleManager.createRequestRoleIntent(
                                RoleManager.ROLE_CALL_SCREENING
                            ),
                            41
                        )
                    } else {
                        Toast.makeText(
                            this,
                            "Call screening role is already enabled.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {
                    Toast.makeText(
                        this,
                        "Call screening role is not supported on this Android version.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )

        content.addView(text("Blocked call history", 20f, true))

        content.addView(button("Clear history") {
            PrefixStore.clearHistory(this)
            render()
        })

        val history =
            PrefixStore.getHistory(this)
                .takeLast(50)
                .reversed()

        if (history.isEmpty()) {
            content.addView(
                text("No blocked calls recorded yet.", 14f)
            )
        } else {
            history.forEach {
                content.addView(text(it, 12f))
            }
        }

        content.addView(
            text(
                "Note: Android/ColorOS may restrict background behavior. " +
                "Keep Call Shield enabled as the system Call Screening app. " +
                "Test with a number you control.",
                12f
            )
        )
    }
}
