package com.passkeycompass.security

import android.app.Activity
import android.os.Bundle
import android.os.Process
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

/** Foreground external recipient for synthetic clipboard tests; no persistence or intent data. */
class ClipboardReceiverActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(null)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val input = EditText(this).apply {
            contentDescription = "Synthetic clipboard receiver"
            isSaveEnabled = false
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
            showSoftInputOnFocus = false
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 96, 24, 48)
            addView(TextView(this@ClipboardReceiverActivity).apply {
                text = "Receiver UID: ${Process.myUid()}"
            })
            addView(input)
            addView(Button(this@ClipboardReceiverActivity).apply {
                isAllCaps = false
                text = "Paste synthetic clipboard"
                setOnClickListener {
                    input.requestFocus()
                    input.onTextContextMenuItem(android.R.id.paste)
                }
            })
            addView(Button(this@ClipboardReceiverActivity).apply {
                isAllCaps = false
                text = "Return to source"
                setOnClickListener { input.text.clear(); finish() }
            })
        })
        input.requestFocus()
    }
}
