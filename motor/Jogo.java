package motor;

import entidades.Boss;
import entidades.Buffing;
import entidades.Inimigo;
import entidades.Jogador;
import entidades.Tiro;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;
import tipos.TipoDeBuff;
import tipos.TipoDeNave;

public class Jogo {
    private int tamanhoTelaX;
    private int tamanhoTelaY;

    private Random random = new Random();

    private Jogador jogador;
    private Score score;
    private GerenciadorTiros motorTiros;
    private GerenciadorColisoes motorColisoes;
    private TipoDeNave naveSelecionada = TipoDeNave.Abelha;

    private ArrayList<Inimigo> enemies;
    private ArrayList<Buffing> buffs;
    private ArrayList<Buffing> buffsPendentes;

    private boolean gameOver;
    private boolean aguardandoGameOver;

    private boolean leftPressed, rightPressed, upPressed, downPressed, spacePressed;

    private int coolDownTiroJogador;
    private int enemySpawnTimer;
    private int buffSpawnTimer;

    private Boss boss;
    private int proximoScoreBoss;
    private int nivelBoss = 1;

    private int nivelDeDificuldade;
    private int timerDaDificuldade;
    private int FPS = 60;
    private int timer;
    private int cronometroPosNivel3;
    private int[] relogio;

    public Jogo(int tamTelaX, int tamTelaY) {
        this.enemies = new ArrayList<>();
        this.buffs = new ArrayList<>();
        this.buffsPendentes = new ArrayList<>();
        this.tamanhoTelaX = tamTelaX;
        this.tamanhoTelaY = tamTelaY;
        inicializarJogo();
    }

    public void setNaveSelecionada(TipoDeNave tipo) {
        this.naveSelecionada = tipo; 
    }

    public void inicializarJogo() {
        this.jogador = new Jogador(naveSelecionada, 25, 38);
        this.jogador.setPos_x(500);
        this.jogador.setPos_y(420);
        motor.GerenciadorSom.tocarMusica("sons/musica_fundo.wav");
        this.score = new Score(0);
        score.setNomePlayer("Jogador 1"); 

        this.nivelDeDificuldade = 1;
        this.timerDaDificuldade = 40; //Tempo do nivel 2
        this.timer = this.FPS * 30;
        this.cronometroPosNivel3 = 1;
        this.relogio = new int[2];

        this.motorTiros = new GerenciadorTiros();
        this.motorColisoes = new GerenciadorColisoes();

        this.enemies.clear();
        this.buffs.clear();

        this.gameOver = false;
        this.aguardandoGameOver = false;

        this.enemySpawnTimer = 0;
        this.buffSpawnTimer = 0;
        this.coolDownTiroJogador = 0;
        this.boss = null;
        this.proximoScoreBoss = 1500;
        this.nivelBoss = 1;

        this.leftPressed = false; 
        this.rightPressed = false;
        this.upPressed = false;
        this.downPressed = false;
        this.spacePressed = false;

        this.motorTiros.reiniciar();
    }

    public void atualizar() {
        if (this.gameOver) return;
        if (this.coolDownTiroJogador > 0) { this.coolDownTiroJogador--; }

        verificarSpawnBoss();
        if (!this.aguardandoGameOver) {
            atualizarMovimentacaoDoJogador();
        }
        atualizarTimerDificuldade();

        if (this.boss != null) {
            this.boss.atualizar(this.motorTiros, this.enemies);
            if (this.boss.getVida() <= 0) {
                this.score.pontuar(100);
                motor.GerenciadorSom.tocarEfeito("sons/inimigo_morte.wav");
                this.boss = null;
                this.nivelBoss++;
                this.proximoScoreBoss = this.score.getScorePlayer() + 500;
            }
        }

        gerarEAtualizarInimigos();
        gerarEAtualizarBuffs();
        atualizarTiros();
        verificarColisao();

        this.buffs.addAll(buffsPendentes);
        this.buffsPendentes.clear();
    }

    private void verificarSpawnBoss() {
        if (this.boss == null && this.score.getScorePlayer() >= this.proximoScoreBoss && this.nivelDeDificuldade > 3) {
            this.enemies.clear();
            this.buffs.clear();
            this.buffsPendentes.clear();
            this.motorTiros.reiniciar();

            int vidaBoss = 120 + (this.nivelBoss - 1) * 60;
            this.boss = new Boss(vidaBoss, 2, this.tamanhoTelaX, this.tamanhoTelaY);
        }
    }

    public void setLeft(boolean pressed) { this.leftPressed = pressed; }
    public void setRight(boolean pressed) { this.rightPressed = pressed; }
    public void setUp(boolean pressed) { this.upPressed = pressed; }
    public void setDown(boolean pressed) { this.downPressed = pressed; }
    public void setSpace(boolean pressed) { this.spacePressed = pressed; }

