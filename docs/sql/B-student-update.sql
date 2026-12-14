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
        s1_0.id=?

    select
        s1_0.id
    from
        student s1_0
    where
        s1_0.br_ind=?
        and s1_0.id<>?
    limit
        ?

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
