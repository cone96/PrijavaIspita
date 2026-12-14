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
        ir1_0.id,
        ir1_0.datum_pocetka,
        ir1_0.datum_pocetka_prijave,
        ir1_0.datum_zavrsetka,
        ir1_0.datum_zavrsetka_prijave,
        ir1_0.naziv
    from
        ispitni_rok ir1_0
    where
        ir1_0.id=?

    select
        count(p1_0.id)>0
    from
        prijava p1_0
    where
        p1_0.student_id=?
        and p1_0.ispit_id=?
        and p1_0.status_prijave='PRIJAVLJEN'

    select
        count(p1_0.id)
    from
        prijava p1_0
    join
        ispit i1_0
            on i1_0.id=p1_0.ispit_id
    where
        p1_0.student_id=?
        and i1_0.ispitni_rok_id=?
        and p1_0.status_prijave='PRIJAVLJEN'

    select
        coalesce(sum(s1_1.kapacitet), 0)
    from
        ispit i1_0
    join
        ispit_sala s1_0
            on i1_0.id=s1_0.ispit_id
    join
        sala s1_1
            on s1_1.id=s1_0.sala_id
    where
        i1_0.id=?

    select
        s1_1.id,
        s1_1.kapacitet,
        s1_1.oznaka
    from
        ispit i1_0
    join
        ispit_sala s1_0
            on i1_0.id=s1_0.ispit_id
    join
        sala s1_1
            on s1_1.id=s1_0.sala_id
    where
        i1_0.id=?
        and s1_1.kapacitet>(
            select
                count(p1_0.id)
            from
                prijava p1_0
            where
                p1_0.ispit_id=?
                and p1_0.sala_id=s1_1.id
                and p1_0.status_prijave='PRIJAVLJEN'
        )
    order by
        s1_1.id

    insert
    into
        prijava
        (datum_odjave, datum_prijave, ispit_id, naknada, sala_id, status_prijave, student_id)
    values
        (?, ?, ?, ?, ?, ?, ?)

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