    public void atualizarMovimentacaoDoJogador() {
        if (this.upPressed && jogador.getPos_y() - jogador.getTam_y() >= 0) {
            this.jogador.moverCima();
        }
        if (this.downPressed && jogador.getPos_y() + jogador.getTam_y() <= this.tamanhoTelaY) {
            this.jogador.moverBaixo();
        }
        if (this.leftPressed && jogador.getPos_x() - jogador.getTam_x() > 0) {
            this.jogador.moverEsquerda();
        }
        if (this.rightPressed && jogador.getPos_x() + jogador.getTam_x() < this.tamanhoTelaX) {
            this.jogador.moverDireita();
        }
    }

    public void atualizarTiros() {
        motorTiros.atualizarTiro(this.tamanhoTelaY);

        if (this.spacePressed && !this.gameOver && !this.aguardandoGameOver && this.coolDownTiroJogador <= 0) {
            this.jogador.disparar(motorTiros);
            this.coolDownTiroJogador = Math.max(4, (int) (20 / jogador.getCadencia()));
        }

        Iterator<Inimigo> inimigoIterator = this.enemies.iterator();
        while (inimigoIterator.hasNext()) {
            Inimigo inimigo = inimigoIterator.next();

            inimigo.atualizarCooldown();
            if ((inimigo.getTipoInimigo() == 2 || inimigo.getTipoInimigo() == 1) && inimigo.podeAtirar()) {
                inimigo.disparar(motorTiros);
                inimigo.resetarCooldown();
            }
        }
    }

    public void atualizarTimerDificuldade() {
        if (this.nivelDeDificuldade > 3) {
            this.cronometroPosNivel3++;
            if (this.cronometroPosNivel3 >= 60) {
                this.timer++;
                this.cronometroPosNivel3 = 0;

                if (this.timer % 30 == 0) {
                    this.nivelDeDificuldade++;
                }
            }
        } else if (this.timer > 0) {
            this.timer--;
        } else {
            this.nivelDeDificuldade++;
            if (this.nivelDeDificuldade <= 3) this.timer = this.FPS * this.timerDaDificuldade;
        }
    }

    public int[] getTimer() {
        if (this.nivelDeDificuldade > 3) {
            this.relogio[0] = this.timer / 60;
            this.relogio[1] = this.timer % 60;
            return this.relogio;
        } else {
            int seconds = (int) Math.ceil((double) this.timer / FPS);
            this.relogio[0] = seconds / 60;
            this.relogio[1] = seconds % 60;
            return this.relogio; 
        }
    }

    public int getDificuldade() {
        return this.nivelDeDificuldade;
    }

