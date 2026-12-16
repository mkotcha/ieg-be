package org.emmek.IEG.services;

import lombok.extern.slf4j.Slf4j;
import org.emmek.IEG.entities.*;
import org.emmek.IEG.exceptions.BadRequestException;
import org.emmek.IEG.payloads.EsitoPunPodDTO;
import org.emmek.IEG.payloads.PunDTO;
import org.emmek.IEG.payloads.PunPodDTO;
import org.emmek.IEG.repositories.FornituraRepository;
import org.emmek.IEG.repositories.PunPodRepository;
import org.emmek.IEG.repositories.PunRepository;
import org.emmek.IEG.repositories.VoceFatturaFornitoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PunService {

    // prezzi in €/kWh con al più 6 decimali: sotto questa differenza sono uguali
    private static final double TOLLERANZA = 5e-7;

    // righe del prezzo dell'energia nella fattura del fornitore: "ACQUISTO PUN F1".."F3" (anche le perdite)
    private static final String TARIFFA_PUN = "ACQUISTO PUN F";

    @Autowired
    private PunRepository punRepository;

    @Autowired
    private PunPodRepository punPodRepository;

    @Autowired
    private FornituraRepository fornituraRepository;

    @Autowired
    private VoceFatturaFornitoreRepository voceFatturaFornitoreRepository;

    public List<Pun> findAll() {
        return punRepository.findAllByOrderByAnnoDescMeseDesc();
    }

    @Transactional(readOnly = true)
    public List<PunPodDTO> findAllPod() {
        return punPodRepository.findAllByOrderByAnnoDescMeseDescFornituraIdAsc().stream()
                .map(p -> new PunPodDTO(p.getId(), p.getMese(), p.getAnno(), p.getF1(), p.getF2(), p.getF3(),
                        p.getFornitura().getId(), p.getFornitura().getCliente().getId(),
                        p.getFornitura().getCliente().getRagioneSociale()))
                .toList();
    }

    /**
     * Inserisce o aggiorna il PUN generale del mese e rimuove i PUN specifici del mese diventati uguali a lui
     * (sarebbero doppioni: senza specifico si usa il generale).
     */
    @Transactional
    public Pun salva(PunDTO body) {
        Pun pun = punRepository.findByMeseAndAnno(body.mese(), body.anno()).orElseGet(Pun::new);
        pun.setMese(body.mese());
        pun.setAnno(body.anno());
        pun.setF1(body.f1());
        pun.setF2(body.f2());
        pun.setF3(body.f3());
        punRepository.save(pun);
        List<PunPod> uguali = punPodRepository.findByMeseAndAnno(body.mese(), body.anno()).stream()
                .filter(p -> uguali(p.getF1(), p.getF2(), p.getF3(), pun)).toList();
        punPodRepository.deleteAll(uguali);
        log.info("PUN generale {}/{} salvato, {} PUN specifici uguali rimossi", body.mese(), body.anno(), uguali.size());
        return pun;
    }

    /**
     * Inserisce o aggiorna i PUN specifici del mese con i prezzi "ACQUISTO PUN F1-F3" che il fornitore applica a ogni
     * POD nelle righe di competenza del mese: le righe normali (non i ricalcoli "Cong.") della sua fattura più
     * recente che le contiene, così una rifatturazione sui consumi reali prevale sulla prima. Se i prezzi del POD
     * coincidono con il PUN generale non serve lo specifico (e quello che c'era viene rimosso). Richiede il PUN
     * generale del mese.
     */
    @Transactional
    public EsitoPunPodDTO aggiornaPunPod(int mese, int anno) {
        Pun generale = punRepository.findByMeseAndAnno(mese, anno).orElseThrow(() -> new BadRequestException(
                "Manca il PUN generale di " + mese + "/" + anno + ": inseriscilo prima di aggiornare quelli specifici"));

        // per pod: la fattura più recente con righe di prezzo, poi il prezzo per fascia da quella fattura
        Map<String, List<VoceFatturaFornitore>> perPod = voceFatturaFornitoreRepository.findByCompetenza(mese, anno)
                .stream()
                .filter(v -> v.getPod() != null && v.getCodTariffa() != null && v.getCodTariffa().startsWith(TARIFFA_PUN))
                .filter(v -> v.getTipoRicalcolo() == null || v.getTipoRicalcolo().isBlank())
                .filter(v -> v.getUnitario() != null && v.getUnitario() > 0)
                .collect(Collectors.groupingBy(VoceFatturaFornitore::getPod, TreeMap::new, Collectors.toList()));
        if (perPod.isEmpty())
            throw new BadRequestException("Nessun prezzo PUN nelle fatture del fornitore importate per " + mese + "/" + anno);

        Map<String, Fornitura> forniture = fornituraRepository.findAllById(perPod.keySet()).stream()
                .collect(Collectors.toMap(Fornitura::getId, Function.identity()));
        Map<String, PunPod> esistenti = punPodRepository.findByMeseAndAnno(mese, anno).stream()
                .collect(Collectors.toMap(p -> p.getFornitura().getId(), Function.identity()));

        int inseriti = 0, aggiornati = 0, invariati = 0, ugualiAlGenerale = 0, rimossi = 0;
        List<String> nonInAnagrafica = new ArrayList<>();
        List<String> incompleti = new ArrayList<>();
        for (Map.Entry<String, List<VoceFatturaFornitore>> e : perPod.entrySet()) {
            String pod = e.getKey();
            Fornitura fornitura = forniture.get(pod);
            if (fornitura == null) {
                nonInAnagrafica.add(pod);
                continue;
            }
            Double[] prezzi = prezziPerFascia(e.getValue());
            if (prezzi == null) {
                incompleti.add(pod);
                continue;
            }
            PunPod esistente = esistenti.get(pod);
            if (uguali(prezzi[0], prezzi[1], prezzi[2], generale)) {
                ugualiAlGenerale++;
                if (esistente != null) {
                    punPodRepository.delete(esistente);
                    rimossi++;
                }
                continue;
            }
            if (esistente == null) {
                esistente = new PunPod();
                esistente.setFornitura(fornitura);
                esistente.setMese(mese);
                esistente.setAnno(anno);
                inseriti++;
            } else if (uguali(prezzi[0], prezzi[1], prezzi[2], esistente.getF1(), esistente.getF2(), esistente.getF3())) {
                invariati++;
                continue;
            } else {
                aggiornati++;
            }
            esistente.setF1(prezzi[0]);
            esistente.setF2(prezzi[1]);
            esistente.setF3(prezzi[2]);
            punPodRepository.save(esistente);
        }
        log.info("PUN specifici {}/{}: {} inseriti, {} aggiornati, {} invariati, {} uguali al generale ({} rimossi), " +
                        "{} pod non in anagrafica, {} incompleti", mese, anno, inseriti, aggiornati, invariati,
                ugualiAlGenerale, rimossi, nonInAnagrafica.size(), incompleti.size());
        return new EsitoPunPodDTO(mese, anno, inseriti, aggiornati, invariati, ugualiAlGenerale, rimossi,
                nonInAnagrafica, incompleti);
    }

    /**
     * Prezzo F1, F2, F3 dalla fattura del fornitore più recente fra quelle delle righe; null se manca una fascia.
     */
    private static Double[] prezziPerFascia(List<VoceFatturaFornitore> righe) {
        Comparator<FatturaFornitore> recente = Comparator
                .comparing((FatturaFornitore f) -> f.getDataEmissione() != null ? f.getDataEmissione() : LocalDate.MIN)
                .thenComparing(FatturaFornitore::getId);
        FatturaFornitore ultima = righe.stream().map(VoceFatturaFornitore::getFatturaFornitore).max(recente).orElseThrow();
        Double[] prezzi = new Double[3];
        for (VoceFatturaFornitore v : righe) {
            if (!v.getFatturaFornitore().getId().equals(ultima.getId())) continue;
            int fascia = v.getCodTariffa().charAt(TARIFFA_PUN.length()) - '1';
            if (fascia >= 0 && fascia < 3 && prezzi[fascia] == null) prezzi[fascia] = v.getUnitario();
        }
        return prezzi[0] == null || prezzi[1] == null || prezzi[2] == null ? null : prezzi;
    }

    private static boolean uguali(Double f1, Double f2, Double f3, Pun pun) {
        return uguali(f1, f2, f3, pun.getF1(), pun.getF2(), pun.getF3());
    }

    private static boolean uguali(Double a1, Double a2, Double a3, Double b1, Double b2, Double b3) {
        return Math.abs(a1 - b1) < TOLLERANZA && Math.abs(a2 - b2) < TOLLERANZA && Math.abs(a3 - b3) < TOLLERANZA;
    }

    public Pun getByMeseAndAnno(int mese, int anno) {
        return punRepository.findByMeseAndAnno(mese, anno).orElseThrow(() -> new RuntimeException("Pun non trovato mese: " + mese + " - anno: " + anno));
    }

    /**
     * PUN da applicare alla fornitura nel mese: quello specifico del POD (tabella pun_pod) se presente,
     * altrimenti quello generico del mese (tabella pun).
     */
    public Pun getPun(Fornitura fornitura, int mese, int anno) {
        return punPodRepository.findByFornituraAndMeseAndAnno(fornitura, mese, anno)
                .map(p -> new Pun(null, p.getF1(), p.getF2(), p.getF3(), mese, anno))
                .orElseGet(() -> getByMeseAndAnno(mese, anno));
    }
}
