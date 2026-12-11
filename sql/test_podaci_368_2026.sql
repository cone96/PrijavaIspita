-- Test podaci za projekat, indeks 368/2026 (c = 8).
-- Pokreće se NAKON prijava_ispita_db_script, na praznoj bazi.
-- Na praznoj bazi sale dobijaju id 1 i 2, a ispitni rok id 1, što očekuje
-- Postman kolekcija (rokId = 1, sala1 = 1, sala2 = 2).
-- Period prijavljivanja mora da obuhvata dan kada se testira prijava
-- (sada 2026-12-01 do 2027-01-10).

USE prijava_ispita;

-- Sale: kapacitet 20 + c = 28 mesta.
INSERT INTO sala (oznaka, kapacitet) VALUES ('A1-368', 28), ('A2-368', 28);

-- Ispitni rok i period prijavljivanja.
INSERT INTO ispitni_rok (naziv, datum_pocetka, datum_zavrsetka,
                         datum_pocetka_prijave, datum_zavrsetka_prijave)
VALUES ('Januarski 368/2026', '2027-01-15', '2027-01-31',
        '2026-12-01', '2027-01-10');
SET @rok = LAST_INSERT_ID();

-- Studenti (ime i prezime nose broj indeksa; br_ind je jedinstven, do 10 znakova).
INSERT INTO student (ime, prezime, br_ind, stanje_racuna) VALUES
 ('Student 368/2026', 'Prvi 368/2026',    '368/2026',   5000.00),
 ('Student 368/2026', 'Drugi 368/2026',   '368/2026-1', 5000.00),
 ('Student 368/2026', 'Treci 368/2026',   '368/2026-2', 1300.00),
 ('Student 368/2026', 'Cetvrti 368/2026', '368/2026-3',  500.00),
 ('Student 368/2026', 'Peti 368/2026',    '368/2026-4', 5000.00),
 ('Student 368/2026', 'Sesti 368/2026',   '368/2026-5', 5000.00);

-- Ispiti u tom roku, nastavnik nosi broj indeksa.
INSERT INTO ispit (naziv, termin, ispitni_rok_id, nastavnik, broj_prijavljenih)
VALUES ('Baze podataka 368/2026',       '2027-01-20 10:00:00', @rok, 'Nastavnik 368/2026', 0);
SET @ispit1 = LAST_INSERT_ID();
INSERT INTO ispit (naziv, termin, ispitni_rok_id, nastavnik, broj_prijavljenih)
VALUES ('Softversko inzenjerstvo 368/2026', '2027-01-22 12:00:00', @rok, 'Nastavnik 368/2026', 0);
SET @ispit2 = LAST_INSERT_ID();
INSERT INTO ispit (naziv, termin, ispitni_rok_id, nastavnik, broj_prijavljenih)
VALUES ('Mreze 368/2026',               '2027-01-25 09:00:00', @rok, 'Nastavnik 368/2026', 0);
SET @ispit3 = LAST_INSERT_ID();

-- Sale po ispitu: prvi i treći ispit u obe sale (56 mesta), drugi samo u prvoj.
INSERT INTO ispit_sala (ispit_id, sala_id) VALUES
 (@ispit1, 1), (@ispit1, 2),
 (@ispit2, 1),
 (@ispit3, 1), (@ispit3, 2);
