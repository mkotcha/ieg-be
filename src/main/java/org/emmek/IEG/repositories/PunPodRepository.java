package org.emmek.IEG.repositories;

import org.emmek.IEG.entities.Fornitura;
import org.emmek.IEG.entities.PunPod;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PunPodRepository extends JpaRepository<PunPod, Long> {
    Optional<PunPod> findByFornituraAndMeseAndAnno(Fornitura fornitura, int mese, int anno);

    List<PunPod> findByMeseAndAnno(int mese, int anno);

    // fornitura e cliente in un'unica query, per l'elenco
    @EntityGraph(attributePaths = {"fornitura", "fornitura.cliente"})
    List<PunPod> findAllByOrderByAnnoDescMeseDescFornituraIdAsc();
}
