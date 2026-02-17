package com.nuketree3.example.gamelifever2;

public class Cell {
    private int xPosition;
    private int yPosition;

    private boolean isAlive;

    public Cell(int xPosition, int yPosition) {
        this.xPosition = xPosition;
        this.yPosition = yPosition;
    }

    public Cell(int xPosition, int yPosition, boolean isAlive) {
        this.xPosition = xPosition;
        this.yPosition = yPosition;
    }

    public void setAlive(boolean alive) {
        isAlive = alive;
    }

    public boolean isAlive() {
        return isAlive;
    }

    public int getXPosition() {
        return xPosition;
    }

    public int getYPosition() {
        return yPosition;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Cell cell) {
            return cell.xPosition == xPosition && cell.yPosition == yPosition;
        }
        return false;
    }
}
