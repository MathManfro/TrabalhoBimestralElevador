package com.ElevadorProject;

import java.util.Random;
import java.util.concurrent.Semaphore;

public class Passageiro extends Thread {
    public int currentFloor;
    public int targetFloor;
    public float posX;
    public float posy;

    public boolean estaNoAndar = true;
    public boolean estaNoElevador = false;
    public boolean completouViagem = false;

    private Elevador elevator;
    private Random random = new Random();
    private int idTextura;

    public boolean caminhando = false;
    public float destinoX;
    private float velocidade = 200f;
    private Semaphore animacaoPassageiro = new Semaphore(0);

    private AndarDataClass meuAndar;
    private boolean aguardaSemaforo = false;

    public Passageiro(int nAndares, Elevador elevator, int currentFloor, AndarDataClass meuAndar) {
        this.elevator = elevator;
        this.currentFloor = currentFloor;
        this.meuAndar = meuAndar;
        this.idTextura = random.nextInt(7);

        do {
            this.targetFloor = random.nextInt(nAndares);
        } while (this.targetFloor == this.currentFloor);

        this.meuAndar.moradores.add(this);
        int posFila = this.meuAndar.moradores.size() - 1;

        this.posX = 225 + (posFila * 50f);
        this.posy = (currentFloor * 75);
    }

    public int getIdTextura() {
        return idTextura;
    }

    public void update(float delta) {
        if (!caminhando) return;

        if (posX < destinoX) {
            posX += velocidade * delta;
            if (posX >= destinoX) {
                posX = destinoX;
                finalizarCaminhada();
            }
        } else if (posX > destinoX) {
            posX -= velocidade * delta;
            if (posX <= destinoX) {
                posX = destinoX;
                finalizarCaminhada();
            }
        }
    }

    private void finalizarCaminhada() {
        caminhando = false;
        if (aguardaSemaforo) {
            animacaoPassageiro.release();
        }
    }

    @Override
    public void run() {
        try {
            elevator.vagas.acquire(); 
            elevator.chamarElevador(this);
            elevator.portaAberta.acquire(); 
            
            this.estaNoAndar = false;
            this.meuAndar.moradores.remove(this);
            this.meuAndar.darPassoAFrente();

            this.destinoX = elevator.getX() + 120;
            this.aguardaSemaforo = true;
            this.caminhando = true;
            animacaoPassageiro.acquire(); 
            this.aguardaSemaforo = false;
            
            this.estaNoElevador = true;
            elevator.acaoPassageiro.release(); 

            elevator.portaAberta.acquire();

            this.estaNoElevador = false; 
            this.destinoX = 650; 
            
            elevator.acaoPassageiro.release(); 

            this.aguardaSemaforo = true;
            this.caminhando = true;
            animacaoPassageiro.acquire(); 
            this.aguardaSemaforo = false;

            this.estaNoAndar = true;
            this.currentFloor = targetFloor; 
            this.completouViagem = true;

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}