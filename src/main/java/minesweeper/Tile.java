package minesweeper;

import processing.core.PConstants;
import processing.core.PFont;
import processing.core.PImage;

import java.util.ArrayList;
import java.util.List;

public class Tile {

    private boolean revealed;
    private boolean toBeRevealed;

    /**
     * 0 - not exploding
     * 1 - to be exploded
     * 2 - exploding
     */
    private int toBeExploded = 0;
    private int x;
    private int y;

    private Mine mine;

    public int adjacentMines = 0;
    private boolean flagged = false;

    public Tile(int x, int y) {
        this.x = x;
        this.y = y;
        this.revealed = false;
    }

    public void draw(App app) {
        PImage tile = app.getSprite("tile1");
        if (revealed) {
            tile = app.getSprite("tile");
        } else if (app.mouseX >= x*App.CELLSIZE && app.mouseX < (x+1)*App.CELLSIZE &&
                app.mouseY >= y*App.CELLSIZE+App.TOPBAR && app.mouseY < (y+1)*App.CELLSIZE+App.TOPBAR) {
            if (app.mousePressed && app.mouseButton == PConstants.LEFT) {
                tile = app.getSprite("tile");
            } else {
                tile = app.getSprite("tile2");
            }
        }

        if (hasMine() && app.isGameEnd()) {
            tile = mine.getSprite(app);
            if (app.frameCount % 3 == 0) {
                mine.tick();
            }
        }

        app.image(tile, x*App.CELLSIZE, y*App.CELLSIZE+App.TOPBAR);
        if (this.toBeRevealed) {
            this.reveal();
        } else if (!this.revealed && this.hasAdjacentEmptyTile(app)/* && app.frameCount % 4 == 0*/) {
            this.toBeRevealed = true;
        }

        if (app.frameCount % 3 == 0) {
            if (toBeExploded > 1) {
                if (this.hasMine()) {
                    this.mine.incrementMineAnimation();
                    this.mine.explode();
                }
            } else if (this.hasAdjacentToBeExploded(app)) {
                this.toBeExploded += 1;
            }
        }

        if (flagged) {
            if (this.isRevealed()) {
                this.flagged = false;
            } else {
                app.image(app.getSprite("flag"), x * App.CELLSIZE, y * App.CELLSIZE + App.TOPBAR);
            }
        }

        if (adjacentMines > 0) {
            app.textSize(20);
            app.fill(App.mineCountColour[adjacentMines][0], App.mineCountColour[adjacentMines][1], App.mineCountColour[adjacentMines][2]);
            app.text(String.valueOf(adjacentMines), x*App.CELLSIZE+10, y*App.CELLSIZE+App.TOPBAR+25);
        }
    }

    public boolean hasMine() {
        return this.mine != null;
    }

    public Mine plantMine() {
        this.mine = new Mine();
        return this.mine;
    }

    public void reveal() {
        this.revealed = true;
    }

    public boolean isFlagged() {
        return this.flagged;
    }

    public void flag() {
        this.flagged = !this.flagged;
    }

    public void startExplosionCascade() {
        this.toBeExploded = 2;
    }

    public boolean isRevealed() {
        return this.revealed;
    }

    public List<Tile> getAdjacentTiles(App app) {
        ArrayList<Tile> result = new ArrayList<>();
        if (x+1 < app.getBoard()[y].length) {
            result.add(app.getBoard()[y][x+1]);
        }
        if (y+1 < app.getBoard().length && x+1 < app.getBoard()[y].length) {
            result.add(app.getBoard()[y+1][x+1]);
        }
        if (y-1 >= 0 && x+1 < app.getBoard()[y].length) {
            result.add(app.getBoard()[y-1][x+1]);
        }
        if (y+1 < app.getBoard().length) {
            result.add(app.getBoard()[y+1][x]);
        }
        if (y-1 >= 0) {
            result.add(app.getBoard()[y-1][x]);
        }
        if (x-1 >= 0) {
            result.add(app.getBoard()[y][x-1]);
        }
        if (x-1 >= 0 && y+1 < app.getBoard().length) {
            result.add(app.getBoard()[y+1][x-1]);
        }
        if (x-1 >= 0 && y-1 >= 0) {
            result.add(app.getBoard()[y-1][x-1]);
        }
        return result;
    }

    public boolean hasAdjacentEmptyTile(App app) {
        if (this.hasMine()) return false;
        for (Tile t : getAdjacentTiles(app)) {
            if (t.revealed && t.countAdjacentMines(app) == 0) { //you also need to ensure the cell has no adjacent mines here
                return true;
            }
        }
        return false;
    }

    public boolean hasAdjacentToBeExploded(App app) {
        for (Tile t : getAdjacentTiles(app)) {
            if (t.toBeExploded > 1) { //you also need to ensure the cell has no adjacent mines here
                return true;
            }
        }
        return false;
    }

    public int countAdjacentMines(App app) {
        if (this.hasMine()) return -1;
        adjacentMines = 0;
        for (Tile t : this.getAdjacentTiles(app)) {
            if (t.hasMine()) {
                adjacentMines += 1;
            }
        }
        return adjacentMines;
    }
}
