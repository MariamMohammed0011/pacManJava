import java.awt.*;
import java.awt.event.*;
import java.io.FileInputStream;
import java.util.HashSet;
import java.util.Random;
import javax.swing.*;

import javazoom.jl.player.Player;

public class PacMan extends JPanel implements ActionListener, KeyListener {

    class Block {
        int x;
        int y;
        int width;
        int height;
        Image image;
        int startX;
        int startY;
        char direction = 'U';
        int velocityX = 0;
        int velocityY = 0;

        // نوع الشبح: "blue","orange","pink","red" أو "" للباقي
        String type = "";

        Block(Image image, int x, int y, int width, int height) {
            this.image = image;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.startX = x;
            this.startY = y;
        }

        void updateDirection(char direction) {
            char prevDirection = this.direction;

            this.direction = direction;
            updateVelocity();
            this.x += this.velocityX;
            this.y += this.velocityY;
            for (Block wall : walls) {
                if (collision(this, wall)) {
                    this.x -= this.velocityX;
                    this.y -= this.velocityY;
                    this.direction = prevDirection;
                    updateVelocity();
                }
            }
        }

        void updateVelocity() {
            if (this.direction == 'U') {
                this.velocityX = 0;
                this.velocityY = -tileSize / 4;
            } else if (this.direction == 'D') {
                this.velocityX = 0;
                this.velocityY = tileSize / 4;
            } else if (this.direction == 'L') {
                this.velocityX = -tileSize / 4;
                this.velocityY = 0;
            } else if (this.direction == 'R') {
                this.velocityX = tileSize / 4;
                this.velocityY = 0;
            }
        }

        void reset() {
            this.x = this.startX;
            this.y = this.startY;
            // اترك direction وvelocity كما هو؛ سيتم تعيين direction خارجيًا إذا أردت
        }
    }

    private int rc = 21;
    private int cc = 19;
    private int tileSize = 32;
    private int boardWidth = cc * tileSize;
    private int boardHieght = rc * tileSize;

    private Image wallImage;
    private Image blueGhostImage;
    private Image orangeGhostImage;
    private Image pinkGhostImage;
    private Image redGhostImage;

    private Image pacmanUpImage;
    private Image pacmanDownImage;
    private Image pacmanLeftImage;
    private Image pacmanRightImage;

    // X = wall, O = skip, P = pac man, ' ' = food
    // Ghosts: b = blue, o = orange, p = pink, r = red
    private String[] tileMap = {
        "XXXXXXXXXXXXXXXXXXX",
        "X        X        X",
        "X XX XXX X XXX XX X",
        "X        B        X",
        "X XX X XXXXX X XX X",
        "X    X       X    X",
        "XXXX XXXX XXXX XXXX",
        "OOOX X       X XOOO",
        "XXXX X XXrXX X XXXX",
        "O       bpo       O",
        "XXXX X XXXXX X XXXX",
        "OOOX X       X XOOO",
        "XXXX X XXXXX X XXXX",
        "X        X        X",
        "X XX XXX X XXX XX X",
        "X  X     P     X  X",
        "XX X X XXXXX X X XX",
        "X    X   X   X    X",
        "X XXXXXX X XXXXXX X",
        "X        B        X",
        "XXXXXXXXXXXXXXXXXXX"
    };

    HashSet<Block> walls;
    HashSet<Block> foods;
    HashSet<Block> ghosts;
    HashSet<Block> bigFoods;

    Block pacman;
    Timer gameLoop;
    char[] directions = {'U','D','L','R'};
    Random random = new Random();

    int score = 0;
    int lives = 3;

    boolean powerMode = false;
    long powerModeTimer = 0;
    long powerDuration = 6000;

    boolean gameOver = false;

    PacMan() {
        setPreferredSize(new Dimension(boardWidth, boardHieght));
        setBackground(Color.BLACK);
        addKeyListener(this);
        setFocusable(true);

        // load images (تأكد أن الملفات في نفس المسار)
        wallImage = new ImageIcon(getClass().getResource("./wall.png")).getImage();
        blueGhostImage = new ImageIcon(getClass().getResource("./blueGhost.png")).getImage();
        orangeGhostImage = new ImageIcon(getClass().getResource("./orangeGhost.png")).getImage();
        pinkGhostImage = new ImageIcon(getClass().getResource("./pinkGhost.png")).getImage();
        redGhostImage = new ImageIcon(getClass().getResource("./redGhost.png")).getImage();

        pacmanUpImage = new ImageIcon(getClass().getResource("./pacmanUp.png")).getImage();
        pacmanDownImage = new ImageIcon(getClass().getResource("./pacmanDown.png")).getImage();
        pacmanLeftImage = new ImageIcon(getClass().getResource("./pacmanLeft.png")).getImage();
        pacmanRightImage = new ImageIcon(getClass().getResource("./pacmanRight.png")).getImage();

        loadMap();

        // أعطي اتجاه ابتدائي للأشباح (لا أغير لوجيك الحركة بعدها)
        for (Block ghost : ghosts) {
            char newDirection = directions[random.nextInt(4)];
            ghost.updateDirection(newDirection);
        }

        gameLoop = new Timer(50, this);
        gameLoop.start();

        // للمراجعة
        System.out.println("Walls: " + walls.size());
        System.out.println("Foods: " + foods.size());
        System.out.println("Ghosts: " + ghosts.size());
        System.out.println("BigFoods: " + bigFoods.size());
    }

