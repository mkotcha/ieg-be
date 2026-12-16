package org.emmek.IEG.payloads;

/**
 * PUN specifico di un POD nel mese (€/kWh per fascia), con il cliente della fornitura: per l'elenco, senza esporre
 * l'entità Fornitura.
 */
public record PunPodDTO(
        Long id,
        int mese,
        int anno,
        Double f1,
        Double f2,
        Double f3,
        String pod,
        Long clienteId,
        String ragioneSociale
) {
}
