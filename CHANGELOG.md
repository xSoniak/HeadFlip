# Changelog

All notable changes to **HeadFlip** will be documented in this file.

## [27.7.0] - 2027-01-02

### Added
- **2.5× Massive Word Bank Expansion (38,058 Unique Short Words):** Expanded **all 27 built-in categories** (from `14,963` to **`38,058`** unique 1–3 word cards: **`19,787` PL + `18,271` EN**), with **522–973 unique cards per language** in every deck (`932` Polish cards in *Polska*) and 100% tailored explainer hints (`💡`).
- **Persistent Played-Word History Across Sessions:** `SessionWordTracker` now saves played words to local app storage (`used_words_history.json`) so cards never repeat even after closing and reopening the app across multiple game nights — until a deck is completely exhausted or manually reset in **Settings → Reset played words**.

### Fixed
- **Consistent Language Tracking in Party Mix:** Ensured language-restricted decks (such as *Polska*) always track played cards under their canonical language key both solo and inside multi-deck mixes.

## [26.6.1] - 2026-12-27

### Fixed & Improved
- **Fair Round Timer:** The countdown clock now runs **only while actively guessing** — it freezes completely on the `GOT IT!` and `PASS!` feedback screens so players never lose precious round seconds between cards.
- **Hold Feedback Until Upright (Tilt Mode):** After tilting down (`GOT IT!`) or up (`PASS!`), the feedback screen now stays on screen with a live alignment prompt (`Hold upright for next card`) until the phone returns to the upright neutral position on your forehead, preventing premature card skips.

## [26.6.0] - 2026-12-27

### Added
- **Live Party Control Console (Home):** Compact cyber-neon top deck with our new HeadFlip brand emblem and 1-tap live toggles for **round duration (`30s/60s/90s/120s`)**, **Challenge Mode**, **Hints (`💡`)**, and **Tilt/Touch** without leaving the home screen.
- **Instant Play Flow:** Tap deck cards to build a Party Mix and press **`LET'S GO`** in the dock for 1-tap instant launch (with quick clear `✕` and optional round-options tune button `⚙`), or **long-press any deck card** to jump straight into a solo round.
- **Immersive 3D Stage Mode (Game):** Sweeping club light beams, circular **Forehead Lock-On Ring** during calibration, glass **Stage Word Card** that tilts in 3D and shifts neon glow dynamically with phone tilt, **🔥 Streak counter (`x2+`)**, **final-10s pulsing edge vignette**, and a full **Pause overlay** (freeze timer, toggle hints live, skip card, or exit).
- **Interactive Referee Scoreboard (Summary):** Tap any played word on the round summary to flip its outcome (**Got it ↔ Pass**) with live-recalculated score, animated **Accuracy Ring (`%`)**, **Best Streak** badge, and **All / Got it / Pass** filter tabs.

### Changed
- **Depth-Rich Deck Cards:** Added subtle tilted watermark icons and a bottom session progress bar on cards when words have already been played; tightened filter pills so all 4 tabs (`All`, `Hype`, `Classics`, `18+`) stay visible together cleanly.

## [26.5.0] - 2026-12-27

### Added
- **Dedicated After Dark 18+ Zone (UI Redesign):** Visually separated all 18+ categories into a distinct neon-crimson **Strefa 18+ / After Dark 18+** section with a glowing gradient divider, VIP header banner, one-tap **Mix 18+** button, and a dedicated **`🔞 18+`** filter tab (visible whenever 18+ decks are unlocked in Settings).
- **7 New Bilingual 18+ Categories (265+ short words each, EN & PL, 100% explainer hints):**
  - 🍸 **Drinks, Bars & Clubs** (*Alko, bary i kluby*)
  - 💘 **Dating, Tinder & Exes** (*Randki, Tinder i ex*)
  - 🔥 **Spicy & Bedroom** (*Seks i sypialnia*)
  - 💀 **Dark Humor & Taboo** (*Czarny humor i tabu*)
  - 🎰 **Casino & Hustle** (*Kasyno i przekręty*)
  - 😵‍💫 **Adulting & Office** (*Dorosłość i korpo*)
  - 🔞 **Party Slang & Drama** (*Imprezowy slang i dramy*)
- Built-in word bank now spans **27 categories** (19 standard + 8 opt-in 18+) and **14,963 unique short words** (7,590 PL + 7,373 EN) with 100% explainer hint coverage.

## [26.4.0] - 2026-12-27

