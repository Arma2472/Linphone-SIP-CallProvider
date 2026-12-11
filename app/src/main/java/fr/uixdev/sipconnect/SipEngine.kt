package fr.uixdev.sipconnect

import android.content.Context
import org.linphone.core.Account
import org.linphone.core.Core
import org.linphone.core.Factory
import org.linphone.core.GlobalState

/**
 * One in-process Linphone Core for the proof of concept.
 * Credentials are kept in memory only; they are not written to disk.
 */
object SipEngine {
    @Volatile private var core: Core? = null
    @Volatile private var registeredAccount: Account? = null

    @Synchronized
    fun register(context: Context, username: String, password: String, domain: String): String {
        require(username.isNotBlank()) { "Le nom d'utilisateur SIP est obligatoire." }
        require(password.isNotBlank()) { "Le mot de passe SIP est obligatoire." }
        require(domain.isNotBlank()) { "Le serveur SIP est obligatoire." }

        val sipCore = core ?: Factory.instance()
            .createCore(null, null, context.applicationContext)
            .also { core = it }

        if (sipCore.globalState != GlobalState.On) sipCore.start()

        registeredAccount?.let {
            sipCore.removeAccount(it)
            registeredAccount = null
        }
        sipCore.clearAllAuthInfo()

        val identity = sipCore.createAddress("sip:$username@$domain")
            ?: throw IllegalArgumentException("Adresse SIP invalide.")
        val server = sipCore.createAddress("sip:$domain")
            ?: throw IllegalArgumentException("Adresse du serveur SIP invalide.")

        val auth = Factory.instance().createAuthInfo(
            username, null, password, null, null, domain
        )
        sipCore.addAuthInfo(auth)

        val params = sipCore.createAccountParams()
        params.identityAddress = identity
        params.serverAddress = server
        params.isRegisterEnabled = true

        val account = sipCore.createAccount(params)
        sipCore.addAccount(account)
        sipCore.defaultAccount = account
        registeredAccount = account
        return "Moteur Linphone démarré. Demande d'inscription envoyée à $domain."
    }

    fun placeCall(number: String): Boolean {
        val sipCore = core ?: return false
        if (registeredAccount == null || number.isBlank()) return false
        val destination = if (number.startsWith("sip:")) number else "sip:$number@sip.linphone.org"
        return sipCore.invite(destination) != null
    }

    fun isReady(): Boolean = core != null && registeredAccount != null
}
