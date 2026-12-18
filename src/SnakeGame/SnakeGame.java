package SnakeGame;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.Random;

public class SnakeGame {
    private static PowerUp[][] powerUps = new PowerUp[30][20];
    private static final int PAUSE_INTERVAL = 95; // it might be a bit fast for a newbie.
    private static boolean isGameOver; // made this and below static, so I can use it in the bomb method.
    private static boolean bombText = false;

    public static void main(String[] args) {
        StdDraw.setCanvasSize(900, 600);
        StdDraw.setXscale(0, 30); // with this length and width of a cell is 1. makes it easy.
        StdDraw.setYscale(0, 20);

        StdDraw.enableDoubleBuffering();

        StdAudio.play(new double[4410]); // this initializes the Audio, so there is not gonna be a lack after eating the first apple.

        // main game loop
        while (true) {
            Snake snake = new Snake();

            Position applePosition = appleSpawn(snake);

            isGameOver = snake.endGame();
            bombText = false;
            powerUps = new PowerUp[30][20];

            while (!isGameOver) {
                StdDraw.clear();
                drawGrid();

                snake.drawSnake();
                drawApple(applePosition);

                powerUpSpawn(snake, applePosition);
                drawpowerUp();

                StdDraw.show();

                StdDraw.pause(PAUSE_INTERVAL);    // I broke the pause up to two chunks and put
                checkForPressedKey(snake); // checks in between, to make it more responsive
                StdDraw.pause(PAUSE_INTERVAL);     // and it actually works really well, even if you tap quickly, it changes direction.
                checkForPressedKey(snake);


                snake.moveSnake(applePosition);
                if (snake.isAppleEaten(applePosition)) {
                    StdAudio.playInBackground("eatApple.wav");
                    applePosition = appleSpawn(snake);
                }

                isGameOver = snake.endGame();

                powerUpCollision(snake);

            }

            endAnimaiton(snake);

            while (!isRestartClicked()) {
                StdDraw.pause(20);
            }
            while (StdDraw.isMousePressed()) {
                StdDraw.pause(20);
            } // First starts the game when the mouse gets up, then no powerup gets placed in the new game.
        }

    }




    public static void drawGrid() {

        // draws the checkered pattern.
        for (int i = 0; i < 30 ; i++) {
            for (int j = 0; j < 20; j++) {
                if ((i + j) % 2 == 0) {
                    StdDraw.setPenColor(251, 192, 78);
                    StdDraw.filledSquare(i+0.5, j+0.5, 0.5);
                } else {
                    StdDraw.setPenColor(252, 177, 80);
                    StdDraw.filledSquare(i+0.5, j+0.5, 0.5);
                }
            }
        }

        StdDraw.resetPenColor();
    }

    public static void checkForPressedKey(Snake snake) {
        if (StdDraw.isKeyPressed(KeyEvent.VK_UP)) {
            snake.changeDirection(Direction.UP);
        } else if (StdDraw.isKeyPressed(KeyEvent.VK_DOWN)) {
            snake.changeDirection(Direction.DOWN);
        } else if (StdDraw.isKeyPressed(KeyEvent.VK_RIGHT)) {
            snake.changeDirection(Direction.RIGHT);
        } else if (StdDraw.isKeyPressed(KeyEvent.VK_LEFT)) {
            snake.changeDirection(Direction.LEFT);
        }
    }

    // Gives the position of the Apple. Picks one randmom, and if it's on top of the snake or powerUp it picks a new one.
    public static Position appleSpawn(Snake snake) {
        Random random = new Random();
        double col = random.nextInt(30) + 0.5;
        double row = random.nextInt(20) + 0.5;

        Position applePosition = new Position(col, row);
        boolean inSnake = false;
        boolean inPowerUp = false; // it could also spawn inside a powerUp.
        for (Position position : snake.positions) {
            if (position.getX() == applePosition.getX() && position.getY() == applePosition.getY()) {
                inSnake = true;
                break;
            }
        }
        for (int i = 0; i < 30; i++) {
            for (int j = 0; j < 20; j++) {
                if (powerUps[i][j] != null &&  i == col - 0.5 && j == row - 0.5){
                    inPowerUp = true;
                    break;
                }
            }
        }

        while (inSnake || inPowerUp) {
            col = random.nextInt(30) + 0.5;
            row = random.nextInt(20) + 0.5;

            applePosition = new Position(col, row);
            inSnake = false;
            inPowerUp = false;

            for (Position position : snake.positions) {
                if (position.getX() == applePosition.getX() && position.getY() == applePosition.getY()) {
                    inSnake = true;
                    break;
                }
            }

            for (int i = 0; i < 30; i++) {
                for (int j = 0; j < 20; j++) {
                    if (powerUps[i][j] != null &&  i == col - 0.5 && j == row - 0.5){
                        inPowerUp = true;
                        break;
                    }
                }
            }

        }
        return applePosition;
    }

    public static void drawApple(Position applePosition) {
        StdDraw.setPenColor(StdDraw.RED);
        StdDraw.filledCircle(applePosition.getX(), applePosition.getY(), 0.4);

        StdDraw.setPenColor(129, 61, 61);
        StdDraw.setPenRadius(0.005);
        StdDraw.line(applePosition.getX(), applePosition.getY() + 0.1, applePosition.getX(), applePosition.getY() + 0.42);
        StdDraw.setPenColor(53, 214, 120);
        StdDraw.filledEllipse(applePosition.getX() + 0.15, applePosition.getY() + 0.42, 0.15, 0.05);

        StdDraw.resetPenColor();
        StdDraw.resetPenRadius();

        StdDraw.show();
    }

