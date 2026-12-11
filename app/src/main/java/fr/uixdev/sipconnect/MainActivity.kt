package fr.uixdev.sipconnect

import android.app.Activity
import android.content.ComponentName
import android.os.Bundle
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var username: EditText
    private lateinit var password: EditText
    private lateinit var domain: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 36, 32, 32)
        }
        status = TextView(this).apply { textSize = 16f }
        username = EditText(this).apply {
            hint = "Identifiant SIP"
            setSingleLine(true)
            setText("0693647004")
        }
        password = EditText(this).apply {
            hint = "Mot de passe SIP"
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        domain = EditText(this).apply {
            hint = "Serveur SIP"
            setSingleLine(true)
            setText("sip.linphone.org")
        }
        val registerPhone = Button(this).apply {
            text = "Enregistrer le compte d'appel Android"
            setOnClickListener { registerPhoneAccount() }
        }
        val registerSip = Button(this).apply {
            text = "Connecter le compte SIP"
            setOnClickListener {
                try {
                    status.text = SipEngine.register(
                        applicationContext,
                        username.text.toString().trim(),
                        password.text.toString(),
                        domain.text.toString().trim()
                    )
                } catch (e: Exception) {
                    status.text = "Erreur SIP : ${e.message ?: e.javaClass.simpleName}"
                }
            }
        }

        layout.addView(status)
        layout.addView(username)
        layout.addView(password)
        layout.addView(domain)
        layout.addView(registerPhone)
        layout.addView(registerSip)
        setContentView(layout)
        refreshStatus()
    }

    private fun accountHandle() = PhoneAccountHandle(
        ComponentName(this, SipConnectionService::class.java),
        "sip-connect-test"
    )

    private fun registerPhoneAccount() {
        try {
            val account = PhoneAccount.builder(accountHandle(), "SIP Connect")
                .setCapabilities(PhoneAccount.CAPABILITY_CALL_PROVIDER)
                .setSupportedUriSchemes(listOf(PhoneAccount.SCHEME_TEL))
                .build()
            getSystemService(TelecomManager::class.java).registerPhoneAccount(account)
            status.text = "Compte d'appel Android enregistré. Connecte ensuite ton compte SIP."
        } catch (e: Exception) {
            status.text = "Erreur Android Telecom : ${e.message ?: e.javaClass.simpleName}"
        }
    }

    private fun refreshStatus() {
        val telecom = getSystemService(TelecomManager::class.java)
        val account = telecom.getPhoneAccount(accountHandle())
        status.text = if (account == null) {
            "SIP Connect prêt. Enregistre d'abord le compte d'appel Android."
        } else {
            "Compte d'appel Android enregistré. Saisis ton mot de passe SIP puis connecte le compte."
        }
    }
}
