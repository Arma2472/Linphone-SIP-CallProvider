# Notes techniques — Android Telecom

Dernière vérification : 2026-12-11

## Correction importante

La note précédente indiquait à tort que `PhoneAccount.CAPABILITY_CALL_PROVIDER` était masquée (`@hide`). La référence officielle Android la publie bien comme constante de l'API publique (valeur 2). Il ne faut donc PAS abandonner cette voie.

Référence officielle :
- https://developer.android.com/reference/android/telecom/PhoneAccount#CAPABILITY_CALL_PROVIDER
- https://developer.android.com/reference/android/telecom/ConnectionService

## Les trois capacités à ne pas confondre

- `CAPABILITY_CALL_PROVIDER` : compte qui propose une méthode d'appel distincte de la SIM. C'est la capacité à tester pour faire apparaître SIP comme une ligne alternative dans le composeur.
- `CAPABILITY_CONNECTION_MANAGER` : gestionnaire qui peut intercepter/gérer des appels lancés via la téléphonie SIM si l'utilisateur l'a choisi comme gestionnaire par défaut. Ce n'est pas le bon modèle pour une deuxième ligne.
- `CAPABILITY_SELF_MANAGED` : application VoIP qui gère sa propre interface d'appel ; ses appels ne sont normalement pas présentés à l'interface d'appel système standard.

## Diagnostic confirmé sur le Samsung Galaxy A41

Appareil : SM-A415F, Android 12 / One UI 4.1, sans root.

Compte SIP : `0693647004@sip.linphone.org` (mot de passe à saisir uniquement sur le téléphone).

Résultats ADB communiqués :
- Linphone possède le rôle `android.app.role.CALL_REDIRECTION`.
- Android Telecom enregistre `org.linphone/org.linphone.telecom.TelecomConnectionService` avec `Capabilities: ConnectionMgr` et `Schemes: sip`.
- Linphone possède aussi un compte Jetpack `SelfManaged` avec `Schemes: tel`.
- Le compte SIP/ConnectionMgr n'apparaît pas dans Téléphone Samsung > Paramètres > Comptes d'appel.
- Le journal Samsung des comptes autorisés montre le service téléphonique système et n'affiche pas Linphone comme fournisseur sélectionnable.

Conclusion : l'enregistrement du compte actuel par Linphone ne démontre pas qu'un compte fournisseur d'appels tiers est impossible. Il utilise la mauvaise capacité pour l'objectif de deuxième ligne.

## Architecture à tester — SIP Connect

Créer une application Android distincte, sans root, qui implémente un véritable service système géré :

1. Déclarer un `ConnectionService` protégé par `android.permission.BIND_TELECOM_CONNECTION_SERVICE`.
2. Créer et enregistrer un `PhoneAccount` avec `CAPABILITY_CALL_PROVIDER` et un identifiant stable non personnel.
3. Déclarer le schéma `tel` pour que le composeur transmette les numéros ordinaires à ce compte. Ne pas présenter le compte comme un schéma `sip` uniquement.
4. Demander à l'utilisateur d'activer le compte dans le menu Comptes d'appel si Samsung expose ce réglage.
5. Implémenter `onCreateOutgoingConnection` : transmettre le numéro à un moteur SIP et synchroniser son état avec `Connection`.
6. Implémenter l'arrivée d'appels : le moteur SIP signale l'appel entrant puis l'application appelle `TelecomManager.addNewIncomingCall()`; `onCreateIncomingConnection` crée la connexion correspondante.
7. Synchroniser réponse, rejet, raccrochage, attente, mute, audio et Bluetooth avec le moteur SIP.
8. Utiliser le SDK Linphone/liblinphone comme moteur SIP plutôt que coder SIP/RTP/ICE soi-même.
9. Stocker les identifiants localement sur l'appareil ; aucun mot de passe dans GitHub, les logs ou GitHub Actions.

La documentation Android indique qu'un `ConnectionService` système géré peut intégrer les appels VoIP à l'application Téléphone et à l'interface d'appel, après enregistrement du PhoneAccount et activation par l'utilisateur dans les paramètres du téléphone.

## Plan de preuve de concept

Étape A — APK minimal sans identifiants SIP :
- enregistrer un PhoneAccount de test avec `CAPABILITY_CALL_PROVIDER` et le schéma `tel` ;
- installer sur le Galaxy A41 ;
- vérifier `dumpsys telecom` et Téléphone > Paramètres > Comptes d'appel.

Critère d'arrêt : si Samsung n'affiche toujours pas le compte, ne pas intégrer encore le moteur SIP ; examiner les restrictions One UI et les journaux Telecom.

Étape B — si le compte apparaît :
- intégrer le SDK Linphone ;
- configurer le compte SIP directement dans l'application sur le téléphone ;
- tester d'abord les appels sortants, puis les entrants et l'audio.

## Limites et sécurité

- La documentation Android rend cette architecture légitime côté API, mais ne garantit pas que chaque version Samsung l'affiche : le test A est obligatoire.
- Le compte de test ne doit jamais être confondu avec une ligne SIM et ne doit pas prendre en charge les appels d'urgence.
- Ne jamais demander à l'utilisateur de communiquer son mot de passe SIP dans le chat.
- Ne pas utiliser la redirection d'appels GSM comme substitut à un compte fournisseur d'appels sélectionnable.
