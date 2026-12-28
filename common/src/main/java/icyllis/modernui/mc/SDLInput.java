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

import icyllis.modernui.view.KeyEvent;
import icyllis.modernui.view.MotionEvent;
import org.jetbrains.annotations.ApiStatus;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.system.MemoryUtil;

import static org.lwjgl.sdl.SDLKeycode.*;

/**
 * Translates the game's input, which is SDL input since 26.3, into the framework's.
 * <p>
 * Key events carry an SDL scancode as their key and SDL modifier bits; mouse buttons are
 * SDL buttons, 1-based, left/middle/right. The framework keeps its own key codes, meta
 * state and button bits.
 */
@ApiStatus.Internal
public final class SDLInput {

    private SDLInput() {
    }

    /**
     * @param scancode an SDL scancode, e.g. {@code KeyEvent.key()} of the game
     * @return the framework key code, or {@link KeyEvent#KEY_UNKNOWN}
     */
    public static int toKeyCode(int scancode) {
        final int[] table = KeyEvent.SDL2FW;
        return scancode >= 0 && scancode < table.length ? table[scancode] : KeyEvent.KEY_UNKNOWN;
    }

    /**
     * @param mods SDL modifier bits, e.g. {@code KeyEvent.modifiers()} of the game
     * @return the framework meta state, both the side-specific and the combined flags
     */
    public static int toMetaState(int mods) {
        int meta = 0;
        if ((mods & SDL_KMOD_LSHIFT) != 0) {
            meta |= KeyEvent.META_SHIFT_ON | KeyEvent.META_LEFT_SHIFT_ON;
        }
        if ((mods & SDL_KMOD_RSHIFT) != 0) {
            meta |= KeyEvent.META_SHIFT_ON | KeyEvent.META_RIGHT_SHIFT_ON;
        }
        if ((mods & SDL_KMOD_LCTRL) != 0) {
            meta |= KeyEvent.META_CTRL_ON | KeyEvent.META_LEFT_CTRL_ON;
        }
        if ((mods & SDL_KMOD_RCTRL) != 0) {
            meta |= KeyEvent.META_CTRL_ON | KeyEvent.META_RIGHT_CTRL_ON;
        }
        if ((mods & SDL_KMOD_LALT) != 0) {
            meta |= KeyEvent.META_ALT_ON | KeyEvent.META_LEFT_ALT_ON;
        }
        if ((mods & SDL_KMOD_RALT) != 0) {
            meta |= KeyEvent.META_ALT_ON | KeyEvent.META_RIGHT_ALT_ON;
        }
        if ((mods & SDL_KMOD_LGUI) != 0) {
            meta |= KeyEvent.META_META_ON | KeyEvent.META_LEFT_META_ON;
        }
        if ((mods & SDL_KMOD_RGUI) != 0) {
            meta |= KeyEvent.META_META_ON | KeyEvent.META_RIGHT_META_ON;
        }
        if ((mods & SDL_KMOD_NUM) != 0) {
            meta |= KeyEvent.META_NUM_LOCK_ON;
        }
        if ((mods & SDL_KMOD_CAPS) != 0) {
            meta |= KeyEvent.META_CAPS_LOCK_ON;
        }
        if ((mods & SDL_KMOD_SCROLL) != 0) {
            meta |= KeyEvent.META_SCROLL_LOCK_ON;
        }
        return meta;
    }

    /**
     * @param button an SDL mouse button, 1-based, e.g. {@code MouseButtonInfo.button()}
     * @return the framework button bit, or 0 if the framework has none for it
     */
    public static int toButton(int button) {
        return switch (button) {
            case SDLMouse.SDL_BUTTON_LEFT -> MotionEvent.BUTTON_PRIMARY;
            case SDLMouse.SDL_BUTTON_RIGHT -> MotionEvent.BUTTON_SECONDARY;
            case SDLMouse.SDL_BUTTON_MIDDLE -> MotionEvent.BUTTON_TERTIARY;
            case SDLMouse.SDL_BUTTON_X1 -> MotionEvent.BUTTON_BACK;
            case SDLMouse.SDL_BUTTON_X2 -> MotionEvent.BUTTON_FORWARD;
            default -> 0;
        };
    }

    /**
     * @return the framework button state of the buttons currently held down
     */
    public static int getButtonState() {
        final int mask = SDLMouse.nSDL_GetMouseState(MemoryUtil.NULL, MemoryUtil.NULL);
        int state = 0;
        if ((mask & SDLMouse.SDL_BUTTON_LMASK) != 0) {
            state |= MotionEvent.BUTTON_PRIMARY;
        }
        if ((mask & SDLMouse.SDL_BUTTON_RMASK) != 0) {
            state |= MotionEvent.BUTTON_SECONDARY;
        }
        if ((mask & SDLMouse.SDL_BUTTON_MMASK) != 0) {
            state |= MotionEvent.BUTTON_TERTIARY;
        }
        if ((mask & SDLMouse.SDL_BUTTON_X1MASK) != 0) {
            state |= MotionEvent.BUTTON_BACK;
        }
        if ((mask & SDLMouse.SDL_BUTTON_X2MASK) != 0) {
            state |= MotionEvent.BUTTON_FORWARD;
        }
        return state;
    }
}
