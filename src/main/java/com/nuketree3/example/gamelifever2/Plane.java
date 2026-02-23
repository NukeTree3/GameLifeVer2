package com.nuketree3.example.gamelifever2;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class Plane {

    private int x;
    private int y;
    private IntegerProperty iteration;

    private int[][] place;

    private final List<Cell> cells;

    private volatile boolean isRun;
    private volatile boolean isPaused;
    private final Object pauseLock = new Object();

    public Plane(int x, int y) {
        this.x = x;
        this.y = y;
        place = new int[x][y];
        cells = Collections.synchronizedList(new ArrayList<>());
        isRun = true;
        isPaused = false;
        iteration = new SimpleIntegerProperty(0);
    }

    public void start() throws InterruptedException {
        getStartConfigurationForCell();
        checkStartAlivePosition();
        while (isRun){
            synchronized (pauseLock) {
                while (isPaused) {
                    pauseLock.wait();
                }
            }
            update();
            iteration.set(iteration.get() + 1);
            TimeUnit.MILLISECONDS.sleep(300);
        }
    }

    public void pause() throws InterruptedException {
        isPaused = true;
    }

    public void stop() throws InterruptedException {
        isRun = false;
        resume();
    }

    public void resume() throws InterruptedException {
        synchronized (pauseLock) {
            isPaused = false;
            pauseLock.notifyAll();
        }
    }

    public void checkStartAlivePosition() {
        for (int i = 0; i < x; i++) {
            for (int j = 0; j < y; j++) {
                if (place[i][j] == 1) {
                    Cell cell = new Cell(i, j, true);
                    if (!cells.contains(cell)) {
                        cells.add(cell);
                    }
                }
                for (int k = -1; k < 2; k++) {
                    for (int l = -1; l < 2; l++) {
                        if (i + k > - 1 && i + k < x && j + l > -1 && j + l < y) {
                            Cell cell = new Cell(i, j, place[i][j] == 1);
                            if (!cells.contains(cell)) {
                                cells.add(cell);
                            }
                        } else {
                            int tempX = i + k;
                            int tempY = j + l;

                            if (tempX == -1){
                                tempX = x - 1;
                            }
                            if (tempX == x) {
                                tempX = 0;
                            }

                            if (tempY == - 1) {
                                tempY = y - 1;
                            }
                            if (tempY == y) {
                                tempY = 0;
                            }
                            Cell cell = new Cell(i, j, place[tempX][tempY] == 1);
                            if (!cells.contains(cell)) {
                                cells.add(cell);
                            }
                        }
                    }
                }
            }
        }
    }

    public void update() {
        List<Cell> cellsForDel = new ArrayList<>();
        for (Cell cell : cells) {
            if (cell.isAlive()) {
                if(getCountAliveCellAround(cell) > 3){
                    cell.setAlive(false);
                }
                else if(getCountAliveCellAround(cell) < 2){
                    cell.setAlive(false);
                }
            }else {
                if(getCountAliveCellAround(cell) == 0){
                    cellsForDel.add(cell);
                }else if(getCountAliveCellAround(cell) == 3){
                    cell.setAlive(true);
                }
            }
        }

        cells.removeAll(cellsForDel);

        rewriteCell();
    }

    public void rewriteCell(){
        place = new int[x][y];
        for (Cell cell : cells) {
            if (cell.isAlive()) {
                place[cell.getXPosition()][cell.getYPosition()] = 1;
            }
        }
    }

    public int getCountAliveCellAround(Cell cell) {
        int count = 0;
        for (int k = -1; k < 2; k++) {
            for (int l = -1; l < 2; l++) {
                if(k == 0 && l == 0){
                    continue;
                }
                if (cell.getXPosition() + k > -1 && cell.getXPosition() + k < x && cell.getYPosition() + l > -1 && cell.getYPosition() + l < y) {
                    if(place[cell.getXPosition() + k][cell.getYPosition() + l] == 1){
                        count++;
                    }
                } else {
                    int tempX = cell.getXPosition() + k;
                    int tempY =  cell.getYPosition() + l;

                    if (tempX == -1) {
                        tempX = x - 1;
                    }
                    if (tempX == x) {
                        tempX = 0;
                    }

                    if (tempY == -1) {
                        tempY = y - 1;
                    }
                    if (tempY == y) {
                        tempY = 0;
                    }
                    if(place[tempX][tempY] == 1){
                        count++;
                    }
                }
            }
        }
        return count;
    }


    public void getStartConfigurationForCell(){
        Random random = new Random();
        for (int i = 0; i < x; i++) {
            for (int j = 0; j < y; j++) {
                place[i][j] = random.nextInt(2);
            }
        }
    }

    public List<Cell> getCells() {
        return new ArrayList<>(cells);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public IntegerProperty getIntegerProperty() {
        return iteration;
    }
}
