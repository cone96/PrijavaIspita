    select
        i1_0.id,
        i1_0.broj_prijavljenih,
        i1_0.ispitni_rok_id,
        i1_0.nastavnik,
        i1_0.naziv,
        s1_0.ispit_id,
        s1_1.id,
        s1_1.kapacitet,
        s1_1.oznaka,
        i1_0.termin,
        i1_0.version
    from
        ispit i1_0
    left join
        ispit_sala s1_0
            on i1_0.id=s1_0.ispit_id
    left join
        sala s1_1
            on s1_1.id=s1_0.sala_id
    where
        i1_0.id=?
    order by
        s1_0.sala_id

    select
        p1_0.id,
        s1_0.id,
        s1_0.ime,
        s1_0.prezime,
        s1_0.br_ind,
        s2_0.id,
        s2_0.oznaka,
        p1_0.datum_prijave
    from
        prijava p1_0
    join
        student s1_0
            on s1_0.id=p1_0.student_id
    left join
        sala s2_0
            on s2_0.id=p1_0.sala_id
    where
        p1_0.ispit_id=?
        and p1_0.status_prijave='PRIJAVLJEN'
    order by
        s1_0.prezime,
        s1_0.ime,
        s1_0.id
