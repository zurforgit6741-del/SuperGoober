package com.example.supergoober;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class Level1View extends View {

    // Block types
    public static final int TYPE_GROUND = 1;
    public static final int TYPE_BRICK = 2;
    public static final int TYPE_QUESTION_MUSHROOM = 3;
    public static final int TYPE_QUESTION_SPEED = 4;
    public static final int TYPE_PIPE = 5;

    // Booster types
    public static final int BOOSTER_MUSHROOM = 1;
    public static final int BOOSTER_SPEED = 2;

    // Game state
    public static final int STATE_PLAYING = 0;
    public static final int STATE_WON = 1;
    public static final int STATE_GAME_OVER = 2;

    private int gameState = STATE_PLAYING;

    // Game loop handler
    private Handler gameHandler;
    private Runnable gameRunnable;

    // Paints
    private Paint paint;

    // Bitmaps for background pictures
    private Bitmap bmpCyberpunk;
    private Bitmap bmpCountryside;

    // Camera zoom & dimensions
    private float zoomFactor = 1.6f; // Camera closer, view smaller
    private float cameraX = 0;
    private int screenWidth;
    private int screenHeight;
    private float levelWidth = 8500; // Expanded MUCH longer level!

    // Player (Main Character) properties
    private float playerX = 100;
    private float playerY = 300;
    private float playerBaseWidth = 60;
    private float playerBaseHeight = 80;
    private float playerWidth = 60;
    private float playerHeight = 80;

    private float velocityX = 0;
    private float velocityY = 0;
    private float moveSpeed = 7.5f;
    private float jumpForce = -18.5f;
    private float gravity = 0.85f;

    private boolean isGrounded = false;
    private boolean isFacingRight = true;
    private boolean isBig = false;
    private boolean isSuperSpeed = false;
    private int speedTimer = 0;

    private int animStep = 0; // Animation counter

    private int lives = 3;
    private int score = 0;
    private int coins = 0;

    // Level elements
    private List<Block> blocks = new ArrayList<>();
    private List<Enemy> enemies = new ArrayList<>();
    private List<BoosterItem> boosters = new ArrayList<>();
    private FlagPole flagPole;
    private Castle finishCastle;

    // Touch controls state
    private boolean btnLeftPressed = false;
    private boolean btnRightPressed = false;
    private boolean btnJumpPressed = false;

    // Touch control button bounds
    private RectF rectBtnLeft = new RectF();
    private RectF rectBtnRight = new RectF();
    private RectF rectBtnJump = new RectF();
    private RectF rectBtnRestart = new RectF();

    public Level1View(Context context) {
        super(context);
        init();
    }

    public Level1View(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Load user background pictures
        try {
            bmpCyberpunk = BitmapFactory.decodeResource(getResources(), R.drawable.bg_cyberpunk);
            bmpCountryside = BitmapFactory.decodeResource(getResources(), R.drawable.bg_countryside);
        } catch (Exception e) {
            e.printStackTrace();
        }

        gameHandler = new Handler(Looper.getMainLooper());
        gameRunnable = new Runnable() {
            @Override
            public void run() {
                if (gameState == STATE_PLAYING) {
                    animStep++;
                    updateGame();
                }
                invalidate();
                gameHandler.postDelayed(this, 16); // ~60 FPS
            }
        };
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        screenWidth = w;
        screenHeight = h;

        setupControlButtons();
        buildLevel();
    }

    private void setupControlButtons() {
        float btnSize = 120;
        float margin = 30;

        rectBtnLeft.set(margin, screenHeight - margin - btnSize, margin + btnSize, screenHeight - margin);
        rectBtnRight.set(margin + btnSize + 20, screenHeight - margin - btnSize, margin + (btnSize * 2) + 20, screenHeight - margin);
        rectBtnJump.set(screenWidth - margin - btnSize, screenHeight - margin - btnSize, screenWidth - margin, screenHeight - margin);
        rectBtnRestart.set(screenWidth / 2f - 120, screenHeight / 2f + 40, screenWidth / 2f + 120, screenHeight / 2f + 110);
    }

    private void buildLevel() {
        blocks.clear();
        enemies.clear();
        boosters.clear();

        float groundY = (screenHeight / zoomFactor) - 140;

        // --- EXPANDED LEVEL 1 MAP (0 to 8500px) ---

        // SECTION 1: Opening Field (0 - 1200)
        blocks.add(new Block(0, groundY, 1200, 220, TYPE_GROUND));
        blocks.add(new Block(300, groundY - 180, 50, 50, TYPE_BRICK));
        blocks.add(new Block(350, groundY - 180, 50, 50, TYPE_QUESTION_MUSHROOM));
        blocks.add(new Block(400, groundY - 180, 50, 50, TYPE_BRICK));
        blocks.add(new Block(500, groundY - 100, 80, 100, TYPE_PIPE));
        blocks.add(new Block(850, groundY - 140, 80, 140, TYPE_PIPE));
        enemies.add(new Enemy(600, groundY - 50, 50, 50, 500, 840));

        // GAP 1 (1200 - 1350)

        // SECTION 2: Brick City & Pipe Park (1350 - 2800)
        blocks.add(new Block(1350, groundY, 1450, 220, TYPE_GROUND));
        blocks.add(new Block(1500, groundY - 180, 50, 50, TYPE_QUESTION_SPEED));
        blocks.add(new Block(1550, groundY - 180, 150, 50, TYPE_BRICK));
        blocks.add(new Block(1600, groundY - 100, 80, 100, TYPE_PIPE));
        blocks.add(new Block(2100, groundY - 180, 50, 50, TYPE_QUESTION_MUSHROOM));
        blocks.add(new Block(2200, groundY - 140, 80, 140, TYPE_PIPE));

        // High Brick Stair
        blocks.add(new Block(2400, groundY - 100, 50, 50, TYPE_BRICK));
        blocks.add(new Block(2450, groundY - 150, 50, 50, TYPE_BRICK));
        blocks.add(new Block(2500, groundY - 200, 50, 50, TYPE_BRICK));

        enemies.add(new Enemy(1700, groundY - 50, 50, 50, 1680, 2100));
        enemies.add(new Enemy(2300, groundY - 50, 50, 50, 2220, 2750));

        // GAP 2 (2800 - 2950)

        // SECTION 3: Floating Island Challenge (2950 - 4500)
        blocks.add(new Block(2950, groundY, 1550, 220, TYPE_GROUND));
        blocks.add(new Block(3200, groundY - 120, 80, 120, TYPE_PIPE));
        blocks.add(new Block(3400, groundY - 180, 50, 50, TYPE_BRICK));
        blocks.add(new Block(3450, groundY - 180, 50, 50, TYPE_QUESTION_SPEED));
        blocks.add(new Block(3500, groundY - 180, 50, 50, TYPE_BRICK));

        // High elevated platform
        blocks.add(new Block(3800, groundY - 260, 250, 50, TYPE_BRICK));
        blocks.add(new Block(4200, groundY - 180, 50, 50, TYPE_QUESTION_MUSHROOM));

        enemies.add(new Enemy(3300, groundY - 50, 50, 50, 3280, 3750));
        enemies.add(new Enemy(3850, groundY - 310, 50, 50, 3800, 4000));
        enemies.add(new Enemy(4100, groundY - 50, 50, 50, 4050, 4450));

        // GAP 3 (4500 - 4650)

        // SECTION 4: Speed & Obstacle Sprint (4650 - 6200)
        blocks.add(new Block(4650, groundY, 1550, 220, TYPE_GROUND));
        blocks.add(new Block(5000, groundY - 140, 80, 140, TYPE_PIPE));
        blocks.add(new Block(5300, groundY - 180, 50, 50, TYPE_BRICK));
        blocks.add(new Block(5350, groundY - 180, 50, 50, TYPE_QUESTION_SPEED));
        blocks.add(new Block(5400, groundY - 180, 50, 50, TYPE_BRICK));
        blocks.add(new Block(5800, groundY - 120, 80, 120, TYPE_PIPE));

        enemies.add(new Enemy(4800, groundY - 50, 50, 50, 4700, 4980));
        enemies.add(new Enemy(5500, groundY - 50, 50, 50, 5480, 5780));

        // GAP 4 (6200 - 6380)

        // SECTION 5: Castle Approach & Flagpole (6380 - 8500)
        blocks.add(new Block(6380, groundY, 2120, 220, TYPE_GROUND));

        // Monumental Stairs to Flag
        for (int i = 0; i < 6; i++) {
            blocks.add(new Block(6800 + (i * 50), groundY - ((i + 1) * 50), 50, (i + 1) * 50, TYPE_BRICK));
        }

        blocks.add(new Block(6800 + 150, groundY - 350, 50, 50, TYPE_QUESTION_MUSHROOM));

        enemies.add(new Enemy(6500, groundY - 50, 50, 50, 6400, 6750));
        enemies.add(new Enemy(7400, groundY - 50, 50, 50, 7200, 7700));

        // Flagpole & Victory Castle at Goal (x = 7900 - 8200)
        flagPole = new FlagPole(7900, groundY - 340, 340);
        finishCastle = new Castle(8100, groundY - 240, 220, 240);

        resetPlayerPosition();
    }

    private void resetPlayerPosition() {
        float groundY = (screenHeight / zoomFactor) - 140;
        playerX = 100;
        playerY = groundY - playerHeight;
        velocityX = 0;
        velocityY = 0;
        isGrounded = true;
    }

    public void restartGame() {
        lives = 3;
        score = 0;
        coins = 0;
        isBig = false;
        isSuperSpeed = false;
        playerWidth = playerBaseWidth;
        playerHeight = playerBaseHeight;
        gameState = STATE_PLAYING;
        buildLevel();
    }

    public void startLoop() {
        gameHandler.removeCallbacks(gameRunnable);
        gameHandler.post(gameRunnable);
    }

    public void stopLoop() {
        gameHandler.removeCallbacks(gameRunnable);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startLoop();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopLoop();
    }

    // --- GAME UPDATE & PHYSICS LOGIC ---
    private void updateGame() {
        if (isBig) {
            playerWidth = playerBaseWidth * 1.3f;
            playerHeight = playerBaseHeight * 1.4f;
        } else {
            playerWidth = playerBaseWidth;
            playerHeight = playerBaseHeight;
        }

        float currentMoveSpeed = isSuperSpeed ? moveSpeed * 1.8f : moveSpeed;
        if (isSuperSpeed) {
            speedTimer--;
            if (speedTimer <= 0) {
                isSuperSpeed = false;
            }
        }

        if (btnLeftPressed) {
            velocityX = -currentMoveSpeed;
            isFacingRight = false;
        } else if (btnRightPressed) {
            velocityX = currentMoveSpeed;
            isFacingRight = true;
        } else {
            velocityX = 0;
        }

        if (btnJumpPressed && isGrounded) {
            velocityY = jumpForce;
            isGrounded = false;
        }

        velocityY += gravity;

        // 1. Horizontal Motion & Collisions
        float nextX = playerX + velocityX;
        if (nextX < 0) nextX = 0;

        RectF playerRectX = new RectF(nextX, playerY, nextX + playerWidth, playerY + playerHeight);
        for (Block b : blocks) {
            if (RectF.intersects(playerRectX, b.getRect())) {
                if (velocityX > 0) { // Moving Right
                    nextX = b.x - playerWidth;
                } else if (velocityX < 0) { // Moving Left
                    nextX = b.x + b.width;
                }
                velocityX = 0;
                break;
            }
        }
        playerX = nextX;

        // 2. Vertical Motion & Collisions
        float nextY = playerY + velocityY;
        isGrounded = false;

        RectF playerRectY = new RectF(playerX, nextY, playerX + playerWidth, nextY + playerHeight);
        for (Block b : blocks) {
            if (RectF.intersects(playerRectY, b.getRect())) {
                if (velocityY > 0) { // Falling Down onto top of block
                    nextY = b.y - playerHeight;
                    velocityY = 0;
                    isGrounded = true;
                } else if (velocityY < 0) { // Jumping Up into bottom of block
                    nextY = b.y + b.height;
                    velocityY = 0;
                    handleBlockHit(b);
                }
                break;
            }
        }
        playerY = nextY;

        // Pit Fall Check
        if (playerY > (screenHeight / zoomFactor) + 120) {
            playerDied();
            return;
        }

        // Boosters Interaction
        RectF currentRect = new RectF(playerX, playerY, playerX + playerWidth, playerY + playerHeight);
        for (int i = boosters.size() - 1; i >= 0; i--) {
            BoosterItem item = boosters.get(i);
            item.update(blocks);

            if (RectF.intersects(currentRect, item.getRect())) {
                if (item.type == BOOSTER_MUSHROOM) {
                    isBig = true;
                    score += 500;
                } else if (item.type == BOOSTER_SPEED) {
                    isSuperSpeed = true;
                    speedTimer = 300;
                    score += 500;
                }
                boosters.remove(i);
            }
        }

        // Enemies Interaction
        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy e = enemies.get(i);
            if (!e.isAlive) continue;

            e.update();
            RectF enemyRect = e.getRect();

            if (RectF.intersects(currentRect, enemyRect)) {
                // Stomp Detection: Player is falling onto the top of the enemy
                if (velocityY > 0 && (playerY + playerHeight - velocityY) <= (e.y + 25)) {
                    e.isAlive = false;
                    velocityY = -12.0f; // Stomp Bounce
                    score += 200;
                } else {
                    // Side Collision -> Hurt Player
                    if (isBig) {
                        isBig = false;
                        playerY -= 15;
                        playerX -= isFacingRight ? 40 : -40;
                    } else if (!isSuperSpeed) {
                        playerDied();
                        return;
                    } else {
                        e.isAlive = false; // Invincible with speed star!
                        score += 200;
                    }
                }
            }
        }

        // Flagpole Check
        if (flagPole != null && playerX + playerWidth >= flagPole.x) {
            gameState = STATE_WON;
            score += 2000 + (lives * 500);
        }

        // Camera Relative Tracking (Mario on left 25% of visible screen)
        float visibleWidth = screenWidth / zoomFactor;
        cameraX = playerX - (visibleWidth * 0.25f);
        if (cameraX < 0) cameraX = 0;
        if (cameraX > levelWidth - visibleWidth) cameraX = levelWidth - visibleWidth;
    }

    private void handleBlockHit(Block b) {
        if (!b.isHit) {
            if (b.type == TYPE_QUESTION_MUSHROOM) {
                b.isHit = true;
                coins += 1;
                score += 100;
                boosters.add(new BoosterItem(b.x + (b.width - 40) / 2f, b.y - 40, 40, 40, BOOSTER_MUSHROOM));
            } else if (b.type == TYPE_QUESTION_SPEED) {
                b.isHit = true;
                coins += 1;
                score += 100;
                boosters.add(new BoosterItem(b.x + (b.width - 40) / 2f, b.y - 40, 40, 40, BOOSTER_SPEED));
            } else if (b.type == TYPE_BRICK) {
                if (isBig) {
                    blocks.remove(b);
                    score += 50;
                }
            }
        }
    }

    private void playerDied() {
        lives--;
        if (lives <= 0) {
            gameState = STATE_GAME_OVER;
        } else {
            isBig = false;
            isSuperSpeed = false;
            resetPlayerPosition();
        }
    }

    // --- RENDER LOGIC ---
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int bgChoice = getContext().getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(SettingsActivity.KEY_BACKGROUND, 0);

        // 1. Draw User Background Image
        drawBackgroundImage(canvas, bgChoice);

        // 2. Save canvas and apply Camera Zoom Scaling
        canvas.save();
        canvas.scale(zoomFactor, zoomFactor);
        canvas.translate(-cameraX, 0);

        // 3. Draw Blocks & Pipes
        for (Block b : blocks) {
            b.draw(canvas, paint);
        }

        // 4. Draw Boosters
        for (BoosterItem item : boosters) {
            item.draw(canvas, paint);
        }

        // 5. Draw Enemies
        for (Enemy e : enemies) {
            e.draw(canvas, paint, animStep);
        }

        // 6. Draw Goal Flagpole & Castle
        if (flagPole != null) flagPole.draw(canvas, paint);
        if (finishCastle != null) finishCastle.draw(canvas, paint);

        // 7. Draw Main Character (Mario)
        drawPlayer(canvas);

        // Restore canvas state from Camera
        canvas.restore();

        // 8. Draw HUD Overlay
        drawHUD(canvas);

        // 9. Draw Touch Controls
        drawTouchControls(canvas);

        // 10. Draw End Screen
        if (gameState == STATE_WON || gameState == STATE_GAME_OVER) {
            drawEndScreen(canvas);
        }
    }

    private void drawBackgroundImage(Canvas canvas, int bgChoice) {
        if (bgChoice == 1 && bmpCyberpunk != null) {
            Rect src = new Rect(0, 0, bmpCyberpunk.getWidth(), bmpCyberpunk.getHeight());
            Rect dst = new Rect(0, 0, screenWidth, screenHeight);
            canvas.drawBitmap(bmpCyberpunk, src, dst, paint);
        } else if (bgChoice == 2 && bmpCountryside != null) {
            Rect src = new Rect(0, 0, bmpCountryside.getWidth(), bmpCountryside.getHeight());
            Rect dst = new Rect(0, 0, screenWidth, screenHeight);
            canvas.drawBitmap(bmpCountryside, src, dst, paint);
        } else {
            canvas.drawColor(Color.parseColor("#5C94FC"));
        }
    }

    private void drawPlayer(Canvas canvas) {
        float x = playerX;
        float y = playerY;
        float w = playerWidth;
        float h = playerHeight;

        // Super Speed Aura Glow
        if (isSuperSpeed) {
            paint.setColor(Color.YELLOW);
            paint.setAlpha(120);
            canvas.drawRect(x - 8, y - 8, x + w + 8, y + h + 8, paint);
            paint.setAlpha(255);
        }

        // --- ENHANCED MARIO MAIN CHARACTER LOOK ---

        // Head / Skin
        paint.setColor(Color.parseColor("#FFCC99"));
        float headHeight = h * 0.35f;
        canvas.drawRect(x + (w * 0.15f), y + (h * 0.15f), x + (w * 0.85f), y + headHeight + (h * 0.15f), paint);

        // Ear
        float earX = isFacingRight ? x + (w * 0.10f) : x + (w * 0.85f);
        canvas.drawCircle(earX, y + (h * 0.28f), 5, paint);

        // Red Cap
        paint.setColor(Color.parseColor("#E52521"));
        canvas.drawRect(x + (w * 0.10f), y, x + (w * 0.90f), y + (h * 0.18f), paint);

        // Cap Visor
        if (isFacingRight) {
            canvas.drawRect(x + (w * 0.4f), y + (h * 0.12f), x + w + 6, y + (h * 0.20f), paint);
        } else {
            canvas.drawRect(x - 6, y + (h * 0.12f), x + (w * 0.6f), y + (h * 0.20f), paint);
        }

        // White Circle with Red 'M' Badge on Cap
        paint.setColor(Color.WHITE);
        canvas.drawCircle(x + (w * 0.5f), y + (h * 0.09f), 7, paint);
        paint.setColor(Color.parseColor("#E52521"));
        paint.setTextSize(11);
        paint.setFakeBoldText(true);
        canvas.drawText("M", x + (w * 0.5f) - 4, y + (h * 0.09f) + 4, paint);

        // Eyes & Mustache
        paint.setColor(Color.BLACK);
        float eyeX = isFacingRight ? x + (w * 0.68f) : x + (w * 0.28f);
        canvas.drawCircle(eyeX, y + (h * 0.25f), 4, paint);

        paint.setColor(Color.parseColor("#331A00")); // Dark Mustache
        canvas.drawRect(x + (w * 0.18f), y + (h * 0.32f), x + (w * 0.82f), y + (h * 0.42f), paint);

        // Red Shirt & Blue Overalls
        paint.setColor(Color.parseColor("#E52521")); // Shirt
        canvas.drawRect(x + (w * 0.1f), y + headHeight + (h * 0.10f), x + (w * 0.9f), y + (h * 0.75f), paint);

        paint.setColor(Color.parseColor("#0022BD")); // Overalls
        canvas.drawRect(x + (w * 0.2f), y + (h * 0.50f), x + (w * 0.8f), y + (h * 0.82f), paint);

        // Yellow Metallic Buttons on Overalls
        paint.setColor(Color.parseColor("#FFD700"));
        canvas.drawCircle(x + (w * 0.35f), y + (h * 0.58f), 4, paint);
        canvas.drawCircle(x + (w * 0.65f), y + (h * 0.58f), 4, paint);

        // Legs & Shoes with Running Animation Effect
        paint.setColor(Color.parseColor("#663300")); // Boots
        boolean legSwap = (animStep % 10 < 5) && (velocityX != 0);

        if (legSwap) {
            canvas.drawRect(x - 4, y + (h * 0.80f), x + (w * 0.45f), y + h, paint);
            canvas.drawRect(x + (w * 0.55f), y + (h * 0.82f), x + w + 4, y + h, paint);
        } else {
            canvas.drawRect(x, y + (h * 0.82f), x + (w * 0.45f), y + h, paint);
            canvas.drawRect(x + (w * 0.55f), y + (h * 0.82f), x + w, y + h, paint);
        }
    }

    private void drawHUD(Canvas canvas) {
        paint.setColor(Color.WHITE);
        paint.setTextSize(36);
        paint.setFakeBoldText(true);

        canvas.drawText("SUPER MARIO  WORLD 1-1", 40, 50, paint);
        canvas.drawText("SCORE: " + score, 40, 95, paint);
        canvas.drawText("LIVES: " + lives, screenWidth - 220, 50, paint);
        canvas.drawText("COINS: " + coins, screenWidth - 220, 95, paint);

        if (isSuperSpeed) {
            paint.setColor(Color.YELLOW);
            canvas.drawText("SPEED BOOST!", screenWidth / 2f - 110, 50, paint);
        } else if (isBig) {
            paint.setColor(Color.GREEN);
            canvas.drawText("SUPER SIZE!", screenWidth / 2f - 90, 50, paint);
        }
    }

    private void drawTouchControls(Canvas canvas) {
        paint.setStyle(Paint.Style.FILL);

        // D-Pad Left
        paint.setColor(btnLeftPressed ? Color.DKGRAY : Color.GRAY);
        paint.setAlpha(180);
        canvas.drawRoundRect(rectBtnLeft, 20, 20, paint);
        paint.setColor(Color.WHITE);
        paint.setTextSize(40);
        canvas.drawText("◄", rectBtnLeft.centerX() - 15, rectBtnLeft.centerY() + 12, paint);

        // D-Pad Right
        paint.setColor(btnRightPressed ? Color.DKGRAY : Color.GRAY);
        paint.setAlpha(180);
        canvas.drawRoundRect(rectBtnRight, 20, 20, paint);
        paint.setColor(Color.WHITE);
        canvas.drawText("►", rectBtnRight.centerX() - 15, rectBtnRight.centerY() + 12, paint);

        // Jump Button
        paint.setColor(btnJumpPressed ? Color.parseColor("#B22222") : Color.parseColor("#E52521"));
        paint.setAlpha(200);
        canvas.drawRoundRect(rectBtnJump, 20, 20, paint);
        paint.setColor(Color.WHITE);
        paint.setTextSize(34);
        canvas.drawText("JUMP", rectBtnJump.centerX() - 38, rectBtnJump.centerY() + 12, paint);

        paint.setAlpha(255);
    }

    private void drawEndScreen(Canvas canvas) {
        paint.setColor(Color.BLACK);
        paint.setAlpha(190);
        canvas.drawRect(0, 0, screenWidth, screenHeight, paint);
        paint.setAlpha(255);

        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(54);
        paint.setFakeBoldText(true);

        if (gameState == STATE_WON) {
            paint.setColor(Color.YELLOW);
            canvas.drawText("★ LEVEL 1 CLEARED! ★", screenWidth / 2f, screenHeight / 2f - 60, paint);
            paint.setTextSize(36);
            paint.setColor(Color.WHITE);
            canvas.drawText("FINAL SCORE: " + score, screenWidth / 2f, screenHeight / 2f, paint);
        } else {
            paint.setColor(Color.RED);
            canvas.drawText("GAME OVER", screenWidth / 2f, screenHeight / 2f - 60, paint);
            paint.setTextSize(36);
            paint.setColor(Color.WHITE);
            canvas.drawText("Try again!", screenWidth / 2f, screenHeight / 2f, paint);
        }

        paint.setColor(Color.parseColor("#43B047"));
        canvas.drawRoundRect(rectBtnRestart, 20, 20, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(32);
        canvas.drawText("RESTART", rectBtnRestart.centerX(), rectBtnRestart.centerY() + 10, paint);

        paint.setTextAlign(Paint.Align.LEFT);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        int pointerIndex = event.getActionIndex();

        float touchX = event.getX(pointerIndex);
        float touchY = event.getY(pointerIndex);

        if (gameState == STATE_WON || gameState == STATE_GAME_OVER) {
            if (action == MotionEvent.ACTION_DOWN) {
                if (rectBtnRestart.contains(touchX, touchY)) {
                    restartGame();
                }
            }
            return true;
        }

        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                handleTouchDown(touchX, touchY);
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_CANCEL:
                handleTouchUp(touchX, touchY);
                break;
        }
        return true;
    }

    private void handleTouchDown(float x, float y) {
        if (rectBtnLeft.contains(x, y)) {
            btnLeftPressed = true;
        }
        if (rectBtnRight.contains(x, y)) {
            btnRightPressed = true;
        }
        if (rectBtnJump.contains(x, y)) {
            btnJumpPressed = true;
        }
    }

    private void handleTouchUp(float x, float y) {
        if (rectBtnLeft.contains(x, y)) {
            btnLeftPressed = false;
        }
        if (rectBtnRight.contains(x, y)) {
            btnRightPressed = false;
        }
        if (rectBtnJump.contains(x, y)) {
            btnJumpPressed = false;
        }
    }

    // --- ENHANCED OBJECT CLASSES ---
    private static class Block {
        float x, y, width, height;
        int type;
        boolean isHit = false;

        Block(float x, float y, float width, float height, int type) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.type = type;
        }

        RectF getRect() {
            return new RectF(x, y, x + width, y + height);
        }

        void draw(Canvas canvas, Paint paint) {
            if (type == TYPE_GROUND) {
                // Vibrant Grass Top
                paint.setColor(Color.parseColor("#00E676"));
                canvas.drawRect(x, y, x + width, y + 20, paint);
                paint.setColor(Color.parseColor("#00A152"));
                canvas.drawRect(x, y + 16, x + width, y + 20, paint);

                // Layered Dirt Body
                paint.setColor(Color.parseColor("#795548"));
                canvas.drawRect(x, y + 20, x + width, y + height, paint);

                // Subtle Pixel Grid Lines on Dirt
                paint.setColor(Color.parseColor("#4E342E"));
                for (float dx = x; dx < x + width; dx += 40) {
                    canvas.drawRect(dx, y + 20, dx + 2, y + height, paint);
                }
            } else if (type == TYPE_PIPE) {
                // Pipe Green Rim & Shaded Body
                paint.setColor(Color.parseColor("#2E7D32"));
                canvas.drawRect(x - 6, y, x + width + 6, y + 30, paint); // Collar
                canvas.drawRect(x, y + 30, x + width, y + height, paint);

                // Highlight Left Edge
                paint.setColor(Color.parseColor("#81C784"));
                canvas.drawRect(x - 2, y + 2, x + 12, y + 28, paint);
                canvas.drawRect(x + 4, y + 30, x + 16, y + height, paint);

                // Dark Right Shadow
                paint.setColor(Color.parseColor("#1B5E20"));
                canvas.drawRect(x + width - 12, y, x + width + 6, y + 30, paint);
                canvas.drawRect(x + width - 10, y + 30, x + width, y + height, paint);
            } else if (type == TYPE_BRICK) {
                // Red Brick Block with Mortar Lines
                paint.setColor(Color.parseColor("#E64A19"));
                canvas.drawRect(x, y, x + width, y + height, paint);

                paint.setColor(Color.parseColor("#BF360C"));
                canvas.drawRect(x + 2, y + 2, x + width - 2, y + height - 2, paint);

                paint.setColor(Color.parseColor("#FF7043"));
                canvas.drawRect(x + 4, y + 4, x + (width / 2f) - 2, y + (height / 2f) - 2, paint);
                canvas.drawRect(x + (width / 2f) + 2, y + (height / 2f) + 2, x + width - 4, y + height - 4, paint);
            } else if (type == TYPE_QUESTION_MUSHROOM || type == TYPE_QUESTION_SPEED) {
                if (isHit) {
                    paint.setColor(Color.parseColor("#795548"));
                    canvas.drawRect(x, y, x + width, y + height, paint);
                    paint.setColor(Color.parseColor("#4E342E"));
                    canvas.drawRect(x + 4, y + 4, x + width - 4, y + height - 4, paint);
                } else {
                    // Golden Shiny Question Block
                    paint.setColor(Color.parseColor("#FFC107"));
                    canvas.drawRect(x, y, x + width, y + height, paint);

                    paint.setColor(Color.parseColor("#FFD54F"));
                    canvas.drawRect(x + 4, y + 4, x + width - 4, y + height - 4, paint);

                    paint.setColor(Color.parseColor("#E65100"));
                    paint.setTextSize(32);
                    paint.setFakeBoldText(true);
                    canvas.drawText("?", x + 15, y + 36, paint);
                }
            }
        }
    }

    private static class Enemy {
        float x, y, width, height;
        float vx = -2.5f;
        float startX, endX;
        boolean isAlive = true;

        Enemy(float x, float y, float width, float height, float startX, float endX) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.startX = startX;
            this.endX = endX;
        }

        RectF getRect() {
            return new RectF(x, y, x + width, y + height);
        }

        void update() {
            x += vx;
            if (x < startX || x > endX) {
                vx = -vx;
            }
        }

        void draw(Canvas canvas, Paint paint, int animStep) {
            if (!isAlive) return;

            // Goomba Brown Mushroom Body
            paint.setColor(Color.parseColor("#8D6E63"));
            canvas.drawArc(new RectF(x, y, x + width, y + height * 0.85f), 180, 180, true, paint);

            // Stem
            paint.setColor(Color.parseColor("#D7CCC8"));
            canvas.drawRect(x + 10, y + (height * 0.45f), x + width - 10, y + height - 8, paint);

            // Eyes & Angry Eyebrows
            paint.setColor(Color.WHITE);
            canvas.drawCircle(x + 15, y + 20, 6, paint);
            canvas.drawCircle(x + width - 15, y + 20, 6, paint);

            paint.setColor(Color.BLACK);
            canvas.drawCircle(x + 15, y + 20, 3, paint);
            canvas.drawCircle(x + width - 15, y + 20, 3, paint);

            // Walking Feet Animation
            boolean step = (animStep % 12 < 6);
            paint.setColor(Color.parseColor("#3E2723"));
            if (step) {
                canvas.drawRect(x + 2, y + height - 10, x + 18, y + height, paint);
                canvas.drawRect(x + width - 22, y + height - 10, x + width - 6, y + height, paint);
            } else {
                canvas.drawRect(x + 6, y + height - 10, x + 22, y + height, paint);
                canvas.drawRect(x + width - 18, y + height - 10, x + width - 2, y + height, paint);
            }
        }
    }

    private static class BoosterItem {
        float x, y, width, height;
        int type;
        float vy = -3.0f;
        float vx = 2.0f;

        BoosterItem(float x, float y, float width, float height, int type) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.type = type;
        }

        RectF getRect() {
            return new RectF(x, y, x + width, y + height);
        }

        void update(List<Block> blocks) {
            vy += 0.5f;
            x += vx;
            y += vy;

            RectF rect = getRect();
            for (Block b : blocks) {
                if (RectF.intersects(rect, b.getRect())) {
                    if (vy > 0) {
                        y = b.y - height;
                        vy = 0;
                    }
                }
            }
        }

        void draw(Canvas canvas, Paint paint) {
            if (type == BOOSTER_MUSHROOM) {
                paint.setColor(Color.RED);
                canvas.drawArc(new RectF(x, y, x + width, y + height * 0.7f), 180, 180, true, paint);

                paint.setColor(Color.WHITE);
                canvas.drawCircle(x + width / 2f, y + 10, 5, paint);

                paint.setColor(Color.parseColor("#FFF8E7"));
                canvas.drawRect(x + 8, y + height * 0.45f, x + width - 8, y + height, paint);
            } else if (type == BOOSTER_SPEED) {
                paint.setColor(Color.YELLOW);
                canvas.drawCircle(x + width / 2f, y + height / 2f, width / 2f, paint);
                paint.setColor(Color.BLACK);
                canvas.drawCircle(x + width / 3f, y + height / 3f, 3, paint);
                canvas.drawCircle(x + (2 * width / 3f), y + height / 3f, 3, paint);
            }
        }
    }

    private static class FlagPole {
        float x, y, height;

        FlagPole(float x, float y, float height) {
            this.x = x;
            this.y = y;
            this.height = height;
        }

        void draw(Canvas canvas, Paint paint) {
            paint.setColor(Color.LTGRAY);
            canvas.drawRect(x, y, x + 12, y + height, paint);

            paint.setColor(Color.YELLOW);
            canvas.drawCircle(x + 6, y, 16, paint);

            paint.setColor(Color.RED);
            Path flag = new Path();
            flag.moveTo(x - 60, y + 30);
            flag.lineTo(x, y + 10);
            flag.lineTo(x, y + 50);
            flag.close();
            canvas.drawPath(flag, paint);
        }
    }

    private static class Castle {
        float x, y, width, height;

        Castle(float x, float y, float width, float height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        void draw(Canvas canvas, Paint paint) {
            // Castle Brick Body
            paint.setColor(Color.parseColor("#D84315"));
            canvas.drawRect(x, y, x + width, y + height, paint);

            // Battlements
            paint.setColor(Color.parseColor("#BF360C"));
            for (float bx = x; bx < x + width; bx += 40) {
                canvas.drawRect(bx, y - 25, bx + 25, y, paint);
            }

            // Arched Doorway
            paint.setColor(Color.BLACK);
            canvas.drawRect(x + (width / 2f) - 30, y + height - 80, x + (width / 2f) + 30, y + height, paint);
            canvas.drawCircle(x + (width / 2f), y + height - 80, 30, paint);
        }
    }
}
