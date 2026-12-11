# Linphone SIP CallProvider — prototype

Objectif : étudier une intégration SIP avec Android Telecom sur le Samsung Galaxy A41 (Android 12), en distinguant un véritable fournisseur d'appels d'une simple redirection d'appels GSM.

## Diagnostic déjà établi

- Linphone 6.3.0-alpha déclare un `TelecomConnectionService` et un `TelecomRedirectionService`.
- Le code amont crée un `PhoneAccount` avec le schéma `sip:`, mais utilise `PhoneAccount.CAPABILITY_CONNECTION_MANAGER`.
- Le service de connexion amont lance l'appel dans Linphone puis retourne une connexion Telecom annulée. Ce n'est pas encore une implémentation complète d'un appel géré par Telecom.
- Sur le Galaxy A41 testé, le compte Linphone visible dans Telecom est un compte Jetpack auto-géré en `tel:`, et non le compte SIP sélectionnable recherché.

## Étapes techniques

1. Vérifier les règles Android Telecom et les restrictions Samsung concernant les fournisseurs d'appels tiers.
2. Déterminer si Android 12 autorise réellement un compte SIP tiers sélectionnable par l'application Téléphone Samsung.
3. Si c'est possible, implémenter l'enregistrement du compte et le cycle de vie des appels sans redirection GSM.
4. Mettre en place une compilation reproductible par GitHub Actions.
5. Tester l'APK sur le Galaxy A41 : visibilité dans Comptes d'appel, appels entrants, sortants et audio.

## Sécurité

Ne jamais placer le mot de passe SIP dans ce dépôt, dans les fichiers de configuration ou dans les journaux CI. Configurer les identifiants directement sur le téléphone.

## État

Prototype documentaire. Aucun APK fonctionnel ni garantie d'affichage dans le composeur Samsung ne sont fournis à ce stade. La faisabilité doit être démontrée sur l'appareil avant de promettre cette fonction.
