# SIP Connect

Prototype Android pour tester un compte fournisseur d'appels et intégrer le moteur Linphone.

## Version 0.2 — intégration initiale

- SDK Linphone Android ajouté via le dépôt Maven officiel.
- Écran de saisie du compte SIP.
- Identifiant et serveur préremplis pour sip.linphone.org.
- Le mot de passe est saisi sur le téléphone et n'est pas stocké dans le dépôt.
- Le compte Android Telecom est enregistré séparément.

## Limites actuelles

Cette version est expérimentale. Elle initialise le moteur SIP et envoie une demande d'enregistrement. Le statut réel de l'enregistrement, les appels entrants, l'audio, le raccrochage et l'intégration complète du cycle Telecom restent à implémenter et tester. Ne pas utiliser pour des appels d'urgence ou comme téléphone principal.

## Compilation

Ouvrir Actions, choisir le dernier workflow « Build SIP Connect proof of concept », puis télécharger l'artefact `sip-connect-proof-debug` après réussite.

## Sécurité

Ne jamais publier le mot de passe SIP dans GitHub ou dans les journaux de compilation.