    // this method just detects the mouse click and puts a PowerUp in the PowerUp array, the method below draws.
    public static void powerUpSpawn(Snake snake, Position applePosition) {
        boolean isOverLapping = false;
        Random random = new Random();

        if (StdDraw.isMousePressed()) {
            int x = (int) Math.floor(StdDraw.mouseX()); //cast to int so i can index into the powerUp array
            int y = (int) Math.floor(StdDraw.mouseY());

            for (Position snakePosition : snake.positions) {
                if (snakePosition.getX() == x + 0.5 && snakePosition.getY() == y + 0.5){
                    isOverLapping = true;
                    break;
                }
            }

            if (applePosition.getX() == x + 0.5 && applePosition.getY() == y + 0.5) isOverLapping = true;

            if (!isOverLapping && powerUps[x][y] == null) {
                powerUps[x][y] = PowerUp.values()[random.nextInt(PowerUp.values().length)];
            }
        }
    }

    // Works by looking through the entire powerup array, and drawing
    public static void drawpowerUp() {
        for (int i = 0; i < 30; i++) {
            for (int j = 0; j < 20; j++) {
                if (powerUps[i][j] == PowerUp.MANGO) {
                    StdDraw.setPenColor(243, 77, 0);
                    StdDraw.filledCircle(i + 0.5, j + 0.5, 0.3);
                    StdDraw.setPenColor(StdDraw.WHITE);
                    StdDraw.text(i + 0.5, j + 0.45, "M");
                    StdDraw.resetPenColor();

                } else if (powerUps[i][j] == PowerUp.PEAR) {
                    StdDraw.setPenColor(46, 183, 92);
                    StdDraw.filledCircle(i + 0.5, j + 0.5, 0.3);
                    StdDraw.setPenColor(StdDraw.WHITE);
                    StdDraw.text(i + 0.5, j + 0.45, "P");
                    StdDraw.resetPenColor();

                } else if (powerUps[i][j] == PowerUp.BOMB) {
                    StdDraw.setPenColor(24, 58, 35);
                    StdDraw.filledCircle(i + 0.5, j + 0.5, 0.3);
                    StdDraw.setPenColor(StdDraw.WHITE);
                    StdDraw.text(i + 0.5, j + 0.45, "B");
                    StdDraw.resetPenColor();
                }
            }
        }
    }

    public static void powerUpCollision(Snake snake) {
        Position head = snake.positions.getFirst();
        for (int i = 0; i < 30; i++) {
            for (int j = 0; j < 20; j++) {
                if (powerUps[i][j] != null && head.getX() - 0.5 == i && head.getY() - 0.5 == j) {

                    if (powerUps[i][j] == PowerUp.BOMB) {
                        isGameOver = true;
                        bombText = true;

                    } else if (powerUps[i][j] == PowerUp.PEAR) {
                        if (snake.positions.size() != 1) {
                            snake.positions.removeLast();
                            powerUps[i][j] = null;
                        }

                    } else { // already has checked that cell is not null, so it must be MANGO
                        snake.setGrowthToSpare(snake.getGrowthToSpare() + 2);
                        powerUps[i][j] = null;
                    }
                }
            }
        }
    }

    public static void endAnimaiton(Snake snake) {
        StdDraw.setPenColor(42, 36, 46);
        StdDraw.filledRectangle(15, 10, 15, 10);
        StdDraw.resetPenColor();

        int apples = snake.positions.size() - 5;
        StdDraw.setTitle("Game Over (Snake length: " + snake.positions.size() + ")");

        StdDraw.setPenColor(247, 114, 112);

        if (bombText) { // bombText is static.
            StdDraw.setFont(new Font("Font.MONOSPACED", Font.ITALIC, 100));
            StdDraw.text(15, 14.3, "BOOOMMM!!!!!");
        }

        StdDraw.setFont(new Font("Font.MONOSPACED", Font.ITALIC, 80));
        StdDraw.text(15, 11.7, "Game Over");

        StdDraw.setPenColor(StdDraw.WHITE);
        StdDraw.setFont(new Font("Font.MONOSPACED", Font.ITALIC, 36));
        if (apples == 1) {
            StdDraw.text(15, 10, "You Ate " + apples + " apple");
        } else {
            StdDraw.text(15, 10, "You Ate " + apples + " apples");
        }


        if (apples < 0) {
            StdDraw.setFont(new Font("Font.MONOSPACED", Font.ITALIC, 20));
            StdDraw.text(15, 9, "Go see a Doctor");
        } else if (apples < 10) {
            StdDraw.setFont(new Font("Font.MONOSPACED", Font.ITALIC, 20));
            StdDraw.text(15, 9, "That's pretty shit 💩");
        } else if (apples < 25) {
            StdDraw.setFont(new Font("Font.MONOSPACED", Font.ITALIC, 20));
            StdDraw.text(15, 9, "Not bad 😏");
        } else {
            StdDraw.setFont(new Font("Font.MONOSPACED", Font.ITALIC, 20));
            StdDraw.text(15, 9, "Wow that's REALLY good 😍");
        }

        StdDraw.setPenColor(StdDraw.YELLOW);
        StdDraw.filledRectangle(15, 6, 4, 1);

        StdDraw.setPenColor(StdDraw.BLACK);
        StdDraw.text(15, 6, "Restart");

        StdDraw.resetFont();

        StdDraw.show();
    }

    public static boolean isRestartClicked() {
        return StdDraw.isMousePressed()
             && StdDraw.mouseX() >= 11
             && StdDraw.mouseX() <= 19
             && StdDraw.mouseY() >= 5
             && StdDraw.mouseY() <= 7;
    }


}
