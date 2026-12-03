# CarCare

Aplikacja na Androida do prowadzenia historii samochodu: serwisy, tankowania, wydatki i przypomnienia
o terminach. Wszystkie dane są zapisywane lokalnie na telefonie w bazie Room (SQLite).

**Technologie:** Kotlin, Jetpack Compose, Material Design 3, MVVM, Room, Navigation Compose,
Coroutines i Flow, WorkManager, SharedPreferences, AndroidX Biometric, JUnit, Compose UI Test.

---

## 1. Instrukcja uruchomienia

### Wymagania
- **Android Studio** w aktualnej stabilnej wersji (ma wbudowane JDK, nic nie trzeba instalować osobno).
- **Android SDK 37** (Android Studio → Settings → Languages & Frameworks → Android SDK → zaznaczyć *Android 37*).
- Telefon albo emulator z **Androidem 8.0 (API 26) lub nowszym**.

| Ustawienie | Wartość |
|---|---|
| `compileSdk` / `targetSdk` | 37 |
| `minSdk` | 26 (Android 8.0) |
| Android Gradle Plugin | 9.4.1 |
| Gradle | 9.6.0 |
| Kotlin | 2.4.21 |

### Uruchomienie aplikacji
1. Android Studio → **File → Open** → wybrać folder `CarCare` i poczekać na synchronizację Gradle.
2. Wybrać emulator albo telefon podłączony kablem (z włączonym debugowaniem USB).
3. Kliknąć **Run ▶**.

Z wiersza poleceń: `./gradlew assembleDebug` (plik APK pojawi się w `app/build/outputs/apk/debug/`).

### Uruchomienie testów
| Testy | Gdzie są | Jak uruchomić |
|---|---|---|
| Jednostkowe (logika, 34 testy) | `app/src/test` | prawy klik na folder → *Run tests* albo `./gradlew test` |
| Interfejsu (Compose, 9 testów) | `app/src/androidTest` | prawy klik na folder → *Run tests* albo `./gradlew connectedAndroidTest` |

Testy interfejsu wymagają włączonego emulatora albo podłączonego telefonu.

---

## 2. Dokumentacja funkcjonalna

### Ekrany
| Ekran | Co można zrobić |
|---|---|
| **Pulpit** | Wybrany pojazd (zdjęcie, przebieg), wydatki w bieżącym miesiącu, średnie spalanie, nadchodzące przypomnienia, ostatnie serwisy, szybkie akcje: *Tankowanie*, *Wydatek*, *Serwis*. Ikony w górnym pasku prowadzą do garażu i ustawień. |
| **Garaż** | Lista pojazdów; dodawanie, edycja, usuwanie, wybór aktywnego pojazdu, zdjęcie z galerii. |
| **Serwis** | Historia napraw i przeglądów; dodawanie, edycja, usuwanie; filtr po kategorii i okresie. |
| **Paliwo** | Historia tankowań, koszt liczony automatycznie (litry × cena), średnie spalanie, koszt na 100 km, wykres. |
| **Wydatki** | Wszystkie koszty (także tankowania i serwisy), sumy za miesiąc i rok, wykres miesięczny, podział na kategorie. |
| **Terminy** | Przypomnienia o przeglądzie, ubezpieczeniu itp.: data, opcjonalny próg przebiegu, oznaczanie jako wykonane. |
| **Ustawienia** | Motyw (jak w telefonie / jasny / ciemny), włączanie powiadomień, blokada aplikacji, wczytanie przykładowych danych do prezentacji. |

### Najważniejsze zachowania
- **Walidacja formularzy** – puste lub błędne pola są podświetlone, a pod nimi jest komunikat po polsku.
- **Ostrzeżenie o mniejszym przebiegu** – jeśli wpisany przebieg jest mniejszy niż wcześniej zapisany,
  pojawia się okno *„Mniejszy przebieg”* z przyciskami *Popraw* i *Zapisz mimo to*
  (np. po wymianie licznika).
