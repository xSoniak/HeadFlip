<p align="center">
  <img src="art/headflip-logo.svg" width="150" height="150" alt="HeadFlip Logo" />
</p>

<h1 align="center">HeadFlip — Open-Source Party Word Guessing Game</h1>

<p align="center">
  <strong>🎮 A 100% free, open-source, offline Android party game (Heads Up! / Czółko style)</strong><br/>
  Hold your phone to your forehead, let friends act out or describe the card, tilt <strong>down</strong> for <em>Got It!</em>, tilt <strong>up</strong> to <em>Pass</em> — no internet, no ads, no accounts.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Game-Open%20Source%20Party%20Game-FF2E93?style=for-the-badge" alt="Open-Source Party Game" />
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-00F0FF?style=for-the-badge" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Offline-100%25%20No%20Internet-00F5A0?style=for-the-badge" alt="100% Offline" />
  <img src="https://img.shields.io/badge/Decks-27%20Categories%20%7C%2038%2C058%20Words-8B3DFF?style=for-the-badge" alt="27 Categories" />
  <img src="https://img.shields.io/badge/License-GNU%20GPL--3.0-FFB800?style=for-the-badge" alt="GNU GPL-3.0" />
</p>

<p align="center">
  <a href="#-english">🇬🇧 <strong>English</strong></a> &nbsp;•&nbsp;
  <a href="#-polski">🇵🇱 <strong>Polski</strong></a> &nbsp;•&nbsp;
  <a href="#screenshots--podgląd">📸 <strong>Screenshots</strong></a> &nbsp;•&nbsp;
  <a href="CHANGELOG.md">📝 <strong>Changelog</strong></a>
</p>

---

## Screenshots / Podgląd

<table>
  <tr>
    <td align="center" width="33%">
      <img src="art/screenshots/01-home.png" alt="Home Screen & Live Party Console" /><br/>
      <sub><strong>Home & Live Party Console</strong><br/>Ekran główny i konsola szybkich ustawień</sub>
    </td>
    <td align="center" width="33%">
      <img src="art/screenshots/02-after-dark-18plus.png" alt="After Dark 18+ Zone" /><br/>
      <sub><strong>After Dark 18+ Zone</strong><br/>Oddzielna Strefa 18+ (opcjonalna)</sub>
    </td>
    <td align="center" width="33%">
      <img src="art/screenshots/06-summary.png" alt="Interactive Round Summary" /><br/>
      <sub><strong>Referee Scoreboard</strong><br/>Podsumowanie z korektą sędziowską</sub>
    </td>
  </tr>
</table>

<table>
  <tr>
    <td align="center" width="33%">
      <img src="art/screenshots/03-stage-gameplay.png" alt="3D Stage Mode Gameplay" /><br/>
      <sub><strong>3D Stage Mode + Hints & Streak</strong><br/>Gra w poziomie z podpowiedziami i serią</sub>
    </td>
    <td align="center" width="33%">
      <img src="art/screenshots/04-tilt-feedback.png" alt="Frozen Timer & Tilt Return Feedback" /><br/>
      <sub><strong>Fair Timer & Upright Lock</strong><br/>Zatrzymany czas do wyprostowania telefonu</sub>
    </td>
    <td align="center" width="33%">
      <img src="art/screenshots/05-pause.png" alt="In-Game Pause Overlay" /><br/>
      <sub><strong>Instant Pause Overlay</strong><br/>Pauza z przełącznikiem podpowiedzi</sub>
    </td>
  </tr>
</table>

---

## 🇬🇧 English

### What is HeadFlip?
**HeadFlip** is an **open-source Android party game** (not a utility app) written in Kotlin and Jetpack Compose, inspired by forehead word-guessing games like *Heads Up!* and *Czółko*. Designed for house parties, trips, and game nights, it works **100% offline** with zero ads, zero trackers, and zero internet permissions.

### How to Play
1. Pick one deck, tap several decks to build a **Party Mix**, tap **Shuffle Mix**, or **long-press any deck** for instant solo play.
2. Adjust round time (`30s / 60s / 90s / 120s`), **Challenge Mode**, **Explainer Hints (`💡`)**, or **Tilt / Touch** directly from the **Live Party Console**.
3. Hold your phone horizontally against your forehead facing your friends — the circular lock-on ring starts the `3-2-1` countdown automatically.
4. **Tilt down** when you guess right (**GOT IT!**) or **tilt up** to skip (**PASS!**). The round clock **freezes automatically** on feedback screens and waits until you bring the phone back upright so you never lose time or skip cards by accident.
5. After time's up, review the round and **tap any word** on the scoreboard to flip its result (*Got it ↔ Pass*) if there was a close call!

