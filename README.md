# Dungeon Crawler 2D

**Projekt i implementacja gry zręcznościowej typu Dungeon Crawler w środowisku Java Swing**

Desktopowa gra 2D z grafiką pixel-art stworzona bez użycia zewnętrznych silników gier w ramach przedmiotu *Języki Programowania w Multimediach i Internecie*. Projekt skupia się na niskopoziomowym renderowaniu grafiki, obsłudze strumieni multimedialnych oraz obiektowej architekturze logiki rozgrywki, z możliwością dystrybucji jako samodzielny plik wykonywalny `.jar`.

## 🛠️ Stos technologiczny

* **Język & Budowanie:** Java (JDK 17+), Maven
* **Grafika & UI:** Java Swing (`JComponent`, `Timer`), `Graphics2D`, `AffineTransform` (skalowanie proporcjonalne sceny, obrót pocisków)
* **Audio:** `javax.sound.sampled` (`Clip`, operacje na buforach PCM 16-bit)
* **Zasoby & Persystencja:** `ImageIO` (wycinanie klatek z arkusza *0x72 DungeonTileset II*), serializacja stanu gry do plików `.properties`

## ⚔️ Główne funkcjonalności

* **Proceduralne Generowanie Poziomów:** Dynamiczne tworzenie układu komnat, przeszkód oraz pułapek podłogowych na każdym kolejnym poziomie podziemi.
* **System Walki i Mobilności:**
  * Celowanie kursorem myszy z obliczaniem kąta lotu (`Math.atan2`) i obrotem sprite'a broni w czasie rzeczywistym.
  * Mechanika uniku (*Dash*) połączona z regenerującym się paskiem staminy, efektem smugi oraz chwilową nietykalnością.
* **Zróżnicowani Przeciwnicy i AI:**
  * Kilka typów wrogów (Szkielet, Demon, Ork) z maszyną stanów (swobodny patrol oraz pościg po wykryciu gracza).
  * Starcia z Bossem pojawiającym się co 5 poziomów, wyposażonym w zwiększoną pulę zdrowia i dedykowany pasek HP.
* **Skalowanie Okna i Interfejs:**
  * Responsywne skalowanie obrazu z zachowaniem proporcji (*letterboxing*) oraz przeliczaniem współrzędnych myszy na wirtualną rozdzielczość planszy.
  * Menu główne, menu pauzy (`ESC`) oraz dedykowany pasek HUD (HP, stamina, poziom, licznik wrogów, wynik).
* **Zapis i Wczytywanie Stanu Gry:** Pełny zapis aktualnego układu mapy, pozycji i zdrowia bohatera oraz wszystkich żyjących przeciwników.
* **Warstwa Audio:** Zapętlona muzyka w tle, efekty dźwiękowe zdarzeń (rzut, trafienie, unik, ukończenie poziomu) oraz dynamiczne cięcie próbki audio na losowe warianty obrażeń.

## 🎮 Sterowanie

* **W / A / S / D** lub **Strzałki** – poruszanie się postacią
* **Lewy przycisk myszy (LPM)** – rzut mieczem w kierunku celownika
* **Spacja** – zryw (*Dash*) zużywający staminę
* **ESC** – menu pauzy / zapis gry
* **M** – wyciszenie dźwięku
* **R** – szybki restart po przegranej
