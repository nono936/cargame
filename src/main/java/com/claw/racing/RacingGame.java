package com.claw.racing;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;

public final class RacingGame extends ApplicationAdapter {
    private static final float WORLD_WIDTH = 1280f;
    private static final float WORLD_HEIGHT = 720f;
    private static final float TRACK_WIDTH = 560f;
    private static final float ACCELERATION = 620f;
    private static final float BRAKE = 760f;
    private static final float DRAG = 0.985f;
    private static final float MAX_SPEED = 620f;
    private static final float TURN_SPEED = 150f;

    private enum Mode {
        MENU,
        PLAYING,
        PAUSED
    }

    private SpriteBatch batch;
    private BitmapFont font;
    private GlyphLayout layout;
    private OrthographicCamera camera;
    private Texture carTexture;
    private Texture pixelTexture;
    private Mode mode;
    private final Vector2 carPosition = new Vector2();
    private float carAngle;
    private float speed;
    private float distance;

    @Override
    public void create() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        layout = new GlyphLayout();
        camera = new OrthographicCamera(WORLD_WIDTH, WORLD_HEIGHT);
        carTexture = createCarTexture();
        pixelTexture = createPixelTexture();
        resetGame();
        mode = Mode.MENU;
    }

    @Override
    public void render() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), 1f / 30f);
        handleGlobalInput();
        if (mode == Mode.PLAYING) {
            updateDriving(delta);
        }

        ScreenUtils.clear(0.05f, 0.07f, 0.08f, 1f);
        camera.position.set(carPosition.x, carPosition.y, 0f);
        camera.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        drawTrack();
        drawCar();
        batch.end();

        batch.setProjectionMatrix(batch.getProjectionMatrix().idt().setToOrtho2D(0, 0, WORLD_WIDTH, WORLD_HEIGHT));
        batch.begin();
        drawHud();
        batch.end();
    }

    private void handleGlobalInput() {
        if (mode == Mode.MENU && Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            resetGame();
            mode = Mode.PLAYING;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (mode == Mode.PLAYING) {
                mode = Mode.PAUSED;
            } else if (mode == Mode.PAUSED) {
                mode = Mode.PLAYING;
            }
        }
    }

    private void updateDriving(float delta) {
        boolean accelerating = Gdx.input.isKeyPressed(Input.Keys.W);
        boolean braking = Gdx.input.isKeyPressed(Input.Keys.S);
        boolean left = Gdx.input.isKeyPressed(Input.Keys.A);
        boolean right = Gdx.input.isKeyPressed(Input.Keys.D);

        if (accelerating) {
            speed += ACCELERATION * delta;
        }
        if (braking) {
            speed -= BRAKE * delta;
        }
        speed = MathUtils.clamp(speed, -MAX_SPEED * 0.45f, MAX_SPEED);
        speed *= (float) Math.pow(DRAG, delta * 60f);

        float turnInput = (left ? 1f : 0f) - (right ? 1f : 0f);
        float turnAuthority = MathUtils.clamp(Math.abs(speed) / 180f, 0.2f, 1f);
        carAngle += turnInput * TURN_SPEED * turnAuthority * delta * Math.signum(speed == 0f ? 1f : speed);

        float radians = carAngle * MathUtils.degreesToRadians;
        carPosition.x += MathUtils.sin(radians) * speed * delta;
        carPosition.y += MathUtils.cos(radians) * speed * delta;
        carPosition.x = MathUtils.clamp(carPosition.x, -TRACK_WIDTH * 0.5f + 34f, TRACK_WIDTH * 0.5f - 34f);
        distance += Math.max(0f, speed * delta);
    }

    private void drawTrack() {
        float bottom = carPosition.y - WORLD_HEIGHT;
        float top = carPosition.y + WORLD_HEIGHT;
        fillRect(-TRACK_WIDTH * 0.5f, bottom, TRACK_WIDTH, WORLD_HEIGHT * 2f, new Color(0.18f, 0.19f, 0.2f, 1f));
        fillRect(-TRACK_WIDTH * 0.5f - 80f, bottom, 80f, WORLD_HEIGHT * 2f, new Color(0.04f, 0.27f, 0.12f, 1f));
        fillRect(TRACK_WIDTH * 0.5f, bottom, 80f, WORLD_HEIGHT * 2f, new Color(0.04f, 0.27f, 0.12f, 1f));
        for (float y = bottom - bottom % 90f; y < top; y += 90f) {
            fillRect(-8f, y, 16f, 48f, Color.WHITE);
            fillRect(-TRACK_WIDTH * 0.5f + 18f, y, 12f, 48f, Color.YELLOW);
            fillRect(TRACK_WIDTH * 0.5f - 30f, y, 12f, 48f, Color.YELLOW);
        }
    }

    private void drawCar() {
        float width = 58f;
        float height = 104f;
        batch.draw(carTexture, carPosition.x - width * 0.5f, carPosition.y - height * 0.5f,
                width * 0.5f, height * 0.5f, width, height, 1f, 1f, -carAngle,
                0, 0, carTexture.getWidth(), carTexture.getHeight(), false, false);
    }

    private void drawHud() {
        drawText("FPS " + Gdx.graphics.getFramesPerSecond(), 24f, 690f, Color.WHITE, 1.2f);
        drawText("Speed " + Math.round(Math.abs(speed)) + "  Distance " + Math.round(distance / 10f), 24f, 650f, Color.WHITE, 1.1f);

        if (mode == Mode.MENU) {
            overlay();
            centered("CLAW RACING", 390f, Color.WHITE, 2.8f);
            centered("Press ENTER to start", 320f, Color.LIGHT_GRAY, 1.5f);
            centered("WASD drive  |  ESC pause", 280f, Color.LIGHT_GRAY, 1.2f);
        } else if (mode == Mode.PAUSED) {
            overlay();
            centered("PAUSED", 375f, Color.WHITE, 2.6f);
            centered("Press ESC to resume", 315f, Color.LIGHT_GRAY, 1.4f);
        }
    }

    private void overlay() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        fillRect(0f, 0f, WORLD_WIDTH, WORLD_HEIGHT, new Color(0f, 0f, 0f, 0.62f));
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void centered(String text, float y, Color color, float scale) {
        font.getData().setScale(scale);
        layout.setText(font, text);
        font.setColor(color);
        font.draw(batch, text, (WORLD_WIDTH - layout.width) * 0.5f, y);
    }

    private void drawText(String text, float x, float y, Color color, float scale) {
        font.getData().setScale(scale);
        font.setColor(color);
        font.draw(batch, text, x, y);
    }

    private void fillRect(float x, float y, float width, float height, Color color) {
        batch.setColor(color);
        batch.draw(pixelTexture, x, y, width, height);
        batch.setColor(Color.WHITE);
    }

    private Texture createCarTexture() {
        Pixmap pixmap = new Pixmap(64, 128, Pixmap.Format.RGBA8888);
        pixmap.setColor(0f, 0f, 0f, 0f);
        pixmap.fill();
        pixmap.setColor(0.82f, 0.08f, 0.08f, 1f);
        pixmap.fillRectangle(12, 10, 40, 108);
        pixmap.setColor(1f, 0.22f, 0.18f, 1f);
        pixmap.fillRectangle(18, 4, 28, 22);
        pixmap.fillRectangle(15, 48, 34, 36);
        pixmap.setColor(0.08f, 0.12f, 0.16f, 1f);
        pixmap.fillRectangle(20, 34, 24, 22);
        pixmap.setColor(0.04f, 0.04f, 0.045f, 1f);
        pixmap.fillRectangle(4, 18, 10, 24);
        pixmap.fillRectangle(50, 18, 10, 24);
        pixmap.fillRectangle(4, 86, 10, 24);
        pixmap.fillRectangle(50, 86, 10, 24);
        pixmap.setColor(1f, 0.95f, 0.55f, 1f);
        pixmap.fillRectangle(18, 0, 10, 8);
        pixmap.fillRectangle(36, 0, 10, 8);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private Texture createPixelTexture() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private void resetGame() {
        carPosition.set(0f, 0f);
        carAngle = 0f;
        speed = 0f;
        distance = 0f;
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        carTexture.dispose();
        pixelTexture.dispose();
    }
}
