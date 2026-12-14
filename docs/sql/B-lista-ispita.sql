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
        i1_0.ispitni_rok_id=?
    order by
        i1_0.id
    limit
        ?, ?

    select
        count(i1_0.id)
    from
        ispit i1_0
    where
        i1_0.ispitni_rok_id=?

    select
        distinct i1_0.id,
        i1_0.broj_prijavljenih,
        i1_0.ispitni_rok_id,
        i1_0.nastavnik,
        i1_0.naziv,
        s1_0.ispit_id,
        s1_1.id,
        s1_1.kapacitet,
        s1_1.oznaka,
        i1_0.termin,
        i1_0.version,
        s1_0.sala_id
    from
        ispit i1_0
    left join
        ispit_sala s1_0
            on i1_0.id=s1_0.ispit_id
    left join
        sala s1_1
            on s1_1.id=s1_0.sala_id
    where
        i1_0.id in (?, ?)
    order by
        s1_0.sala_id
