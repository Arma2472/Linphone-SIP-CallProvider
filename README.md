# SIP Connect — Android Telecom proof of concept

Objectif : tester une vraie entrée « fournisseur d'appels » dans Android Telecom sur le Samsung Galaxy A41 (Android 12 / One UI 4.1), puis connecter ce fournisseur à un moteur SIP.

## Diagnostic appareil

- Linphone 6.3.0-alpha a bien un TelecomConnectionService et un TelecomRedirectionService.
- Le compte de ce service est enregistré avec CAPABILITY_CONNECTION_MANAGER et le schéma sip:.
- Le Galaxy A41 affiche ce compte dans dumpsys telecom, mais pas dans Téléphone > Paramètres > Comptes d'appel.
- Linphone détient le rôle Android CALL_REDIRECTION, ce qui ne transforme pas le compte en fournisseur d'appels sélectionnable.
- Le compte Jetpack de Linphone est SELF_MANAGED avec le schéma tel:; il reste distinct du fournisseur d'appels recherché.

## Correction importante

La documentation Android publique expose bien PhoneAccount.CAPABILITY_CALL_PROVIDER (valeur 2). La note précédente du dépôt qui disait que cette constante était cachée était incorrecte. C'est CAPABILITY_SIM_SUBSCRIPTION qui est réservé au framework pour représenter une SIM intégrée. Voir la documentation officielle Android et le code AOSP référencés dans TECHNICAL-NOTES.md.

## Prototype ajouté

L'application de test SIP Connect (test) enregistre un PhoneAccount avec :
- CAPABILITY_CALL_PROVIDER
- le schéma tel:
- un ConnectionService Android déclaré dans le manifeste.

Cette première APK sert uniquement à répondre à une question : Samsung Téléphone affiche-t-il un fournisseur d'appels tiers créé avec l'API publique ?

Important : ce prototype ne contient pas encore de moteur SIP. Les appels seront volontairement refusés tant que l'étape de connexion SIP n'aura pas été développée et testée. Ne pas l'utiliser pour des appels réels.

## Compilation

GitHub Actions compile l'APK de débogage. Dans le dépôt : onglet Actions > « Build SIP Connect proof of concept » > dernier workflow réussi > Artifacts.

## Étapes après le test sur le téléphone

1. Installer l'APK de preuve de concept.
2. Appuyer sur « Enregistrer le compte d'appel de test ».
3. Vérifier si « SIP Connect (test) » apparaît dans les comptes d'appel Samsung.
4. Si oui, intégrer le moteur Linphone SDK et implémenter les appels entrants/sortants dans le cycle de vie Telecom.
5. Si non, analyser le filtrage Samsung : une application ordinaire ne peut pas garantir de contourner une liste d'autorisation OEM.

## Sécurité

Ne jamais placer le mot de passe SIP dans GitHub, les journaux CI ou les sources. Saisir les identifiants uniquement sur le téléphone.