package cauana;
import robocode.*;
import java.awt.Color;

//radar alerta sempre,
//mira com boa potência,
//movimentação em zig-zag para evitar os tiros adversários, 
//correção automática ao bater em paredes

public class Cauana extends Robot {

    private boolean movingForward = true;

    public void run() {

        setColors(Color.black, Color.black, Color.black);

        // radar sempre girando para encontrar inimigos
        while (true) {
            turnGunRight(360);
            movimentacaoEvasiva();
        }
    }

    // movimento em zig-zag para atrapalhar mira do oponente	
    private void movimentacaoEvasiva() {
        if (movingForward) {
            ahead(100);
            turnRight(20);
        } else {
            back(100);
            turnLeft(20);
        }
    }

    // quando achar um robô 
    public void onScannedRobot(ScannedRobotEvent e) {

        double distancia = e.getDistance();
        double energiaInimigo = e.getEnergy();

        // potência de tiro 
        double power;
        if (distancia < 150) {
            power = 3;
        } else if (distancia < 300) {
            power = 2;
        } else {
            power = 1;
        }

        // evita que gaste energia se o inimigo estiver quase morto
        if (energiaInimigo < 20) {
            power = 1.5;
        }

        fire(power);

        // tenta manter radar alinhado no inimigo
        turnGunRight(normalizeBearing(getHeading() - getGunHeading() + e.getBearing()));
    }

    // quando leva um tiro
    public void onHitByBullet(HitByBulletEvent e) {

        // troca direção para atrapalhar mira
        movingForward = !movingForward;

        // dá uma evasão
        turnRight(30);
        ahead(40);
    }

    // se bater na parede
    public void onHitWall(HitWallEvent e) {

        // dá ré e gira para sair do canto que está
        back(50);
        turnRight(60);
        movingForward = true;
    }

    // faz ajuste de ângulos
    private double normalizeBearing(double angulo) {
        while (angulo > 180) angulo -= 360;
        while (angulo < -180) angulo += 360;
        return angulo;
    }
}