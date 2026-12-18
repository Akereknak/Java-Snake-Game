package SnakeGame;


import java.util.LinkedList;

public class Snake {
    LinkedList<Position> positions = new LinkedList<>();
    private Direction direction;
    private int growthToSpare = 0;

    public Snake() {
        positions.addFirst(new Position(10.5, 9.5));
        positions.addFirst(new Position(11.5, 9.5));
        positions.addFirst(new Position(12.5, 9.5));
        positions.addFirst(new Position(13.5, 9.5));
        positions.addFirst(new Position(14.5, 9.5));
        this.direction = Direction.RIGHT;
    }

    // growthToSpare is for the MANGO.
    public int getGrowthToSpare() {
        return growthToSpare;
    }

    public void setGrowthToSpare(int growthToSpare) {
        this.growthToSpare = growthToSpare;
    }

    public void drawSnake() {
        Position head = positions.getFirst();
        Position tail = positions.getLast();
        Position prev = head;

        for (Position position : positions) {
            if (position == head) {
                StdDraw.setPenColor(StdDraw.YELLOW);
                StdDraw.filledCircle(position.getX(), position.getY(), 0.4);

                // Luckily for the head, since that is with the direction, we can use the direction for the orientation for the eyes.
                StdDraw.setPenColor(StdDraw.BLACK);
                if (Direction.RIGHT == direction) {
                    StdDraw.filledCircle(position.getX() + 0.2, position.getY() + 0.105, 0.05);
                    StdDraw.filledCircle(position.getX() + 0.2, position.getY() - 0.105, 0.05);
                } else if (Direction.LEFT == direction) {
                    StdDraw.filledCircle(position.getX() - 0.2, position.getY() + 0.105, 0.05);
                    StdDraw.filledCircle(position.getX() - 0.2, position.getY() - 0.105, 0.05);
                } else if (Direction.UP == direction) {
                    StdDraw.filledCircle(position.getX() + 0.105, position.getY() + 0.2, 0.05);
                    StdDraw.filledCircle(position.getX() - 0.105, position.getY() + 0.2, 0.05);
                }
                else if (Direction.DOWN == direction) {
                    StdDraw.filledCircle(position.getX() + 0.105, position.getY() - 0.2, 0.05);
                    StdDraw.filledCircle(position.getX() - 0.105, position.getY() - 0.2, 0.05);
                }

                StdDraw.setPenColor(StdDraw.PURPLE);

            } else if (position == tail) {
                double avgX = (prev.getX() + position.getX())/ 2.0;
                double avgY = (prev.getY() + position.getY())/ 2.0;
                // for the tail we cannot use the direction like the head, the average values will change realtive to the tail, depending on where the prev is, so we can use that.
                if (position.getX() < avgX) {
                    StdDraw.filledPolygon(new double[] {position.getX(), prev.getX()-0.4, prev.getX()-0.4}, new double[] {position.getY(), prev.getY() + 0.4, prev.getY() - 0.4});
                } else if (position.getX() > avgX) {
                    StdDraw.filledPolygon(new double[] {position.getX(), prev.getX()+0.4, prev.getX()+0.4}, new double[] {position.getY(), prev.getY() + 0.4, prev.getY() - 0.4});
                } else if (position.getY() < avgY) {
                    StdDraw.filledPolygon(new double[] {position.getX(), prev.getX()-0.4, prev.getX()+0.4}, new double[] {position.getY(), prev.getY() - 0.4, prev.getY() - 0.4});
                } else if (position.getY() > avgY) {
                    StdDraw.filledPolygon(new double[] {position.getX(), prev.getX()-0.4, prev.getX()+0.4}, new double[] {position.getY(), prev.getY() + 0.4, prev.getY() + 0.4});
                }
            } else {
                StdDraw.filledRectangle(position.getX(), position.getY(), 0.4, 0.4);
                double avgX = (prev.getX() + position.getX())/ 2.0;
                double avgY = (prev.getY() + position.getY())/ 2.0;
                StdDraw.filledRectangle(avgX, avgY, 0.4, 0.4); // Finding the average between the prev and current gives the center of those two rectangles, so from there a square can be drawn.
                prev = position;
            }
        }

        StdDraw.resetPenColor();
    }

    public void moveSnake(Position applePosition) {
        if (direction == Direction.RIGHT) {
            positions.addFirst(new Position(positions.getFirst().getX() + 1, positions.getFirst().getY()));
            if (!isAppleEaten(applePosition)) {
                if (growthToSpare == 0) positions.removeLast();
                else growthToSpare--;
            }
        } else if (direction == Direction.LEFT) {
            positions.addFirst(new Position(positions.getFirst().getX() - 1, positions.getFirst().getY()));
            if (!isAppleEaten(applePosition)) {
                if (growthToSpare == 0) positions.removeLast();
                else growthToSpare--;
            }
        } else if (direction == Direction.UP) {
            positions.addFirst(new Position(positions.getFirst().getX(), positions.getFirst().getY() + 1));
            if (!isAppleEaten(applePosition)) {
                if (growthToSpare == 0) positions.removeLast();
                else growthToSpare--;
            }
        } else {
            positions.addFirst(new Position(positions.getFirst().getX(), positions.getFirst().getY() - 1));
            if (!isAppleEaten(applePosition)) {
                if (growthToSpare == 0) positions.removeLast();
                else growthToSpare--;
            }
        }
    }

    // checks that the snake doesn't go back on itself.
    public void changeDirection(Direction newDirection) {
        if (newDirection == Direction.UP && direction != Direction.DOWN) {
            direction = Direction.UP;
        } else if (newDirection == Direction.DOWN && direction != Direction.UP) {
            direction = Direction.DOWN;
        } else if (newDirection == Direction.RIGHT && direction != Direction.LEFT) {
            direction = Direction.RIGHT;
        } else if (newDirection == Direction.LEFT && direction != Direction.RIGHT) {
            direction = Direction.LEFT;
        }
    }

    public boolean isAppleEaten(Position applePosition) {
        if (positions.getFirst().getX() == applePosition.getX() && positions.getFirst().getY() == applePosition.getY()) return true;
        else return false;
    }

    public boolean endGame(){
        boolean isGameOver = true;

        Position head = positions.getFirst();

        for (Position position : positions) { // after first iteration isGameOver gets switched to false
            if (head.getX() == position.getX() && head.getY() == position.getY()) {           // and only switched over if the head is somewhere in the body
                isGameOver = !isGameOver;     // and it should work since the head cannot be at multible places in the body at once.
            }                                 //  so it would only switch over once
        }

        if(isGameOver) return true;

        if (head.getX() < 0 || head.getX() > 30 || head.getY() < 0 || head.getY() > 20) return true;

        return false;
    }
}
