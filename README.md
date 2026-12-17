# Teksto skaičiuoklė

Android programėlė suskaičiuoja įvesto teksto sakinius, žodžius, rašybos ženklus ir skaičius. Projekto modulis yra `CounterV202610191030`, paketas `com.example.counterv202610191030`, versija `1.0`. Ekrane rodomas pavadinimas yra **Teksto skaičiuoklė**.

Šis aplankas apima MIPT praktikos darbą Nr. 2 (programėlė) ir praktikos darbą Nr. 6 (automatinis testavimas).

## Praktikos darbo Nr. 6 tikslas

Automatiškai patikrinti jau sukurtą Android programėlę.

- Unit testai tikrina skaičiavimą ir ekrano logiką klasių bei metodų lygmeniu.
- Kodo padengimas turi siekti 100 % klasių ir metodų lygmeniu.
- UI testai tikrina grafinę sąsają: įvestį, skaičiavimą, tuščio lauko tikrinimą, testinių sakinių generavimą, istoriją, ekrano pasukimą ir slinkimą.

Programėlės skaičiavimo taisyklės per testų kūrimą nekeistos.

## Testavimo rezultatai

Rezultatai gauti 2026-12-17. Unit testai vykdyti kompiuteryje. UI testai vykdyti emuliatoriuje **Medium Phone API 37.0**.

| Patikra | Rezultatas |
|---|---|
| Unit testai | 44 sėkmingi, 0 nesėkmingų, 0 praleistų |
| Klasių padengimas | 100 % (4 iš 4) |
| Metodų padengimas | 100 % (27 iš 27) |
| Eilučių padengimas | 100 % (142 iš 142) |
| Šakų padengimas | 100 % (60 iš 60) |
| UI scenarijai | 6 sėkmingi, 0 nesėkmingų |
| Įrenginio paketo testas | 1 sėkmingas |

`connectedDebugAndroidTest` ataskaitoje iš viso yra 7 testai: 6 UI scenarijai ir anksčiau buvęs `ExampleInstrumentedTest`, kuris patikrina, ar paketas yra `com.example.counterv202610191030`.

Padengtos klasės: `TextAnalyzer`, `TextAnalyzer.Result`, `MainActivity` ir jos teksto stebėtojas.

Išsaugotos ataskaitos:

- [Unit testų HTML](docs/unit-tests/index.html)
- [JaCoCo padengimo HTML](docs/coverage/index.html)
- [UI testų HTML](docs/ui-tests/index.html)
- [Unit ir UI rezultatų XML](docs/results)

## Unit testai

44 testai, visi sėkmingi.

| Klasė | Testai | Kas tikrinama |
|---|---:|---|
| `TextAnalyzerTest` | 31 | Sakinių, žodžių, simbolių ir skaičių taisyklės, tuščias tekstas, tarpai, eilučių lūžiai, lietuviškos raidės, jaustukas ir istorijos viena eilutė |
| `MainActivityTest` | 13 | Tuščias laukas, rezultatų rodymas, istorija, testinių sakinių ciklas, būsenos atkūrimas ir slinkimas. Android aplinka imituojama su Robolectric |

## UI testavimo scenarijai

Visi 6 scenarijai yra klasėje `WordCounterUiTest` ir baigėsi sėkmingai.

| Scenarijus | Kas patikrinta |
|---|---|
| `scenario1_labasRytas_showsFourMetrics` | Įvedamas „Labas rytas“, paspaudžiamas „Skaičiuoti“. Rezultatai yra 1 sakinys, 2 žodžiai, 11 rašybos ženklų ir 0 skaičių. Ta pati eilutė atsiranda istorijoje. |
| `scenario2_emptyInput_isRejected` | Tuščias ir tik iš tarpų sudarytas tekstas neleidžiamas. Rodoma klaida „Įveskite tekstą. Tuščias laukas neskaičiuojamas.“ Rezultatai lieka „—“, istorija nesukuriama. Įrašius tekstą klaida dingsta, bet skaičiavimas dar nevyksta. |
| `scenario3_generateSample_cyclesSentencesAndDoesNotCalculateAlone` | „Generuoti testinį sakinį“ paeiliui įrašo keturis sakinius ir po ketvirto grįžta į pirmą. Kol nepaspaustas „Skaičiuoti“, rezultatai nesikeičia. Po paspaudimo pirmas sakinys suskaičiuojamas. |
| `scenario4_repeatedCalculation_buildsHistoryInOrder` | Suskaičiuojami trys tekstai. Paskutiniai rezultatai yra 1, 3, 20 ir 0. Istorijoje lieka visos trys eilutės ta pačia tvarka. |
| `scenario5_rotation_keepsResultsAndHistory` | Po „Labas rytas“ skaičiavimo ekranas pasukamas į gulsčią padėtį ir atgal. Rezultatai, įvestas tekstas ir istorija išlieka. Vėlesnis skaičiavimas prideda antrą istorijos eilutę. |
| `scenario6_scroll_reachesBottomHistoryAndControlsStayUsable` | Ilgas tekstas išstumia istoriją žemiau matomos srities. Slinkimas pasiekia apatinę istorijos eilutę. Po to vėl galima įvesti „Labas rytas“ ir jį suskaičiuoti. |

