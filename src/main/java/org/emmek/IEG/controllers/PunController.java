package org.emmek.IEG.controllers;

import org.emmek.IEG.entities.Pun;
import org.emmek.IEG.exceptions.BadRequestException;
import org.emmek.IEG.payloads.EsitoPunPodDTO;
import org.emmek.IEG.payloads.PunDTO;
import org.emmek.IEG.payloads.PunPodDTO;
import org.emmek.IEG.services.PunService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * PUN generali (inseriti a mano) e specifici per POD (dalle righe della fattura del fornitore).
 */
@RestController
@RequestMapping("/api/pun")
public class PunController {

    @Autowired
    private PunService punService;

    // PUN generali, dal mese più recente
    @GetMapping("")
    public List<Pun> getPun() {
        return punService.findAll();
    }

    // inserisce o aggiorna il PUN generale del mese
    @PostMapping("")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Pun salva(@RequestBody @Validated PunDTO body, BindingResult validation) {
        if (validation.hasErrors()) throw new BadRequestException(validation.getAllErrors());
        return punService.salva(body);
    }

    // PUN specifici per POD (prevalgono su quello generale del mese), dal mese più recente
    @GetMapping("/pod")
    public List<PunPodDTO> getPunPod() {
        return punService.findAllPod();
    }

    // inserisce/aggiorna i PUN specifici del mese dai prezzi della fattura del fornitore importata
    @PostMapping("/pod/aggiorna")
    @PreAuthorize("hasAuthority('ADMIN')")
    public EsitoPunPodDTO aggiornaPunPod(@RequestParam int mese, @RequestParam int anno) {
        return punService.aggiornaPunPod(mese, anno);
    }
}
