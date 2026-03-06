package minesweeper;

import processing.core.PApplet;
import processing.core.PConstants;
import processing.core.PImage;
import processing.data.JSONArray;
import processing.data.JSONObject;
import processing.event.KeyEvent;
import processing.event.MouseEvent;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import java.io.*;
import java.util.*;
import java.util.List;

public class App extends PApplet {

    public static final int CELLSIZE = 32; //8;
    public static final int CELLHEIGHT = 32;

    public static final int CELLAVG = 32;
    public static final int TOPBAR = 64;
    public static int WIDTH = 864; //CELLSIZE*BOARD_WIDTH;
    public static int HEIGHT = 640; //BOARD_HEIGHT*CELLSIZE+TOPBAR;
    public static final int BOARD_WIDTH = WIDTH/CELLSIZE;
    public static final int BOARD_HEIGHT = 20;

    public static final int FPS = 30;

    public String configPath;

    public static Random random = new Random();
	
	// Feel free to add any additional methods or attributes you want. Please put classes in different files.

    public App() {
        this.configPath = "config.json";
    }

    /**
     * Initialise the setting of the window size.
     */
	@Override
    public void settings() {
        size(WIDTH, HEIGHT);
    }

    private Tile[][] board;
    private int time = 0;
    private int gameStatus = 0;
    private HashMap<String, PImage> sprites = new HashMap<>();

    private List<Mine> mines;
    private int mineAnimationSeq = 0;

    private static int mineCount = 100;

    public PImage getSprite(String s) {
        PImage result = sprites.get(s);
        if (result == null) {
            try {
				// the image is loaded from relative path: "src/main/resources/minesweeper/..."
				result = loadImage(URLDecoder.decode(this.getClass().getResource(s+".png").getPath(), StandardCharsets.UTF_8.name()));
			} catch (UnsupportedEncodingException e) {
				throw new RuntimeException(e);
			}
            sprites.put(s, result);
        }
        return result;
    }

    public Tile[][] getBoard() {
        return this.board;
    }

    public boolean isGameEnd() {
        return this.gameStatus == 1;
    }

    public static int[][] mineCountColour = new int[][] {
            {0,0,0}, // 0 is not shown
            {0,0,255},
            {0,133,0},
            {255,0,0},
            {0,0,132},
            {132,0,0},
            {0,132,132},
            {132,0,132},
            {32,32,32}
    };

    /**
     * Load all resources such as images. Initialise the elements such as the player and map elements.
     */
	@Override
    public void setup() {
        frameRate(FPS);
		//See PApplet javadoc:
		//loadJSONObject(configPath)
		//loadImage(this.getClass().getResource(filename).getPath().replace("%20", " "));
        this.time = 0;
        this.gameStatus = 0;
        this.mineAnimationSeq = 0;
        this.mines = new ArrayList<>();

        String[] sprites = new String[] {
                "tile1",
                "tile2",
                "flag",
                "tile"
        };
        for (int i = 0; i < sprites.length; i++) {
            getSprite(sprites[i]);
        }
        for (int i = 0; i < 10; i++) {
            getSprite("mine"+String.valueOf(i));
        }

        //create attributes for data storage, eg board
        this.board = new Tile[(HEIGHT-TOPBAR)/CELLSIZE][WIDTH/CELLSIZE];

        ArrayList<Tile> allTiles = new ArrayList<>();
        for (int i = 0; i < this.board.length; i++) {
            for (int i2 = 0; i2 < this.board[i].length; i2++) {
                Tile t = new Tile(i2, i);
                this.board[i][i2] = t;
                allTiles.add(t);
            }
        }

        for (int i = 0; i < mineCount; i++) {
            int rand = random.nextInt(allTiles.size());
            while (allTiles.get(rand).hasMine()) {
                rand += 1;
                if (rand >= allTiles.size()) {
                    rand = 0;
                }
            }
            Tile m = allTiles.get(rand);
            Mine mine = m.plantMine();
            this.mines.add(mine);
        }
    }

    /**
     * Receive key pressed signal from the keyboard.
     */
	@Override
    public void keyPressed(KeyEvent event){
        System.out.println(event.getKeyCode());
        if (event.getKeyCode() == 82) {
            this.setup();
        }
    }

    /**
     * Receive key released signal from the keyboard.
     */
	@Override
    public void keyReleased(){
        
    }

    @Override
    public void mousePressed(MouseEvent e) {

    }

    @Override
    public void mouseReleased(MouseEvent e) {
        //set tile status to revealed
        int mouseX = e.getX();
        int mouseY = e.getY()-App.TOPBAR;
        if (mouseX >= 0 && mouseX < WIDTH && mouseY >= 0 && mouseY < HEIGHT) {
            Tile t = board[mouseY/App.CELLSIZE][mouseX/App.CELLSIZE];
            if (e.getButton() == PConstants.LEFT) {
                if (t.isFlagged()) return;
                t.reveal();
                if (t.hasMine()) {
                    this.gameStatus = 1;
                    t.startExplosionCascade();
                }
            } else {
                t.flag();
            }
        }
    }

    /**
     * Draw all elements in the game by current frame.
     */
	@Override
    public void draw() {
        //draw game board
        background(200,200,200);
        int nonRevealedNonMines = 0;
        for (int i = 0; i < this.board.length; i++) {
            for (int i2 = 0; i2 < this.board[i].length; i2++) {
                this.board[i][i2].draw(this);
                if (!this.board[i][i2].isRevealed() && !this.board[i][i2].hasMine()) {
                    nonRevealedNonMines += 1;
                }
            }
        }

        if (this.isGameEnd()) {
            textSize(30);
            fill(0);
            text("You lost!", 150, App.TOPBAR-10);
            //Alternative way to trigger explosion cascade:
            /*if (mineAnimationSeq < this.mines.size() && frameCount % 3 == 0) {
                Mine mine = this.mines.get(mineAnimationSeq);
                mine.explode();
                mineAnimationSeq += 1;
            }*/
        } else if (nonRevealedNonMines == 0) {
            textSize(30);
            fill(0);
            text("You win!", 150, App.TOPBAR-10);
        } else {
            if (frameCount % App.FPS == 0) {
                this.time += 1;
            }
        }
        textSize(30);
        fill(0);
        text("Time: "+this.time, WIDTH-200, App.TOPBAR-10);
    }


    public static void main(String[] args) {
        try {
            mineCount = Integer.parseInt(args[0]);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {}
        PApplet.main("minesweeper.App");
    }

}