### Key Features
- **27 Built-in Categories (38,058 unique short words — 19,787 PL & 18,271 EN):** Every category holds **520–970+ unique 1–3 word cards** per language with optional **on-screen explainer hints (`💡`)** so friends never get stuck describing tricky cards.
  - **19 Standard Party Categories:** Poland *(PL-only, 932 words)*, Pop Culture & Memes, Brands & Logos, Games/IT & Tech, Retro 90s & 2000s, Movies & Series, Music, Emotions & Vibes, Actions & Charades, School & Campus, Cars & Motors, Famous People, Superheroes & Magic, Food & Drinks, Sports & Travel, Animals, Jobs & Characters, Everyday Objects, Cartoons & Fairytales.
  - **8 Opt-In After Dark 18+ Categories** *(unlocked in Settings in a dedicated crimson 18+ zone & filter)*: Party 18+, Drinks/Bars & Clubs, Dating/Tinder & Exes, Spicy & Bedroom, Party Slang & Drama, Dark Humor & Taboo, Casino & Hustle, Adulting & Office.
- **Zero-Repeat History Across Sessions:** Played words are persisted locally across app restarts so your group won't see repeats over multiple game nights until a deck is finished (or reset anytime in Settings).
- **Immersive 3D Stage Mode:** Sweeping club spotlights, a glass stage card that tilts in 3D with your phone, live **🔥 Streak** counter, final-10s urgency glow, and an in-round **Pause** overlay (freeze clock, toggle hints, skip card).
- **Challenge / Charades Mode:** Random per-card rules (*Act it out*, *Hum/sounds only*, *One-word clue*, *Yes/No only*, *No hands*, *Rhyming clue*, *Explain like I'm 5*, *Slow-motion mime*).
- **Custom Decks + JSON Import/Export (in Settings):** Create your own inside-joke decks (bulk paste supported), edit/delete them, and share decks as `.json` files via Android Storage Access Framework.
- **Synthesized PCM Audio & Haptics:** All arcade sound effects are synthesized locally in code — tiny APK (`~3.6 MB`), zero copyrighted audio blobs, instant response.
- **100% Offline & Private:** No `INTERNET` permission, no telemetry, licensed under **GNU GPL-3.0**.

### Custom Deck JSON Format
```json
{
  "schemaVersion": 1,
  "id": "custom_party_night",
  "title": { "en": "Friday Night", "pl": "Piątkowa Domówka" },
  "description": { "en": "Our group's inside jokes", "pl": "Hasła naszej ekipy" },
  "icon": "🎉",
  "theme": "NEON_PINK",
  "isAdult": false,
  "words": {
    "en": ["Karaoke", "Pizza Box", "Air Guitar", "Disco Ball", "Plot Twist"],
    "pl": ["Karaoke", "Pudełko po pizzy", "Powietrzna gitara", "Kula dyskotekowa", "Zwrot akcji"]
  }
}
```
Supported `theme` values: `NEON_VIOLET`, `NEON_CYAN`, `NEON_PINK`, `NEON_LIME`, `NEON_ORANGE`, `NEON_INDIGO`, `NEON_FUCHSIA`, `NEON_MINT`, `NEON_RED`.

### Download & Building from Source
- **Ready-to-install APK:** Download the latest signed release from [GitHub Releases](../../releases).
- **Build from source** *(requires JDK 17 & Android SDK API 35)*:
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

---

## 🇵🇱 Polski

### Czym jest HeadFlip?
**HeadFlip** to w 100% darmowa, **otwartoźródłowa gra imprezowa na Androida (Open Source, GNU GPL-3.0)** inspirowana grą *Czółko* / *Heads Up!*. Powstała jako gra na domówki, wyjazdy i spotkania ze znajomymi — działa **w 100% offline**, bez reklam, bez kont i bez uprawnienia dostępu do internetu.

### Jak grać?
1. Zaznacz jedną lub kilka kategorii do **Imprezowego Miksu**, kliknij **LOSUJ MIX** albo **przytrzymaj dowolną kartę**, aby od razu uruchomić szybką rundę solo.
2. Z poziomu **konsoli u góry ekranu** jednym kliknięciem ustaw czas rundy (`30 / 60 / 90 / 120 s`), **Tryb wyzwań**, **Podpowiedzi (`💡`)** lub przełącz **Tilt / Dotyk**.
3. Przyłóż telefon poziomo do czoła ekranem do znajomych — okrągły pierścień sam wykryje pozycję i rozpocznie odliczanie `3-2-1`.
4. **Kiwnij ekranem w dół**, gdy odgadniesz (**TRAFIONE!**), albo **odchyl w górę**, aby pominąć (**PAS!**). Podczas ekranów zaliczenia i pasa **czas rundy zatrzymuje się**, a aplikacja czeka na wyprostowanie telefonu — nie tracisz ani sekundy i nie przeskakujesz haseł przypadkiem.
5. Po zakończeniu rundy sprawdź wynik i w razie spornej sytuacji **dotknij dowolnego hasła na liście**, aby skorygować jego status (*Trafione ↔ Pas*) — wynik, skuteczność i ranga przeliczą się na żywo!

### Najważniejsze funkcje gry
- **27 wbudowanych kategorii (38 058 krótkich haseł — 19 787 PL i 18 271 EN):** Każda kategoria ma **520–970+ unikalnych haseł** (maks. 1–3 słowa) na język oraz opcjonalne **podpowiedzi skojarzeniowe (`💡`)** dla osób tłumaczących.
  - **19 kategorii standardowych:** 🇵🇱 Polska *(widoczna w języku polskim, 932 hasła)*, Popkultura i memy, Marki i loga, Gry/IT i technologia, Retro i lata 90./2000., Filmy i seriale, Muzyka, Emocje/miny i stany, Akcje i pantomima, Szkoła i studia, Motoryzacja, Znane osoby, Superbohaterowie i magia, Jedzenie i picie, Sport i podróże, Zwierzęta, Zawody i postacie, Przedmioty, Bajki i kreskówki.
  - **8 kategorii w oddzielnej Strefie 18+** *(odblokowywane w Ustawieniach — własny karmazynowy dział i zakładka filtra `🔞 18+`)*: Domówka 18+, Alko/bary i kluby, Randki/Tinder i ex, Seks i sypialnia, Imprezowy slang i dramy, Czarny humor i tabu, Kasyno i przekręty, Dorosłość i korpo.
- **Brak powtórek między sesjami:** Zagrane hasła zapisują się lokalnie na urządzeniu (również po zamknięciu aplikacji), więc nie powtórzą się przez wiele spotkań aż do wyczerpania całej talii lub ręcznego resetu w Ustawieniach.
- **Immersyjny Stage Mode 3D:** Klubowe reflektory, szklana karta hasła reagująca 3D na przechył telefonu, licznik serii **`🔥 x2+`**, winieta ostatnich 10 sekund oraz pełna **Pauza (`⏸`)** (zamrożenie czasu, przełączanie podpowiedzi na żywo, wymiana hasła).
- **Tryb wyzwań / kalambury:** 8 losowych zasad na kartę (*Tylko pokaż*, *Zanuć/dźwięki*, *Jedno słowo*, *Tylko Tak/Nie*, *Bez rąk*, *Rym*, *Jak 5-latkowi*, *Zwolnione tempo*).
- **Własne talie i JSON (w Ustawieniach):** Twórz własne kategorie z żartami swojej ekipy (wklejanie listy linia po linii), edytuj je oraz importuj/eksportuj pliki `.json`.
- **Syntezowane dźwięki PCM i haptyka:** Wszystkie efekty dźwiękowe są generowane lokalnie w kodzie — lekkie APK (`~3,6 MB`) i zerowe opóźnienia.
- **Prywatność i Open Source:** Brak uprawnienia `INTERNET`, brak reklam i śledzenia, otwarty kod na licencji **GNU GPL-3.0**.

### Pobieranie i budowanie ze źródeł
- **Gotowe APK do instalacji:** Pobierz najnowszą podpisaną wersję z zakładki [Releases](../../releases).
- **Kompilacja ze źródeł** *(wymagane JDK 17 i Android SDK API 35)*:
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

---

## License / Licencja

HeadFlip is free and open-source software licensed under the **[GNU General Public License v3.0](LICENSE)**.
