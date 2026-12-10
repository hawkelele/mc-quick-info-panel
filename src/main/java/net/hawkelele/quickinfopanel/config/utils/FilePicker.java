package net.hawkelele.quickinfopanel.config.utils;

//? if >=1.21.6 {
import net.minecraft.client.Minecraft;
//? if >=26.3 {
import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDL_DialogFileCallback;
import org.lwjgl.sdl.SDL_DialogFileFilter;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
//?} else {
/*import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.util.concurrent.CompletableFuture;
*///?}

import java.nio.file.Path;
import java.util.function.Consumer;

public class FilePicker {
    //? if >=26.3 {
    // SDL keeps using these until the dialog closes, so they're freed when the next one opens
    private static SDL_DialogFileCallback callback;
    private static SDL_DialogFileFilter.Buffer filters;
    private static ByteBuffer filterName;
    private static ByteBuffer filterPattern;
    private static volatile boolean open;
    //?}

    public static void openJson(String title, Consumer<Path> onPicked) {
        Minecraft minecraft = Minecraft.getInstance();
        //? if >=26.3 {
        if (open) {
            return;
        }
        free();
        filterName = MemoryUtil.memUTF8("JSON");
        filterPattern = MemoryUtil.memUTF8("json");
        filters = SDL_DialogFileFilter.calloc(1);
        filters.get(0).name(filterName).pattern(filterPattern);
        callback = SDL_DialogFileCallback.create((userdata, files, filter) -> {
            open = false;
            long first = files != 0 ? MemoryUtil.memGetAddress(files) : 0;
            if (first != 0) {
                Path file = Path.of(MemoryUtil.memUTF8(first));
                minecraft.execute(() -> onPicked.accept(file));
            }
        });
        open = true;
        SDLDialog.SDL_ShowOpenFileDialog(callback, 0, minecraft.getWindow().handle(), filters, (CharSequence) null, false);
        //?} else {
        /*CompletableFuture.supplyAsync(() -> {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer patterns = stack.mallocPointer(1);
                patterns.put(stack.UTF8("*.json")).flip();
                return TinyFileDialogs.tinyfd_openFileDialog(title, "", patterns, "JSON", false);
            }
        }).thenAcceptAsync(file -> {
            if (file != null) {
                onPicked.accept(Path.of(file));
            }
        }, minecraft);
        *///?}
    }

    //? if >=26.3 {
    private static void free() {
        if (callback != null) {
            callback.free();
            filters.free();
            MemoryUtil.memFree(filterName);
            MemoryUtil.memFree(filterPattern);
            callback = null;
        }
    }
    //?}
}
//?}