    public void loadMap() {
        walls = new HashSet<Block>();
        foods = new HashSet<Block>();
        ghosts = new HashSet<Block>();
        bigFoods = new HashSet<Block>();

        for (int r = 0; r < rc; r++) {
            for (int c = 0; c < cc; c++) {
                String row = tileMap[r];
                char tileMapChar = row.charAt(c);
                int x = c * tileSize;
                int y = r * tileSize;

                if (tileMapChar == 'X') { // block wall
                    Block wall = new Block(wallImage, x, y, tileSize, tileSize);
                    walls.add(wall);
                } else if (tileMapChar == 'b') { // blue ghost
                    Block ghost = new Block(blueGhostImage, x, y, tileSize, tileSize);
                    ghost.type = "blue";
                    ghosts.add(ghost);
                } else if (tileMapChar == 'o') { // orange ghost
                    Block ghost = new Block(orangeGhostImage, x, y, tileSize, tileSize);
                    ghost.type = "orange";
                    ghosts.add(ghost);
                } else if (tileMapChar == 'p') { // pink ghost
                    Block ghost = new Block(pinkGhostImage, x, y, tileSize, tileSize);
                    ghost.type = "pink";
                    ghosts.add(ghost);
                } else if (tileMapChar == 'r') { // red ghost
                    Block ghost = new Block(redGhostImage, x, y, tileSize, tileSize);
                    ghost.type = "red";
                    ghosts.add(ghost);
                } else if (tileMapChar == 'P') { // pacman
                    pacman = new Block(pacmanRightImage, x, y, tileSize, tileSize);
                } else if (tileMapChar == ' ') { // food
                    Block food = new Block(null, x + 14, y + 14, 4, 4);
                    foods.add(food);
                } else if (tileMapChar == 'B') {  // Big Power Dot
                    Block bigFood = new Block(null, x + 8, y + 8, 16, 16);
                    bigFoods.add(bigFood);
                }
                // بقية الحالات (O الخ) تجاهلناها كما عندك
            }
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if (pacman != null && pacman.image != null)
            g.drawImage(pacman.image, pacman.x, pacman.y, pacman.width, pacman.height, null);

        for (Block ghost : ghosts) {
            if (ghost.image != null)
                g.drawImage(ghost.image, ghost.x, ghost.y, ghost.width, ghost.height, null);
        }

        for (Block wall : walls) {
            if (wall.image != null)
                g.drawImage(wall.image, wall.x, wall.y, wall.width, wall.height, null);
        }

        g.setColor(Color.white);
        for (Block food : foods) {
            g.fillRect(food.x, food.y, food.width, food.height);
        }

        g.setColor(Color.yellow);
        for (Block bf : bigFoods) {
            g.fillOval(bf.x, bf.y, bf.width, bf.height);
        }

        // score & lives
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        if (gameOver) {
            g.drawString("Game Over : " + score, tileSize/2, tileSize/2);
        } else {
            g.drawString("Lives: " + lives + "  Score: " + score, tileSize/2, tileSize/2);
        }
    }

    public void move() {
        // ====== انتهاء Power Mode ======
        if (powerMode && System.currentTimeMillis() - powerModeTimer >= powerDuration) {
            powerMode = false;
            // عدل صور الأشباح إلى الأصلية بناءً على type
            for (Block ghost : ghosts) {
                switch (ghost.type) {
                    case "blue": ghost.image = blueGhostImage; break;
                    case "orange": ghost.image = orangeGhostImage; break;
                    case "pink": ghost.image = pinkGhostImage; break;
                    case "red": ghost.image = redGhostImage; break;
                    default: break;
                }
            }
        }

        // حركة الباك مان
        if (pacman != null) {
            pacman.x += pacman.velocityX;
            pacman.y += pacman.velocityY;

            // check wall collision for pacman
            for (Block wall : walls) {
                if (collision(pacman, wall)) {
                    pacman.x -= pacman.velocityX;
                    pacman.y -= pacman.velocityY;
                    break;
                }
            }
        }

        // أحداث التلامس مع الأشباح
        for (Block ghost : ghosts) {
            if (pacman != null && collision(ghost, pacman)) {
                if (powerMode) {
                    // Pac-Man eats ghost: زيادة نقاط وإعادة الشبح لمكانه الابتدائي
                    score += 200;
                    ghost.reset();
                    // قبل أن نغيّر الصورة - نعيدها لصورتها الأصلية حسب النوع
                    switch (ghost.type) {
                        case "blue": ghost.image = blueGhostImage; break;
                        case "orange": ghost.image = orangeGhostImage; break;
                        case "pink": ghost.image = pinkGhostImage; break;
                        case "red": ghost.image = redGhostImage; break;
                        default: break;
                    }
                    // لا نغيّر لوجيك الحركة (الشبح سيحصل على اتجاه لاحقًا عندما يتحرك)
                } else {
                    // Pac-Man يتلقى ضربة
                    lives -= 1;
                    if (lives == 0) {
                        gameOver = true;
                        return;
                    }
                    resetPositions();
                    return;
                }
            }

            // لا نغير من لوجيك الحركة — نتركه كما هو
            // لكن نطبّق الحركة الاعتيادية
            ghost.x += ghost.velocityX;
            ghost.y += ghost.velocityY;

            for (Block wall : walls) {
                if (collision(ghost, wall) || ghost.x <= 0 || ghost.x + ghost.width >= boardWidth) {
                    ghost.x -= ghost.velocityX;
                    ghost.y -= ghost.velocityY;
                    char newDirection = directions[random.nextInt(4)];
                    ghost.updateDirection(newDirection);
                }
            }
        }

        // معالجة الطعام العادي
        Block foodEaten = null;
        for (Block food : foods) {
            if (pacman != null && collision(pacman, food)) {
                foodEaten = food;
                score += 10;
            }
        }
        if (foodEaten != null) foods.remove(foodEaten);

        // معالجة الـ Big Power Dots
        Block bigFoodEaten = null;
        for (Block bf : bigFoods) {
            if (pacman != null && collision(pacman, bf)) {
                bigFoodEaten = bf;
                score += 50;

                powerMode = true;
                powerModeTimer = System.currentTimeMillis();
playMP3("../bin/sounds/bigeat.mp3");
                // الأشباح تصبح "خائفة" — نظهرهم بصورة الـ blueGhostImage كدلالة للخوف
                for (Block ghost : ghosts) {
                    ghost.image = blueGhostImage;
                }
            }
        }
        if (bigFoodEaten != null) bigFoods.remove(bigFoodEaten);
    }

    public boolean collision(Block a, Block b) {
        return a.x < b.x + b.width &&
               a.x + a.width > b.x &&
               a.y < b.y + b.height &&
               a.y + a.height > b.y;
    }

    public void resetPositions() {
        if (pacman != null) {
            pacman.reset();
            pacman.velocityX = 0;
            pacman.velocityY = 0;
        }
        for (Block ghost : ghosts) {
            ghost.reset();
            char newDirection = directions[random.nextInt(4)];
            ghost.updateDirection(newDirection);
            // نعيد صورة الشبح الأصلية أيضاً (بإمكانك تركها كما هي)
            switch (ghost.type) {
                case "blue": ghost.image = blueGhostImage; break;
                case "orange": ghost.image = orangeGhostImage; break;
                case "pink": ghost.image = pinkGhostImage; break;
                case "red": ghost.image = redGhostImage; break;
                default: break;
            }
        }
    }




 public void playMP3(String filePath) {
        new Thread(() -> {
            try {
                FileInputStream fis = new FileInputStream(filePath);
                Player player = new Player(fis);
                player.play();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    
    @Override
    public void actionPerformed(ActionEvent e) {
        // أتحقق من انتهاء Power Mode هنا أيضاً (اختياري، لكن نتركه في move() كذلك)
        // ثم نفذ الحركة وإعادة الرسم
        move();
        repaint();
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
        // تحكّم بالاتجاهات كما عندك
        if (e.getKeyCode() == KeyEvent.VK_UP) {
            pacman.updateDirection('U');
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            pacman.updateDirection('D');
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            pacman.updateDirection('L');
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            pacman.updateDirection('R');
        }

        if (pacman.direction == 'U') {
            pacman.image = pacmanUpImage;
        } else if (pacman.direction == 'D') {
            pacman.image = pacmanDownImage;
        } else if (pacman.direction == 'L') {
            pacman.image = pacmanLeftImage;
        } else if (pacman.direction == 'R') {
            pacman.image = pacmanRightImage;
        }
    }
}
