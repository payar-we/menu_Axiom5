package com.axiomstudio.menu;

import com.axiomstudio.menu.mixin.NativeImageAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/** Reproduce principal.mjpeg (un solo archivo) como fondo en bucle. */
public final class MenuVideo {
    private static final int W = 1280, H = 720, FPS = 30;
    private static final Identifier ID = Identifier.of("axiommenu", "video_frame");

    private static byte[] data;
    private static final List<int[]> frames = new ArrayList<>(); // {inicio, largo}
    private static NativeImageBackedTexture texture;

    private final AtomicReference<ByteBuffer> ready = new AtomicReference<>();
    private volatile boolean running;
    private Thread thread;
    private boolean hasImage;

    private static synchronized void load() {
        if (data != null) return;
        try (InputStream in = MenuVideo.class.getResourceAsStream("/assets/axiommenu/video/principal.mjpeg")) {
            if (in == null) throw new IOException("falta principal.mjpeg");
            data = in.readAllBytes();
        } catch (IOException e) {
            System.err.println("[AxiomMenu] No se pudo leer el video: " + e);
            data = new byte[0];
        }
        int start = -1;
        for (int i = 0; i + 1 < data.length; i++) {
            if ((data[i] & 0xFF) != 0xFF) continue;
            int marker = data[i + 1] & 0xFF;
            if (marker == 0xD8 && start < 0) {
                start = i;
            } else if (marker == 0xD9 && start >= 0) {
                frames.add(new int[]{start, i + 2 - start});
                start = -1;
            }
        }
    }

    public void start() {
        if (running) return;
        load();
        if (frames.isEmpty()) return;
        running = true;
        thread = new Thread(this::decodeLoop, "axiommenu-video");
        thread.setDaemon(true);
        thread.start();
    }

    private void decodeLoop() {
        ByteBuffer jpeg = MemoryUtil.memAlloc(frames.stream().mapToInt(f -> f[1]).max().orElse(1));
        long begin = System.nanoTime();
        int last = -1;
        try {
            while (running) {
                int index = (int) (((System.nanoTime() - begin) * FPS / 1_000_000_000L) % frames.size());
                if (index == last) {
                    Thread.sleep(3);
                    continue;
                }
                last = index;
                int[] f = frames.get(index);
                jpeg.clear();
                jpeg.put(data, f[0], f[1]).flip();
                try (MemoryStack stack = MemoryStack.stackPush()) {
                    IntBuffer w = stack.mallocInt(1), h = stack.mallocInt(1), c = stack.mallocInt(1);
                    ByteBuffer pixels = STBImage.stbi_load_from_memory(jpeg, w, h, c, 4);
                    if (pixels == null) continue;
                    if (w.get(0) != W || h.get(0) != H) {
                        STBImage.stbi_image_free(pixels);
                        continue;
                    }
                    ByteBuffer old = ready.getAndSet(pixels);
                    if (old != null) STBImage.stbi_image_free(old);
                }
            }
        } catch (InterruptedException ignored) {
        } finally {
            MemoryUtil.memFree(jpeg);
        }
    }

    public void stop() {
        running = false;
        if (thread != null) {
            try {
                thread.join(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            thread = null;
        }
        ByteBuffer old = ready.getAndSet(null);
        if (old != null) STBImage.stbi_image_free(old);
    }

    /** Dibuja el video cubriendo toda la pantalla sin deformarse. */
    public void render(DrawContext context, int width, int height) {
        ByteBuffer pixels = ready.getAndSet(null);
        if (pixels != null) {
            if (texture == null) {
                texture = new NativeImageBackedTexture(new NativeImage(W, H, false));
                MinecraftClient.getInstance().getTextureManager().registerTexture(ID, texture);
            }
            NativeImage image = texture.getImage();
            MemoryUtil.memCopy(MemoryUtil.memAddress(pixels),
                    ((NativeImageAccessor) (Object) image).axiommenu$getPointer(), (long) W * H * 4);
            STBImage.stbi_image_free(pixels);
            texture.bindTexture();
            image.upload(0, 0, 0, 0, 0, W, H, true, true, false, false);
            hasImage = true;
        }
        if (!hasImage && texture == null) {
            context.fill(0, 0, width, height, 0xFF120A2A);
            return;
        }
        float scale = Math.max(width / (float) W, height / (float) H);
        int dw = (int) Math.ceil(W * scale), dh = (int) Math.ceil(H * scale);
        context.drawTexture(ID, (width - dw) / 2, (height - dh) / 2, dw, dh, 0, 0, W, H, W, H);
    }
}
