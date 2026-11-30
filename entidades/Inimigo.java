package entidades;

import java.awt.Graphics;
import java.awt.Image;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;
import interfaces.Atirador;
import motor.GerenciadorTiros;

public class Inimigo extends Entidade implements Atirador {

    private static final Map<String, Image[]> CACHE_SPRITES = new HashMap<>();

    private int tipoInimigo;
    private int cooldownAtual;
    private Image[] framesIdle;
    private Image[] framesAtaque;

    private boolean atacando = false;
    private boolean removerAposAtaque = false;
    private boolean jaCausouDano = false;

    private int frameAtual = 0;
    private int contadorAnimacao = 0;
    private int velocidadeAnimacao = 4;

    public Inimigo(int vida, int dano, double vel_x, double vel_y, double cadencia, double tam_x, double tam_y, int tipoInimigo) {
        super(vida, dano, vel_x, vel_y, cadencia, tam_x, tam_y);
        this.escalaVisual = 2.0;
        setTipoInimigo(tipoInimigo);
    }

    @Override
    public void desenhar(Graphics g) {
        if (sprite != null && sprite.getWidth(null) > 0) {
            double escalaAtual = (this.atacando && this.tipoInimigo == 3) ? 4.8 : this.escalaVisual;
            double raioVisual = Math.max(getTam_x(), getTam_y()) * escalaAtual;

            int x = (int) (getPos_x() - raioVisual);
            int y = (int) (getPos_y() - raioVisual);
            int tamanho = (int) (raioVisual * 2);

            g.drawImage(sprite, x, y, tamanho, tamanho, null);
        } else {
            super.desenhar(g);
        }
    }

    @Override
    public void mover() {
        if (!atacando) {
            super.mover();
        }
    }

    public void setTipoInimigo(int tipoInimigo) {
        this.tipoInimigo = tipoInimigo;

        String pasta = switch (this.tipoInimigo) {
            case 3 -> {
                this.escalaVisual = 3.0;
                yield "chinelo";
            }
            case 2 -> {
                this.escalaVisual = 2.5;
                yield "baigon";
            }
            case 1 -> {
                this.escalaVisual = 2.5;
                yield "lanca";
            }
            default -> {
                this.escalaVisual = 3.0;
                yield "chinelo";
            }
        };

        this.framesIdle = carregarFrames(pasta, "idle");
        if (pasta.equals("chinelo")) {
            this.framesAtaque = carregarFrames(pasta, "ataque");
        }

        if (this.framesIdle != null && this.framesIdle.length > 0) {
            this.setSprite(this.framesIdle[0]);
        }
    }

    public int getTipoInimigo() {
        return this.tipoInimigo;
    }

    public boolean isAtacando() {
        return this.atacando;
    }

    public boolean isJaCausouDano() {
        return this.jaCausouDano;
    }

    public boolean deveRemover() {
        return this.removerAposAtaque;
    }

    private static Image[] carregarFrames(String pasta, String acao) {
        String chave = pasta + "/" + acao;
        if (!CACHE_SPRITES.containsKey(chave)) {
            Image[] frames = new Image[16];
            for (int i = 0; i < 16; i++) {
                String caminho = String.format("imagens/%s/%s/frame_%02d.png", pasta, acao, i);
                frames[i] = new ImageIcon(caminho).getImage();
            }
            CACHE_SPRITES.put(chave, frames);
        }
        return CACHE_SPRITES.get(chave);
    }

    public void iniciarAtaque() {
        this.jaCausouDano = true;
        if (this.framesAtaque != null && this.framesAtaque.length > 0 && !this.atacando) {
            this.atacando = true;
            this.frameAtual = 0;
            this.contadorAnimacao = 0;
            this.setSprite(this.framesAtaque[0]);
        } else if (this.framesAtaque == null || this.framesAtaque.length == 0) {
            this.removerAposAtaque = true;
        }
    }

    public void atualizarAnimacao() {
        Image[] animacaoAtual = (atacando && framesAtaque != null) ? framesAtaque : framesIdle;
        if (animacaoAtual == null || animacaoAtual.length == 0) return;

        contadorAnimacao++;
        if (contadorAnimacao >= velocidadeAnimacao) {
            contadorAnimacao = 0;
            frameAtual++;

            if (frameAtual >= animacaoAtual.length) {
                frameAtual = 0;
                if (atacando) {
                    atacando = false;
                    this.removerAposAtaque = true;
                    return;
                }
            }
            this.setSprite(animacaoAtual[frameAtual]);
        }
    }

  @Override
    public void disparar(GerenciadorTiros gerenciador) {
        double posY = getPos_y() + getTam_y();
        double velY = -15.0;

        Tiro newTiro;

        if (getTipoInimigo() == 1) {
            // Cria o Tiro já com a hitbox do feixe (50px de largura x 180px de comprimento)
            newTiro = new Tiro(1, getDano(), 0.0, velY, getCadencia(), 25.0, 150.0);
            newTiro.setPos_x(getPos_x());
            newTiro.setPos_y(posY + 90.0);
            newTiro.carregarAnimacaoInimigo("lanca/tiro", 2.0);
            newTiro.configurarComoFeixe(this, 45);
        } else {
            newTiro = new Tiro(1, getDano(), 0.0, velY, getCadencia(), 6.0, 10.0);
            newTiro.setPos_x(getPos_x());
            newTiro.setPos_y(posY);
            if (getTipoInimigo() == 2) {
                newTiro.carregarAnimacaoInimigo("baigon/tiro", 2.5);
            }
        }

        gerenciador.adicionarTiroInimigo(newTiro);
    }

    public void atualizarCooldown() {
        if (this.cooldownAtual > 0) {
            this.cooldownAtual--;
        }
    }

    public boolean podeAtirar() {
        return this.cooldownAtual <= 0;
    }

   public void resetarCooldown() {
        if (getTipoInimigo() == 1) {
            this.cooldownAtual = 90;
        } else {
            this.cooldownAtual = Math.max(4, (int) (70 / getCadencia()));
        }
    }
}