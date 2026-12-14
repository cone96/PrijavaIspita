    select
        p1_0.student_id,
        p1_0.ispit_id
    from
        prijava p1_0
    where
        p1_0.id=?

    select
        s1_0.id,
        s1_0.br_ind,
        s1_0.ime,
        s1_0.prezime,
        s1_0.stanje_racuna,
        s1_0.version
    from
        student s1_0
    where
        s1_0.id=? for update

    select
        i1_0.id,
        i1_0.broj_prijavljenih,
        i1_0.ispitni_rok_id,
        i1_0.nastavnik,
        i1_0.naziv,
        i1_0.termin,
        i1_0.version
    from
        ispit i1_0
    where
        i1_0.id=? for update

    select
        p1_0.id,
        p1_0.datum_odjave,
        p1_0.datum_prijave,
        p1_0.ispit_id,
        p1_0.naknada,
        p1_0.sala_id,
        p1_0.status_prijave,
        p1_0.student_id
    from
        prijava p1_0
    where
        p1_0.id=? for update

    update
        student
    set
        br_ind=?,
        ime=?,
        prezime=?,
        stanje_racuna=?,
        version=?
    where
        id=?
        and version=?

    update
        ispit
    set
        broj_prijavljenih=?,
        ispitni_rok_id=?,
        nastavnik=?,
        naziv=?,
        termin=?,
        version=?
    where
        id=?
        and version=?

    update
        prijava
    set
        datum_odjave=?,
        datum_prijave=?,
        ispit_id=?,
        naknada=?,
        sala_id=?,
        status_prijave=?,
        student_id=?
    where
        id=?