### Added
- **5 New Bilingual Categories (260+ short words each, EN & PL, 100% explainer hints):**
  - 🏷️ **Brands & Logos** (*Marki i loga*)
  - 🚗 **Cars & Motors** (*Motoryzacja*)
  - 🏫 **School & Campus** (*Szkoła i studia*)
  - 📼 **Retro 90s & 2000s** (*Retro i lata 90./2000.*)
  - 🎭 **Emotions & Vibes** (*Emocje, miny i stany*)
- Built-in word bank now spans **20 categories** and **10,897 unique short words** (max 3 words per card, 5,566 PL + 5,331 EN) with full explainer hint coverage.

## [26.3.2] - 2026-12-27

### Changed
- **Custom Decks Moved to Settings:** Moved the "Your custom decks" management section (create new deck, JSON import/export, and custom deck list) from the Home screen into **Settings** so the Home screen stays focused on party categories. Created custom decks remain playable directly in the main category grid.

### Fixed
- **Filter Pill Border Clipping:** Fixed left/vertical neon border clipping on the active `All` / `Wszystkie` filter pill inside `LazyRow` by adding safe content padding and removing overflow scaling on the selected state.

## [26.3.1] - 2026-12-27

### Changed
- **New Cyber-Neon Logo & App Icon:** Replaced the launcher icon with a new vector design combining a stylized head profile, glowing forehead card, and curved up/down tilt arrows (magenta UP / cyan-mint DOWN) matching the in-app theme.
- **Project Brand Assets (`art/`):** Added clean scalable SVG brand assets (`art/headflip-logo.svg` and `art/headflip-mark.svg`) and embedded the logo in `README.md`.

## [26.3.0] - 2026-12-27

### Added
- **Explainer Hints on Game Screen:** Optional toggleable clue keywords (`💡`) displayed beneath each word to help friends describe tricky cards without getting stuck (configurable in Settings and Pre-Game sheet).
- **7,250+ Short Words (250+ per Category & Language):** Expanded every single built-in category (all 15 decks, EN & PL) to 250+ unique words with dedicated explainer hints.

### Changed
- **Max 3 Words Rule:** Enforced a 1–3 word limit across all built-in decks so every card is quick to read and fun to explain.
- **Home Top Spacing Fix:** Removed double status-bar top padding above the `HEADFLIP` header so vertical screen space is used cleanly.

## [26.2.1] - 2026-12-27

### Changed
- **Teen / Cyber-Party Redesign:** Replaced childish rounded/balloon styling with a sharper, higher-contrast dark neon aesthetic (`#07070F` base, sleek `18dp` cards, neon square icon tiles and checkboxes, cyber violet-magenta-cyan gradients).
- Updated category ordering to highlight **Polska**, **Pop Culture & Memes**, **Games/IT**, **Movies & Series**, and **Music** upfront.
- Updated filter tabs to **All / Hype & Pop / Classics** and refreshed post-round ranks (*PARTY GOAT*, *PURE FIRE*, *SOLID VIBE*, *WARM-UP RUN*).

## [26.2.0] - 2026-12-27

### Added
- **Massive Word Bank (~3,590 words):** Expanded all 9 original categories to 125–135 unique words per language.
- **5 New Family & Party Categories (EN + PL, 120 words each):** Cartoons & Fairytales, Superheroes & Magic, Actions & Charades, Jobs & Characters, Sports & Travel.
- **Poland (`Polska`) Category:** 130 authentic Polish words, shown automatically whenever the app or system language is set to Polish.
- **Kid- & Party-Friendly UI:** Squish-bounce tactile cards with glowing emoji stickers, playful filter pills (*All / Family & Kids / Party*), one-tap **Surprise Mix!** randomizer, bubbly pop sound effects on tap, and fun post-round ranks.
- Dedicated release keystore signing setup (external `keystore.properties` / CI env vars) for seamless in-place app updates.

## [26.1.0] - 2026-12-27

### Added
- Initial open-source release of **HeadFlip** (GPL-3.0).
- **Neon Party** Jetpack Compose UI with animated club spotlights, disco sparkles, rotating neon borders, shockwave countdown, burst feedback effects, and round summary confetti.
- Multi-category **Party Mix** selection (play one, several, or all decks mixed together with per-word category tags).
- Tilt detection (`TiltDetector`) using gravity sensor with low-pass accelerometer fallback and hysteresis.
- Optional left/right touch controls for devices without sensors or table play.
- 9 built-in bilingual (EN + PL) categories (~540+ words per language), including opt-in Party 18+ deck.
- Challenge / Charades mode with 8 random per-word modifiers.
- Custom deck creator with bulk word entry and `.json` import/export via Android Storage Access Framework.
- Synthesized PCM sound effects (`SoundEffectsEngine`) and haptic feedback (`HapticsEngine`).
- Session-wide non-repeating word tracker and independent UI / word-deck language settings.
