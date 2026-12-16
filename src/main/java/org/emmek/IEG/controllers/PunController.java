package org.emmek.IEG.controllers;

import org.emmek.IEG.entities.Pun;
import org.emmek.IEG.payloads.PunPodDTO;
import org.emmek.IEG.services.PunService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * PUN in sola lettura: i valori si inseriscono direttamente nel database (tabelle pun e pun_pod).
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

    // PUN specifici per POD (prevalgono su quello generale del mese), dal mese più recente
    @GetMapping("/pod")
    public List<PunPodDTO> getPunPod() {
        return punService.findAllPod();
    }
}
