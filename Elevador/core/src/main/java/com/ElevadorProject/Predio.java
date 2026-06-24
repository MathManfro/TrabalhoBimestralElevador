package com.ElevadorProject;

import java.util.Random;

import com.badlogic.gdx.graphics.Texture;

public class Predio {
	Elevador elevator;
	Passageiro[] passager;
	AndarDataClass[] grownd;
	
	public int nPassageiros = 20;
	public int nAndares = 6;
	
	Random random = new Random();
	
	int[] andarP;
	
	public Predio(Texture imgFechada, Texture imgAberta)
	{
	    elevator = new Elevador(imgFechada, imgAberta, 10); 
	    new Thread(elevator).start();
		elevator.scale(0.02f);
		System.out.println("Elevador Andar : " + elevator.currentFloor);
		passager = new Passageiro[nPassageiros];
		grownd = new AndarDataClass[nAndares];
		andarP = new int[nAndares];
		
		for(int i = 0 ;i < nAndares ; i++) 
		{
			grownd[i] = new AndarDataClass();
		}
		
		for (int j = 0; j < nPassageiros; j++) {
		    int rnd = random.nextInt(nAndares);
		    
		    passager[j] = new Passageiro(nAndares, elevator, rnd, grownd[rnd]);
		    passager[j].start();
		    
		    System.out.println("passageiro Andar : " + rnd);
		}
	}
}