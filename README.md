# SIP Connect — fournisseur d'appels SIP pour Android

Objectif : tester une vraie intégration d'un compte SIP dans Android Telecom et, si le Samsung Galaxy A41 l'accepte, dans le composeur Samsung comme méthode d'appel distincte de la SIM.

Appareil cible : Samsung Galaxy A41 (SM-A415F), Android 12 / One UI 4.1, sans root.

Compte SIP cible : `0693647004@sip.linphone.org`. Le mot de passe sera saisi uniquement dans l'application sur le téléphone.

## Diagnostic

Linphone 6.3.0-alpha a bien enregistré un service Telecom, mais avec `CAPABILITY_CONNECTION_MANAGER` et le schéma `sip`. Il n'apparaît pas dans Téléphone Samsung > Paramètres > Comptes d'appel. Le rôle de redirection est actif, mais la redirection n'est pas une deuxième ligne.

## Solution à tester

La piste correcte est un `ConnectionService` système géré avec un `PhoneAccount` utilisant `CAPABILITY_CALL_PROVIDER` (constante publique Android) et le schéma `tel`. Ce modèle est prévu par Android pour intégrer des appels VoIP à l'application Téléphone et à son interface d'appel.

Le développement commencera par un APK minimal sans compte SIP : il vérifiera uniquement si Samsung affiche le fournisseur d'appels. Si le test passe, nous intégrerons le moteur SIP du SDK Linphone pour les appels entrants/sortants.

## Important

- Ce projet ne promet pas encore que Samsung affichera le compte : cela doit être testé sur l'appareil.
- Aucun mot de passe SIP dans le dépôt ou les journaux CI.
- Pas de root, pas de modification de la SIM, pas de simple redirection GSM.
- Aucun appel d'urgence ne doit être routé par ce fournisseur SIP.

Voir [TECHNICAL-NOTES.md](TECHNICAL-NOTES.md) pour le diagnostic et l'architecture détaillée.
