package fr.uixdev.sipconnect

import android.app.Activity
import android.content.ComponentName
import android.os.Bundle
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }
        status = TextView(this).apply { textSize = 17f }
        val register = Button(this).apply {
            text = "Enregistrer le compte d'appel de test"
            setOnClickListener { registerPhoneAccount() }
        }
        layout.addView(status)
        layout.addView(register)
        setContentView(layout)
        refreshStatus()
    }

    private fun accountHandle() = PhoneAccountHandle(
        ComponentName(this, SipConnectionService::class.java),
        "sip-connect-test"
    )

    private fun registerPhoneAccount() {
        try {
            val account = PhoneAccount.builder(accountHandle(), "SIP Connect (test)")
                .setCapabilities(PhoneAccount.CAPABILITY_CALL_PROVIDER)
                .setSupportedUriSchemes(listOf(PhoneAccount.SCHEME_TEL))
                .build()
            getSystemService(TelecomManager::class.java).registerPhoneAccount(account)
            status.text = "Compte de test enregistré dans Android Telecom. Ouvre Téléphone > Paramètres > Comptes d'appel pour vérifier s'il apparaît."
        } catch (e: Exception) {
            status.text = "Échec de l'enregistrement : ${e.javaClass.simpleName}: ${e.message}"
        }
    }

    private fun refreshStatus() {
        val telecom = getSystemService(TelecomManager::class.java)
        val account = telecom.getPhoneAccount(accountHandle())
        status.text = if (account == null) {
            "Aucun compte de test enregistré. Appuie sur le bouton."
        } else {
            "Compte enregistré. Capacités : ${account.capabilities}. Schémas : ${account.supportedUriSchemes.joinToString()}"
        }
    }
}
