package fr.uixdev.sipconnect

import android.telecom.Connection
import android.telecom.ConnectionRequest
import android.telecom.ConnectionService
import android.telecom.DisconnectCause

/**
 * Registration-only proof of concept.
 * No SIP media/signalling is implemented in this first test APK.
 */
class SipConnectionService : ConnectionService() {
    override fun onCreateOutgoingConnection(
        connectionManagerPhoneAccount: android.telecom.PhoneAccountHandle?,
        request: ConnectionRequest
    ): Connection {
        return Connection.createFailedConnection(
            DisconnectCause(DisconnectCause.ERROR, "Prototype: SIP engine not connected yet")
        )
    }

    override fun onCreateIncomingConnection(
        connectionManagerPhoneAccount: android.telecom.PhoneAccountHandle?,
        request: ConnectionRequest
    ): Connection {
        return Connection.createFailedConnection(
            DisconnectCause(DisconnectCause.ERROR, "Prototype: SIP engine not connected yet")
        )
    }
}
