package com.jeu.lightsout.service;

import org.springframework.stereotype.Service;
import java.util.Random;

@Service
public class GameService {
    private int size = 5; // حجم الشبكة 5x5
    private boolean[][] grid;

    public void initGame(int level) {
        // تحديد الحجم بناء على المستوى (المتطلب الوظيفي 2)
        if (level == 1) this.size = 3;
        else if (level == 2) this.size = 5;
        else this.size = 7;

        this.grid = new boolean[size][size];
        generateRandomSolvableGrid();
    }

    // منطق قلب الضوء وجيرانه
    public void makeMove(int row, int col) {
        toggle(row, col);       // المربع نفسه
        toggle(row - 1, col);   // فوق
        toggle(row + 1, col);   // تحت
        toggle(row, col - 1);   // يسار
        toggle(row, col + 1);   // يمين
    }

    private void toggle(int r, int c) {
        if (r >= 0 && r < size && c >= 0 && c < size) {
            grid[r][c] = !grid[r][c];
        }
    }

    public boolean isWon() {
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (grid[r][c]) return false; // إذا وجدنا ضوءاً واحداً مشتعلاً لم نفز بعد
            }
        }
        return true;
    }

    private void generateRandomSolvableGrid() {
        Random rand = new Random();
        // نقوم بحركات عشوائية لضمان أن اللعبة قابلة للحل
        for (int i = 0; i < size * size; i++) {
            makeMove(rand.nextInt(size), rand.nextInt(size));
        }
    }

    // Getters
    public boolean[][] getGrid() { return grid; }
    public int getSize() { return size; }
}