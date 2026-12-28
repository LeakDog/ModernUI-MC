/*
 * Modern UI.
 * Copyright (C) 2019-2026 BloCamLimb. All rights reserved.
 *
 * Modern UI is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * Modern UI is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Modern UI. If not, see <https://www.gnu.org/licenses/>.
 */

package icyllis.modernui.mc;

import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.ApiStatus;
import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDL_DialogFileCallback;
import org.lwjgl.sdl.SDL_DialogFileFilter;
import org.lwjgl.system.MemoryUtil;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.nio.ByteBuffer;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

import static icyllis.modernui.mc.ModernUIMod.LOGGER;

/**
 * Native file dialogs. Since 26.3 the game runs on SDL3 and no longer ships tinyfd, so
 * this is built on SDL's asynchronous dialogs, which must be shown from the main thread.
 */
@ApiStatus.Internal
public final class FileDialogs {

    private FileDialogs() {
    }

    /**
     * Show an open-file dialog for a single file.
     *
     * @param filterName a description of the accepted files, e.g. "Ogg Vorbis (*.ogg)"
     * @param extensions the accepted extensions without "*.", separated by ';', e.g. "ttf;otf"
     * @param executor   where to deliver the result
     * @param callback   receives the chosen path, or null if canceled or failed
     */
    public static void openFile(@Nonnull String filterName,
                                @Nonnull String extensions,
                                @Nonnull Executor executor,
                                @Nonnull Consumer<String> callback) {
        final Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> show(minecraft, false, filterName, extensions, null, executor, callback));
    }

    /**
     * Show a save-file dialog. The chosen path may lack the extension, depending on the platform.
     *
     * @param filterName  a description of the accepted files, e.g. "PNG (*.png)"
     * @param extensions  the accepted extensions without "*.", separated by ';', e.g. "png"
     * @param defaultName the suggested file name, or null
     * @param executor    where to deliver the result
     * @param callback    receives the chosen path, or null if canceled or failed
     */
    public static void saveFile(@Nonnull String filterName,
                                @Nonnull String extensions,
                                @Nullable String defaultName,
                                @Nonnull Executor executor,
                                @Nonnull Consumer<String> callback) {
        final Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> show(minecraft, true, filterName, extensions, defaultName, executor, callback));
    }

    private static void show(@Nonnull Minecraft minecraft,
                             boolean save,
                             @Nonnull String filterName,
                             @Nonnull String extensions,
                             @Nullable String defaultLocation,
                             @Nonnull Executor executor,
                             @Nonnull Consumer<String> callback) {
        // SDL reads the filters when the dialog is shown and may call back on another thread
        // later, so everything handed to it must stay alive until the callback has run
        final ByteBuffer name = MemoryUtil.memUTF8(filterName);
        final ByteBuffer pattern = MemoryUtil.memUTF8(extensions);
        final ByteBuffer location = defaultLocation != null ? MemoryUtil.memUTF8(defaultLocation) : null;
        final SDL_DialogFileFilter.Buffer filters = SDL_DialogFileFilter.calloc(1);
        filters.get(0).name(name).pattern(pattern);

        final SDL_DialogFileCallback[] holder = new SDL_DialogFileCallback[1];
        holder[0] = SDL_DialogFileCallback.create((userdata, filelist, filter) -> {
            String path = null;
            if (filelist == MemoryUtil.NULL) {
                LOGGER.error(ModernUIMod.MARKER, "File dialog failed: {}", SDLError.SDL_GetError());
            } else {
                // NULL-terminated list, empty when the dialog was canceled
                long first = MemoryUtil.memGetAddress(filelist);
                if (first != MemoryUtil.NULL) {
                    path = MemoryUtil.memUTF8(first);
                }
            }
            filters.free();
            MemoryUtil.memFree(name);
            MemoryUtil.memFree(pattern);
            MemoryUtil.memFree(location);
            // never free the trampoline while it is still executing
            minecraft.schedule(() -> holder[0].free());
            final String result = path;
            executor.execute(() -> callback.accept(result));
        });

        final long window = minecraft.getWindow().handle();
        if (save) {
            SDLDialog.SDL_ShowSaveFileDialog(holder[0], MemoryUtil.NULL, window, filters, location);
        } else {
            SDLDialog.SDL_ShowOpenFileDialog(holder[0], MemoryUtil.NULL, window, filters, location, false);
        }
    }
}
