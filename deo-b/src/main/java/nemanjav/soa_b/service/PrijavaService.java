package nemanjav.soa_b.service;

import nemanjav.soa_b.dto.PrijavaDTO;

// Ista podela kao u Delu A: jedan interfejs, više implementacija koje se
// razlikuju samo po zaštiti od istovremenih prijava. Aktivna implementacija
// bira se svojstvom prijava.mode (application.properties).
public interface PrijavaService {

    PrijavaDTO prijaviIspit(int studentId, int ispitId);

    PrijavaDTO odjaviIspit(int prijavaId);
}
