| Verzija | Scenario | Pokušaj | Poslato | 201 | 409 | 409 konflikt | Ostalo | Očekivano 201 | Trajanje (ms) | Razlozi 409 | Stanje u bazi | Ocena |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| A-bez-zastite | capacity | 1 | 50 | 44 | 6 | 0 | 0 | 28 | 279 | kapacitet x6 | prijava=44, brojač=3, maks. u sali=44/28, naplaćeno=57200.00 (očekivano 57200.00), zbir stanja=192800.00 | GREŠKA: prekoračen kapacitet: 44 prijava na 28 mesta; sala preopterećena: 44; brojač (3) ≠ prijave (44) |
| A-bez-zastite | capacity | 2 | 50 | 48 | 2 | 0 | 0 | 28 | 152 | kapacitet x2 | prijava=48, brojač=3, maks. u sali=48/28, naplaćeno=62400.00 (očekivano 62400.00), zbir stanja=187600.00 | GREŠKA: prekoračen kapacitet: 48 prijava na 28 mesta; sala preopterećena: 48; brojač (3) ≠ prijave (48) |
| A-bez-zastite | capacity | 3 | 50 | 50 | 0 | 0 | 0 | 28 | 140 | - | prijava=50, brojač=3, maks. u sali=50/28, naplaćeno=65000.00 (očekivano 65000.00), zbir stanja=185000.00 | GREŠKA: prekoračen kapacitet: 50 prijava na 28 mesta; sala preopterećena: 50; brojač (3) ≠ prijave (50) |
| A-bez-zastite | capacity | 4 | 50 | 50 | 0 | 0 | 0 | 28 | 141 | - | prijava=50, brojač=3, maks. u sali=50/28, naplaćeno=65000.00 (očekivano 65000.00), zbir stanja=185000.00 | GREŠKA: prekoračen kapacitet: 50 prijava na 28 mesta; sala preopterećena: 50; brojač (3) ≠ prijave (50) |
| A-bez-zastite | capacity | 5 | 50 | 50 | 0 | 0 | 0 | 28 | 129 | - | prijava=50, brojač=2, maks. u sali=50/28, naplaćeno=65000.00 (očekivano 65000.00), zbir stanja=185000.00 | GREŠKA: prekoračen kapacitet: 50 prijava na 28 mesta; sala preopterećena: 50; brojač (2) ≠ prijave (50) |
| A-bez-zastite | balance | 1 | 50 | 35 | 15 | 0 | 0 | 3 | 116 | limit 6 po roku x15 | prijava=35, stanje=1300.00, naplaćeno=2600.00 (očekivano 45500.00) | GREŠKA: previše prijava: 35 (dozvoljeno 3); stanje 1300.00 ≠ očekivano -41600.00 |
| A-bez-zastite | balance | 2 | 50 | 34 | 16 | 0 | 0 | 3 | 118 | limit 6 po roku x16 | prijava=34, stanje=1300.00, naplaćeno=2600.00 (očekivano 44200.00) | GREŠKA: previše prijava: 34 (dozvoljeno 3); stanje 1300.00 ≠ očekivano -40300.00 |
| A-bez-zastite | balance | 3 | 50 | 35 | 15 | 0 | 0 | 3 | 113 | limit 6 po roku x15 | prijava=35, stanje=1300.00, naplaćeno=2600.00 (očekivano 45500.00) | GREŠKA: previše prijava: 35 (dozvoljeno 3); stanje 1300.00 ≠ očekivano -41600.00 |
| A-bez-zastite | balance | 4 | 50 | 37 | 13 | 0 | 0 | 3 | 98 | limit 6 po roku x13 | prijava=37, stanje=1300.00, naplaćeno=2600.00 (očekivano 48100.00) | GREŠKA: previše prijava: 37 (dozvoljeno 3); stanje 1300.00 ≠ očekivano -44200.00 |
| A-bez-zastite | balance | 5 | 50 | 36 | 14 | 0 | 0 | 3 | 100 | limit 6 po roku x14 | prijava=36, stanje=1300.00, naplaćeno=2600.00 (očekivano 46800.00) | GREŠKA: previše prijava: 36 (dozvoljeno 3); stanje 1300.00 ≠ očekivano -42900.00 |
| A-bez-zastite | limit | 1 | 50 | 37 | 13 | 0 | 0 | 6 | 100 | limit 6 po roku x13 | prijava=37, stanje=97400.00, naplaćeno=2600.00 (očekivano 48100.00) | GREŠKA: previše prijava: 37 (dozvoljeno 6); stanje 97400.00 ≠ očekivano 51900.00 |
| A-bez-zastite | limit | 2 | 50 | 35 | 15 | 0 | 0 | 6 | 81 | limit 6 po roku x15 | prijava=35, stanje=97400.00, naplaćeno=2600.00 (očekivano 45500.00) | GREŠKA: previše prijava: 35 (dozvoljeno 6); stanje 97400.00 ≠ očekivano 54500.00 |
| A-bez-zastite | limit | 3 | 50 | 36 | 14 | 0 | 0 | 6 | 85 | limit 6 po roku x14 | prijava=36, stanje=97400.00, naplaćeno=2600.00 (očekivano 46800.00) | GREŠKA: previše prijava: 36 (dozvoljeno 6); stanje 97400.00 ≠ očekivano 53200.00 |
| A-bez-zastite | limit | 4 | 50 | 36 | 14 | 0 | 0 | 6 | 90 | limit 6 po roku x14 | prijava=36, stanje=97400.00, naplaćeno=2600.00 (očekivano 46800.00) | GREŠKA: previše prijava: 36 (dozvoljeno 6); stanje 97400.00 ≠ očekivano 53200.00 |
| A-bez-zastite | limit | 5 | 50 | 36 | 14 | 0 | 0 | 6 | 92 | limit 6 po roku x14 | prijava=36, stanje=97400.00, naplaćeno=2600.00 (očekivano 46800.00) | GREŠKA: previše prijava: 36 (dozvoljeno 6); stanje 97400.00 ≠ očekivano 53200.00 |
| A-pesimisticka | capacity | 1 | 50 | 28 | 22 | 0 | 0 | 28 | 591 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-pesimisticka | capacity | 2 | 50 | 28 | 22 | 0 | 0 | 28 | 364 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-pesimisticka | capacity | 3 | 50 | 28 | 22 | 0 | 0 | 28 | 343 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-pesimisticka | capacity | 4 | 50 | 28 | 22 | 0 | 0 | 28 | 325 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-pesimisticka | capacity | 5 | 50 | 28 | 22 | 0 | 0 | 28 | 299 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-pesimisticka | balance | 1 | 50 | 3 | 47 | 0 | 0 | 3 | 243 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-pesimisticka | balance | 2 | 50 | 3 | 47 | 0 | 0 | 3 | 226 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-pesimisticka | balance | 3 | 50 | 3 | 47 | 0 | 0 | 3 | 227 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-pesimisticka | balance | 4 | 50 | 3 | 47 | 0 | 0 | 3 | 212 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-pesimisticka | balance | 5 | 50 | 3 | 47 | 0 | 0 | 3 | 203 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-pesimisticka | limit | 1 | 50 | 6 | 44 | 0 | 0 | 6 | 220 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-pesimisticka | limit | 2 | 50 | 6 | 44 | 0 | 0 | 6 | 212 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-pesimisticka | limit | 3 | 50 | 6 | 44 | 0 | 0 | 6 | 217 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-pesimisticka | limit | 4 | 50 | 6 | 44 | 0 | 0 | 6 | 198 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-pesimisticka | limit | 5 | 50 | 6 | 44 | 0 | 0 | 6 | 198 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-optimisticka-r0 | capacity | 1 | 50 | 4 | 0 | 46 | 0 | 28 | 271 | konflikt (verzija/deadlock) x46 | prijava=4, brojač=4, maks. u sali=4/28, naplaćeno=5200.00 (očekivano 5200.00), zbir stanja=244800.00 | OK |
| A-optimisticka-r0 | capacity | 2 | 50 | 3 | 0 | 47 | 0 | 28 | 134 | konflikt (verzija/deadlock) x47 | prijava=3, brojač=3, maks. u sali=3/28, naplaćeno=3900.00 (očekivano 3900.00), zbir stanja=246100.00 | OK |
| A-optimisticka-r0 | capacity | 3 | 50 | 3 | 0 | 47 | 0 | 28 | 99 | konflikt (verzija/deadlock) x47 | prijava=3, brojač=3, maks. u sali=3/28, naplaćeno=3900.00 (očekivano 3900.00), zbir stanja=246100.00 | OK |
| A-optimisticka-r0 | capacity | 4 | 50 | 3 | 0 | 47 | 0 | 28 | 108 | konflikt (verzija/deadlock) x47 | prijava=3, brojač=3, maks. u sali=3/28, naplaćeno=3900.00 (očekivano 3900.00), zbir stanja=246100.00 | OK |
| A-optimisticka-r0 | capacity | 5 | 50 | 3 | 0 | 47 | 0 | 28 | 105 | konflikt (verzija/deadlock) x47 | prijava=3, brojač=3, maks. u sali=3/28, naplaćeno=3900.00 (očekivano 3900.00), zbir stanja=246100.00 | OK |
| A-optimisticka-r0 | balance | 1 | 50 | 3 | 0 | 47 | 0 | 3 | 86 | konflikt (verzija/deadlock) x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-optimisticka-r0 | balance | 2 | 50 | 3 | 0 | 47 | 0 | 3 | 92 | konflikt (verzija/deadlock) x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-optimisticka-r0 | balance | 3 | 50 | 2 | 0 | 48 | 0 | 3 | 78 | konflikt (verzija/deadlock) x48 | prijava=2, stanje=1300.00, naplaćeno=2600.00 (očekivano 2600.00) | OK |
| A-optimisticka-r0 | balance | 4 | 50 | 2 | 0 | 48 | 0 | 3 | 68 | konflikt (verzija/deadlock) x48 | prijava=2, stanje=1300.00, naplaćeno=2600.00 (očekivano 2600.00) | OK |
| A-optimisticka-r0 | balance | 5 | 50 | 3 | 0 | 47 | 0 | 3 | 72 | konflikt (verzija/deadlock) x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-optimisticka-r0 | limit | 1 | 50 | 3 | 0 | 47 | 0 | 6 | 80 | konflikt (verzija/deadlock) x47 | prijava=3, stanje=96100.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-optimisticka-r0 | limit | 2 | 50 | 3 | 0 | 47 | 0 | 6 | 67 | konflikt (verzija/deadlock) x47 | prijava=3, stanje=96100.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-optimisticka-r0 | limit | 3 | 50 | 2 | 0 | 48 | 0 | 6 | 52 | konflikt (verzija/deadlock) x48 | prijava=2, stanje=97400.00, naplaćeno=2600.00 (očekivano 2600.00) | OK |
| A-optimisticka-r0 | limit | 4 | 50 | 3 | 0 | 47 | 0 | 6 | 63 | konflikt (verzija/deadlock) x47 | prijava=3, stanje=96100.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-optimisticka-r0 | limit | 5 | 50 | 3 | 0 | 47 | 0 | 6 | 53 | konflikt (verzija/deadlock) x47 | prijava=3, stanje=96100.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-optimisticka-r10 | capacity | 1 | 50 | 28 | 2 | 20 | 0 | 28 | 798 | kapacitet x2, konflikt (verzija/deadlock) x20 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-optimisticka-r10 | capacity | 2 | 50 | 28 | 13 | 9 | 0 | 28 | 514 | kapacitet x13, konflikt (verzija/deadlock) x9 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-optimisticka-r10 | capacity | 3 | 50 | 28 | 17 | 5 | 0 | 28 | 382 | kapacitet x17, konflikt (verzija/deadlock) x5 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-optimisticka-r10 | capacity | 4 | 50 | 28 | 21 | 1 | 0 | 28 | 370 | kapacitet x21, konflikt (verzija/deadlock) x1 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-optimisticka-r10 | capacity | 5 | 50 | 28 | 21 | 1 | 0 | 28 | 298 | kapacitet x21, konflikt (verzija/deadlock) x1 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-optimisticka-r10 | balance | 1 | 50 | 3 | 47 | 0 | 0 | 3 | 72 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-optimisticka-r10 | balance | 2 | 50 | 3 | 47 | 0 | 0 | 3 | 68 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-optimisticka-r10 | balance | 3 | 50 | 3 | 47 | 0 | 0 | 3 | 73 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-optimisticka-r10 | balance | 4 | 50 | 3 | 47 | 0 | 0 | 3 | 82 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-optimisticka-r10 | balance | 5 | 50 | 3 | 47 | 0 | 0 | 3 | 74 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-optimisticka-r10 | limit | 1 | 50 | 6 | 44 | 0 | 0 | 6 | 111 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-optimisticka-r10 | limit | 2 | 50 | 6 | 44 | 0 | 0 | 6 | 103 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-optimisticka-r10 | limit | 3 | 50 | 6 | 44 | 0 | 0 | 6 | 115 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-optimisticka-r10 | limit | 4 | 50 | 6 | 44 | 0 | 0 | 6 | 110 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-optimisticka-r10 | limit | 5 | 50 | 6 | 44 | 0 | 0 | 6 | 109 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-bez-zastite-RC | capacity | 1 | 50 | 39 | 11 | 0 | 0 | 28 | 283 | kapacitet x11 | prijava=39, brojač=3, maks. u sali=39/28, naplaćeno=50700.00 (očekivano 50700.00), zbir stanja=199300.00 | GREŠKA: prekoračen kapacitet: 39 prijava na 28 mesta; sala preopterećena: 39; brojač (3) ≠ prijave (39) |
| A-bez-zastite-RC | capacity | 2 | 50 | 46 | 4 | 0 | 0 | 28 | 163 | kapacitet x4 | prijava=46, brojač=3, maks. u sali=46/28, naplaćeno=59800.00 (očekivano 59800.00), zbir stanja=190200.00 | GREŠKA: prekoračen kapacitet: 46 prijava na 28 mesta; sala preopterećena: 46; brojač (3) ≠ prijave (46) |
| A-bez-zastite-RC | capacity | 3 | 50 | 49 | 1 | 0 | 0 | 28 | 145 | kapacitet x1 | prijava=49, brojač=3, maks. u sali=49/28, naplaćeno=63700.00 (očekivano 63700.00), zbir stanja=186300.00 | GREŠKA: prekoračen kapacitet: 49 prijava na 28 mesta; sala preopterećena: 49; brojač (3) ≠ prijave (49) |
| A-bez-zastite-RC | balance | 1 | 50 | 30 | 20 | 0 | 0 | 3 | 113 | limit 6 po roku x20 | prijava=30, stanje=1300.00, naplaćeno=2600.00 (očekivano 39000.00) | GREŠKA: previše prijava: 30 (dozvoljeno 3); stanje 1300.00 ≠ očekivano -35100.00 |
| A-bez-zastite-RC | balance | 2 | 50 | 32 | 18 | 0 | 0 | 3 | 108 | limit 6 po roku x18 | prijava=32, stanje=1300.00, naplaćeno=2600.00 (očekivano 41600.00) | GREŠKA: previše prijava: 32 (dozvoljeno 3); stanje 1300.00 ≠ očekivano -37700.00 |
| A-bez-zastite-RC | balance | 3 | 50 | 33 | 17 | 0 | 0 | 3 | 113 | limit 6 po roku x17 | prijava=33, stanje=1300.00, naplaćeno=2600.00 (očekivano 42900.00) | GREŠKA: previše prijava: 33 (dozvoljeno 3); stanje 1300.00 ≠ očekivano -39000.00 |
| A-bez-zastite-RC | limit | 1 | 50 | 33 | 17 | 0 | 0 | 6 | 114 | limit 6 po roku x17 | prijava=33, stanje=97400.00, naplaćeno=2600.00 (očekivano 42900.00) | GREŠKA: previše prijava: 33 (dozvoljeno 6); stanje 97400.00 ≠ očekivano 57100.00 |
| A-bez-zastite-RC | limit | 2 | 50 | 34 | 16 | 0 | 0 | 6 | 118 | limit 6 po roku x16 | prijava=34, stanje=97400.00, naplaćeno=2600.00 (očekivano 44200.00) | GREŠKA: previše prijava: 34 (dozvoljeno 6); stanje 97400.00 ≠ očekivano 55800.00 |
| A-bez-zastite-RC | limit | 3 | 50 | 34 | 16 | 0 | 0 | 6 | 105 | limit 6 po roku x16 | prijava=34, stanje=97400.00, naplaćeno=2600.00 (očekivano 44200.00) | GREŠKA: previše prijava: 34 (dozvoljeno 6); stanje 97400.00 ≠ očekivano 55800.00 |
| A-bez-zastite-SER | capacity | 1 | 50 | 4 | 0 | 46 | 0 | 28 | 272 | konflikt (verzija/deadlock) x46 | prijava=4, brojač=4, maks. u sali=4/28, naplaćeno=5200.00 (očekivano 5200.00), zbir stanja=244800.00 | OK |
| A-bez-zastite-SER | capacity | 2 | 50 | 3 | 0 | 47 | 0 | 28 | 150 | konflikt (verzija/deadlock) x47 | prijava=3, brojač=3, maks. u sali=3/28, naplaćeno=3900.00 (očekivano 3900.00), zbir stanja=246100.00 | OK |
| A-bez-zastite-SER | capacity | 3 | 50 | 3 | 0 | 47 | 0 | 28 | 128 | konflikt (verzija/deadlock) x47 | prijava=3, brojač=3, maks. u sali=3/28, naplaćeno=3900.00 (očekivano 3900.00), zbir stanja=246100.00 | OK |
| A-bez-zastite-SER | balance | 1 | 50 | 3 | 0 | 47 | 0 | 3 | 95 | konflikt (verzija/deadlock) x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-bez-zastite-SER | balance | 2 | 50 | 3 | 0 | 47 | 0 | 3 | 87 | konflikt (verzija/deadlock) x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-bez-zastite-SER | balance | 3 | 50 | 3 | 0 | 47 | 0 | 3 | 93 | konflikt (verzija/deadlock) x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-bez-zastite-SER | limit | 1 | 50 | 3 | 0 | 47 | 0 | 6 | 97 | konflikt (verzija/deadlock) x47 | prijava=3, stanje=96100.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-bez-zastite-SER | limit | 2 | 50 | 3 | 0 | 47 | 0 | 6 | 104 | konflikt (verzija/deadlock) x47 | prijava=3, stanje=96100.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-bez-zastite-SER | limit | 3 | 50 | 3 | 0 | 47 | 0 | 6 | 83 | konflikt (verzija/deadlock) x47 | prijava=3, stanje=96100.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-pesimisticka-RC | capacity | 1 | 50 | 28 | 22 | 0 | 0 | 28 | 565 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-pesimisticka-RC | capacity | 2 | 50 | 28 | 22 | 0 | 0 | 28 | 350 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-pesimisticka-RC | capacity | 3 | 50 | 28 | 22 | 0 | 0 | 28 | 328 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-pesimisticka-RC | balance | 1 | 50 | 3 | 47 | 0 | 0 | 3 | 246 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-pesimisticka-RC | balance | 2 | 50 | 3 | 47 | 0 | 0 | 3 | 224 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-pesimisticka-RC | balance | 3 | 50 | 3 | 47 | 0 | 0 | 3 | 229 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-pesimisticka-RC | limit | 1 | 50 | 6 | 44 | 0 | 0 | 6 | 237 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-pesimisticka-RC | limit | 2 | 50 | 6 | 44 | 0 | 0 | 6 | 220 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-pesimisticka-RC | limit | 3 | 50 | 6 | 44 | 0 | 0 | 6 | 214 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-pesimisticka-SER | capacity | 1 | 50 | 28 | 22 | 0 | 0 | 28 | 568 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-pesimisticka-SER | capacity | 2 | 50 | 28 | 22 | 0 | 0 | 28 | 356 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-pesimisticka-SER | capacity | 3 | 50 | 28 | 22 | 0 | 0 | 28 | 339 | kapacitet x22 | prijava=28, brojač=28, maks. u sali=28/28, naplaćeno=36400.00 (očekivano 36400.00), zbir stanja=213600.00 | OK |
| A-pesimisticka-SER | balance | 1 | 50 | 3 | 47 | 0 | 0 | 3 | 234 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-pesimisticka-SER | balance | 2 | 50 | 3 | 47 | 0 | 0 | 3 | 227 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-pesimisticka-SER | balance | 3 | 50 | 3 | 47 | 0 | 0 | 3 | 220 | nedovoljno sredstava x47 | prijava=3, stanje=0.00, naplaćeno=3900.00 (očekivano 3900.00) | OK |
| A-pesimisticka-SER | limit | 1 | 50 | 6 | 44 | 0 | 0 | 6 | 223 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-pesimisticka-SER | limit | 2 | 50 | 6 | 44 | 0 | 0 | 6 | 228 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
| A-pesimisticka-SER | limit | 3 | 50 | 6 | 44 | 0 | 0 | 6 | 212 | limit 6 po roku x44 | prijava=6, stanje=92200.00, naplaćeno=7800.00 (očekivano 7800.00) | OK |
