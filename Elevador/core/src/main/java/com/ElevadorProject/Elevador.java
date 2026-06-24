package com.ElevadorProject;

import java.util.Random;
import java.util.concurrent.Semaphore;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;

public class Elevador extends Sprite implements Runnable {
    public int currentFloor;
    private float posY;
    private float speed = 250f; 
    
    private int targetFloor;
    public boolean moving = false;
    private boolean buscandoPassageiro = false;

    private Passageiro passageiroAtual;

    private Texture texturaFechada;
    private Texture texturaAberta;
    
    public Semaphore vagas = new Semaphore(1, true);
    public Semaphore portaAberta = new Semaphore(0);
    private Semaphore animacaoConcluida = new Semaphore(0);
    
    public Semaphore chamadas = new Semaphore(0);
    public Semaphore acaoPassageiro = new Semaphore(0);

    public Elevador(Texture imgFechada, Texture imgAberta, int nAndares) { 
        super(imgFechada);
        this.texturaFechada = imgFechada;
        this.texturaAberta = imgAberta;
        
        Random random = new Random();
        
        this.currentFloor = random.nextInt(nAndares);
        this.posY = (currentFloor * 75) - 80;
        this.setPosition(0, posY);
    }


    public void VisitarAndar(int andar) {
        this.targetFloor = andar;
        this.moving = true;
        System.out.println("[ELEVADOR] Movendo para o andar " + targetFloor);
        
        try {
            animacaoConcluida.acquire(); 
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        this.currentFloor = targetFloor;
    }

    public void AbrirPorta() {
        System.out.println("[ELEVADOR] Porta aberta no andar " + currentFloor);
        this.setTexture(texturaAberta);
        this.setRegion(texturaAberta); 
        portaAberta.release();
    }

    public void FecharPorta() {
        try {
            Thread.sleep(400); 
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        this.setTexture(texturaFechada); 
        this.setRegion(texturaFechada);
        System.out.println("[ELEVADOR] Porta fechada.");
    }


    @Override
    public void run() {
        while (true) {
            try {
                chamadas.acquire();

                VisitarAndar((int) passageiroAtual.currentFloor);
                AbrirPorta();
                acaoPassageiro.acquire(); 
                FecharPorta();
                buscandoPassageiro = false;

                VisitarAndar(passageiroAtual.targetFloor);
                AbrirPorta(); 
                acaoPassageiro.acquire();
                FecharPorta();

                passageiroAtual = null;
                vagas.release();

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void update(float delta) {
        if (!moving) return;

        float targetY = (targetFloor * 75) - 80;

        if (posY < targetY) {
            posY += speed * delta;
            if (posY > targetY) posY = targetY; 
        } else if (posY > targetY) {
            posY -= speed * delta;
            if (posY < targetY) posY = targetY;
        }

        this.setPosition(0, posY);

        if (passageiroAtual != null && passageiroAtual.estaNoElevador) {
            passageiroAtual.posy = this.getY() + 80;
            passageiroAtual.posX = this.getX() + 120;
        }

        if (Math.abs(posY - targetY) < 1f) {
            moving = false;
            animacaoConcluida.release(); 
        }
    }

    public void chamarElevador(Passageiro p) {
        this.passageiroAtual = p;
        this.buscandoPassageiro = true;
        chamadas.release(); 
    }

    public Passageiro getPassageiroAtual() {
        return this.passageiroAtual;
    }
}