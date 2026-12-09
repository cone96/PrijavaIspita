create database if not exists prijava_ispita;

use prijava_ispita;

create table student (
	id int AUTO_INCREMENT PRIMARY KEY,
    ime varchar(30) not null,
    prezime varchar(30) not null,
    br_ind varchar(10) not null,
    stanje_racuna decimal(10,2) not null DEFAULT 0.00,
    UNIQUE (br_ind),
    version BIGINT NOT NULL DEFAULT 0
);

create table ispitni_rok (
    id int AUTO_INCREMENT PRIMARY KEY,
    naziv varchar(20) not null,
    datum_pocetka date not null,
    datum_zavrsetka date not null,
    datum_pocetka_prijave date not null,
    datum_zavrsetka_prijave date not null
);

create table sala (
    id int AUTO_INCREMENT PRIMARY KEY,
    oznaka varchar(10) not null,
    kapacitet int not null default 28,
    UNIQUE (oznaka)
);

create table ispit (
    id int AUTO_INCREMENT PRIMARY KEY,
    naziv varchar(50) not null,
    termin datetime not null,
    ispitni_rok_id int not null,
    nastavnik varchar(60) not null,
    broj_prijavljenih int not null default 0,
    FOREIGN KEY (ispitni_rok_id) REFERENCES ispitni_rok(id),
    version BIGINT NOT NULL DEFAULT 0
);

-- Sale dodeljene ispitu (veza M:N). Kapacitet ispita = zbir kapaciteta njegovih sala.
create table ispit_sala (
    ispit_id int not null,
    sala_id int not null,
    PRIMARY KEY (ispit_id, sala_id),
    FOREIGN KEY (ispit_id) REFERENCES ispit(id),
    FOREIGN KEY (sala_id) REFERENCES sala(id)
);

create table prijava (
	id int AUTO_INCREMENT PRIMARY KEY,
    student_id int not null,
    ispit_id int not null,
    sala_id int null,
    datum_prijave datetime not null default CURRENT_TIMESTAMP,
    naknada decimal(10,2) not null default 1300.00,
    status_prijave varchar(20) NOT null default 'PRIJAVLJEN',
    datum_odjave datetime null,
	FOREIGN KEY (student_id) REFERENCES student(id),
	FOREIGN KEY (ispit_id) REFERENCES ispit(id),
    FOREIGN KEY (sala_id) REFERENCES sala(id)
);
