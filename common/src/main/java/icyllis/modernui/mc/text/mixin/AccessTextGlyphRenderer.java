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

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * The per-submit state {@code TextFeatureRenderer.buildGroup} keeps in its glyph visitor,
 * read by {@link MixinTextFeatureRenderer} in place of the visitor itself.
 */
@Mixin(targets = "net.minecraft.client.renderer.feature.TextFeatureRenderer$GlyphRenderer")
public interface AccessTextGlyphRenderer {

    @Accessor("pose")
    Matrix4f modernUI_MC$getPose();

    @Accessor("lightCoords")
    int modernUI_MC$getLightCoords();

    @Accessor("displayMode")
    Font.DisplayMode modernUI_MC$getDisplayMode();

    // the enclosing renderer, which owns the vertex builders of this group
    @Accessor("this$0")
    TextFeatureRenderer modernUI_MC$getOwner();
}
