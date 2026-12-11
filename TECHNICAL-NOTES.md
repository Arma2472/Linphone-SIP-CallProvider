# Notes techniques — Android Telecom

Date de vérification : 2026-12-11

## Différence entre les capacités PhoneAccount

- `CAPABILITY_CONNECTION_MANAGER` (valeur 1) permet à un service de connexion d'agir comme gestionnaire de connexions et d'intercepter des appels placés via la téléphonie SIM si l'utilisateur l'a choisi comme gestionnaire par défaut.
- `CAPABILITY_CALL_PROVIDER` (valeur 2) désigne un compte comme méthode de placement d'appels distincte de la téléphonie SIM.
- Dans le code AOSP consulté, `CAPABILITY_CALL_PROVIDER` est marqué `@hide`. Il ne faut donc pas supposer qu'une application tierce peut l'utiliser proprement avec le SDK Android public.
- `CAPABILITY_SELF_MANAGED` est destiné aux applications VoIP qui fournissent leur propre interface d'appel ; ce n'est pas une garantie d'apparition comme compte sélectionnable dans le composeur Samsung.

Références :
- https://developer.android.com/reference/android/telecom/PhoneAccount
- https://developer.android.com/reference/android/telecom/TelecomManager#registerPhoneAccount(android.telecom.PhoneAccount)
- https://android.googlesource.com/platform/frameworks/base/+/35c3cb6/telecomm/java/android/telecom/PhoneAccount.java

## État de Linphone amont

Le code inspecté dans BelledonneCommunications/linphone-android :
- `TelecomRedirectionService.getPhoneAccount()` crée un PhoneAccount avec `CAPABILITY_CONNECTION_MANAGER` et le schéma `sip:`.
- L'enregistrement de ce compte est déclenché depuis le flux de redirection.
- `TelecomConnectionService.onCreateOutgoingConnection()` lance un appel dans le Core Linphone, mais retourne ensuite `Connection.createCanceledConnection()`. Cela ne constitue pas un cycle de vie d'appel Telecom complet.

## Décision de développement

Ne pas remplacer simplement la constante de capacité et publier un APK en prétendant que l'intégration native fonctionne. Il faut d'abord démontrer sur Android 12 / One UI 4.1 :
1. qu'un compte SIP tiers peut être enregistré sans API cachée non fiable ;
2. que Samsung Téléphone l'affiche dans Comptes d'appel ;
3. que les états d'appel et les contrôles audio/raccrochage sont correctement synchronisés.

Aucun mot de passe SIP ni identifiant secret ne doit être commité.
