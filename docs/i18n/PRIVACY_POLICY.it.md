# Informativa sulla privacy — CornerBell

**Data di entrata in vigore:** 28 dicembre 2026  
**Editore:** Northfield Software LTD (Maani Singh)  
**Contatto:** `support@northfieldsoftware.co.uk`  
**Indirizzo:** 89 Queens Head Road, Birmingham, Regno Unito

## 1. Architettura Offline-First
CornerBell esegue il timer dei round, la sintesi della campanella in ottone, l'attenuazione AudioFocus, le chiamate di combo Markov e il registro camp Room **al 100% localmente sul tuo dispositivo** senza registrazione di account obbligatoria e senza tracker pubblicitari di terze parti.

## 2. Cloud Sync & Coach AI opzionali
- **Google Sign-In & Cloud Firestore (Opzionale):** Se scegli di accedere tramite le Impostazioni, i tuoi preset di round personalizzati, mazzi di combo e log camp vengono memorizzati sotto il tuo record utente isolato (`/users/{uid}/...`) in Firebase Firestore (`fleet-04-maani`, database `corner-bell`) esclusivamente per sincronizzare i tuoi dati tra i tuoi dispositivi.
- **Firebase AI Logic (Opzionale):** Quando tocchi "Genera piano Coach", il tuo prompt di allenamento viene inviato a Gemini 2.5 Flash per generare un piano di allenamento strutturato. I prompt non vengono venduti o utilizzati per pubblicità.

## 3. Autorizzazioni utilizzate
- `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: Mantengono affidabili la campanella dei round e le chiamate vocali a schermo spento.
- `POST_NOTIFICATIONS`: Mostra i controlli dei round sulla schermata di blocco (Pausa, Salta, Ferma).

## 4. Cancellazione dei dati
Puoi eliminare qualsiasi log camp locale, preset personalizzato o mazzo di combo nell'app in qualsiasi momento, oppure disconnetterti e richiedere la cancellazione completa dei dati dell'account inviando un'e-mail a `support@northfieldsoftware.co.uk`.
