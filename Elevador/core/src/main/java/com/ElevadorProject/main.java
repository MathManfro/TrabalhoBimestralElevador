package com.ElevadorProject;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;

public class main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture textureElevador;
    private Texture textureElevadorAberto;
    private Texture textureAndar;
    private Texture[] texturePassageiro;
    
    Predio predio;

    @Override
    public void create() {
        batch = new SpriteBatch();
        textureElevador = new Texture("Elevador.png");
        textureElevadorAberto = new Texture("ElevadorAberto.png");
        
        textureAndar = new Texture("chao.jpg");
        
        texturePassageiro = new Texture[7];
        texturePassageiro[0] = new Texture("Passageiro1.png");
        texturePassageiro[1] = new Texture("Passageiro2.png");
        texturePassageiro[2] = new Texture("Passageiro3.png");
        texturePassageiro[3] = new Texture("Passageiro4.png");
        texturePassageiro[4] = new Texture("Passageiro5.png");
        texturePassageiro[5] = new Texture("Passageiro6.png");
        texturePassageiro[6] = new Texture("Passageiro7.png");
        
        predio = new Predio(textureElevador, textureElevadorAberto);

        for (AndarDataClass andar : predio.grownd) {
            for (Passageiro p : andar.moradores) {
                if (p != null && p.getState() == Thread.State.NEW) { 
                    p.start();
                }
            }
        }
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        predio.elevator.update(delta);

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        batch.begin();
        
        for (int i = 0; i < predio.grownd.length; i++) {
            float posY = i * 75;
            batch.draw(textureAndar, 200, posY + 5, 500, 10); 
        }
        
        
        predio.elevator.draw(batch);
        
        for (Passageiro p : predio.passager) {
            
        	p.update(delta);
        	batch.draw(texturePassageiro[p.getIdTextura()], p.posX, p.posy, 50, 90);
        }
        
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        textureElevador.dispose();
        textureElevadorAberto.dispose();
        
        textureAndar.dispose();
        
        for (Texture texture : texturePassageiro) {
            texture.dispose();
        }
    }
}