- **Spalanie** jest liczone metodą „do pełna”: potrzeba co najmniej dwóch tankowań do pełna.
- **Powiadomienia** – WorkManager raz dziennie sprawdza terminy; powiadomienie pojawia się 7 dni
  przed datą albo 500 km przed progiem przebiegu. Można je wyłączyć w ustawieniach.
- **Blokada aplikacji** – po włączeniu aplikacja przy starcie prosi o odcisk palca, twarz albo
  PIN/wzór telefonu. Opcja jest dostępna tylko, gdy telefon ma ustawioną blokadę ekranu.
- **Obsługa błędów** – błąd bazy danych albo nieudane wczytanie zdjęcia pokazuje okno
  *„Wystąpił problem”* zamiast zamykać aplikację. Usuwanie zawsze wymaga potwierdzenia.
- **Ciemny motyw**, obsługa tabletów (treść ma maks. 600 dp szerokości) i opisy dla czytnika ekranu.

---

## 3. Architektura

Aplikacja ma architekturę **MVVM** (Model – View – ViewModel) z jedną aktywnością i ekranami w Compose.

```
 Ekran (Compose)  ──zdarzenia──▶  ViewModel  ──▶  CarCareRepository  ──▶  DAO  ──▶  Room (SQLite)
       ▲                              │
       └──────── StateFlow ◀──────────┘ (dane wracają jako Flow)
```

- **View (ekrany Compose)** – tylko rysują dane i przekazują kliknięcia do ViewModelu.
- **ViewModel** – trzyma stan ekranu (`StateFlow`), uruchamia zapisy w korutynach (`viewModelScope`)
  i łapie błędy. Przeżywa obrót ekranu.
- **Repository** – jedno miejsce, z którego ViewModele biorą dane; ukrywa szczegóły bazy.
- **DAO + Room** – zapytania SQL i tabele. Odczyty zwracają `Flow`, więc listy odświeżają się same
  po każdej zmianie w bazie.
- **Ustawienia** (`AppSettings`) są osobno w **SharedPreferences**, bo to kilka prostych wartości,
  a nie rekordy.

### Struktura projektu
```
app/src/main/java/com/example/carcare/
├── CarCareApp.kt            klasa Application: tworzy bazę, repozytorium i ustawienia
├── MainActivity.kt          jedyna aktywność: motyw z ustawień, blokada aplikacji, nawigacja
├── data/
│   ├── entity/              encje Room (tabele)
│   ├── dao/                 DAO Room (zapytania SQL)
│   ├── database/            CarCareDatabase
│   ├── DemoData.kt          przykładowe dane do prezentacji (Ustawienia → Wczytaj przykładowe dane)
│   ├── repository/          CarCareRepository – jedyna klasa, z którą rozmawiają ViewModele
│   └── settings/            AppSettings – ustawienia w SharedPreferences
├── presentation/
│   ├── BaseViewModel.kt     wspólny rodzic ViewModeli: łapie błędy bazy, trzyma komunikat błędu
│   ├── navigation/          trasy, NavHost i dolny pasek nawigacji
│   ├── theme/               kolory (jasne i ciemne), kształty, typografia
│   ├── components/          wspólne elementy: karty, pola formularzy, wykres, okna dialogowe
│   ├── dashboard/           pulpit
│   ├── garage/              garaż i formularz pojazdu
│   ├── service/             serwis i formularz
│   ├── fuel/                paliwo i formularz
│   ├── expenses/            wydatki i formularz
│   ├── reminders/           terminy i formularz
│   ├── settings/            SettingsViewModel + SettingsScreen
│   └── lock/                LockScreen – ekran blokady
└── utils/                   czysta logika: obliczenia, walidacja, formatowanie, powiadomienia, blokada
app/src/test/                testy jednostkowe
app/src/androidTest/         testy interfejsu
```

