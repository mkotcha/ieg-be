package org.emmek.IEG.payloads;

import java.util.List;

/**
 * Esito dell'aggiornamento dei PUN specifici di un mese dalle righe della fattura del fornitore.
 *
 * @param inseriti            nuovi PUN specifici
 * @param aggiornati          PUN specifici esistenti con valori cambiati
 * @param invariati           PUN specifici esistenti già con gli stessi valori
 * @param ugualiAlGenerale    POD con prezzi uguali al PUN generale: niente PUN specifico (quelli che c'erano rimossi)
 * @param rimossi             PUN specifici rimossi perché uguali al generale
 * @param podNonInAnagrafica  POD delle righe del fornitore che non sono tra le forniture
 * @param podIncompleti       POD senza il prezzo di tutte e tre le fasce: saltati
 */
public record EsitoPunPodDTO(
        int mese,
        int anno,
        int inseriti,
        int aggiornati,
        int invariati,
        int ugualiAlGenerale,
        int rimossi,
        List<String> podNonInAnagrafica,
        List<String> podIncompleti
) {
}
