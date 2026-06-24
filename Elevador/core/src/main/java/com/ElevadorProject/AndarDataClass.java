package com.ElevadorProject;

import java.util.ArrayList;
import java.util.List;

public class AndarDataClass {
    public List<Passageiro> moradores = new ArrayList<Passageiro>();

    public void darPassoAFrente() {
        for (int i = 0; i < moradores.size(); i++) {
            Passageiro p = moradores.get(i);
            p.destinoX = 225 + (i * 50f);
            p.caminhando = true;
        }
    }
}