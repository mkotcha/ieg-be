package org.emmek.IEG.services;

import org.emmek.IEG.entities.Cliente;
import org.emmek.IEG.entities.Fornitura;
import org.emmek.IEG.enums.*;
import org.emmek.IEG.payloads.FornituraDTO;
import org.emmek.IEG.repositories.FornituraRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class FornituraService {

    @Autowired
    private FornituraRepository fornituraRepository;

//    @Autowired
//    private ClienteService clienteService;

    @Autowired
    private OffertaService offertaService;

    public Page<Fornitura> findAll(int page, int size, String sort) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        return fornituraRepository.findAll(pageable);
    }

    public void save(Fornitura fornitura) {
        fornituraRepository.save(fornitura);
    }

    public Fornitura finById(String pod) {
        return fornituraRepository.findById(pod).orElseThrow(() -> new RuntimeException("Fornitura con id: " + pod + " non trovata"));
    }

    public List<String> getListaPod() {
        return fornituraRepository.getListaPod();
    }

    public Fornitura findById(String id) {
        return fornituraRepository.findById(id).orElseThrow(() -> new RuntimeException("Fornitura con id: " + id + " non trovata"));
    }

    public List<Fornitura> findByCliente(Cliente cliente) {
        return fornituraRepository.findByCliente(cliente);
    }

    public void delete(String id) {
        Fornitura fornitura = fornituraRepository.findById(id).orElseThrow(() -> new RuntimeException("Fornitura con id: " + id + " non trovata"));
        fornituraRepository.delete(fornitura);
    }

    public Fornitura setFornitura(FornituraDTO payload, Cliente cliente) {
        Fornitura fornitura = new Fornitura();
        fornitura.setActive(true);
        fornitura.setId(payload.id());
        fornitura.setCliente(cliente);
        if (payload.idPrezzo() != null) {
            fornitura.setOfferta(offertaService.findById(Long.valueOf(payload.idPrezzo())));
        }

        fornitura.setBta(BTA.valueOf(payload.bta()));
        fornitura.setCap(Integer.parseInt(payload.cap()));
        fornitura.setCodiceDistributore(CodiceDistributore.valueOf(payload.codiceDistributore()));
        fornitura.setComune(payload.comune());
        fornitura.setDataSwitch(LocalDate.parse(payload.dataSwitch()));
        if (payload.dataSwitchOut() != null && !payload.dataSwitchOut().isBlank()) {
            fornitura.setDataSwitchOut(LocalDate.parse(payload.dataSwitchOut()));
        }
        fornitura.setFatturazione(Fatturazione.valueOf(payload.fatturazione()));
        fornitura.setFornitore(payload.fornitore());
        fornitura.setIndirizzo(payload.indirizzo());
        fornitura.setIva(Double.parseDouble(payload.iva()));
        fornitura.setPotenzaDisponibile(Double.parseDouble(payload.potenzaDisponibile()));
        fornitura.setPotenzaImpegnata(Double.parseDouble(payload.potenzaImpegnata()));
        fornitura.setProvincia(payload.provincia());
        fornitura.setTipoContatore(TipoContatore.valueOf(payload.tipoContatore()));
        fornitura.setTipoPrelievo(TipoPrelievo.valueOf(payload.tipoPrelievo()));
        fornitura.setRettificaProgrammazione(parseImporto(payload.rettificaProgrammazione()));
        if (payload.active() != null) fornitura.setActive(payload.active());
        return fornituraRepository.save(fornitura);
    }

    /**
     * Cambia l'offerta della fornitura; vale dalle fatture calcolate da ora in poi.
     */
    public Fornitura setOfferta(String pod, long offertaId) {
        Fornitura fornitura = findById(pod);
        fornitura.setOfferta(offertaService.findById(offertaId));
        return fornituraRepository.save(fornitura);
    }

    /**
     * Importo opzionale, anche con la virgola decimale; vuoto o 0 = null.
     */
    private static Double parseImporto(String valore) {
        if (valore == null || valore.isBlank()) return null;
        double d = Double.parseDouble(valore.trim().replaceAll(",", "."));
        return d == 0 ? null : d;
    }

    public Fornitura updateFornitura(String id, FornituraDTO payload, Cliente cliente) {
        Fornitura fornitura = findById(id);
        fornitura.setCliente(cliente);
        if (payload.idPrezzo() != null) {
            fornitura.setOfferta(offertaService.findById(Long.valueOf(payload.idPrezzo())));
        }
        
        fornitura.setBta(BTA.valueOf(payload.bta()));
        fornitura.setCap(Integer.parseInt(payload.cap()));
        fornitura.setCodiceDistributore(CodiceDistributore.valueOf(payload.codiceDistributore()));
        fornitura.setComune(payload.comune());
        fornitura.setDataSwitch(LocalDate.parse(payload.dataSwitch()));
        if (payload.dataSwitchOut() != null && !payload.dataSwitchOut().isBlank()) {
            fornitura.setDataSwitchOut(LocalDate.parse(payload.dataSwitchOut()));
        }
        fornitura.setFatturazione(Fatturazione.valueOf(payload.fatturazione()));
        fornitura.setFornitore(payload.fornitore());
        fornitura.setIndirizzo(payload.indirizzo());
        fornitura.setIva(Double.parseDouble(payload.iva()));
        fornitura.setPotenzaDisponibile(Double.parseDouble(payload.potenzaDisponibile()));
        fornitura.setPotenzaImpegnata(Double.parseDouble(payload.potenzaImpegnata()));
        fornitura.setProvincia(payload.provincia());
        fornitura.setTipoContatore(TipoContatore.valueOf(payload.tipoContatore()));
        fornitura.setTipoPrelievo(TipoPrelievo.valueOf(payload.tipoPrelievo()));
        fornitura.setRettificaProgrammazione(parseImporto(payload.rettificaProgrammazione()));
        if (payload.active() != null) fornitura.setActive(payload.active());
        return fornituraRepository.save(fornitura);
    }

}
