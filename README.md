# Wachtwoordmanager

Android-app voor het lokaal en versleuteld bijhouden van wachtwoorden. Alles blijft op het toestel zelf, er gaat niets naar een server.

## Functies

- Kluis versleuteld met AES-256-GCM, sleutel afgeleid met PBKDF2-HMAC-SHA256 (600.000 iteraties)
- Wachtwoordgenerator (instelbare lengte, symbolen, optioneel zonder verwarrende tekens)
- Sterkte-indicatie op basis van entropie
- Ingebouwde TOTP-codes (RFC 6238) voor 2FA-items
- Categorieën en favorieten, met zoeken en filteren
- Vergrendelen met vingerafdruk, gekoppeld aan een sleutel in de Android Keystore
- Automatisch vergrendelen na inactiviteit, klembord wist zichzelf na een instelbare tijd
- Schermafbeeldingen worden geblokkeerd (FLAG_SECURE)
- Versleutelde export/import voor back-ups, met eigen back-upwachtwoord
- Hoofdwachtwoord wijzigen zonder gegevens te verliezen
- Licht/donker thema

## Beveiliging

Het hoofdwachtwoord wordt nooit opgeslagen. Bij het aanmaken van de kluis wordt er met PBKDF2 een AES-sleutel afgeleid uit het wachtwoord plus een willekeurige salt; die sleutel versleutelt de data met AES-GCM. Zonder het juiste wachtwoord is de opgeslagen data niet te ontsleutelen.

Voor vingerafdruk-ontgrendeling wordt het hoofdwachtwoord versleuteld met een AES-sleutel die in de Android Keystore staat en alleen bruikbaar is na een geslaagde biometrische check. Er staat dus nergens een leesbaar wachtwoord in de app-opslag, ook niet voor iemand die op een geroot toestel de SharedPreferences uitleest. Wordt er een nieuwe vingerafdruk toegevoegd op het toestel, dan wordt deze sleutel automatisch ongeldig en moet vingerafdruk-ontgrendeling opnieuw worden ingesteld.

Na een paar foutieve wachtwoordpogingen wordt er een oplopende wachttijd ingebouwd om het gokken van het wachtwoord te vertragen.

## Projectstructuur

- `App.java` — thema, auto-lock, FLAG_SECURE
- `Crypto.java` — AES-256-GCM + PBKDF2
- `BiometrieSleutel.java` — Keystore-sleutel voor vingerafdruk-ontgrendeling
- `Kluis.java` — opslag en CRUD van wachtwoorditems, back-up, wachtwoord wijzigen
- `WachtwoordItem.java` — datamodel
- `WachtwoordSterkte.java` — entropieberekening
- `TotpGenerator.java` — TOTP/HOTP
- `AvatarHulp.java` — gekleurde initialen per item
- `ItemAdapter.java`, `MainActivity.java`, `ItemActivity.java`, `LoginActivity.java`, `SettingsActivity.java` — schermen en lijstweergave

## Bouwen

```bash
./gradlew assembleDebug
```

De APK staat daarna in `app/build/outputs/apk/debug/`. Voor een release-build (`assembleRelease`) wordt de code verkleind en geobfusceerd via R8.

## Installeren

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

Omdat de app niet via de Play Store wordt geïnstalleerd, waarschuwt Play Protect bij installatie standaard dat het om een onbekende bron gaat — dat gebeurt bij elke gesideloade app, ongeacht wat erin zit. Zie de opmerking hieronder als je dat wilt vermijden.
