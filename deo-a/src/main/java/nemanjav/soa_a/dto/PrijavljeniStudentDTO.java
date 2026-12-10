package nemanjav.soa_a.dto;

public record PrijavljeniStudentDTO(
        int prijavaId,
        int studentId,
        String ime,
        String prezime,
        String brInd,
        Integer salaId,
        String salaOznaka,
        String datumPrijave) {
}
