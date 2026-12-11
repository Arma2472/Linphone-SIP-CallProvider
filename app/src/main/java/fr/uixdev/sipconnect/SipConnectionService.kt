package fr.uixdev.sipconnect

import android.telecom.Connection
import android.telecom.ConnectionRequest
import android.telecom.ConnectionService
import android.telecom.DisconnectCause

class SipConnectionService : ConnectionService() {
    override fun onCreateOutgoingConnection(
        connectionManagerPhoneAccount: android.telecom.PhoneAccountHandle?,
        request: ConnectionRequest
    ): Connection {
        if (!SipEngine.isReady()) {
            return Connection.createFailedConnection(
                DisconnectCause(DisconnectCause.ERROR, "Connecte d'abord ton compte SIP dans SIP Connect.")
            )
        }

        val number = request.address?.schemeSpecificPart.orEmpty()
        val started = SipEngine.placeCall(number)
        return if (started) {
            Connection.createFailedConnection(
                DisconnectCause(DisconnectCause.ERROR, "Appel transmis au moteur SIP. L'interface d'appel est encore en cours d'intégration.")
            )
        } else {
            Connection.createFailedConnection(
                DisconnectCause(DisconnectCause.ERROR, "Impossible de démarrer l'appel SIP.")
            )
        }
    }

    override fun onCreateIncomingConnection(
        connectionManagerPhoneAccount: android.telecom.PhoneAccountHandle?,
        request: ConnectionRequest
    ): Connection {
        return Connection.createFailedConnection(
            DisconnectCause(DisconnectCause.ERROR, "La réception des appels sera ajoutée dans la prochaine étape.")
        )
    }
}
