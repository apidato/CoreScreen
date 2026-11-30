# CoreScreen

[ 🇬🇧 English | 🇪🇸 Español ]

---

## 🇬🇧 English

**CoreScreen** is a minimalist Android launcher focused on simplicity, reduced visual noise, and a calm, battery-friendly experience. Designed to deliver a clean, essential, and responsive home interface from the first touch.

### ✨ Key Features

* **Dynamic Multi-Language Support:** Full runtime localization for English, Spanish, Portuguese, German, and French using `AppCompatDelegate` and `LocaleListCompat`. Users can select their preferred language or follow the system default directly from settings.
* **Upgraded Digital & Constellation Analog Clocks:**
    * **Digital Clock:** Larger primary hours and minutes (`HH:mm`) paired with compact seconds (`ss`) for clear at-a-glance reading.
    * **Constellation Analog Clock (No Second Hand):** Custom `Canvas` clock featuring 12 subtle markers (larger cardinal points and smaller secondary points), smooth hour and minute hands, and a low-noise vanishing-marker logic every 5 seconds instead of a continuous second hand or heavy glow effects.
* **Large Icon-Only Favorites & Accordion Search:** Pin up to 3 favorite apps rendered as larger, clean, icon-only shortcuts spaced evenly (`space-around`) with standard icon styling, paired with an accordion-style search bar that opens smoothly without forcing the keyboard open by default.
* **Clean Quick-Action Controls:** Bottom-right floating action cluster for toggling all installed apps, opening the search bar, and accessing settings, without intrusive status bars or footer clutter.
* **Flexible Customization & Lock Screen:** Built-in settings for solid, gradient, or darkened image backgrounds, color palettes (background, text/accent, widgets), custom list font sizes and families (`Plus Jakarta`, `Monospace`, `Sans-serif`, `Serif`), optional full-phone search, and a minimalist lock screen (`LockScreenActivity`) with dynamic greetings and clock options.
* **Sleep-Compliant Refresh Behavior:** Updates clock views on a 1-second cadence only while visible and attached to the window, avoiding tight repaint loops and keeping normal screen sleep behavior intact.

### 🛠️ Technologies

* **Language:** Kotlin
* **Platform:** Android (`Activities`, `Intents`, `SharedPreferences`, Custom `View` / `Canvas` components, `ValueAnimator`)
* **Architecture & UI:** `AppCompat`, Dynamic Runtime Locales, Immersive Sticky UI

### 🚀 Installation & Usage

1. Clone the repository:

```bash
git clone [https://github.com/apidato/CoreScreen.git](https://github.com/apidato/CoreScreen.git)