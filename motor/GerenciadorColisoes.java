package motor;

import entidades.Boss;
import entidades.Buffing;
import entidades.Entidade;
import entidades.Inimigo;
import entidades.Jogador;
import entidades.Tiro;
import java.awt.Image;
import java.util.Iterator;
import java.util.List;
import javax.swing.ImageIcon;

public class GerenciadorColisoes {
    private Image spriteImpacto = new ImageIcon(
        "imagens/tipoTiro/tiro_impacto.png"
    ).getImage();
    
    private boolean colidem(Entidade a, Entidade b) {
        return Math.abs(a.getPos_x() - b.getPos_x())
                <= (a.getTam_x() + b.getTam_x()) * 0.85
            && Math.abs(a.getPos_y() - b.getPos_y())
                <= (a.getTam_y() + b.getTam_y()) * 0.85;
    }

    public boolean verificarColisoes(Jogador jogador, List<Inimigo> inimigos, List<Tiro> tiroJogador, List<Tiro> tiroInimigo, List<Buffing> buffs, Score score, Boss boss) {
        boolean jogadorMorreu = false;

        // Colisao com o boss
        if (boss != null) {
            if (colidem(jogador, boss) && boss.podeCausarDanoContato()) {
                if (!jogador.receberDano(boss.getDano())) {
                    jogadorMorreu = true;
                }
                motor.GerenciadorSom.tocarEfeito("sons/dano.wav");
            }

            // Tiros do jogador acertando o boss
            Iterator<Tiro> tiroJogadorBossIter = tiroJogador.iterator();
            while (tiroJogadorBossIter.hasNext()) {
                Tiro tiro = tiroJogadorBossIter.next();
                if (colidem(tiro, boss) && !tiro.isEmImpacto()) {
                    tiro.iniciarImpacto(spriteImpacto);
                    boss.receberDano(tiro.getDano());
                }
            }
        }

        // Colisao com inimigos
        Iterator<Inimigo> inimigoIterator = inimigos.iterator();
        while (inimigoIterator.hasNext()) {
            Inimigo inimigo = inimigoIterator.next();

            // 1. Remove o inimigo somente após terminar a animação de ataque
            if (inimigo.deveRemover()) {
                inimigoIterator.remove();
                continue;
            }

            // 2. Aplica dano uma única vez e dispara a animação de ataque na colisão
            if (!inimigo.isJaCausouDano() && colidem(jogador, inimigo)) {
                if (!jogador.receberDano(inimigo.getDano())) {
                    jogadorMorreu = true;
                }
                motor.GerenciadorSom.tocarEfeito("sons/dano.wav");
                inimigo.iniciarAtaque();
                continue;
            }

            // 3. Tiros do jogador acertando o inimigo
            if (!inimigo.isJaCausouDano()) {
                Iterator<Tiro> tiroJogadorIterator = tiroJogador.iterator();
                while (tiroJogadorIterator.hasNext()) {
                    Tiro tiro = tiroJogadorIterator.next();

                    if (colidem(tiro, inimigo) && !tiro.isEmImpacto()) {
                        tiro.iniciarImpacto(spriteImpacto);
                        boolean vivo = inimigo.receberDano(tiro.getDano());

                        if (!vivo) {
                            score.pontuar(10 * inimigo.getTipoInimigo());
                            GerenciadorSom.tocarEfeito("sons/inimigo_morte.wav");
                            inimigoIterator.remove();
                            break;
                        }
                    }
                }
            }
        }

        // Colisao dos tiros dos inimigos e do boss no jogador
        Iterator<Tiro> tiroInimigoIterator = tiroInimigo.iterator();
        while (tiroInimigoIterator.hasNext()) {
            Tiro tiro = tiroInimigoIterator.next();

            if (tiro.isFeixeExpirado()) {
                tiroInimigoIterator.remove();
                continue;
            }

            if (colidem(tiro, jogador)) {
                // Só remove se for projétil comum (feixe contínuo permanece ativo até expirar)
                if (tiro.getTam_y() <= 15) {
                    tiroInimigoIterator.remove();
                }

                boolean vivo = jogador.receberDano(tiro.getDano());

                if (!vivo) {
                    jogadorMorreu = true;
                    break;
                }
            }
        }

        // Colisao com buffs
        Iterator<Buffing> buffIterator = buffs.iterator();
        while (buffIterator.hasNext()) {
            Buffing buff = buffIterator.next();

            if (colidem(jogador, buff)) {
                buff.ativarBuffing(jogador);
                GerenciadorSom.tocarEfeito("sons/buff.wav");
                buffIterator.remove();
            }
        }

        return jogadorMorreu;
    }
}