# ANOVA i kontrasti
Ovaj program implementira jednofaktorsku analizu varijanse (ANOVA) i analizu kontrasta u Java programskom jeziku, kroz interaktivnu Swing aplikaciju.
Korisnik unosi eksperimentalne podatke (mjerenja po alternativama), a aplikacija automatski računa sve ključne vrijednosti: **srednje vrijednosti**, **efekte**, **varijanse**, **F-test**, **intervale povjerenja** i 
provjerava da li postoji statistički značajna razlika između sistema.

Program koristi **Apache Commons Math3** biblioteku za statističke proračune.

## Funkcionalnosti
* Unos podataka po alternativama u grafičkom interfejsu
* Automatsko računanje:
  * srednjih vrijednosti i efekata
  * suma kvadrata (SSA, SSE, SST)
  * srednjih kvadrata (MSA, MSE)
  * izračunate i tabelarne F-vrijednosti
* Prikaz procentualne varijacije između alternativa i greške mjerenja
* Analiza kontrasta - automatska identifikacija parova alternativa sa statistički značajnim razlikama
* Učitavanje koeficijenta povjerenja iz _coef.properties_ fajla

## Primjer izvršavanja
<p align="center">
<img width="1919" height="1021" alt="anova1" src="https://github.com/user-attachments/assets/83332b27-b50b-42b1-841f-5839ae5c2a59">
<br>
<em>Početni ekran</em>
</p>

<p align="center">
<img width="1919" height="1020" alt="anova2" src="https://github.com/user-attachments/assets/7e2c4507-f30a-4527-a8ab-42ae3209cc95">
<br>
<em>ANOVA</em>
</p>

<p align="center">  
<img width="1919" height="1017" alt="anova3" src="https://github.com/user-attachments/assets/ce85b343-a5b7-4581-af14-bc02a0c54582">
<br>
<em>Kontrasti</em>
</p>


## Napomena
Program zahtijeva da sve alternative imaju isti broj mjerenja.

## Korišteni statistički pojmovi
* SSA - suma kvadrata alternativa
* SSE - suma kvadrata greške
* SST - ukupna suma kvadrata
* MSA, MSE - srednje vrijednosti kvadrata alternativa/greške
* F-test - testira značajnost razlika između srednjih vrijednosti
* kontrasti - poređenje svake dvije alternative pomoću t-testa

# Autorska prava
© 2025 Aleksandra Vučićević