## Testavimo technologijos

- JUnit 4.13.2 Unit testams
- Robolectric 4.18 `MainActivity` Unit testams be emuliatoriaus
- JaCoCo 0.8.16 kodo padengimui. Jis įjungtas debug variantui per `enableUnitTestCoverage`
- Espresso 3.7.0 UI testams
- AndroidX Test Ext JUnit 1.3.0 ir `AndroidJUnitRunner`
- Android emuliatorius Medium Phone API 37.0 UI testams
- Java 11, Android Gradle Plugin 9.4.1, Gradle 9.6.0

## Testų paleidimas

Projekto šaknis yra aplankas, kuriame yra `settings.gradle.kts`. Komandos vykdomos šioje šaknyje.

Unit testai, be emuliatoriaus:

```bat
gradlew.bat testDebugUnitTest
```

Padengimo ataskaita. Ji sukuriama ir projekto `app\build` aplanke, o šios README kopija yra `docs\coverage\index.html`.

```bat
gradlew.bat createDebugUnitTestCoverageReport
```

UI testai. Prieš komandą turi būti įjungtas emuliatorius arba prijungtas telefonas.

```bat
gradlew.bat connectedDebugAndroidTest
```

Android Studio:

1. **File → Open** ir atidarykite projekto šaknį.
2. Palaukite Gradle sinchronizacijos.
3. Unit testams paleiskite `app` → `verification` → `testDebugUnitTest`.
4. Padengimui paleiskite `app` → `verification` → `createDebugUnitTestCoverageReport`.
5. UI testams pasirinkite emuliatorių **Medium Phone API 37.0** ir paleiskite `app` → `verification` → `connectedDebugAndroidTest`.

## Pagrindinės funkcijos

- Skaičiuoja keturias metrikas ir parodo jas vienu metu.
- Tikrina, ar laukas nėra tuščias. Tuščias arba tik iš tarpų sudarytas tekstas neskaičiuojamas, o lauke parodomas pranešimas „Įveskite tekstą. Tuščias laukas neskaičiuojamas.“
- Generuoja testinius sakinius. Mygtukas paeiliui įrašo vieną iš keturių sakinių. Skaičiavimas prasideda tik paspaudus „Skaičiuoti“.
- Kaupia skaičiavimų istoriją veikiančiame seanse. Eilutės formatas: `„tekstas“ => sakiniai, žodžiai, rašybos ženklai, skaičiai`.
- Istoriją ir paskutinį rezultatą išlaiko pasukus ekraną. Į failą ar duomenų bazę istorija nerašoma.
- Sąsajos tekstai laikomi `strings.xml`, todėl juos galima lokalizuoti. Numatytoji kalba yra lietuvių.
- Skaičiavimas yra klasėje `TextAnalyzer`, atskirtoje nuo ekrano.

## Naudojimas

1. Atidarykite programėlę **Teksto skaičiuoklė**.
2. Įrašykite tekstą arba paspauskite **Generuoti testinį sakinį**.
3. Paspauskite **Skaičiuoti**.
4. Keturi skaičiai atsiranda kortelėje, o ta pati eilutė prisideda prie istorijos.
5. Jei tekstas ilgesnis už ekraną arba atidaryta klaviatūra, turinį galima paslinkti. Antraštė lieka vietoje.

Generuojami sakiniai, iš eilės:

1. `Labas rytas`
2. `Rugsėjo 1 prasidėjo karas. Liūdna`
3. `Kiek yra 12 obuolių ir 3 kriaušių? Puiku!`
4. `Šiandien graži diena`

Po ketvirto sakinio sąrašas prasideda iš naujo.

## Skaičiavimo taisyklės

Skaičiai istorijoje ir rezultatų kortelėje išdėstyti taip: sakiniai, žodžiai, rašybos ženklai, skaičiai.

| Metrika | Taisyklė |
|---|---|
| Sakiniai | Tekstas skaidomas pagal `.`, `!` ir `?`. Kiekviena netuščia dalis yra sakinys. Jei šių ženklų nėra, visas netuščias tekstas yra vienas sakinys. Keli ženklai iš eilės, pavyzdžiui `!!!`, sudaro vieną ribą. |
| Žodžiai | Tekstas skaidomas pagal tarpus, tabuliaciją ir eilučių lūžius. Žodis yra dalis, kurioje yra bent viena raidė. Grynas skaičius, pavyzdžiui `1`, žodžiu nelaikomas. Skyryba, prilipusi prie žodžio, atskiro žodžio nesukuria. |
| Rašybos ženklai | Skaičiuojami visi simboliai: raidės, tarpai, skyryba ir skaitmenys. Vienas Unikodo simbolis skaičiuojamas vieną kartą, taip pat ir jaustukas. |
| Skaičiai | Skaičius yra vientisa skaitmenų seka. `2026` yra vienas skaičius, `1 ir 2` yra du. |

