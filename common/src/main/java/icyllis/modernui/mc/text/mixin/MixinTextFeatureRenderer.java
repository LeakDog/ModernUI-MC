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

package icyllis.modernui.mc.text.mixin;

import icyllis.modernui.mc.text.ModernTextRenderer;
import icyllis.modernui.mc.text.TextLayout;
import icyllis.modernui.mc.text.TextLayoutEngine;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * All 3D world text: signs, text displays, maps and entity name tags. 26.3 merged the
 * former {@code NameTagFeatureRenderer} into this renderer, so this is the only entry.
 * <p>
 * {@code buildGroup} stays vanilla, it sets up the per-submit state and dispatches on the
 * submit content. Only text content is taken over here and drawn by the Modern Text Engine;
 * standalone backgrounds are still drawn by vanilla.
 */
@Mixin(TextFeatureRenderer.class)
public abstract class MixinTextFeatureRenderer {

    @Inject(method = "renderText", at = @At("HEAD"), cancellable = true)
    private static void onRenderText(Font font,
                                     @Coerce AccessTextGlyphRenderer glyphRenderer,
                                     TextFeatureRenderer.Content.Text text,
                                     CallbackInfo ci) {
        ci.cancel();

        final TextLayout.BufferSource source =
                ((AccessRenderTypeFeatureRenderer) glyphRenderer.modernUI_MC$getOwner())
                        ::modernUI_MC$getVertexBuilder;

        final boolean wasInWorldRendering = TextLayoutEngine.sCurrentInWorldRendering;
        TextLayoutEngine.sCurrentInWorldRendering = true;
        try {
            if (text.outlineColor() == 0) {
                ModernTextRenderer.drawWorldText(text.string(),
                        text.x(), text.y(), text.color(), text.dropShadow(),
                        glyphRenderer.modernUI_MC$getPose(), source,
                        glyphRenderer.modernUI_MC$getDisplayMode(),
                        text.backgroundColor(), glyphRenderer.modernUI_MC$getLightCoords());
            } else {
                ModernTextRenderer.drawWorldText8xOutline(text.string(),
                        text.x(), text.y(), text.color(), text.outlineColor(),
                        glyphRenderer.modernUI_MC$getPose(), source,
                        glyphRenderer.modernUI_MC$getLightCoords());
            }
        } finally {
            TextLayoutEngine.sCurrentInWorldRendering = wasInWorldRendering;
        }
    }
}
