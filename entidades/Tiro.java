package entidades;

import java.awt.Graphics;
import java.awt.Image;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

public class Tiro extends Entidade {

    private static final Map<String, Image[]> CACHE_PROJETEIS = new HashMap<>();

    private boolean acertou;
    private boolean emImpacto = false;
    private int tempoImpacto = 10;
    private boolean desenharQuadrado = false;

    private Image[] framesAnimacao;
    private Image[] framesImpacto;
    private int frameAtual = 0;
    private int contadorAnimacao = 0;
    private Inimigo donoFeixe = null;
    private int duracaoFeixe = 0;
    private int direcaoVoo = 1;
    private boolean jaNasceu = false;

    public Tiro(int vida, int dano, double vel_x, double vel_y, double cadencia, double tam_x, double tam_y) {
        super(vida, dano, vel_x, vel_y, cadencia, tam_x, tam_y);
        this.acertou = false;
        this.escalaVisual = 1.7;
    }

    public void setFramesAnimacao(Image[] framesAnimacao) {
        this.framesAnimacao = framesAnimacao;
        if (framesAnimacao != null && framesAnimacao.length > 0) {
            setSprite(framesAnimacao[0]);
        }
    }
   public void configurarComoFeixe(Inimigo dono, int duracaoFrames) {
        this.donoFeixe = dono;
        this.duracaoFeixe = duracaoFrames;
        this.desenharQuadrado = false; // desenha esticado verticalmente como feixe
    }

    public boolean isFeixeExpirado() {
        return this.donoFeixe != null && this.duracaoFeixe <= 0;
    }

    public void setFramesImpacto(Image[] framesImpacto) {
        this.framesImpacto = framesImpacto;
    }

    // Carrega os 16 frames de ataque de um inimigo (ex: "baigon/ataque" ou "chama/ataque") usando cache
    public void carregarAnimacaoInimigo(String pastaAcao, double escala) {
        this.escalaVisual = escala;
        this.desenharQuadrado = true;

        if (!CACHE_PROJETEIS.containsKey(pastaAcao)) {
            Image[] frames = new Image[16];
            for (int i = 0; i < 16; i++) {
                String caminho = String.format("imagens/%s/frame_%02d.png", pastaAcao, i);
                frames[i] = new ImageIcon(caminho).getImage();
            }
            CACHE_PROJETEIS.put(pastaAcao, frames);
        }

        setFramesAnimacao(CACHE_PROJETEIS.get(pastaAcao));
    }

   @Override
    public void desenhar(Graphics g) {
        if (desenharQuadrado && sprite != null && sprite.getWidth(null) > 0 && !emImpacto) {
            double raioVisual = Math.max(getTam_x(), getTam_y()) * this.escalaVisual;

            int x = (int) (getPos_x() - raioVisual);
            int y = (int) (getPos_y() - raioVisual);
            int tamanho = (int) (raioVisual * 2);

            g.drawImage(sprite, x, y, tamanho, tamanho, null);
        } else if (donoFeixe != null && sprite != null && sprite.getWidth(null) > 0) {
            
            int x = (int) (getPos_x() - getTam_x());
            int y = (int) (getPos_y() - getTam_y());
            int w = (int) (getTam_x() * 2);
            int h = (int) (getTam_y() * 2);
            g.drawImage(sprite, x, y, w, h, null);
        } else {
            super.desenhar(g);
        }
    }


    private void atualizarAnimacao() {
        if (emImpacto) {
            contadorAnimacao++;
            if (framesImpacto != null && framesImpacto.length > 0) {
                if (contadorAnimacao >= 2) {
                    contadorAnimacao = 0;
                    int indice = Math.min(frameAtual, framesImpacto.length - 1);
                    setSprite(framesImpacto[indice]);
                    frameAtual++;
                }
            }
        } else if (framesAnimacao != null && framesAnimacao.length > 0) {
            int indiceSeguro = Math.min(frameAtual, framesAnimacao.length - 1);
            setSprite(framesAnimacao[indiceSeguro]);

            if (!jaNasceu) {
                frameAtual++;
                if (frameAtual >= framesAnimacao.length - 1) {
                    frameAtual = framesAnimacao.length - 1;
                    jaNasceu = true;
                    direcaoVoo = -1;
                }
            } else {
                int inicioPulso = Math.max(0, framesAnimacao.length - 6);
                frameAtual += direcaoVoo;

                if (frameAtual >= framesAnimacao.length - 1) {
                    frameAtual = framesAnimacao.length - 1;
                    direcaoVoo = -1;
                } else if (frameAtual <= inicioPulso) {
                    frameAtual = inicioPulso;
                    direcaoVoo = 1;
                }
            }
        }
    }

    public void acertarAlvo(double x, double y) {
        if (this.colisao(x, y)) {
            this.acertou = true;
        }
    }

    public boolean getAcertou() {
        return this.acertou;
    }

    public void iniciarImpacto(Image imagemFallback) {
        this.emImpacto = true;
        this.frameAtual = 0;
        this.contadorAnimacao = 0;

        if (framesImpacto != null && framesImpacto.length > 0) {
            setSprite(framesImpacto[0]);
            this.tempoImpacto = framesImpacto.length * 2;
        } else if (imagemFallback != null) {
            setSprite(imagemFallback);
        }
    }

    public boolean isEmImpacto() {
        return emImpacto;
    }

    public boolean atualizarImpacto() {
        atualizarAnimacao();
        tempoImpacto--;
        return tempoImpacto <= 0;
    }

    @Override
    public void mover() {
        if (this.donoFeixe != null) {
            this.duracaoFeixe--;
           
            setPos_x(this.donoFeixe.getPos_x());
            setPos_y(this.donoFeixe.getPos_y() + this.donoFeixe.getTam_y() + getTam_y());
            atualizarAnimacao();
            return;
        }

        setPos_x(getPos_x() + getVel_x());
        setPos_y(getPos_y() - getVel_y());
        atualizarAnimacao();
    }
}