# Notes techniques — Android Telecom

Date : 2026-12-11

## Correction sur CAPABILITY_CALL_PROVIDER

La note initiale affirmait que PhoneAccount.CAPABILITY_CALL_PROVIDER était masquée. Cette affirmation était erronée. La documentation Android publique décrit cette constante et sa valeur (2). Elle signifie que le compte peut placer des appels comme méthode distincte de la téléphonie SIM.

La capacité réservée au framework pour représenter une SIM est CAPABILITY_SIM_SUBSCRIPTION. Il ne faut pas confondre ces deux capacités.

Sources officielles :
- https://developer.android.com/reference/android/telecom/PhoneAccount#CAPABILITY_CALL_PROVIDER
- https://developer.android.com/reference/android/telecom/PhoneAccount#CAPABILITY_CONNECTION_MANAGER
- https://android.googlesource.com/platform/frameworks/base/+/9ef04bf/telecomm/java/android/telecom/PhoneAccount.java

## Différences utiles

- CAPABILITY_CALL_PROVIDER : fournisseur d'appels tiers, méthode distincte de la SIM.
- CAPABILITY_CONNECTION_MANAGER : gestionnaire pouvant traiter des appels placés via la téléphonie SIM si l'utilisateur le choisit.
- CAPABILITY_SELF_MANAGED : application VoIP qui gère sa propre interface d'appel ; ce n'est pas un fournisseur affiché comme ligne indépendante.
- CAPABILITY_SIM_SUBSCRIPTION : capacité réservée au système pour une SIM.

## Résultats observés sur le Galaxy A41

Le résultat ADB fourni par l'utilisateur montre :

    PhoneAccount: ComponentInfo{org.linphone/org.linphone.telecom.TelecomConnectionService}
    Capabilities: ConnectionMgr
    Schemes: sip

Le rôle CALL_REDIRECTION appartient à org.linphone. Les journaux montrent que Samsung reçoit l'événement de compte enregistré, mais l'interface Samsung ne présente pas Linphone dans « Comptes d'appel ».

Cela prouve l'enregistrement Telecom, pas la visibilité dans l'interface Samsung.

## Stratégie de test

Le prototype SIP Connect utilise les API publiques :
- CAPABILITY_CALL_PROVIDER
- schéma tel: (le composeur téléphone compose des numéros, pas directement une URI SIP)
- un ConnectionService déclaré avec la permission BIND_TELECOM_CONNECTION_SERVICE.

Le but immédiat est de vérifier si One UI 4.1 affiche ce fournisseur tiers. Le prototype actuel n'implémente pas encore la signalisation SIP : ses callbacks de connexion échouent volontairement. Il ne faut donc pas le présenter comme une application d'appel opérationnelle.

Si Samsung l'affiche, l'étape suivante est d'intégrer le moteur Linphone SDK et de relier les états Connection aux appels SIP entrants/sortants. Si Samsung ne l'affiche pas, il faudra alors étudier une restriction OEM ou une application téléphone alternative ; le root ne doit pas être proposé comme solution certaine sans preuve.

## Sécurité

Ne jamais commiter de mot de passe SIP ni l'injecter dans les logs GitHub Actions.