### Baza danych
| Encja | Tabela | Najważniejsze pola |
|---|---|---|
| `VehicleEntity` | `vehicles` | brand, model, year, registrationNumber, vin, engineCapacity, fuelType, currentMileage, photoPath, isActive |
| `ServiceRecordEntity` | `service_records` | vehicleId, name, description, date, mileage, cost, category, notes |
| `FuelRecordEntity` | `fuel_records` | vehicleId, date, mileage, liters, pricePerLiter, totalCost, fullTank |
| `ExpenseEntity` | `expenses` | vehicleId, title, date, amount, category, notes |
| `ReminderEntity` | `reminders` | vehicleId, title, description, dueDate, mileageThreshold, isCompleted |

- Relacja **1:N**: jeden pojazd ma wiele serwisów, tankowań, wydatków i przypomnień.
  Klucz obcy `vehicleId` ma `ON DELETE CASCADE`, więc usunięcie pojazdu usuwa też jego wpisy.
- Daty są zapisane jako `Long` – liczba dni od 1970-01-01 (`LocalDate.toEpochDay()`),
  dzięki temu nie trzeba konwerterów typów.
- Aktywny pojazd ma `isActive = 1`; zapytania DAO zwracają wpisy aktywnego pojazdu.

### Najważniejsze klasy i funkcje
- `CarCareRepository` – `saveVehicle` (pierwszy pojazd staje się aktywny), `saveFuelRecord` /
  `saveServiceRecord` (podnoszą przebieg pojazdu), `previousMileage` (najwyższy wcześniejszy przebieg).
- `BaseViewModel` – `runSafely` (zapis/usuwanie), `loadSafely` (odczyt jednego rekordu), `toState`
  (lista jako `StateFlow`); błędy trafiają do `errorMessage` i są pokazywane w `ErrorDialog`.
- `FuelCalculator.kt` – `consumptionSegments` i `averageConsumption` (spalanie „do pełna”).
- `ExpenseCalculator.kt` – łączy wydatki, tankowania i serwisy; sumy za miesiąc, rok i kategorie.
- `Validators.kt` – każda funkcja zwraca komunikat błędu albo `null`; `isMileageLower` decyduje
  o ostrzeżeniu o przebiegu.
- `ReminderRules.kt` + `ReminderWorker` – kiedy przypomnienie jest „na czasie” i codzienne sprawdzanie.
- `AppSettings` – motyw, powiadomienia, blokada; każde ustawienie to `StateFlow`, więc zmiana
  działa od razu.
- `AppLock.kt` – `canUseAppLock` (czy telefon ma blokadę ekranu) i `createUnlockPrompt`
  (systemowe okno odcisku palca / PIN-u).

---

## 4. Bezpieczeństwo

- **Bezpieczne przechowywanie** – baza, zdjęcia i ustawienia leżą w prywatnym folderze aplikacji,
  do którego inne aplikacje nie mają dostępu. `android:allowBackup="false"` – dane nie trafiają
  do kopii zapasowej w chmurze.
- **Kontrola dostępu** – opcjonalna blokada aplikacji odciskiem palca / PIN-em telefonu
  (AndroidX Biometric). Sama aplikacja nie przechowuje żadnego hasła – sprawdza je system.
- **Walidacja danych** – wszystkie formularze sprawdzają dane przed zapisem; zapytania Room są
  parametryzowane, więc nie ma ryzyka SQL injection.
- Aplikacja działa offline i nie wysyła danych do internetu.

---

## 5. Decyzje projektowe

- Jedno repozytorium zamiast kilku – mniej plików, każdy ViewModel potrzebuje jednego obiektu.
- Bez frameworka do wstrzykiwania zależności – ViewModele biorą repozytorium z `CarCareApp`.
- Ustawienia w SharedPreferences, a nie w Room – to kilka wartości, nie tabela rekordów.
- Wykresy narysowane zwykłymi elementami Compose, bez dodatkowej biblioteki.
- Koszty tankowań i serwisów są liczone w wydatkach bezpośrednio z ich tabel, a nie kopiowane,
  więc dane nie mogą się rozjechać.
- `MainActivity` dziedziczy po `FragmentActivity`, bo tego wymaga okno odcisku palca, a motyw okna
  to `Theme.AppCompat.DayNight` (potrzebny temu oknu na starszych Androidach).