Istorijos kabutės `„ “` yra tik rodymas. Jos į rašybos ženklų skaičių neįeina. Eilutės lūžis istorijoje rodomas tarpu, bet metrikos skaičiuojamos pagal pradinį tekstą.

## Pavyzdžiai

| Tekstas | Sakiniai | Žodžiai | Rašybos ženklai | Skaičiai |
|---|---:|---:|---:|---:|
| Labas rytas | 1 | 2 | 11 | 0 |
| Rugsėjo 1 prasidėjo karas. Liūdna | 2 | 4 | 33 | 1 |
| Kiek yra 12 obuolių ir 3 kriaušių? Puiku! | 2 | 6 | 41 | 2 |
| Šiandien graži diena | 1 | 3 | 20 | 0 |

`Labas rytas` yra 5 raidės, tarpas ir 5 raidės, iš viso 11 simbolių. Žodžiai yra `Labas` ir `rytas`.

`Rugsėjo 1 prasidėjo karas. Liūdna` turi du sakinius, nes juos skiria taškas. Žodžiai yra `Rugsėjo`, `prasidėjo`, `karas` ir `Liūdna`. Skaitmuo `1` yra skaičius, ne žodis. Simbolių yra 33.

Trečiame sakinyje žodžiai yra `Kiek`, `yra`, `obuolių`, `ir`, `kriaušių` ir `Puiku`. Skaičiai yra `12` ir `3`.

Istorijoje pirmoji eilutė atrodo taip:

```text
„Labas rytas“ => 1, 2, 11, 0
```

## Technologijos

- Java 11
- Android SDK: `minSdk` 24, `targetSdk` 37, `compileSdk` 37
- Android Gradle Plugin 9.4.1
- Gradle 9.6.0
- AndroidX AppCompat 1.8.0
- Material Components 1.14.0, Material 3 tema
- Sąsaja aprašyta XML failuose. Ekranas sudarytas iš `ScrollView`, `TextInputLayout` ir Material kortelių

Programėlės kodas parašytas Java kalba. Atskiro Kotlin kodo projekte nėra.

## Projekto struktūra

```text
WordCounter-MIPT-6/
├── app/src/main/java/.../
│   ├── MainActivity.java
│   └── TextAnalyzer.java
├── app/src/test/java/.../
│   ├── TextAnalyzerTest.java
│   └── MainActivityTest.java
├── app/src/androidTest/java/.../
│   ├── WordCounterUiTest.java
│   └── ExampleInstrumentedTest.java
├── docs/
│   ├── unit-tests/          Unit testų HTML
│   ├── coverage/            JaCoCo HTML
│   ├── ui-tests/            UI testų HTML
│   └── results/             JUnit XML
├── gradle/
├── build.gradle.kts
└── settings.gradle.kts
```

## Paleidimas per Android Studio

1. **File → Open** ir atidarykite projekto šaknį su `settings.gradle.kts`.
2. Palaukite, kol baigsis Gradle sinchronizacija.
3. Pasirinkite emuliatorių arba prijungtą telefoną.
4. Paspauskite **Run**.

Įrenginio programų sąraše programėlė vadinasi **Teksto skaičiuoklė**.

## Code Review patobulinimai

Peržiūros metu pataisyti du dalykai.

1. **Slenkamas ekranas.** Turinys po antrašte įdėtas į `ScrollView`. Anksčiau aukštis buvo fiksuotas, todėl atidarius klaviatūrą istorija ir apatiniai mygtukai galėjo netilpti į langą. Dabar lauką, mygtukus, rezultatus ir istoriją galima paslinkti.
2. **Istorijos eilutės ilgis.** Kiekvienas eilutės lūžio ženklas istorijoje keičiamas vienu tarpu. `Labas`, po jo `\r\n`, po jo `rytas` istorijoje rodoma kaip `Labas  rytas`, o rašybos ženklų lieka 12.

Skaičiavimo taisyklės per šiuos pataisymus nepasikeitė.

## Žinomi apribojimai

- Sakinio pabaiga yra tik `.`, `!` ir `?`. Santrumpos skaidomos, todėl `t. y. taip` yra trys sakiniai, o `2026 m. sukanka 12 metų.` yra du sakiniai, trys žodžiai, 24 simboliai ir du skaičiai.
- `1.5` yra du sakiniai ir du skaičiai, nes taškas kartu yra ir sakinio riba. `1,5` yra vienas sakinys ir du skaičiai.
- `15min` yra vienas žodis ir vienas skaičius.
- `labas-rytas` yra vienas žodis, nes jame nėra tarpo.
- Nelaužomas tarpas `\u00A0` žodžių neatskiria. Jis įskaičiuojamas į simbolius.
- Tik iš skyrybos sudarytas tekstas, pavyzdžiui `.` arba `!!!`, turi nulį sakinių. Tarpų juosta iki skaičiavimo nepraleidžiama, nes programa ją laiko tuščiu lauku.
- Uždarius programėlę iš naujausių programų sąrašo istorija neišlieka. Ji nėra saugoma diske.
