package org.emmek.IEG.payloads;

public record FornituraDTO(
        String id,
        String bta,
        String cap,
        String idCliente,
        String codiceDistributore,
        String comune,
        String dataSwitch,
        String dataSwitchOut,
        String fatturazione,
        String fornitore,
        String indirizzo,
        String iva,
        String potenzaDisponibile,
        String potenzaImpegnata,
        String idPrezzo,
        String provincia,
        String tipoContatore,
        String tipoPrelievo,
        // € al mese, negativo = restituzione al cliente; vuoto = nessuna rettifica
        String rettificaProgrammazione,
        // null = attiva se nuova, invariata se in modifica; le forniture non attive restano fuori dalla fattura
        Boolean active
) {
}
