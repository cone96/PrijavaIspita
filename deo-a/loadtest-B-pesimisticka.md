| Verzija | Scenario | Pokušaj | Poslato | 201 | 409 | 409 konflikt | Ostalo | Očekivano 201 | Trajanje (ms) | Razlozi 409 | Stanje u bazi | Ocena |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| B-pesimisticka | capacity | 1 | 50 | 28 | 22 | 0 | 0 | 28 | 710 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| B-pesimisticka | capacity | 2 | 50 | 28 | 22 | 0 | 0 | 28 | 304 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| B-pesimisticka | capacity | 3 | 50 | 28 | 22 | 0 | 0 | 28 | 302 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| B-pesimisticka | capacity | 4 | 50 | 28 | 22 | 0 | 0 | 28 | 268 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| B-pesimisticka | capacity | 5 | 50 | 28 | 22 | 0 | 0 | 28 | 266 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| B-pesimisticka | balance | 1 | 50 | 3 | 47 | 0 | 0 | 3 | 181 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| B-pesimisticka | balance | 2 | 50 | 3 | 47 | 0 | 0 | 3 | 176 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| B-pesimisticka | balance | 3 | 50 | 3 | 47 | 0 | 0 | 3 | 178 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| B-pesimisticka | balance | 4 | 50 | 3 | 47 | 0 | 0 | 3 | 174 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| B-pesimisticka | balance | 5 | 50 | 3 | 47 | 0 | 0 | 3 | 173 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| B-pesimisticka | limit | 1 | 50 | 6 | 44 | 0 | 0 | 6 | 184 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| B-pesimisticka | limit | 2 | 50 | 6 | 44 | 0 | 0 | 6 | 198 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| B-pesimisticka | limit | 3 | 50 | 6 | 44 | 0 | 0 | 6 | 186 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| B-pesimisticka | limit | 4 | 50 | 6 | 44 | 0 | 0 | 6 | 178 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| B-pesimisticka | limit | 5 | 50 | 6 | 44 | 0 | 0 | 6 | 196 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
