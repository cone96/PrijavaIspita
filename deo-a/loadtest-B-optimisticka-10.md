| Verzija | Scenario | Pokušaj | Poslato | 201 | 409 | 409 konflikt | Ostalo | Očekivano 201 | Trajanje (ms) | Razlozi 409 | Stanje u bazi | Ocena |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| B-optimisticka-10 | capacity | 1 | 50 | 28 | 3 | 19 | 0 | 28 | 906 | kapacitet x3, konflikt (verzija/deadlock) x19 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| B-optimisticka-10 | capacity | 2 | 50 | 28 | 14 | 8 | 0 | 28 | 394 | kapacitet x14, konflikt (verzija/deadlock) x8 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| B-optimisticka-10 | capacity | 3 | 50 | 28 | 14 | 8 | 0 | 28 | 402 | kapacitet x14, konflikt (verzija/deadlock) x8 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| B-optimisticka-10 | capacity | 4 | 50 | 28 | 16 | 6 | 0 | 28 | 389 | kapacitet x16, konflikt (verzija/deadlock) x6 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| B-optimisticka-10 | capacity | 5 | 50 | 28 | 16 | 6 | 0 | 28 | 368 | kapacitet x16, konflikt (verzija/deadlock) x6 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| B-optimisticka-10 | balance | 1 | 50 | 3 | 47 | 0 | 0 | 3 | 97 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| B-optimisticka-10 | balance | 2 | 50 | 3 | 47 | 0 | 0 | 3 | 84 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| B-optimisticka-10 | balance | 3 | 50 | 3 | 47 | 0 | 0 | 3 | 98 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| B-optimisticka-10 | balance | 4 | 50 | 3 | 47 | 0 | 0 | 3 | 102 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| B-optimisticka-10 | balance | 5 | 50 | 3 | 47 | 0 | 0 | 3 | 103 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| B-optimisticka-10 | limit | 1 | 50 | 6 | 44 | 0 | 0 | 6 | 146 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| B-optimisticka-10 | limit | 2 | 50 | 6 | 44 | 0 | 0 | 6 | 171 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| B-optimisticka-10 | limit | 3 | 50 | 6 | 44 | 0 | 0 | 6 | 164 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| B-optimisticka-10 | limit | 4 | 50 | 6 | 44 | 0 | 0 | 6 | 148 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| B-optimisticka-10 | limit | 5 | 50 | 6 | 44 | 0 | 0 | 6 | 155 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