    public void gerarEAtualizarInimigos() {
        this.enemySpawnTimer++;
        int limiteSpawn = Math.max(10, 40 - (this.nivelDeDificuldade * 5));
        int dano;
        double velY;

        if (this.nivelDeDificuldade == 1) {
            if (this.enemySpawnTimer >= limiteSpawn) {
                int tipoDeInimigo = 3;
                dano = 10;
                int vidaInimigo = (tipoDeInimigo * 2) + this.nivelDeDificuldade;
                velY = 2.0 + (5 - tipoDeInimigo) + (this.nivelDeDificuldade * 0.5);

                Inimigo novoInimigo = new Inimigo(vidaInimigo, dano, 0, velY, 1, 15, 15, tipoDeInimigo);

                double enemyX = 20 + random.nextInt(Math.max(1, this.tamanhoTelaX - 40));
                novoInimigo.setPos_x(enemyX);
                novoInimigo.setPos_y(0);

                enemies.add(novoInimigo);
                this.enemySpawnTimer = 0;
            }
        } else if (this.nivelDeDificuldade == 2) {
            this.timerDaDificuldade = 60;

            if (this.enemySpawnTimer >= limiteSpawn) {
                int tipoDeInimigo = random.nextInt(2) + 2;

                int vidaInimigo = (tipoDeInimigo * 2) + this.nivelDeDificuldade;
                velY = 2.0 + (5 - tipoDeInimigo) + (this.nivelDeDificuldade * 0.5);
                if (tipoDeInimigo == 2) {
                    dano = 1;
                } else {
                    dano = 10;
                }

                Inimigo novoInimigo = new Inimigo(vidaInimigo, dano, 0, velY, 2, 15, 15, tipoDeInimigo);

                double enemyX = 20 + random.nextInt(Math.max(1, this.tamanhoTelaX - 40));
                novoInimigo.setPos_x(enemyX);
                novoInimigo.setPos_y(0);

                enemies.add(novoInimigo);
                this.enemySpawnTimer = 0;
            }
        } else if (this.nivelDeDificuldade == 3) {
            if (this.enemySpawnTimer >= limiteSpawn) {
                int tipoDeInimigo = random.nextInt(3) + 1;

                int vidaInimigo = (tipoDeInimigo * 3) + this.nivelDeDificuldade;
                if (tipoDeInimigo == 1){
                    velY = 4.0 + (this.nivelDeDificuldade * 0.5);
                } else {
                    velY = 2.0 + (5 - tipoDeInimigo) + (this.nivelDeDificuldade * 0.5);
                }

                if (tipoDeInimigo == 2 || tipoDeInimigo == 1) {
                    dano = 1;
                } else {
                    dano = 10;
                }

                Inimigo novoInimigo = new Inimigo(vidaInimigo, dano, 0, velY, 3, 15, 15, tipoDeInimigo);

                double enemyX = 20 + random.nextInt(Math.max(1, this.tamanhoTelaX - 40));
                novoInimigo.setPos_x(enemyX);
                novoInimigo.setPos_y(0);

                enemies.add(novoInimigo);
                this.enemySpawnTimer = 0;
            }
        } else {
            if (this.enemySpawnTimer >= limiteSpawn) {
                int tipoDeInimigo = random.nextInt(3) + 1;

                int vidaInimigo = (tipoDeInimigo * 3) + this.nivelDeDificuldade;

                if (tipoDeInimigo == 1){
                    velY = 4.0 + (this.nivelDeDificuldade * 0.5);
                } else {
                    velY = 2.0 + (5 - tipoDeInimigo) + (this.nivelDeDificuldade * 0.5);
                }

                if (tipoDeInimigo == 2 || tipoDeInimigo == 1) {
                    dano = 3;
                } else {
                    dano = 10;
                }

                Inimigo novoInimigo = new Inimigo(vidaInimigo, dano, 0, velY, 3, 15, 15, tipoDeInimigo);

                double enemyX = 20 + random.nextInt(Math.max(1, this.tamanhoTelaX - 40));
                novoInimigo.setPos_x(enemyX);
                novoInimigo.setPos_y(0);

                enemies.add(novoInimigo);
                this.enemySpawnTimer = 0;
            }
        }

        Iterator<Inimigo> inimigoIter = enemies.iterator();
        while (inimigoIter.hasNext()) {
            Inimigo inimigo = inimigoIter.next();
            inimigo.mover();

            if (inimigo.getPos_y() - inimigo.getTam_y() > this.tamanhoTelaY) {
                inimigoIter.remove();
                continue;
            }
        }
    }

    public void gerarEAtualizarBuffs() {
        this.buffSpawnTimer++;

        if (this.buffSpawnTimer >= 1000) {
            TipoDeBuff[] opcoesBuff = TipoDeBuff.values();
            int indiceSorteado = random.nextInt(opcoesBuff.length);

            Buffing buff = new Buffing(1, 0, 0, 3, 0, 10, 10, opcoesBuff[indiceSorteado]);

            double buffX = 20 + random.nextInt(Math.max(1, this.tamanhoTelaX - 40));
            buff.setPos_x(buffX);
            buff.setPos_y(0);

            this.buffsPendentes.add(buff);
            this.buffSpawnTimer = 0;
        }

        Iterator<Buffing> buffingIter = buffs.iterator();
        while (buffingIter.hasNext()) {
            Buffing buff = buffingIter.next();
            buff.mover();

            if (buff.getPos_y() - buff.getTam_y() > this.tamanhoTelaY) {
                buffingIter.remove();
                continue;
            }
        }
    }

    public void verificarColisao() {
        boolean jogadorMorreu = motorColisoes.verificarColisoes(
            this.jogador, this.enemies,
            this.motorTiros.getTirosJogador(),
            this.motorTiros.getTirosInimigos(),
            this.buffs, this.score, this.boss
        );

        if (jogadorMorreu) {
            this.aguardandoGameOver = true;
        }

        if (this.aguardandoGameOver) {
            boolean algumAtacando = false;
            for (Inimigo en : this.enemies) {
                if (en.isAtacando()) {
                    algumAtacando = true;
                    break;
                }
            }

            if (!algumAtacando) {
                this.gameOver = true;
                motor.GerenciadorSom.pararMusica();
                motor.GerenciadorSom.tocarEfeito("sons/gameover.wav");
            }
        }
    }

    public Jogador getJogador() { return this.jogador; }
    public ArrayList<Inimigo> getEnemies() { return this.enemies; }
    public ArrayList<Buffing> getBuffs() { return this.buffs; }
    public ArrayList<Tiro> getBulletsJogador() { return this.motorTiros.getTirosJogador(); }
    public ArrayList<Tiro> getBulletsInimigo() { return this.motorTiros.getTirosInimigos(); }
    public boolean isGameOver() { return this.gameOver; }
    public Score getScore() { return this.score; }
    public Boss getBoss() { return this.boss; }
}